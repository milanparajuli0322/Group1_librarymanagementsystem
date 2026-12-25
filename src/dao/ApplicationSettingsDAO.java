package dao;

import database.Mysqlconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ApplicationSettingsDAO
{
    private static final int DEFAULT_TIMEOUT_MINUTES = 5;
    private static final String KEY = "session_timeout_minutes";

    public int getSessionTimeoutMinutes()
    {
        String sql = "SELECT setting_value FROM application_settings "
                + "WHERE setting_key = ?";

        Mysqlconnection db = new Mysqlconnection();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, KEY);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return Integer.parseInt(rs.getString("setting_value"));
                }
            }
        }
        catch (SQLException | NumberFormatException e)
        {
            throw new RuntimeException("Failed to retrieve application settings.", e);
        }

        return DEFAULT_TIMEOUT_MINUTES;
    }

    public void updateSessionTimeoutMinutes(int minutes)
    {
        if (minutes < 2 || minutes > 1440)
        {
            throw new IllegalArgumentException(
                    "Session timeout must be between 2 and 1440 minutes."
            );
        }

        String sql = "UPDATE application_settings "
                + "SET setting_value = ? "
                + "WHERE setting_key = ?";

        Mysqlconnection db = new Mysqlconnection();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, String.valueOf(minutes));
            ps.setString(2, KEY);

            int rows = ps.executeUpdate();

            if (rows == 0)
            {
                throw new SQLException("Session timeout setting was not found.");
            }

            ActivityLogDAO.log(
                    "SETTINGS_UPDATED",
                    "Session timeout changed to " + minutes + " minutes"
            );
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update session timeout.", e);
        }
    }
}
