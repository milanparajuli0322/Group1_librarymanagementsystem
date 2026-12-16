package dao;

import database.Mysqlconnection;
import model.ReportActivity;
import model.ReportStatistic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO
{
    private final Mysqlconnection database;

    public ReportDAO()
    {
        database = new Mysqlconnection();
    }

    public List<ReportStatistic> getMostBorrowedBooks(int month)
    {
        String sql =
                "SELECT b.id, b.title, COUNT(br.id) AS total " +
                "FROM borrowings br " +
                "INNER JOIN books b ON br.book_id = b.id " +
                "WHERE (? = 0 OR (MONTH(br.borrow_date) = ? " +
                "AND YEAR(br.borrow_date) = YEAR(CURDATE()))) " +
                "GROUP BY b.id, b.title " +
                "ORDER BY total DESC, b.title ASC " +
                "LIMIT 5";

        List<ReportStatistic> results = new ArrayList<>();

        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, month);
            statement.setInt(2, month);

            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    results.add(new ReportStatistic(
                            result.getInt("id"),
                            result.getString("title"),
                            result.getInt("total")
                    ));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Unable to retrieve most borrowed books: " + e.getMessage(), e
            );
        }

        return results;
    }

    public List<ReportStatistic> getMostActiveMembers(int month)
    {
        String sql =
                "SELECT m.id, m.name, COUNT(br.id) AS total " +
                "FROM borrowings br " +
                "INNER JOIN members m ON br.member_id = m.id " +
                "WHERE (? = 0 OR (MONTH(br.borrow_date) = ? " +
                "AND YEAR(br.borrow_date) = YEAR(CURDATE()))) " +
                "GROUP BY m.id, m.name " +
                "ORDER BY total DESC, m.name ASC " +
                "LIMIT 5";

        List<ReportStatistic> results = new ArrayList<>();

        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, month);
            statement.setInt(2, month);

            try (ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    results.add(new ReportStatistic(
                            result.getInt("id"),
                            result.getString("name"),
                            result.getInt("total")
                    ));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Unable to retrieve most active members: " + e.getMessage(), e
            );
        }

        return results;
    }

    public List<ReportActivity> getRecentActivity()
    {
        String sql =
                "SELECT username, action, details, created_at " +
                "FROM activity_logs " +
                "ORDER BY created_at DESC, id DESC";

        List<ReportActivity> results = new ArrayList<>();

        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery())
        {
            while (result.next())
            {
                results.add(new ReportActivity(
                        result.getString("username"),
                        result.getString("action"),
                        result.getString("details"),
                        result.getTimestamp("created_at") == null
                                ? ""
                                : result.getTimestamp("created_at").toString()
                ));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Unable to retrieve recent activity: " + e.getMessage(), e
            );
        }

        return results;
    }
}
