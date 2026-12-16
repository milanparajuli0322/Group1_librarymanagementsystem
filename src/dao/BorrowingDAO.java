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
    public enum IssueResult
    {
        SUCCESS,
        SUCCESS_LIMIT_REACHED,
        INVALID_INPUT,
        MEMBER_NOT_FOUND,
        MEMBER_INACTIVE,
        MEMBERSHIP_NOT_FOUND,
        MEMBER_ALREADY_HAS_BOOK,
        BORROW_LIMIT_REACHED,
        BOOK_NOT_FOUND,
        BOOK_UNAVAILABLE
    }

    public boolean issueBook(int memberId, int bookId)
    {
        IssueResult result = issueBookWithResult(memberId, bookId);

        return result == IssueResult.SUCCESS
                || result == IssueResult.SUCCESS_LIMIT_REACHED;
    }

    public IssueResult issueBookWithResult(int memberId, int bookId)
    {
        if (memberId <= 0 || bookId <= 0)
        {
            return IssueResult.INVALID_INPUT;
        }

        String memberSQL =
                "SELECT name, member_id, membership_id, status FROM members WHERE id=? FOR UPDATE";

        String membershipSQL =
                "SELECT name, borrow_limit, loan_days FROM membership_types WHERE id=?";

        String duplicateSQL =
                "SELECT COUNT(*) FROM borrowings "
                + "WHERE member_id=? AND book_id=? AND status='BORROWED'";

        String countSQL =
                "SELECT COUNT(*) FROM borrowings "
                + "WHERE member_id=? AND status='BORROWED'";

        String bookSQL =
                "SELECT title, isbn, quantity FROM books WHERE id=? FOR UPDATE";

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
                String memberName;
                String memberCode;

                try (PreparedStatement statement =
                        connection.prepareStatement(memberSQL))
                {
                    statement.setInt(1, memberId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return IssueResult.MEMBER_NOT_FOUND;
                        }

                        memberName = rs.getString("name");
                        memberCode = rs.getString("member_id");
                        membershipId = rs.getInt("membership_id");
                        memberStatus = rs.getString("status");
                    }
                }

                if (!"ACTIVE".equalsIgnoreCase(memberStatus))
                {
                    connection.rollback();
                    return IssueResult.MEMBER_INACTIVE;
                }

                int borrowLimit;
                int loanDays;
                String membershipName;

                try (PreparedStatement statement =
                        connection.prepareStatement(membershipSQL))
                {
                    statement.setInt(1, membershipId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return IssueResult.MEMBERSHIP_NOT_FOUND;
                        }

                        membershipName = rs.getString("name");
                        borrowLimit = rs.getInt("borrow_limit");
                        loanDays = rs.getInt("loan_days");
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(duplicateSQL))
                {
                    statement.setInt(1, memberId);
                    statement.setInt(2, bookId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        rs.next();

                        if (rs.getInt(1) > 0)
                        {
                            connection.rollback();
                            return IssueResult.MEMBER_ALREADY_HAS_BOOK;
                        }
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
                    return IssueResult.BORROW_LIMIT_REACHED;
                }

                int availableQuantity;
                String bookTitle;
                String bookIsbn;

                try (PreparedStatement statement =
                        connection.prepareStatement(bookSQL))
                {
                    statement.setInt(1, bookId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return IssueResult.BOOK_NOT_FOUND;
                        }

                        bookTitle = rs.getString("title");
                        bookIsbn = rs.getString("isbn");
                        availableQuantity = rs.getInt("quantity");
                    }
                }

                if (availableQuantity <= 0)
                {
                    connection.rollback();
                    return IssueResult.BOOK_UNAVAILABLE;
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
                        return IssueResult.BOOK_UNAVAILABLE;
                    }
                }

                connection.commit();

                ActivityLogDAO.log(
                        "BOOK_ISSUED",
                        "Issued '" + bookTitle
                                + "' (ISBN: " + bookIsbn + ")"
                                + " to " + memberName
                                + " (" + memberCode + ")"
                                + " | Membership: " + membershipName
                                + " | Due: " + dueDate
                );

                if (activeBorrowings + 1 >= borrowLimit)
                {
                    return IssueResult.SUCCESS_LIMIT_REACHED;
                }

                return IssueResult.SUCCESS;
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
                "SELECT b.book_id, bk.title, m.name AS member_name, m.member_id AS member_code "
                + "FROM borrowings b "
                + "INNER JOIN books bk ON b.book_id = bk.id "
                + "INNER JOIN members m ON b.member_id = m.id "
                + "WHERE b.id=? AND b.status='BORROWED' FOR UPDATE";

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
                String bookTitle;
                String memberName;
                String memberCode;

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
                        bookTitle = rs.getString("title");
                        memberName = rs.getString("member_name");
                        memberCode = rs.getString("member_code");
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

                ActivityLogDAO.log(
                        "BOOK_RETURNED",
                        "Returned '" + bookTitle
                                + "' from " + memberName
                                + " (" + memberCode + ")"
                                + " | Borrowing ID: " + borrowingId
                );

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

    public List<Borrowing> getActiveBorrowingsForBook(int bookId)
    {
        if (bookId <= 0)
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
                + "WHERE b.book_id=? AND b.status='BORROWED' "
                + "ORDER BY m.name ASC, b.id DESC";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, bookId);

            try (ResultSet rs = statement.executeQuery())
            {
                while (rs.next())
                {
                    borrowings.add(mapBorrowing(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve book borrowing records.", e);
        }

        return borrowings;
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
                    borrowings.add(mapBorrowing(rs));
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

    public List<Borrowing> getBorrowingsByStatus(
            String keyword,
            LocalDate fromDate,
            LocalDate toDate,
            String status)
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
                + "WHERE 1=1 "
        );

        if (status != null && !status.equalsIgnoreCase("All"))
        {
            String databaseStatus;

            switch (status.trim().toUpperCase())
            {
                case "ACTIVE":
                case "BORROWED":
                    databaseStatus = "BORROWED";
                    break;

                case "RETURNED":
                    databaseStatus = "RETURNED";
                    break;

                case "DAMAGED":
                    databaseStatus = "DAMAGED";
                    break;

                case "LOST":
                    databaseStatus = "LOST";
                    break;

                default:
                    return borrowings;
            }

            sql.append("AND b.status=? ");
            parameters.add(databaseStatus);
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
            sql.append("AND b.borrow_date >= ? ");
            parameters.add(Date.valueOf(fromDate));
        }

        if (toDate != null)
        {
            sql.append("AND b.borrow_date <= ? ");
            parameters.add(Date.valueOf(toDate));
        }

        sql.append("ORDER BY b.borrow_date DESC, b.id DESC");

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
                    borrowings.add(mapBorrowing(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve borrowing history.", e);
        }

        return borrowings;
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
                    borrowings.add(mapBorrowing(rs));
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

    private Borrowing mapBorrowing(ResultSet rs) throws SQLException
    {
        return new Borrowing(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getInt("book_id"),
                rs.getString("member_name"),
                rs.getString("member_code"),
                rs.getString("book_title"),
                rs.getDate("borrow_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                rs.getString("status")
        );
    }
}
