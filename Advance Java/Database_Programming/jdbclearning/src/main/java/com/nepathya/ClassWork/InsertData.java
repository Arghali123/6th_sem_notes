package com.nepathya.ClassWork;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class InsertData {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/studentdb";
        String username = "Daenish";
        String password = "Daenish";

        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            Statement statement = connection.createStatement();
            String sql = """
                          INSERT INTO users(
                    username, email, password)
                    VALUES ( 'aayush', 'aayush@gmail.com', 'aayush@123');
                         """;

            statement.execute(sql);

            System.out.println("Inserted Data successfully");

            statement.close();
            connection.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
