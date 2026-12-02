package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.Properties;
import java.io.FileInputStream;

public class DatabaseInitializer {

    public static void initialize() {

        Mysqlconnection mysql = new Mysqlconnection();

        try {
            Connection connection = mysql.openConnection("db.url");

            Statement statement = connection.createStatement();

            statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS librarymanagementsystem"
            );

            statement.close();
            connection.close();

            Connection dbConnection = mysql.openConnection("db.database");

            Statement dbStatement = dbConnection.createStatement();

            dbStatement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS books(
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    title VARCHAR(255) NOT NULL,
                    author VARCHAR(255) NOT NULL,
                    isbn VARCHAR(50) UNIQUE NOT NULL,
                    category VARCHAR(100) NOT NULL,
                    publication_date DATE,
                    quantity INT NOT NULL,
                    status VARCHAR(50) DEFAULT 'Available'
                )
            """);

            dbStatement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS book_reports(
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    book_id INT NOT NULL,
                    report_type VARCHAR(20) NOT NULL,
                    quantity INT NOT NULL,
                    report_date DATE NOT NULL,
                    description VARCHAR(255),
                    FOREIGN KEY (book_id) REFERENCES books(id)
                )
            """);

            dbStatement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users(
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(100) UNIQUE NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL
                )
            """);

            Properties props = new Properties();

            try (FileInputStream in = new FileInputStream("db.properties")) {
                props.load(in);
            }

            if (props.getProperty("admin.username") == null ||
                props.getProperty("admin.email") == null ||
                props.getProperty("admin.password") == null) {

                throw new Exception("Missing admin configuration in db.properties");
            }

            PreparedStatement checkAdmin = dbConnection.prepareStatement(
                    "SELECT * FROM users WHERE username=?"
            );

            checkAdmin.setString(1, props.getProperty("admin.username"));

            ResultSet rs = checkAdmin.executeQuery();

            if (!rs.next()) {

                PreparedStatement insertAdmin = dbConnection.prepareStatement("""
                    INSERT INTO users (username, email, password)
                    VALUES (?, ?, ?)
                """);

                insertAdmin.setString(1, props.getProperty("admin.username"));
                insertAdmin.setString(2, props.getProperty("admin.email"));
                insertAdmin.setString(3, props.getProperty("admin.password"));

                insertAdmin.executeUpdate();
                insertAdmin.close();
            }

            rs.close();
            checkAdmin.close();
            dbStatement.close();
            dbConnection.close();

            System.out.println("Database Ready");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
