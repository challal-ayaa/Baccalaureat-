package com.bacplus.utils;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class DatabaseUtil {
    private static SessionFactory sessionFactory;

    static {
        try {
            // Create the SessionFactory from hibernate.cfg.xml
            sessionFactory = new Configuration()
                    .configure("hibernate.cfg.xml") // Load hibernate configuration
                    .addAnnotatedClass(com.bacplus.models.Category.class)
                    .addAnnotatedClass(com.bacplus.models.Word.class)
                    .addAnnotatedClass(com.bacplus.models.Player.class)
                    .addAnnotatedClass(com.bacplus.models.GameSession.class)
                    .buildSessionFactory();
        } catch (Throwable ex) {
            // Make sure you log the exception, as it might be swallowed
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        // Close caches and connection pools
        getSessionFactory().close();
    }
}