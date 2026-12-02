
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
            // Create database
            try(Connection connection = mysql.openConnection("db.url");
                Statement statement = connection.createStatement())
            {
                statement.executeUpdate(
                        "CREATE DATABASE IF NOT EXISTS librarymanagementsystem");
            }

            // Connect to library database
            try(Connection dbConnection = mysql.openConnection("db.database");
                Statement dbStatement = dbConnection.createStatement())
            {
                // Create users table
                dbStatement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users(
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        username VARCHAR(100) UNIQUE NOT NULL,
                        email VARCHAR(100) UNIQUE NOT NULL,
                        password VARCHAR(255) NOT NULL,
                        role VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN',
                        status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
                    )
                """);
                                // Create activity logs table
                dbStatement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS activity_logs(
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        user_id INT NULL,
                        username VARCHAR(100) NOT NULL,
                        action VARCHAR(100) NOT NULL,
                        details TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                // Add role column if missing
                addColumnIfMissing(
                        dbConnection,
                        "role",
                        "ALTER TABLE users ADD COLUMN role "
                        + "VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN'"
                );

                // Add status column if missing
                addColumnIfMissing(
                        dbConnection,
                        "status",
                        "ALTER TABLE users ADD COLUMN status "
                        + "VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'"
                );

                // Ensure password column supports hashes
                dbStatement.executeUpdate(
                        "ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL");

                // Load admin configuration
                Properties props = new Properties();

                try(FileInputStream in = new FileInputStream("db.properties"))
                {
                    props.load(in);
                }

                String adminUsername = props.getProperty("admin.username");
                String adminEmail = props.getProperty("admin.email");
                String adminPassword = props.getProperty("admin.password");

                if(adminUsername == null || adminEmail == null
                        || adminPassword == null || adminPassword.isBlank())
                {
                    throw new Exception("Missing or empty admin configuration");
                }

                // Check whether admin already exists
                try(PreparedStatement checkAdmin =
                        dbConnection.prepareStatement(
                                "SELECT id FROM users WHERE username = ?"))
                {
                    checkAdmin.setString(1, adminUsername);

                    try(ResultSet rs = checkAdmin.executeQuery())
                    {
                        if(!rs.next())
                        {
                            // Create default admin with hashed password
                            try(PreparedStatement insertAdmin =
                                    dbConnection.prepareStatement("""
                                        INSERT INTO users
                                        (username, email, password, role, status)
                                        VALUES (?, ?, ?, 'ADMIN', 'ACTIVE')
                                    """))
                            {
                                insertAdmin.setString(1, adminUsername);
                                insertAdmin.setString(2, adminEmail);
                                insertAdmin.setString(
                                        3,
                                        PasswordUtil.hashPassword(adminPassword)
                                );

                                insertAdmin.executeUpdate();
                            }
                        }
                    }
                }
            }

            System.out.println("Database Ready");
        }
        catch(Exception e)
        {
            System.out.println("Database initialization failed: "
                    + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void addColumnIfMissing(
            Connection connection, String columnName, String sql)
            throws SQLException
    {
        try(PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = 'users' AND COLUMN_NAME = ?"))
        {
            statement.setString(1, columnName);

            try(ResultSet rs = statement.executeQuery())
            {
                if(rs.next() && rs.getInt(1) == 0)
                {
                    try(Statement alterStatement = connection.createStatement())
                    {
                        alterStatement.executeUpdate(sql);
                    }
                }
            }
        }
    }
}
