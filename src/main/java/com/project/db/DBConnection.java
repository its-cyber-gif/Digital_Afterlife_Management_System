package com.project.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;

public class DBConnection {

    private static Connection con;

    public static Connection getConnection() {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            Properties props = new Properties();

            InputStream input = DBConnection.class
                    .getClassLoader()
                    .getResourceAsStream("application.properties");

            if (input == null) {
                throw new RuntimeException(" db.properties file not found in resources folder");
            }

            props.load(input);
            String url = props.getProperty("db.url");
            String username = props.getProperty("db.username");
            String password = props.getProperty("db.password");
            con = DriverManager.getConnection(url, username, password);

            System.out.println(" Database Connected Successfully");

        } catch (Exception e) {
            System.out.println(" Database Connection Failed");
            e.printStackTrace();
        }

        return con;
    }
}