package com.aracservis.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * SINGLETON DESENİ
 * Amaç: Uygulama boyunca veritabanına tek bir bağlantı nesnesi üzerinden erişmek.
 * Neden: Her DAO kendi bağlantısını açsaydı aynı SQLite dosyasına birden fazla
 * bağlantı açılır, "database is locked" hataları ve kaynak israfı oluşurdu;
 * - synchronized: aynı anda iki iş parçacığının iki örnek oluşturması engellenir.
 */
public final class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:aracservis.db";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        connect();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void connect() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Veritabanına bağlanılamadı: " + e.getMessage(), e);
        }
    }

    /** Bağlantı kapanmışsa yeniden açar ve geçerli bağlantıyı döndürür. */
    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            connect();
        }
        return connection;
    }

    public synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {

        }
    }
}
