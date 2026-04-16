package com.hospital.smart_hospital.patterns.singleton;

/**
 * Singleton Pattern - Database Connection Manager (enforced by framework)
 * Thread-safe singleton for managing database connections
 */
public class DatabaseConnectionManager {
    private static volatile DatabaseConnectionManager instance;
    private String connectionString;

    private DatabaseConnectionManager() {
        // Private constructor to prevent instantiation
    }

    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionManager.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionManager();
                    instance.connectionString = "mongodb+srv://..."; // Atlas connection
                }
            }
        }
        return instance;
    }

    public String getConnectionString() {
        return connectionString;
    }
}
