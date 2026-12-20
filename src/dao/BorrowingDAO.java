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

    public enum RenewalResult
    {
        SUCCESS,
        ALREADY_RENEWED,
        NOT_FOUND,
        NOT_ACTIVE,
        MEMBERSHIP_NOT_FOUND,
        INVALID_LOAN_PERIOD
    }

    public static class RenewalInfo
    {
        private final int borrowingId;
        private final String memberName;
        private final String memberCode;
        private final String bookTitle;
        private final LocalDate currentDueDate;
        private final int loanDays;
        private final int renewalCount;
        private final String status;

        public RenewalInfo(
                int borrowingId,
                String memberName,
                String memberCode,
                String bookTitle,
                LocalDate currentDueDate,
                int loanDays,
                int renewalCount,
                String status)
        {
            this.borrowingId = borrowingId;
            this.memberName = memberName;
            this.memberCode = memberCode;
            this.bookTitle = bookTitle;
            this.currentDueDate = currentDueDate;
            this.loanDays = loanDays;
            this.renewalCount = renewalCount;
            this.status = status;
        }

        public int getBorrowingId()
        {
            return borrowingId;
        }

        public String getMemberName()
        {
            return memberName;
        }

        public String getMemberCode()
        {
            return memberCode;
        }

        public String getBookTitle()
        {
            return bookTitle;
        }

        public LocalDate getCurrentDueDate()
        {
            return currentDueDate;
        }

        public int getLoanDays()
        {
            return loanDays;
        }

        public int getRenewalCount()
        {
            return renewalCount;
        }

        public String getStatus()
        {
            return status;
        }

        public LocalDate getNewDueDate()
        {
            return currentDueDate.plusDays(loanDays);
        }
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
                "SELECT name, member_id, membership_id, status "
                + "FROM members WHERE id=? FOR UPDATE";

        String membershipSQL =
                "SELECT name, borrow_limit, loan_days "
                + "FROM membership_types WHERE id=?";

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
                "UPDATE books SET quantity=quantity-1 "
                + "WHERE id=? AND quantity>0";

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

                if (loanDays <= 0 || borrowLimit <= 0)
                {
                    connection.rollback();
                    return IssueResult.MEMBERSHIP_NOT_FOUND;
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

    public RenewalInfo getRenewalInfo(int borrowingId)
    {
        if (borrowingId <= 0)
        {
            return null;
        }

        String sql =
                "SELECT b.id, b.due_date, b.renewal_count, b.status, "
                + "m.name AS member_name, "
                + "m.member_id AS member_code, "
                + "bk.title AS book_title, "
                + "mt.id AS membership_id, "
                + "mt.loan_days "
                + "FROM borrowings b "
                + "INNER JOIN members m ON b.member_id=m.id "
                + "INNER JOIN books bk ON b.book_id=bk.id "
                + "LEFT JOIN membership_types mt ON m.membership_id=mt.id "
                + "WHERE b.id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, borrowingId);

            try (ResultSet rs = statement.executeQuery())
            {
                if (!rs.next())
                {
                    return null;
                }

                int loanDays = rs.getInt("loan_days");

                if (rs.wasNull())
                {
                    loanDays = 0;
                }

                Date dueDate = rs.getDate("due_date");

                if (dueDate == null)
                {
                    return null;
                }

                return new RenewalInfo(
                        rs.getInt("id"),
                        rs.getString("member_name"),
                        rs.getString("member_code"),
                        rs.getString("book_title"),
                        dueDate.toLocalDate(),
                        loanDays,
                        rs.getInt("renewal_count"),
                        rs.getString("status")
                );
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve renewal information.", e);
        }
    }

    public RenewalResult renewBorrowing(int borrowingId)
    {
        if (borrowingId <= 0)
        {
            return RenewalResult.NOT_FOUND;
        }

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                int bookId;
                int renewalCount;
                String status;
                LocalDate currentDueDate;

                String lockSQL =
                        "SELECT book_id, due_date, renewal_count, status "
                        + "FROM borrowings WHERE id=? FOR UPDATE";

                try (PreparedStatement statement =
                        connection.prepareStatement(lockSQL))
                {
                    statement.setInt(1, borrowingId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return RenewalResult.NOT_FOUND;
                        }

                        bookId = rs.getInt("book_id");
                        renewalCount = rs.getInt("renewal_count");
                        status = rs.getString("status");

                        Date dueDate = rs.getDate("due_date");

                        if (dueDate == null)
                        {
                            connection.rollback();
                            return RenewalResult.NOT_ACTIVE;
                        }

                        currentDueDate = dueDate.toLocalDate();
                    }
                }

                if (renewalCount > 0)
                {
                    connection.rollback();
                    return RenewalResult.ALREADY_RENEWED;
                }

                if (!"BORROWED".equalsIgnoreCase(status))
                {
                    connection.rollback();
                    return RenewalResult.NOT_ACTIVE;
                }

                int memberId;
                String bookTitle;
                String memberName;
                String memberCode;
                int membershipId;

                String detailsSQL =
                        "SELECT b.book_id, "
                        + "m.id AS member_id, "
                        + "m.name AS member_name, "
                        + "m.member_id AS member_code, "
                        + "m.membership_id, "
                        + "bk.title AS book_title "
                        + "FROM borrowings b "
                        + "INNER JOIN members m ON b.member_id=m.id "
                        + "INNER JOIN books bk ON b.book_id=bk.id "
                        + "WHERE b.id=?";

                try (PreparedStatement statement =
                        connection.prepareStatement(detailsSQL))
                {
                    statement.setInt(1, borrowingId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return RenewalResult.NOT_FOUND;
                        }

                        memberId = rs.getInt("member_id");
                        memberName = rs.getString("member_name");
                        memberCode = rs.getString("member_code");
                        membershipId = rs.getInt("membership_id");
                        bookTitle = rs.getString("book_title");
                    }
                }

                String membershipSQL =
                        "SELECT id, loan_days "
                        + "FROM membership_types WHERE id=?";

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
                            return RenewalResult.MEMBERSHIP_NOT_FOUND;
                        }

                        loanDays = rs.getInt("loan_days");
                    }
                }

                if (loanDays <= 0)
                {
                    connection.rollback();
                    return RenewalResult.INVALID_LOAN_PERIOD;
                }

                LocalDate newDueDate =
                        currentDueDate.plusDays(loanDays);

                String updateSQL =
                        "UPDATE borrowings "
                        + "SET due_date=?, renewal_count=1 "
                        + "WHERE id=? "
                        + "AND status='BORROWED' "
                        + "AND renewal_count=0";

                try (PreparedStatement statement =
                        connection.prepareStatement(updateSQL))
                {
                    statement.setDate(1, Date.valueOf(newDueDate));
                    statement.setInt(2, borrowingId);

                    if (statement.executeUpdate() == 0)
                    {
                        connection.rollback();
                        return RenewalResult.ALREADY_RENEWED;
                    }
                }

                connection.commit();

                try
                {
                    ActivityLogDAO.log(
                            "BOOK_RENEWED",
                            "Renewed '" + bookTitle
                            + "' for " + memberName
                            + " (" + memberCode + ")"
                            + " | Borrowing ID: " + borrowingId
                            + " | Previous due date: " + currentDueDate
                            + " | Additional days: " + loanDays
                            + " | New due date: " + newDueDate
                    );
                }
                catch (RuntimeException e)
                {
                    System.err.println(
                            "Borrowing renewed, but activity logging failed: "
                            + e.getMessage());
                }

                return RenewalResult.SUCCESS;
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to renew borrowing.", e);
        }
    }

    public boolean returnBook(int borrowingId)
    {
        if (borrowingId <= 0)
        {
            return false;
        }

        String selectSQL =
                "SELECT b.book_id, bk.title, "
                + "m.name AS member_name, "
                + "m.member_id AS member_code "
                + "FROM borrowings b "
                + "INNER JOIN books bk ON b.book_id=bk.id "
                + "INNER JOIN members m ON b.member_id=m.id "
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
                + "b.borrow_date, b.due_date, b.status, b.renewal_count "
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
                + "b.borrow_date, b.due_date, b.status, b.renewal_count "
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
                + "b.borrow_date, b.due_date, b.status, b.renewal_count "
                + "FROM borrowings b "
                + "INNER JOIN members m ON b.member_id=m.id "
                + "INNER JOIN books bk ON b.book_id=bk.id "
                + "WHERE 1=1 "
        );

        if (status != null && !status.trim().equalsIgnoreCase("All")
                && !status.trim().isEmpty())
        {
            switch (status.trim().toUpperCase())
            {
                case "ACTIVE":
                case "BORROWED":
                    sql.append("AND b.status='BORROWED' ");
                    break;

                case "RENEWED":
                    sql.append(
                            "AND b.status='BORROWED' "
                            + "AND b.renewal_count>0 "
                    );
                    break;

                case "RETURNED":
                    sql.append("AND b.status='RETURNED' ");
                    break;

                case "DAMAGED":
                    sql.append("AND b.status='DAMAGED' ");
                    break;

                case "LOST":
                    sql.append("AND b.status='LOST' ");
                    break;

                default:
                    return borrowings;
            }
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
                + "b.borrow_date, b.due_date, b.status, b.renewal_count "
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
        int renewalCount = rs.getInt("renewal_count");
        String status = rs.getString("status");

        if ("BORROWED".equalsIgnoreCase(status) && renewalCount > 0)
        {
            status = "RENEWED";
        }

        return new Borrowing(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getInt("book_id"),
                rs.getString("member_name"),
                rs.getString("member_code"),
                rs.getString("book_title"),
                rs.getDate("borrow_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                status,
                renewalCount
        );
    }
}
