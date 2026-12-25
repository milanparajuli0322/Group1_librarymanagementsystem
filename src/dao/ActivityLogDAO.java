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
        Integer uid = null;
        String who = "SYSTEM";

        if (UserSession.getCurrentUser() != null)
        {
            uid = UserSession.getCurrentUser().getId();
            who = UserSession.getCurrentUser().getUsername();
        }

        logActivity(uid, who, action, details);
    }

    public static void logActivity(Integer userId, String username,
            String action, String details)
    {
        String sql = "INSERT INTO activity_logs "
                + "(user_id, username, action, details) "
                + "VALUES (?, ?, ?, ?)";

        Mysqlconnection db = new Mysqlconnection();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            if (userId == null)
            {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            else
            {
                ps.setInt(1, userId);
            }

            ps.setString(2, safeText(username, "SYSTEM"));
            ps.setString(3, safeText(action, "UNKNOWN"));
            ps.setString(4, details == null ? "" : details);

            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to log activity", e);
        }
    }

    private static String safeText(String value, String fallback)
    {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }
}
