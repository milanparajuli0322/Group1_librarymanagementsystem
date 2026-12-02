package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;

public class DatabaseInitializer
{
    public static void initialize()
    {
        Mysqlconnection mysql = new Mysqlconnection();

        try
        {
            // Create database if it does not exist
            try (Connection connection = mysql.openConnection("db.url");
                 Statement statement = connection.createStatement())
            {
                statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS librarymanagementsystem"
                );
            }

            // Connect to the application database
            try (Connection connection = mysql.openConnection("db.database"))
            {
                // Create users table
                try (Statement statement = connection.createStatement())
                {
                    statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS users(
                            id INT PRIMARY KEY AUTO_INCREMENT,
                            username VARCHAR(100) UNIQUE NOT NULL,
                            email VARCHAR(100) UNIQUE NOT NULL,
                            password VARCHAR(255) NOT NULL,
                            role VARCHAR(20) NOT NULL DEFAULT 'LIBRARIAN'
                        )
                    """);
                }

                // Add role column to existing databases
                try (Statement statement = connection.createStatement())
                {
                    try
                    {
                        statement.executeUpdate(
                            "ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'LIBRARIAN'"
                        );
                    }
                    catch (SQLException e)
                    {
                        // Ignore duplicate-column error.
                        // This means the role column already exists.
                        if (!e.getMessage().toLowerCase().contains("duplicate"))
                        {
                            throw e;
                        }
                    }
                }

                // Read admin configuration
                Properties props = new Properties();

                try (FileInputStream in = new FileInputStream("db.properties"))
                {
                    props.load(in);
                }

                String adminUsername = props.getProperty("admin.username");
                String adminEmail = props.getProperty("admin.email");
                String adminPassword = props.getProperty("admin.password");

                if (adminUsername == null ||
                    adminEmail == null ||
                    adminPassword == null)
                {
                    throw new Exception(
                        "Missing admin configuration in db.properties"
                    );
                }

                // Check whether admin already exists
                boolean adminExists;

                try (PreparedStatement check = connection.prepareStatement(
                    "SELECT id FROM users WHERE username = ?"))
                {
                    check.setString(1, adminUsername);

                    try (ResultSet rs = check.executeQuery())
                    {
                        adminExists = rs.next();
                    }
                }

                if (!adminExists)
                {
                    // Create admin account
                    try (PreparedStatement insert = connection.prepareStatement(
                        """
                        INSERT INTO users(username, email, password, role)
                        VALUES(?,?,?,'ADMIN')
                        """))
                    {
                        insert.setString(1, adminUsername);
                        insert.setString(2, adminEmail);
                        insert.setString(3, adminPassword);

                        insert.executeUpdate();
                    }
                }
                else
                {
                    // Ensure configured admin has ADMIN role
                    try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE users SET role = 'ADMIN' WHERE username = ?"))
                    {
                        update.setString(1, adminUsername);
                        update.executeUpdate();
                    }
                }
            }

            System.out.println("Database Ready");

        }
        catch (Exception e)
        {
            System.out.println("Database Initialization Error:");
            e.printStackTrace();
        }
    }
}