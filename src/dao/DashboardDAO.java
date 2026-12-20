package dao;

import database.Mysqlconnection;
import model.DashboardStatistics;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO
{
    private final Mysqlconnection mysql;

    public DashboardDAO()
    {
        mysql = new Mysqlconnection();
    }

    public DashboardStatistics getDashboardStatistics()
    {
        String sql =
                "SELECT "
                + "(SELECT COUNT(*) FROM books) AS total_books, "
                + "(SELECT COUNT(*) FROM members) AS total_members, "
                + "(SELECT COUNT(*) FROM borrowings "
                + "WHERE status = 'BORROWED') AS active_loans, "
                + "(SELECT COUNT(*) FROM borrowings "
                + "WHERE status = 'BORROWED' "
                + "AND due_date < CURRENT_DATE) AS overdue_books";

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery())
        {
            if (resultSet.next())
            {
                return new DashboardStatistics(
                        resultSet.getInt("total_books"),
                        resultSet.getInt("total_members"),
                        resultSet.getInt("active_loans"),
                        resultSet.getInt("overdue_books")
                );
            }

            throw new SQLException(
                    "Dashboard statistics could not be retrieved."
            );
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Unable to retrieve dashboard statistics.",
                    e
            );
        }
    }
}
