package dao;

import database.Mysqlconnection;
import model.Reservation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private final Mysqlconnection mysql = new Mysqlconnection();

    public static class ReservableBook {

        private final int id;
        private final String title;

        public ReservableBook(int id, String title) {
            this.id = id;
            this.title = title;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        @Override
        public String toString() {
            return title + " (ID: " + id + ")";
        }
    }

    public List<Reservation> getAllReservations() throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql =
                "SELECT r.id, r.member_id, m.name AS member_name, "
                + "r.book_id, b.title AS book_title, "
                + "r.reserved_at, r.status "
                + "FROM reservations r "
                + "INNER JOIN members m ON r.member_id = m.id "
                + "INNER JOIN books b ON r.book_id = b.id "
                + "ORDER BY r.reserved_at DESC, r.id DESC";

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                reservations.add(new Reservation(
                        result.getInt("id"),
                        result.getInt("member_id"),
                        result.getString("member_name"),
                        result.getInt("book_id"),
                        result.getString("book_title"),
                        result.getTimestamp("reserved_at"),
                        result.getString("status")
                ));
            }
        }

        return reservations;
    }

    public List<ReservableBook> getUnavailableBooks() throws SQLException {

        List<ReservableBook> books = new ArrayList<>();

        String sql =
                "SELECT id, title FROM books "
                + "WHERE quantity = 0 "
                + "AND LOWER(COALESCE(status, '')) NOT IN ('lost', 'damaged') "
                + "ORDER BY title";

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                books.add(new ReservableBook(
                        result.getInt("id"),
                        result.getString("title")
                ));
            }
        }

        return books;
    }

    public boolean createReservation(int memberId, int bookId)
            throws SQLException {

        String bookSql =
                "SELECT title, quantity, status FROM books WHERE id = ? FOR UPDATE";

        String memberSql =
                "SELECT name, member_id, status FROM members WHERE id = ? FOR UPDATE";

        String duplicateSql =
                "SELECT id FROM reservations "
                + "WHERE member_id = ? AND book_id = ? "
                + "AND status = 'ACTIVE' LIMIT 1";

        String insertSql =
                "INSERT INTO reservations (member_id, book_id, status) "
                + "VALUES (?, ?, 'ACTIVE')";

        try (Connection connection = mysql.openConnection()) {

            connection.setAutoCommit(false);

            try {

                String bookTitle;

                try (PreparedStatement statement =
                        connection.prepareStatement(bookSql)) {

                    statement.setInt(1, bookId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException("The selected book does not exist.");
                        }

                        bookTitle = result.getString("title");

                        if (result.getInt("quantity") != 0) {
                            throw new SQLException(
                                    "This book is currently available and cannot be reserved."
                            );
                        }

                        String status = result.getString("status");

                        if (status != null
                                && (status.equalsIgnoreCase("lost")
                                || status.equalsIgnoreCase("damaged"))) {

                            throw new SQLException(
                                    "Lost or damaged books cannot be reserved."
                            );
                        }
                    }
                }

                String memberName;
                String memberCode;

                try (PreparedStatement statement =
                        connection.prepareStatement(memberSql)) {

                    statement.setInt(1, memberId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException("The selected member does not exist.");
                        }

                        memberName = result.getString("name");
                        memberCode = result.getString("member_id");

                        if (!"ACTIVE".equalsIgnoreCase(
                                result.getString("status"))) {

                            throw new SQLException(
                                    "Only active members can make reservations."
                            );
                        }
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(duplicateSql)) {

                    statement.setInt(1, memberId);
                    statement.setInt(2, bookId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (result.next()) {
                            throw new SQLException(
                                    "This member already has an active reservation for this book."
                            );
                        }
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(1, memberId);
                    statement.setInt(2, bookId);
                    statement.executeUpdate();
                }

                connection.commit();

                ActivityLogDAO.log(
                        "RESERVATION_CREATED",
                        "Reserved '" + bookTitle
                                + "' for " + memberName
                                + " (" + memberCode + ")"
                );

                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    public boolean cancelReservation(int reservationId)
            throws SQLException {

        String selectSql =
                "SELECT r.id, m.name AS member_name, m.member_id AS member_code, "
                + "b.title AS book_title "
                + "FROM reservations r "
                + "INNER JOIN members m ON r.member_id = m.id "
                + "INNER JOIN books b ON r.book_id = b.id "
                + "WHERE r.id = ? AND r.status = 'ACTIVE'";

        String sql =
                "UPDATE reservations "
                + "SET status = 'CANCELLED' "
                + "WHERE id = ? AND status = 'ACTIVE'";

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String memberName = "";
            String memberCode = "";
            String bookTitle = "";

            try (PreparedStatement select =
                    connection.prepareStatement(selectSql)) {
                select.setInt(1, reservationId);

                try (ResultSet rs = select.executeQuery()) {
                    if (rs.next()) {
                        memberName = rs.getString("member_name");
                        memberCode = rs.getString("member_code");
                        bookTitle = rs.getString("book_title");
                    }
                }
            }

            statement.setInt(1, reservationId);

            boolean cancelled = statement.executeUpdate() > 0;

            if (cancelled) {
                ActivityLogDAO.log(
                        "RESERVATION_CANCELLED",
                        "Cancelled reservation for '" + bookTitle
                                + "' by " + memberName
                                + " (" + memberCode + ")"
                                + " | Reservation ID: " + reservationId
                );
            }

            return cancelled;
        }
    }
}
