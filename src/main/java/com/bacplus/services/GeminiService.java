package com.bacplus.services;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.HashMap;

public class GeminiService {
    // informations pour l'api
    private static final String API_KEY = "VOTRE_CLE_API_ICI";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key="
            + API_KEY;

    private final HttpClient httpClient;
    private final Gson gson;

    // Constructeur pour la creation de l'api
    public GeminiService() {
        this.httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.gson = new Gson();
    }

    // Fonction pour valider les mots
    public CompletableFuture<Map<String, Boolean>> validateBatch(Map<String, String> answers, String letter) {
        if (answers == null || answers.isEmpty()) {
            return CompletableFuture.completedFuture(new HashMap<>());
        }
        // prompt pour valider les mots
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append(
                "Tu es l'arbitre d'un jeu de Petit Bac. Valide les mots suivants pour leurs catégories respectives. ");
        promptBuilder.append("Tous les mots doivent obligatoirement commencer par la lettre '").append(letter)
                .append("'. ");
        promptBuilder.append("Sois strict sur les catégories (une Pomme n'est pas un Pays). ");
        promptBuilder.append("Réponds UNIQUEMENT au format JSON avec une clé pour chaque catégorie : ");
        promptBuilder
                .append("{ \"Catégorie1\": boolean, \"Catégorie2\": boolean, ... }. \n\nListe des mots à valider :\n");

        for (Map.Entry<String, String> entry : answers.entrySet()) {
            promptBuilder.append("- ").append(entry.getKey()).append(" : \"").append(entry.getValue()).append("\"\n");
        }
        // prompt en json
        String promptText = promptBuilder.toString();

        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", promptText);

        JsonArray parts = new JsonArray();
        parts.add(textPart);

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject requestBody = new JsonObject();
        requestBody.add("contents", contents);

        String jsonBody = gson.toJson(requestBody);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    Map<String, Boolean> results = new HashMap<>();
                    for (String cat : answers.keySet()) {
                        results.put(cat, false);
                    }

                    if (response.statusCode() != 200) {
                        System.err
                                .println("GEMINI BATCH API ERROR: " + response.statusCode() + " - " + response.body());
                        return new HashMap<>();
                    }

                    try {
                        JsonObject responseJson = gson.fromJson(response.body(), JsonObject.class);
                        String contentText = responseJson.getAsJsonArray("candidates")
                                .get(0).getAsJsonObject()
                                .getAsJsonObject("content")
                                .getAsJsonArray("parts")
                                .get(0).getAsJsonObject()
                                .get("text").getAsString();

                        String cleanJson = contentText.replaceAll("(?s)```json(.*?)```", "$1")
                                .replaceAll("```", "")
                                .trim();

                        JsonObject batchResult = gson.fromJson(cleanJson, JsonObject.class);

                        for (String cat : answers.keySet()) {
                            if (batchResult.has(cat)) {
                                results.put(cat, batchResult.get(cat).getAsBoolean());
                            }
                        }

                        System.out.println("GEMINI BATCH VALIDATION SUCCESSFUL");
                        return results;

                    } catch (Exception e) {
                        System.err.println("GEMINI BATCH PARSING ERROR: " + e.getMessage());
                        System.err.println("RAW CONTENT: " + response.body());
                        return results;
                    }
                });
    }

    // Fonction pour valider un mot unique
    public CompletableFuture<Boolean> isValidWord(String word, String category, String letter) {
        Map<String, String> single = new HashMap<>();
        single.put(category, word);
        return validateBatch(single, letter).thenApply(res -> res.getOrDefault(category, false));
    }
}
