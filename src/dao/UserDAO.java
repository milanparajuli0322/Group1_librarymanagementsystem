
package dao;

import database.Mysqlconnection;
import database.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO
{
    public boolean findUser(String username, String password)
    {
        String sql = "SELECT id, password FROM users "
                   + "WHERE username = ? OR email = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try(Connection connection = mysql.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, username);
                statement.setString(2, username);

                try(ResultSet rs = statement.executeQuery())
                {
                    if(rs.next())
                    {
                        int userId = rs.getInt("id");
                        String storedPassword = rs.getString("password");

                        // Check a newly hashed password
                        if(storedPassword.startsWith("pbkdf2$"))
                        {
                            return PasswordUtil.verifyPassword(
                                    password, storedPassword);
                        }

                        // Support existing plain-text passwords temporarily
                        if(storedPassword.equals(password))
                        {
                            String hashedPassword =
                                    PasswordUtil.hashPassword(password);

                            try(PreparedStatement update =
                                    connection.prepareStatement(
                                            "UPDATE users SET password = ? WHERE id = ?"))
                            {
                                update.setString(1, hashedPassword);
                                update.setInt(2, userId);
                                update.executeUpdate();
                            }

                            return true;
                        }
                    }
                }
            }
        }
        catch(Exception e)
        {
            System.out.println("Login Error: " + e.getMessage());
        }

        return false;
    }
}
