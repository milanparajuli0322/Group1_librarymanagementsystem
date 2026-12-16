package dao;

import database.Mysqlconnection;
import model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ActivityLogDAO
{
    public static void log(String action, String details)
    {
        Integer userId = null;
        String username = "SYSTEM";

        if (UserSession.getCurrentUser() != null)
        {
            userId = UserSession.getCurrentUser().getId();
            username = UserSession.getCurrentUser().getUsername();
        }

        logActivity(userId, username, action, details);
    }

    public static void logActivity(Integer userId, String username, String action, String details)
    {
        String sql = "INSERT INTO activity_logs "
                + "(user_id, username, action, details) "
                + "VALUES (?, ?, ?, ?)";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                if (userId == null)
                {
                    statement.setNull(1, java.sql.Types.INTEGER);
                }
                else
                {
                    statement.setInt(1, userId);
                }

                statement.setString(2, username == null || username.trim().isEmpty() ? "SYSTEM" : username);
                statement.setString(3, action == null ? "UNKNOWN" : action);
                statement.setString(4, details == null ? "" : details);

                statement.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to log activity", e);
        }
    }
}
