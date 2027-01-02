package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.FileInputStream;

public class Mysqlconnection implements Dbconnection
{
    private static class Config
    {
        final String url;
        final String user;
        final String password;

        Config(String url, String user, String password)
        {
            this.url = url;
            this.user = user;
            this.password = password;
        }
    }

    public Connection openConnection(String urlKey)
    {
        try
        {
            Config cfg = load(urlKey);
            return DriverManager.getConnection(cfg.url, cfg.user, cfg.password);
        }
        catch (Exception e)
        {
            throw new RuntimeException(
                    "Database connection failed: " + e.getMessage(), e);
        }
    }

    private Config load(String urlKey) throws Exception
    {
        Properties props = new Properties();

        try (FileInputStream in = new FileInputStream("db.properties"))
        {
            props.load(in);
        }

        String url = props.getProperty(urlKey);
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        if (isBlank(url) || isBlank(user) || isBlank(password))
        {
            throw new IllegalStateException(
                    "Missing or empty database configuration: " + urlKey);
        }

        return new Config(url, user, password);
    }

    private boolean isBlank(String s)
    {
        return s == null || s.trim().isEmpty();
    }

    @Override
    public Connection openConnection()
    {
        return openConnection("db.database");
    }
}
