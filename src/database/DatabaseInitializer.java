package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseInitializer
{
    public static void initialize()
    {
        try
        {
            Connection connection =
                    DriverManager.getConnection(
                            "db.url",
                            "db.user",
                            "db.password");

            Statement statement =
                    connection.createStatement();

            statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS librarymanagementsystem");

            connection.close();

            Connection dbConnection =
                    DriverManager.getConnection(
                            "jdbc:mysql://localhost:3306/library_management_system",
                            "root",
                            "YOUR_PASSWORD");

            Statement dbStatement =
                    dbConnection.createStatement();

            dbStatement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users(
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(100) UNIQUE NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL
                )
            """);

            PreparedStatement checkAdmin =
                    dbConnection.prepareStatement(
                            "SELECT * FROM users WHERE username=?");

            checkAdmin.setString(1, "admin");

            ResultSet rs = checkAdmin.executeQuery();

            if(!rs.next())
            {
                PreparedStatement insertAdmin =
                        dbConnection.prepareStatement(
                                """
                                INSERT INTO users
                                (username,email,password)
                                VALUES(?,?,?)
                                """);

                insertAdmin.setString(1, "admin");
                insertAdmin.setString(2, "admin@gmail.com");
                insertAdmin.setString(3, "admin123");

                insertAdmin.executeUpdate();
            }

            dbConnection.close();

            System.out.println("Database Ready");
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}
