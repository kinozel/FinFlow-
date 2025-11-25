/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package finflow;

/**
 *
 * @author MyBook Hype AMD
 */
import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConfig {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/finflow_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; // Sesuaikan password

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
