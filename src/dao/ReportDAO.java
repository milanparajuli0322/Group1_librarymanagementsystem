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
    private final Mysqlconnection db = new Mysqlconnection();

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

        List<ReportStatistic> list = new ArrayList<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, month);
            ps.setInt(2, month);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    list.add(new ReportStatistic(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getInt("total")));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Unable to retrieve most borrowed books: " + e.getMessage(), e);
        }

        return list;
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

        List<ReportStatistic> list = new ArrayList<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, month);
            ps.setInt(2, month);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    list.add(new ReportStatistic(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("total")));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Unable to retrieve most active members: " + e.getMessage(), e);
        }

        return list;
    }

    public List<ReportActivity> getRecentActivity()
    {
        String sql =
                "SELECT username, action, details, created_at " +
                "FROM activity_logs " +
                "ORDER BY created_at DESC, id DESC";

        List<ReportActivity> list = new ArrayList<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                list.add(new ReportActivity(
                        rs.getString("username"),
                        rs.getString("action"),
                        rs.getString("details"),
                        rs.getTimestamp("created_at") == null
                                ? ""
                                : rs.getTimestamp("created_at").toString()));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Unable to retrieve recent activity: " + e.getMessage(), e);
        }

        return list;
    }
}
