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

            try(FileInputStream in = new FileInputStream("db.properties"))
            {
                props.load(in);
            }

            String url = props.getProperty(urlKey);
            String username = props.getProperty("db.user");
            String password = props.getProperty("db.password");

            if(url == null || username == null || password == null)
            {
                throw new Exception("Missing database configuration: " + urlKey);
            }

            Connection connection = DriverManager.getConnection(
                    url,
                    username,
                    password
            );

            System.out.println("Connection successful");

            return connection;
        }
        catch(Exception e)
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
