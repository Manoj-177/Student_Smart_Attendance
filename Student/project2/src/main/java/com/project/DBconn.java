package com.project;

import java.sql.Connection;

import java.sql.DriverManager;

public class DBconn {
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/project2", // ⚠ replace yourdb with your DB name
            "root",  // ⚠ your DB username
            "manoj123" // ⚠ your DB password
        );
    }
}
