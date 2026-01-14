package com.bacplus.controllers;

import com.bacplus.models.Word;
import com.bacplus.models.Category;
import com.bacplus.utils.DatabaseUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class WordDAO {

    public void saveWord(Word word) {
        // Prevent duplicates for the same category
        Word existing = getWordByTextAndCategory(word.getWordText(), word.getCategoryName());
        if (existing != null) {
            return;
        }

        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(word);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void updateWord(Word word) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(word);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void deleteWord(Long wordId) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Word word = session.get(Word.class, wordId);
            if (word != null) {
                session.delete(word);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public Word getWordById(Long id) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            return session.get(Word.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Word> getAllWords() {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<Word> query = session.createQuery("FROM Word", Word.class);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Word> getWordsByCategory(Category category) {
        return getWordsByCategory(category.getName());
    }

    public List<Word> getWordsByCategory(String categoryName) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<Word> query = session.createQuery(
                    "FROM Word WHERE categoryName = :categoryName", Word.class);
            query.setParameter("categoryName", categoryName);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Word getWordByTextAndCategory(String text, String categoryName) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<Word> query = session.createQuery(
                    "FROM Word WHERE LOWER(wordText) = LOWER(:text) AND categoryName = :categoryName", Word.class);
            query.setParameter("text", text);
            query.setParameter("categoryName", categoryName);
            List<Word> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Word> getWordsByCategoryWithId(Long categoryId) {
        // Since we no longer store category ID in Word, we would need to join with
        // Category table if we wanted to filter by ID.
        // For simplicity, if this is needed, we should pass the category name instead.
        // Disabling this method or making it empty for now as requested by user's shift
        // to names.
        return null;
    }

    public void validateWord(Long wordId, boolean validated) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Word word = session.get(Word.class, wordId);
            if (word != null) {
                word.setValidated(validated);
                session.update(word);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
}