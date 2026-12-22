package com.nepathya.ClassWork;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CRUD {

    private static final String URL = "jdbc:postgresql://localhost:5432/studentdb";
    private static final String USER = "Daenish";
    private static final String PASSWORD = "Daenish";

    public static void main(String[] args) {
        String insertSql = "INSERT INTO users (id,username, email, password) VALUES (?,?, ?, ?)";
        String updateSql = "UPDATE users SET email = ?, password = ? WHERE id = ?";
        String deleteSql = "DELETE FROM users WHERE id = ?";
        String selectSql = "SELECT id, username, email, password FROM users ORDER BY id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false);

            // 1. Insert 3 students
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStudent(insertStmt,1,"Daenish", "daenish@gmail.com", "daenish@123");
                insertStudent(insertStmt,2, "Aayush", "aayush@gmail.com", "aayush@123");
                insertStudent(insertStmt,3, "Ashik", "ashik@gmail.com", "ashik@123");
                int[] insertedCounts = insertStmt.executeBatch();
                System.out.println("Inserted rows: " + insertedCounts.length);
            }

            // 2. Update one student (id = 2)
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, "hari@gmail.com");
                updateStmt.setString(2, "hari@123");
                updateStmt.setInt(3, 2);
                int updatedRows = updateStmt.executeUpdate();
                System.out.println("Updated rows: " + updatedRows);
            }

            // 3. Delete one student record (id = 3)
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, 3);
                int deletedRows = deleteStmt.executeUpdate();
                System.out.println("Deleted rows: " + deletedRows);
            }

            conn.commit();

            // Display remaining rows
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                    ResultSet rs = selectStmt.executeQuery()) {
                System.out.println("\nCurrent users table:");
                while (rs.next()) {
                    System.out.printf("id=%d | username=%s | email=%s | password=%s%n",
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("password"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void insertStudent(PreparedStatement stmt, int id, String username, String email, String password)
            throws SQLException {

        stmt.setInt(1, id);
        stmt.setString(2, username);
        stmt.setString(3, email);
        stmt.setString(4, password);
        stmt.addBatch();
    }
}