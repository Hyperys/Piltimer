package com.piltimer.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton que administra la conexión a la base de datos MySQL.
 * Para cambiar credenciales, editar las constantes DB_*.
 */
public class DatabaseConnection {

    // --- Configuración de conexión ---
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "piltimer_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; // Cambia por tu contraseña de MySQL

    private static final String JDBC_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City";

    private static Connection connection;

    private DatabaseConnection() {
        /* No instanciable */ }

    /**
     * Devuelve la conexión activa. Si no existe o está cerrada, crea una nueva.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
                System.out.println("[DB] Conexión establecida con " + DB_NAME);
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                        "Driver MySQL no encontrado. Verifica que mysql-connector-java esté en el classpath.", e);
            }
        }
        return connection;
    }

    /**
     * Cierra la conexión si está activa.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Conexión cerrada.");
            } catch (SQLException e) {
                System.err.println("[DB] Error al cerrar conexión: " + e.getMessage());
            }
        }
    }
}
