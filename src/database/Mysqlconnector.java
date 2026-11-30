package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.FileInputStream;

public class Mysqlconnector implements Databaseconnection 
{
    @Override
    public Connection openConnection() 
    {
        try 
        {
            Properties props = new Properties();
            FileInputStream in = new FileInputStream("db.properties");
            props.load(in);
            in.close();

            String url = props.getProperty("db.url");
            String username = props.getProperty("db.user");
            String password = props.getProperty("db.password");
            
            Connection connection = DriverManager.getConnection(url, username, password);
            
            if(connection == null)
            {
                System.out.println("Not connected");
            }
            else
            {
                System.out.println("Connection successful");
            }
            return connection;
            
        } 
        catch (Exception e) 
        {
            System.out.println("Connection Error: " + e);
            return null;
        }
    }

    public static void main(String[] args) 
    {
        new Mysqlconnector().openConnection();
    }
}
