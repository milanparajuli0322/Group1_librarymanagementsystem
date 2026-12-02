package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Properties;
import java.io.FileInputStream;

import dao.PasswordUtil;

public class DatabaseInitializer
{
    public static void initialize()
    {
        Mysqlconnection mysql = new Mysqlconnection();

        try
        {
            try (Connection connection = mysql.openConnection("db.url");
                 Statement statement = connection.createStatement())
            {
                statement.executeUpdate(
                        "CREATE DATABASE IF NOT EXISTS librarymanagementsystem"
                );
            }
            
            try (Connection connection = mysql.openConnection("db.database"))
            {
                try (Statement statement = connection.createStatement())
                {
                    statement.executeUpdate(
                            "CREATE TABLE IF NOT EXISTS books ("
                            + "id INT PRIMARY KEY AUTO_INCREMENT, "
                            + "title VARCHAR(255) NOT NULL, "
                            + "author VARCHAR(255) NOT NULL, "
                            + "isbn VARCHAR(50) UNIQUE NOT NULL, "
                            + "category VARCHAR(100) NOT NULL, "
                            + "publication_date DATE, "
                            + "quantity INT NOT NULL, "
                            + "status VARCHAR(50) DEFAULT 'Available'"
                            + ")"
                    );
                    
                    statement.executeUpdate(
                            "CREATE TABLE IF NOT EXISTS book_reports ("
                            + "id INT PRIMARY KEY AUTO_INCREMENT, "
                            + "book_id INT NOT NULL, "
                            + "report_type VARCHAR(20) NOT NULL, "
                            + "quantity INT NOT NULL, "
                            + "report_date DATE NOT NULL, "
                            + "description VARCHAR(255), "
                            + "FOREIGN KEY (book_id) REFERENCES books(id)"
                            + ")"
                    );

                    statement.executeUpdate(
                            "CREATE TABLE IF NOT EXISTS users ("
                            + "id INT PRIMARY KEY AUTO_INCREMENT, "
                            + "username VARCHAR(100) UNIQUE NOT NULL, "
                            + "email VARCHAR(100) UNIQUE NOT NULL, "
                            + "password VARCHAR(255) NOT NULL, "
                            + "role VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN', "
                            + "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'"
                            + ")"
                    );

                    statement.executeUpdate(
                            "CREATE TABLE IF NOT EXISTS activity_logs ("
                            + "id INT PRIMARY KEY AUTO_INCREMENT, "
                            + "user_id INT NULL, "
                            + "username VARCHAR(100) NOT NULL, "
                            + "action VARCHAR(100) NOT NULL, "
                            + "details TEXT, "
                            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                            + ")"
                    );

                    statement.executeUpdate(
                            "ALTER TABLE users "
                            + "MODIFY password VARCHAR(255) NOT NULL"
                    );
                }

                addColumnIfMissing(
                        connection,
                        "role",
                        "ALTER TABLE users ADD COLUMN role "
                        + "VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN'"
                );

                addColumnIfMissing(
                        connection,
                        "status",
                        "ALTER TABLE users ADD COLUMN status "
                        + "VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'"
                );

                Properties props = new Properties();

                try (FileInputStream input =
                        new FileInputStream("db.properties"))
                {
                    props.load(input);
                }

                String adminUsername =
                        props.getProperty("admin.username");

                String adminEmail =
                        props.getProperty("admin.email");

                String adminPassword =
                        props.getProperty("admin.password");

                if (adminUsername == null || adminEmail == null
                        || adminPassword == null
                        || adminUsername.trim().isEmpty()
                        || adminEmail.trim().isEmpty()
                        || adminPassword.trim().isEmpty())
                {
                    throw new Exception(
                            "Admin configuration is missing in db.properties"
                    );
                }

                adminUsername = adminUsername.trim();
                adminEmail = adminEmail.trim();

                boolean adminExists = false;

                try (PreparedStatement check =
                        connection.prepareStatement(
                                "SELECT id FROM users WHERE username = ?"))
                {
                    check.setString(1, adminUsername);

                    try (ResultSet result = check.executeQuery())
                    {
                        adminExists = result.next();
                    }
                }

                if (!adminExists)
                {
                    String sql = "INSERT INTO users "
                            + "(username, email, password, role, status) "
                            + "VALUES (?, ?, ?, 'ADMIN', 'ACTIVE')";

                    try (PreparedStatement insert =
                            connection.prepareStatement(sql))
                    {
                        insert.setString(1, adminUsername);
                        insert.setString(2, adminEmail);
                        insert.setString(
                                3,
                                PasswordUtil.hashPassword(adminPassword)
                        );

                        insert.executeUpdate();
                    }
                }
                else
                {
                    try (PreparedStatement update =
                            connection.prepareStatement(
                                    "UPDATE users SET role = 'ADMIN' "
                                    + "WHERE username = ?"))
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
            System.out.println(
                    "Database initialization failed: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private static void addColumnIfMissing(
            Connection connection,
            String columnName,
            String sql
    ) throws SQLException
    {
        String checkSql =
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = 'users' "
                + "AND COLUMN_NAME = ?";

        try (PreparedStatement check =
                connection.prepareStatement(checkSql))
        {
            check.setString(1, columnName);

            try (ResultSet result = check.executeQuery())
            {
                if (result.next() && result.getInt(1) == 0)
                {
                    try (Statement statement =
                            connection.createStatement())
                    {
                        statement.executeUpdate(sql);
                    }
                }
            }
        }
    }
}
