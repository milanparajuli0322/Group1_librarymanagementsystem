
package dao;

import database.Mysqlconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ActivityLogDAO
{
    public void logActivity(
            Integer userId,
            String username,
            String action,
            String details)
    {
        String sql = "INSERT INTO activity_logs "
                   + "(user_id, username, action, details) "
                   + "VALUES (?, ?, ?, ?)";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try(Connection connection = mysql.openConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql))
            {
                if(userId == null)
                {
                    statement.setNull(1, java.sql.Types.INTEGER);
                }
                else
                {
                    statement.setInt(1, userId);
                }

                statement.setString(2, username);
                statement.setString(3, action);
                statement.setString(4, details);

                statement.executeUpdate();
            }
        }
        catch(SQLException e)
        {
            System.out.println("Activity Log Error: " + e.getMessage());
        }
    }
}
