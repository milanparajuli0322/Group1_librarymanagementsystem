package dao;

import database.Mysqlconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ApplicationSettingsDAO
{
    private static final int DEFAULT_TIMEOUT_MINUTES = 5;
    private static final String TIMEOUT_KEY = "session_timeout_minutes";
    private static final String OVERDUE_KEY = "overdue_fine_per_day";
    private static final String LOST_KEY = "lost_book_fine";
    private static final String DAMAGED_KEY = "damaged_book_fine";

    public int getSessionTimeoutMinutes()
    {
        return getSetting(TIMEOUT_KEY, DEFAULT_TIMEOUT_MINUTES);
    }

    public void updateSessionTimeoutMinutes(int minutes)
    {
        if (minutes < 2 || minutes > 1440)
        {
            throw new IllegalArgumentException(
                    "Session timeout must be between 2 and 1440 minutes.");
        }

        Mysqlconnection db = new Mysqlconnection();
        int previousMinutes;

        try (Connection conn = db.openConnection())
        {
            previousMinutes = getSetting(
                    conn, TIMEOUT_KEY, DEFAULT_TIMEOUT_MINUTES);

            updateSetting(conn, TIMEOUT_KEY, minutes);
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to update session timeout.", e);
        }

        ActivityLogDAO.log(
                "SETTINGS_UPDATED",
                "Session timeout changed from "
                + previousMinutes + " minutes to "
                + minutes + " minutes.");
    }

    public int getOverdueFinePerDay()
    {
        return getSetting(OVERDUE_KEY, 100);
    }

    public int getLostBookFine()
    {
        return getSetting(LOST_KEY, 1000);
    }

    public int getDamagedBookFine()
    {
        return getSetting(DAMAGED_KEY, 500);
    }

    public void updateFineSettings(
            int overdueFine,
            int lostFine,
            int damagedFine)
    {
        validateFine(overdueFine, "Overdue fine");
        validateFine(lostFine, "Lost book fine");
        validateFine(damagedFine, "Damaged book fine");

        Mysqlconnection db = new Mysqlconnection();

        int previousOverdue;
        int previousLost;
        int previousDamaged;

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                previousOverdue = getSetting(conn, OVERDUE_KEY, 100);
                previousLost = getSetting(conn, LOST_KEY, 1000);
                previousDamaged = getSetting(conn, DAMAGED_KEY, 500);

                updateSetting(conn, OVERDUE_KEY, overdueFine);
                updateSetting(conn, LOST_KEY, lostFine);
                updateSetting(conn, DAMAGED_KEY, damagedFine);

                conn.commit();
            }
            catch (SQLException | RuntimeException e)
            {
                conn.rollback();
                throw e;
            }
            finally
            {
                conn.setAutoCommit(true);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to update fine settings.", e);
        }

        ActivityLogDAO.log(
                "FINE_SETTINGS_UPDATED",
                "Overdue fine changed from NPR "
                + previousOverdue + " to NPR "
                + overdueFine + " per day, lost book fine changed from NPR "
                + previousLost + " to NPR "
                + lostFine + ", and damaged book fine changed from NPR "
                + previousDamaged + " to NPR "
                + damagedFine + ".");
    }

    private int getSetting(String key, int defaultValue)
    {
        Mysqlconnection db = new Mysqlconnection();

        try (Connection conn = db.openConnection())
        {
            return getSetting(conn, key, defaultValue);
        }
        catch (SQLException | NumberFormatException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve application setting: " + key, e);
        }
    }

    private int getSetting(
            Connection conn, String key, int defaultValue)
            throws SQLException
    {
        String sql = "SELECT setting_value FROM application_settings "
                + "WHERE setting_key = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, key);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return Integer.parseInt(
                            rs.getString("setting_value"));
                }
            }
        }

        return defaultValue;
    }

    private void updateSetting(Connection conn, String key, int value)
            throws SQLException
    {
        String sql = "INSERT INTO application_settings "
                + "(setting_key, setting_value) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "setting_value = VALUES(setting_value)";

        try (PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, key);
            ps.setString(2, String.valueOf(value));
            ps.executeUpdate();
        }
    }

    private void validateFine(int amount, String name)
    {
        if (amount <= 0 || amount > 1000000)
        {
            throw new IllegalArgumentException(
                    name + " must be between NPR 1 and NPR 1,000,000.");
        }
    }
}
