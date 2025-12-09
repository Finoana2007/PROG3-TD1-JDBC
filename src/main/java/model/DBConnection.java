package model;

import com.sun.jdi.connect.spi.Connection;

import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // ⚠️ Variables en clair (OBLIGATOIRE pour le devoir)
    private static final String URL = "jdbc:postgresql://localhost:5432/product_management_db";
    private static final String USER = "product_manager_user";
    private static final String PASSWORD = "123456";

    // Méthode qui retourne une connexion active à PostgreSQL
    public static Connection getDBConnection() throws SQLException {
        return (Connection) DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
