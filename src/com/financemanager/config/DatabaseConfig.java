package com.financemanager.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    
    private static final String URL = "jdbc:postgresql://localhost:5432/finance_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "mi_nueva_clave_123";  // ⚠️ TU NUEVA CONTRASEÑA AQUÍ
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    public static void close() {
        // No hay pool que cerrar
    }
}