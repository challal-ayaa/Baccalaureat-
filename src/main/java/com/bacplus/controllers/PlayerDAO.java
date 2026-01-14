package com.bacplus.controllers;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.bacplus.models.Player;
import com.bacplus.utils.DatabaseUtil;

public class PlayerDAO {
    
    public void savePlayer(Player player) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(player);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
    
    public void updatePlayer(Player player) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(player);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
    
    public void deletePlayer(Long playerId) {
        Transaction transaction = null;
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Player player = session.get(Player.class, playerId);
            if (player != null) {
                session.delete(player);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
    
    public Player getPlayerById(Long id) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            return session.get(Player.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public List<Player> getAllPlayers() {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<Player> query = session.createQuery("FROM Player", Player.class);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public Player getPlayerByUsername(String username) {
        try (Session session = DatabaseUtil.getSessionFactory().openSession()) {
            Query<Player> query = session.createQuery(
                "FROM Player WHERE username = :username", Player.class);
            query.setParameter("username", username);
            List<Player> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}