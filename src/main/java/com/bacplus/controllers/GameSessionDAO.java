package com.bacplus.controllers;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.bacplus.models.GameSession;
import com.bacplus.utils.DatabaseUtil;

public class GameSessionDAO {

    public void saveGameSession(GameSession gameSession) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(gameSession);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void updateGameSession(GameSession gameSession) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(gameSession);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void deleteGameSession(Long gameSessionId) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            GameSession gameSession = session.get(GameSession.class, gameSessionId);
            if (gameSession != null) {
                session.delete(gameSession);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public GameSession getGameSessionById(Long id) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            return session.get(GameSession.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<GameSession> getAllGameSessions() {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<GameSession> query = session.createQuery("FROM GameSession", GameSession.class);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<GameSession> getGameSessionsByMode(String gameMode) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<GameSession> query = session.createQuery(
                    "FROM GameSession WHERE gameMode = :gameMode", GameSession.class);
            query.setParameter("gameMode", gameMode);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public GameSession getGameSessionByRoomCode(String roomCode) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<GameSession> query = session.createQuery(
                    "FROM GameSession WHERE roomCode = :roomCode", GameSession.class);
            query.setParameter("roomCode", roomCode);
            List<GameSession> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<GameSession> getWaitingGameSessions() {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<GameSession> query = session.createQuery(
                    "FROM GameSession WHERE status = 'WAITING'", GameSession.class);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}