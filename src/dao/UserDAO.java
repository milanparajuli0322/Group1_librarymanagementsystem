package dao;

import database.Mysqlconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO
{
    public boolean findUser(String username, String password)
    {
        String sql = "SELECT * FROM users WHERE (username = ? OR email = ?) AND password = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try(Connection connection = mysql.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, username);
                statement.setString(2, username);
                statement.setString(3, password);

                try(ResultSet rs = statement.executeQuery())
                {
                    return rs.next();
                }
            }
        }
        catch(Exception e)
        {
            System.out.println("Login Error: " + e.getMessage());
            return false;
        }
    }
}
