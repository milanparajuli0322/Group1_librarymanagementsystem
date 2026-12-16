package dao;

import database.Mysqlconnection;
import model.Borrowing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowingDAO
{
    public boolean issueBook(int memberId, int bookId)
    {
        if (memberId <= 0 || bookId <= 0)
        {
            return false;
        }

        String memberSQL =
                "SELECT membership_id, status FROM members WHERE id=? FOR UPDATE";

        String membershipSQL =
                "SELECT borrow_limit, loan_days FROM membership_types WHERE id=?";

        String countSQL =
                "SELECT COUNT(*) FROM borrowings "
                + "WHERE member_id=? AND status='BORROWED'";

        String bookSQL =
                "SELECT quantity FROM books WHERE id=? FOR UPDATE";

        String insertSQL =
                "INSERT INTO borrowings "
                + "(member_id, book_id, borrow_date, due_date, status) "
                + "VALUES (?, ?, ?, ?, 'BORROWED')";

        String updateBookSQL =
                "UPDATE books SET quantity=quantity-1 WHERE id=? AND quantity>0";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                int membershipId;
                String memberStatus;

                try (PreparedStatement statement =
                        connection.prepareStatement(memberSQL))
                {
                    statement.setInt(1, memberId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return false;
                        }

                        membershipId = rs.getInt("membership_id");
                        memberStatus = rs.getString("status");
                    }
                }

                if (!"ACTIVE".equalsIgnoreCase(memberStatus))
                {
                    connection.rollback();
                    return false;
                }

                int borrowLimit;
                int loanDays;

                try (PreparedStatement statement =
                        connection.prepareStatement(membershipSQL))
                {
                    statement.setInt(1, membershipId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return false;
                        }

                        borrowLimit = rs.getInt("borrow_limit");
                        loanDays = rs.getInt("loan_days");
                    }
                }

                int activeBorrowings;

                try (PreparedStatement statement =
                        connection.prepareStatement(countSQL))
                {
                    statement.setInt(1, memberId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        rs.next();
                        activeBorrowings = rs.getInt(1);
                    }
                }

                if (activeBorrowings >= borrowLimit)
                {
                    connection.rollback();
                    return false;
                }

                int availableQuantity;

                try (PreparedStatement statement =
                        connection.prepareStatement(bookSQL))
                {
                    statement.setInt(1, bookId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return false;
                        }

                        availableQuantity = rs.getInt("quantity");
                    }
                }

                if (availableQuantity <= 0)
                {
                    connection.rollback();
                    return false;
                }

                LocalDate borrowDate = LocalDate.now();
                LocalDate dueDate = borrowDate.plusDays(loanDays);

                try (PreparedStatement statement =
                        connection.prepareStatement(insertSQL))
                {
                    statement.setInt(1, memberId);
                    statement.setInt(2, bookId);
                    statement.setDate(3, Date.valueOf(borrowDate));
                    statement.setDate(4, Date.valueOf(dueDate));
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(updateBookSQL))
                {
                    statement.setInt(1, bookId);

                    if (statement.executeUpdate() == 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to issue book.", e);
        }
    }

    public boolean returnBook(int borrowingId)
    {
        if (borrowingId <= 0)
        {
            return false;
        }

        String selectSQL =
                "SELECT book_id FROM borrowings "
                + "WHERE id=? AND status='BORROWED' FOR UPDATE";

        String updateBorrowingSQL =
                "UPDATE borrowings SET status='RETURNED', "
                + "returned_at=CURRENT_DATE "
                + "WHERE id=? AND status='BORROWED'";

        String updateBookSQL =
                "UPDATE books SET quantity=quantity+1 WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                int bookId;

                try (PreparedStatement statement =
                        connection.prepareStatement(selectSQL))
                {
                    statement.setInt(1, borrowingId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return false;
                        }

                        bookId = rs.getInt("book_id");
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(updateBorrowingSQL))
                {
                    statement.setInt(1, borrowingId);

                    if (statement.executeUpdate() == 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(updateBookSQL))
                {
                    statement.setInt(1, bookId);

                    if (statement.executeUpdate() == 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to return book.", e);
        }
    }

    public List<Borrowing> getActiveBorrowingsForMember(int memberId)
    {
        if (memberId <= 0)
        {
            return new ArrayList<>();
        }

        List<Borrowing> borrowings = new ArrayList<>();

        String sql =
                "SELECT b.id, b.member_id, b.book_id, "
                + "m.name AS member_name, "
                + "m.member_id AS member_code, "
                + "bk.title AS book_title, "
                + "b.borrow_date, b.due_date, b.status "
                + "FROM borrowings b "
                + "INNER JOIN members m ON b.member_id=m.id "
                + "INNER JOIN books bk ON b.book_id=bk.id "
                + "WHERE b.member_id=? AND b.status='BORROWED' "
                + "ORDER BY b.due_date ASC, b.id DESC";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, memberId);

            try (ResultSet rs = statement.executeQuery())
            {
                while (rs.next())
                {
                    borrowings.add(new Borrowing(
                            rs.getInt("id"),
                            rs.getInt("member_id"),
                            rs.getInt("book_id"),
                            rs.getString("member_name"),
                            rs.getString("member_code"),
                            rs.getString("book_title"),
                            rs.getDate("borrow_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            rs.getString("status")
                    ));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve member borrowing records.", e);
        }

        return borrowings;
    }

    public List<Borrowing> getActiveBorrowings(
            String keyword, LocalDate fromDate, LocalDate toDate)
    {
        return getBorrowings(keyword, fromDate, toDate, false);
    }

    public List<Borrowing> getOverdueBorrowings(
            String keyword, LocalDate fromDate, LocalDate toDate)
    {
        return getBorrowings(keyword, fromDate, toDate, true);
    }

    private List<Borrowing> getBorrowings(
            String keyword,
            LocalDate fromDate,
            LocalDate toDate,
            boolean overdueOnly)
    {
        List<Borrowing> borrowings = new ArrayList<>();
        List<Object> parameters = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT b.id, b.member_id, b.book_id, "
                + "m.name AS member_name, "
                + "m.member_id AS member_code, "
                + "bk.title AS book_title, "
                + "b.borrow_date, b.due_date, b.status "
                + "FROM borrowings b "
                + "INNER JOIN members m ON b.member_id=m.id "
                + "INNER JOIN books bk ON b.book_id=bk.id "
                + "WHERE b.status='BORROWED' "
        );

        if (overdueOnly)
        {
            sql.append("AND b.due_date < CURRENT_DATE ");
        }

        if (keyword != null && !keyword.trim().isEmpty())
        {
            sql.append("AND (m.name LIKE ? OR m.member_id LIKE ?) ");

            String search = "%" + keyword.trim() + "%";
            parameters.add(search);
            parameters.add(search);
        }

        if (fromDate != null)
        {
            sql.append(overdueOnly
                    ? "AND b.due_date >= ? "
                    : "AND b.borrow_date >= ? ");

            parameters.add(Date.valueOf(fromDate));
        }

        if (toDate != null)
        {
            sql.append(overdueOnly
                    ? "AND b.due_date <= ? "
                    : "AND b.borrow_date <= ? ");

            parameters.add(Date.valueOf(toDate));
        }

        sql.append(overdueOnly
                ? "ORDER BY b.due_date ASC, b.id DESC"
                : "ORDER BY b.borrow_date DESC, b.id DESC");

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString()))
        {
            for (int i = 0; i < parameters.size(); i++)
            {
                statement.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = statement.executeQuery())
            {
                while (rs.next())
                {
                    borrowings.add(new Borrowing(
                            rs.getInt("id"),
                            rs.getInt("member_id"),
                            rs.getInt("book_id"),
                            rs.getString("member_name"),
                            rs.getString("member_code"),
                            rs.getString("book_title"),
                            rs.getDate("borrow_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            rs.getString("status")
                    ));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve borrowing records.", e);
        }

        return borrowings;
    }
}
