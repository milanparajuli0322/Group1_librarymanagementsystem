package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.FileInputStream;

public class Mysqlconnection implements Dbconnection
{
    public Connection openConnection(String urlKey)
    {
        try
        {
            Properties props = new Properties();

            try (FileInputStream in = new FileInputStream("db.properties"))
            {
                props.load(in);
            }

            String url = props.getProperty(urlKey);
            String username = props.getProperty("db.user");
            String password = props.getProperty("db.password");

            if (url == null || url.trim().isEmpty()|| username == null || username.trim().isEmpty()|| password == null || password.trim().isEmpty())
            {
                throw new IllegalStateException("Missing or empty database configuration: " + urlKey);
            }

            return DriverManager.getConnection(url, username, password);
        }
        catch (Exception e)
        {
            throw new RuntimeException("Database connection failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Connection openConnection()
    {
        return openConnection("db.database");
    }
}
