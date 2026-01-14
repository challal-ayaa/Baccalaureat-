package com.bacplus.services;

import com.bacplus.controllers.WordDAO;
import com.bacplus.models.Word;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ValidationService {

    private final WordDAO wordDAO;
    private final GeminiService geminiService;

    public ValidationService() {
        this.wordDAO = new WordDAO();
        this.geminiService = new GeminiService();
    }

    /**
     * Valide un lot de mots en vérifiant d'abord la base de données locale.
     * Si un mot n'est pas trouvé ou invalide en base, utilise l'API Gemini.
     * Les nouveaux mots validés par l'API sont ensuite persistés en base.
     * 
     * @param answers Carte des catégories et mots proposés par le joueur.
     * @param letter  La lettre imposée pour cette manche.
     * @return CompletableFuture avec les résultats de validation.
     */
    public CompletableFuture<Map<String, Boolean>> validateBatch(Map<String, String> answers, String letter) {
        Map<String, Boolean> results = new HashMap<>();
        Map<String, String> toValidateWithApi = new HashMap<>();

        for (Map.Entry<String, String> entry : answers.entrySet()) {
            String category = entry.getKey();
            String wordText = entry.getValue().trim();

            if (wordText.isEmpty()) {
                results.put(category, false);
                continue;
            }

            // Vérification stricte de la lettre au premier abord (Optionnel si l'API s'en
            // charge,
            // mais plus rapide si on le fait ici)
            if (!wordText.toLowerCase().startsWith(letter.toLowerCase())) {
                results.put(category, false);
                continue;
            }

            // 1. Recherche en base de données
            Word dbWord = wordDAO.getWordByTextAndCategory(wordText, category);
            if (dbWord != null) {
                System.out.println("[VALIDATION SOURCE: DATABASE] Word: '" + wordText + "' in category: '" + category
                        + "' -> " + (dbWord.isValidated() ? "VALID" : "INVALID"));
                results.put(category, dbWord.isValidated());
            } else {
                // 2. Pas en base, on devra demander à l'API
                toValidateWithApi.put(category, wordText);
            }
        }

        if (toValidateWithApi.isEmpty()) {
            return CompletableFuture.completedFuture(results);
        }

        // 3. Appel API pour les mots inconnus
        System.out.println("[Validation] Appel API pour " + toValidateWithApi.size() + " mots...");
        return geminiService.validateBatch(toValidateWithApi, letter)
                .thenApply(apiResults -> {
                    for (Map.Entry<String, Boolean> entry : apiResults.entrySet()) {
                        String category = entry.getKey();
                        Boolean isValid = entry.getValue();
                        String wordText = toValidateWithApi.get(category);

                        // Mettre à jour les résultats finaux
                        results.put(category, isValid);

                        // Persister le nouveau mot en base pour les futures validations
                        Word newWord = new Word(wordText, category);
                        newWord.setValidated(isValid);
                        wordDAO.saveWord(newWord);
                        System.out.println("[VALIDATION SOURCE: API] Word: '" + wordText + "' in category: '" + category
                                + "' -> " + (isValid ? "VALID" : "INVALID") + " (Saved to DB)");
                    }
                    return results;
                });
    }
}
