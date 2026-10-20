package com.daily_diary.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

/**
 * HibernateUtil is a utility class that initializes and manages a singleton
 * instance of Hibernate {@link SessionFactory}.
 *
 * It loads settings from 'hibernate.cfg.xml' and optionally allows environment
 * variable overrides (DB_URL, DB_USER, DB_PASSWORD) so credentials are never hardcoded.
 */
public class HibernateUtil {

    private static StandardServiceRegistry registry;
    private static SessionFactory sessionFactory;

    // Private constructor to prevent instantiation
    private HibernateUtil() {
    }

    /**
     * Builds and returns the singleton SessionFactory instance.
     * Uses StandardServiceRegistryBuilder following Hibernate 6 recommendations.
     *
     * @return active SessionFactory
     */
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                // Step 1: Create StandardServiceRegistryBuilder and load hibernate.cfg.xml
                StandardServiceRegistryBuilder registryBuilder = new StandardServiceRegistryBuilder()
                        .configure("hibernate.cfg.xml");

                // Step 2: Allow environment variables to override DB credentials if present
                String envUrl = System.getenv("DB_URL");
                String envUser = System.getenv("DB_USER");
                String envPass = System.getenv("DB_PASSWORD");

                if (envUrl != null && !envUrl.trim().isEmpty()) {
                    registryBuilder.applySetting("hibernate.connection.url", envUrl);
                }
                if (envUser != null && !envUser.trim().isEmpty()) {
                    registryBuilder.applySetting("hibernate.connection.username", envUser);
                }
                if (envPass != null) {
                    registryBuilder.applySetting("hibernate.connection.password", envPass);
                }

                // Step 3: Build registry
                registry = registryBuilder.build();

                // Step 4: Build Metadata & SessionFactory
                MetadataSources sources = new MetadataSources(registry);
                Metadata metadata = sources.getMetadataBuilder().build();
                sessionFactory = metadata.getSessionFactoryBuilder().build();

            } catch (Exception e) {
                System.err.println("\n[ERROR] Initial SessionFactory creation failed: " + e.getMessage());
                System.err.println("[TIP] 1. Ensure MySQL service is running on port 3306.");
                System.err.println("[TIP] 2. Verify that database 'daily_diary' exists (Run 'CREATE DATABASE daily_diary;').");
                System.err.println("[TIP] 3. Check username/password in 'src/main/resources/hibernate.cfg.xml'.\n");
                if (registry != null) {
                    StandardServiceRegistryBuilder.destroy(registry);
                }
                throw new ExceptionInInitializerError(e);
            }
        }
        return sessionFactory;
    }

    /**
     * Closes the SessionFactory and releases caches and connection pools.
     * Must be invoked during application termination.
     */
    public static synchronized void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
        if (registry != null) {
            StandardServiceRegistryBuilder.destroy(registry);
        }
        try {
            com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
        } catch (Throwable ignored) {
        }
    }
}
