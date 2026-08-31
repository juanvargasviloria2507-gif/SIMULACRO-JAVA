package com.vetcare.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // TODO: ajusta estos datos a tu base de datos (MySQL o PostgreSQL)
    private static final String URL = "jdbc:mysql://localhost:3306/vetcare_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Gui1193.";

    // IMPORTANTE: no está permitido usar una única conexión global abierta durante toda la app.
    // Cada método de los repositorios debe abrir su propia conexión con try-with-resources
    // y cerrarla al terminar. Este método es solo una fábrica de conexiones nuevas.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
