
package dao;

import database.Mysqlconnection;
import database.PasswordUtil;
import model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO
{
    public User authenticateUser(String username, String password)
    {
        String sql = "SELECT id, username, email, password, role, status "
                   + "FROM users WHERE username = ? OR email = ?";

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
                        int id = rs.getInt("id");
                        String storedPassword = rs.getString("password");
                        String role = rs.getString("role");
                        String status = rs.getString("status");

                        if(!"ACTIVE".equalsIgnoreCase(status))
                        {
                            return null;
                        }

                        boolean validPassword;

                        if(storedPassword.startsWith("pbkdf2$"))
                        {
                            validPassword = PasswordUtil.verifyPassword(
                                    password, storedPassword);
                        }
                        else
                        {
                            validPassword = storedPassword.equals(password);

                            if(validPassword)
                            {
                                String hashedPassword =
                                        PasswordUtil.hashPassword(password);

                                try(PreparedStatement update =
                                        connection.prepareStatement(
                                                "UPDATE users SET password = ? WHERE id = ?"))
                                {
                                    update.setString(1, hashedPassword);
                                    update.setInt(2, id);
                                    update.executeUpdate();
                                }
                            }
                        }

                        if(validPassword)
                        {
                            return new User(
                                    id,
                                    rs.getString("username"),
                                    rs.getString("email"),
                                    null,
                                    role,
                                    status
                            );
                        }
                    }
                }
            }
        }
        catch(Exception e)
        {
            System.out.println("Authentication Error: " + e.getMessage());
        }

        return null;
    }
}
