package dao;

import model.Reservation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO extends BaseDAO<Reservation>
{
    @Override
    protected String tableName()
    {
        return "reservations";
    }

    @Override
    protected String entityName()
    {
        return "reservation";
    }

    @Override
    protected Reservation mapRow(ResultSet rs) throws SQLException
    {
        return new Reservation(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getString("member_name"),
                rs.getInt("book_id"),
                rs.getString("book_title"),
                rs.getTimestamp("reserved_at"),
                rs.getString("status"));
    }

    public static class ReservableBook
    {
        private final int id;
        private final String title;

        public ReservableBook(int id, String title)
        {
            this.id = id;
            this.title = title;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }

        @Override
        public String toString()
        {
            return title + " (ID: " + id + ")";
        }
    }

    public List<Reservation> getAllReservations() throws SQLException
    {
        List<Reservation> results = new ArrayList<>();

        String sql = "SELECT r.id, r.member_id, m.name AS member_name, "
                + "r.book_id, b.title AS book_title, "
                + "r.reserved_at, r.status "
                + "FROM reservations r "
                + "INNER JOIN members m ON r.member_id = m.id "
                + "INNER JOIN books b ON r.book_id = b.id "
                + "ORDER BY r.reserved_at DESC, r.id DESC";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                results.add(mapRow(rs));
            }
        }

        return results;
    }

    public List<ReservableBook> getUnavailableBooks() throws SQLException
    {
        List<ReservableBook> list = new ArrayList<>();

        String sql = "SELECT id, title FROM books "
                + "WHERE quantity = 0 "
                + "AND LOWER(COALESCE(status, '')) NOT IN ('lost', 'damaged') "
                + "ORDER BY title";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                list.add(new ReservableBook(
                        rs.getInt("id"),
                        rs.getString("title")));
            }
        }

        return list;
    }

    public boolean createReservation(int memberId, int bookId) throws SQLException
    {
        String bookLookup = "SELECT title, quantity, status FROM books "
                + "WHERE id = ? FOR UPDATE";
        String memberLookup = "SELECT name, member_id, status FROM members "
                + "WHERE id = ? FOR UPDATE";
        String dupCheck = "SELECT id FROM reservations "
                + "WHERE member_id = ? AND book_id = ? AND status = 'ACTIVE' LIMIT 1";
        String insert = "INSERT INTO reservations (member_id, book_id, status) "
                + "VALUES (?, ?, 'ACTIVE')";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                String bookTitle;
                try (PreparedStatement ps = conn.prepareStatement(bookLookup))
                {
                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (!rs.next())
                        {
                            throw new SQLException("The selected book does not exist.");
                        }

                        bookTitle = rs.getString("title");

                        if (rs.getInt("quantity") != 0)
                        {
                            throw new SQLException(
                                    "This book is currently available and cannot be reserved.");
                        }

                        String st = rs.getString("status");
                        if (st != null && (st.equalsIgnoreCase("lost")
                                || st.equalsIgnoreCase("damaged")))
                        {
                            throw new SQLException(
                                    "Lost or damaged books cannot be reserved.");
                        }
                    }
                }

                String memberName;
                String memberCode;
                try (PreparedStatement ps = conn.prepareStatement(memberLookup))
                {
                    ps.setInt(1, memberId);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (!rs.next())
                        {
                            throw new SQLException("The selected member does not exist.");
                        }

                        memberName = rs.getString("name");
                        memberCode = rs.getString("member_id");

                        if (!"ACTIVE".equalsIgnoreCase(rs.getString("status")))
                        {
                            throw new SQLException(
                                    "Only active members can make reservations.");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(dupCheck))
                {
                    ps.setInt(1, memberId);
                    ps.setInt(2, bookId);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (rs.next())
                        {
                            throw new SQLException(
                                    "This member already has an active reservation for this book.");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        insert, Statement.RETURN_GENERATED_KEYS))
                {
                    ps.setInt(1, memberId);
                    ps.setInt(2, bookId);
                    ps.executeUpdate();
                }

                conn.commit();

                ActivityLogDAO.log(
                        "RESERVATION_CREATED",
                        "Reserved '" + bookTitle
                                + "' for " + memberName
                                + " (" + memberCode + ")");

                return true;
            }
            catch (SQLException e)
            {
                conn.rollback();
                throw e;
            }
            finally
            {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean cancelReservation(int reservationId) throws SQLException
    {
        String infoSql = "SELECT r.id, m.name AS member_name, m.member_id AS member_code, "
                + "b.title AS book_title "
                + "FROM reservations r "
                + "INNER JOIN members m ON r.member_id = m.id "
                + "INNER JOIN books b ON r.book_id = b.id "
                + "WHERE r.id = ? AND r.status = 'ACTIVE'";

        String updateSql = "UPDATE reservations SET status = 'CANCELLED' "
                + "WHERE id = ? AND status = 'ACTIVE'";

        try (Connection conn = db.openConnection();
             PreparedStatement upd = conn.prepareStatement(updateSql))
        {
            String memberName = "";
            String memberCode = "";
            String bookTitle = "";

            try (PreparedStatement info = conn.prepareStatement(infoSql))
            {
                info.setInt(1, reservationId);

                try (ResultSet rs = info.executeQuery())
                {
                    if (rs.next())
                    {
                        memberName = rs.getString("member_name");
                        memberCode = rs.getString("member_code");
                        bookTitle = rs.getString("book_title");
                    }
                }
            }

            upd.setInt(1, reservationId);
            boolean cancelled = upd.executeUpdate() > 0;

            if (cancelled)
            {
                ActivityLogDAO.log(
                        "RESERVATION_CANCELLED",
                        "Cancelled reservation for '" + bookTitle
                                + "' by " + memberName
                                + " (" + memberCode + ")"
                                + " | Reservation ID: " + reservationId);
            }

            return cancelled;
        }
    }
}
