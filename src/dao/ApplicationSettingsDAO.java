package dao;

import database.Mysqlconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ApplicationSettingsDAO
{
    private static final int DEFAULT_TIMEOUT_MINUTES = 5;

    public int getSessionTimeoutMinutes()
    {
        String sql = "SELECT setting_value FROM application_settings "
                + "WHERE setting_key = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, "session_timeout_minutes");

                try (ResultSet resultSet = statement.executeQuery())
                {
                    if (resultSet.next())
                    {
                        return Integer.parseInt(resultSet.getString("setting_value"));
                    }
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

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, String.valueOf(minutes));
                statement.setString(2, "session_timeout_minutes");

                int rowsUpdated = statement.executeUpdate();

                if (rowsUpdated == 0)
                {
                    throw new SQLException("Session timeout setting was not found.");
                }

                ActivityLogDAO.log(
                        "SETTINGS_UPDATED",
                        "Session timeout changed to " + minutes + " minutes"
                );
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update session timeout.", e);
        }
    }
}
