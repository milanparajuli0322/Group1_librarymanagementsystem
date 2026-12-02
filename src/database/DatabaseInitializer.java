package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.Properties;
import java.io.FileInputStream;

public class DatabaseInitializer
{
    public static void initialize()
    {
        Mysqlconnection mysql = new Mysqlconnection();

        try
        {
            Connection connection = mysql.openConnection("db.url");

            Statement statement = connection.createStatement();

            statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS librarymanagementsystem");

            statement.close();
            connection.close();

            Connection dbConnection = mysql.openConnection("db.database");

            Statement dbStatement = dbConnection.createStatement();

            dbStatement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users(
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(100) UNIQUE NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL
                )
            """);
            
            Properties props = new Properties();
            try(FileInputStream in = new FileInputStream("db.properties"))
            {
                props.load(in);
            }

            if(props.getProperty("admin.username") == null ||
               props.getProperty("admin.email") == null ||
               props.getProperty("admin.password") == null)
            {
                throw new Exception("Missing admin configuration in db.properties");
            }
            
            PreparedStatement checkAdmin =
                    dbConnection.prepareStatement(
                            "SELECT * FROM users WHERE username=?");

            checkAdmin.setString(1, props.getProperty("admin.username"));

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

                insertAdmin.setString(1, props.getProperty("admin.username"));
                insertAdmin.setString(2, props.getProperty("admin.email"));
                insertAdmin.setString(
    3,
    PasswordUtil.hashPassword(props.getProperty("admin.password"))
);
                insertAdmin.executeUpdate();

                insertAdmin.close();
            }

            rs.close();
            checkAdmin.close();
            dbStatement.close();
            dbConnection.close();

            System.out.println("Database Ready");
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}
