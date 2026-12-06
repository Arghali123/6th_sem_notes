package com.nepathya.ClassWork;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class CreateTable {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/studentdb";
        String username = "Daenish";
        String password = "Daenish";

        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            Statement statement = connection.createStatement();
            String sql = """
                           CREATE TABLE IF NOT EXISTS users (
                        id INT  PRIMARY KEY,
                        username VARCHAR(50) NOT NULL UNIQUE,
                        email TEXT NOT NULL UNIQUE,
                        password VARCHAR(50) NOT NULL
                    );
                           """;

            statement.execute(sql);

            System.out.println("Table created successfully");

            statement.close();
            connection.close();

        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();

        }
    }
}
