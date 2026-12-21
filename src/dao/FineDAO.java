package dao;

import database.Mysqlconnection;
import model.Fine;
import model.FinePayment;
import model.UserSession;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class FineDAO
{
    public List<Fine> getAllFines()
    {
        String sql = "SELECT f.*, m.name AS member_name, "
                + "m.member_id AS member_code "
                + "FROM fines f "
                + "JOIN members m ON f.member_id = m.id "
                + "ORDER BY f.created_at DESC, f.id DESC";

        List<Fine> fines = new ArrayList<>();

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet result = statement.executeQuery())
            {
                while (result.next())
                {
                    fines.add(mapFine(result));
                }
            }

            return fines;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve fines.", e);
        }
    }

    public List<Fine> getFinesByMemberId(int memberId)
    {
        String sql = "SELECT f.*, m.name AS member_name, "
                + "m.member_id AS member_code "
                + "FROM fines f "
                + "JOIN members m ON f.member_id = m.id "
                + "WHERE f.member_id = ? "
                + "ORDER BY f.created_at DESC, f.id DESC";

        List<Fine> fines = new ArrayList<>();

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, memberId);

                try (ResultSet result = statement.executeQuery())
                {
                    while (result.next())
                    {
                        fines.add(mapFine(result));
                    }
                }
            }

            return fines;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve member fines.", e);
        }
    }

    public Fine getFineById(int fineId)
    {
        String sql = "SELECT f.*, m.name AS member_name, "
                + "m.member_id AS member_code "
                + "FROM fines f "
                + "JOIN members m ON f.member_id = m.id "
                + "WHERE f.id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, fineId);

                try (ResultSet result = statement.executeQuery())
                {
                    if (result.next())
                    {
                        return mapFine(result);
                    }
                }
            }

            return null;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve fine.", e);
        }
    }

    public List<FinePayment> getPaymentsByFineId(int fineId)
    {
        String sql = "SELECT * FROM fine_payments "
                + "WHERE fine_id = ? "
                + "ORDER BY payment_date DESC, id DESC";

        List<FinePayment> payments = new ArrayList<>();

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, fineId);

                try (ResultSet result = statement.executeQuery())
                {
                    while (result.next())
                    {
                        payments.add(mapPayment(result));
                    }
                }
            }

            return payments;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve payment history.", e);
        }
    }

    public List<FinePayment> getPaymentsByMemberId(int memberId)
    {
        String sql = "SELECT p.* FROM fine_payments p "
                + "JOIN fines f ON p.fine_id = f.id "
                + "WHERE f.member_id = ? "
                + "ORDER BY p.payment_date DESC, p.id DESC";

        List<FinePayment> payments = new ArrayList<>();

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, memberId);

                try (ResultSet result = statement.executeQuery())
                {
                    while (result.next())
                    {
                        payments.add(mapPayment(result));
                    }
                }
            }

            return payments;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve member payment history.", e);
        }
    }

    public BigDecimal getOutstandingAmount(int memberId)
    {
        String sql = "SELECT COALESCE(SUM(total_amount - paid_amount), 0) "
                + "FROM fines WHERE member_id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, memberId);

                try (ResultSet result = statement.executeQuery())
                {
                    if (result.next())
                    {
                        return result.getBigDecimal(1);
                    }
                }
            }

            return BigDecimal.ZERO;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve outstanding fines.", e);
        }
    }

    public boolean hasFineRecordsForMember(int memberId)
    {
        String sql = "SELECT COUNT(*) FROM fines WHERE member_id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, memberId);

                try (ResultSet result = statement.executeQuery())
                {
                    return result.next() && result.getInt(1) > 0;
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to check member fine records.", e);
        }
    }

    public int createFixedFineForReport(
            int reportId,
            int memberId,
            Integer borrowingId,
            String reportType,
            int quantity)
    {
        if (quantity <= 0)
        {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        String normalizedType = reportType == null
                ? ""
                : reportType.trim().toUpperCase();

        BigDecimal unitAmount;

        if ("LOST".equals(normalizedType))
        {
            unitAmount = new BigDecimal("1000.00");
        }
        else if ("DAMAGED".equals(normalizedType))
        {
            unitAmount = new BigDecimal("500.00");
        }
        else
        {
            throw new IllegalArgumentException(
                    "Report type must be LOST or DAMAGED."
            );
        }

        BigDecimal totalAmount = unitAmount.multiply(
                BigDecimal.valueOf(quantity)
        );

        String sql = "INSERT INTO fines "
                + "(member_id, borrowing_id, report_id, reason, "
                + "total_amount, paid_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, 0.00, 'UNPAID')";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         sql,
                         Statement.RETURN_GENERATED_KEYS))
            {
                statement.setInt(1, memberId);

                if (borrowingId == null)
                {
                    statement.setNull(2, Types.INTEGER);
                }
                else
                {
                    statement.setInt(2, borrowingId);
                }

                statement.setInt(3, reportId);
                statement.setString(4, normalizedType);
                statement.setBigDecimal(5, totalAmount);

                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys())
                {
                    if (keys.next())
                    {
                        ActivityLogDAO.log(
                                "FINE_CREATED",
                                normalizedType + " fine created for member ID "
                                + memberId + ", amount NPR " + totalAmount
                        );

                        return keys.getInt(1);
                    }
                }
            }

            throw new SQLException("Fine record could not be created.");
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to create fine record.", e);
        }
    }

    public boolean recordPayment(
            int fineId,
            BigDecimal amount,
            String paymentMethod,
            String reference,
            String notes)
    {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
            );
        }

        if (paymentMethod == null || paymentMethod.trim().isEmpty())
        {
            throw new IllegalArgumentException(
                    "Payment method is required."
            );
        }

        if (amount.scale() > 2)
        {
            throw new IllegalArgumentException(
                    "Payment amount cannot have more than two decimal places."
            );
        }

        String fineSql = "SELECT total_amount, paid_amount "
                + "FROM fines WHERE id = ? FOR UPDATE";

        String paymentSql = "INSERT INTO fine_payments "
                + "(fine_id, amount, payment_method, reference, notes, "
                + "recorded_by, recorded_by_username) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String updateSql = "UPDATE fines "
                + "SET paid_amount = ?, status = ? WHERE id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                connection.setAutoCommit(false);

                try
                {
                    BigDecimal totalAmount;
                    BigDecimal paidAmount;

                    try (PreparedStatement statement =
                            connection.prepareStatement(fineSql))
                    {
                        statement.setInt(1, fineId);

                        try (ResultSet result = statement.executeQuery())
                        {
                            if (!result.next())
                            {
                                throw new IllegalArgumentException(
                                        "Fine record was not found."
                                );
                            }

                            totalAmount = result.getBigDecimal("total_amount");
                            paidAmount = result.getBigDecimal("paid_amount");
                        }
                    }

                    BigDecimal outstanding = totalAmount.subtract(paidAmount);

                    if (amount.compareTo(outstanding) > 0)
                    {
                        throw new IllegalArgumentException(
                                "Payment exceeds the outstanding amount of NPR "
                                + outstanding.toPlainString()
                        );
                    }

                    BigDecimal newPaidAmount = paidAmount.add(amount);

                    String newStatus = newPaidAmount.compareTo(totalAmount) == 0
                            ? "PAID"
                            : "PARTIALLY_PAID";

                    Integer userId = null;
                    String username = "SYSTEM";

                    if (UserSession.getCurrentUser() != null)
                    {
                        userId = UserSession.getCurrentUser().getId();
                        username = UserSession.getCurrentUser().getUsername();
                    }

                    try (PreparedStatement statement =
                            connection.prepareStatement(paymentSql))
                    {
                        statement.setInt(1, fineId);
                        statement.setBigDecimal(2, amount);
                        statement.setString(3, paymentMethod.trim());
                        statement.setString(4, emptyToNull(reference));
                        statement.setString(5, emptyToNull(notes));

                        if (userId == null)
                        {
                            statement.setNull(6, Types.INTEGER);
                        }
                        else
                        {
                            statement.setInt(6, userId);
                        }

                        statement.setString(7, username);
                        statement.executeUpdate();
                    }

                    try (PreparedStatement statement =
                            connection.prepareStatement(updateSql))
                    {
                        statement.setBigDecimal(1, newPaidAmount);
                        statement.setString(2, newStatus);
                        statement.setInt(3, fineId);
                        statement.executeUpdate();
                    }

                    connection.commit();

                    ActivityLogDAO.log(
                            "FINE_PAYMENT_RECORDED",
                            "Payment of NPR " + amount.toPlainString()
                            + " recorded for fine ID " + fineId
                    );

                    return true;
                }
                catch (Exception e)
                {
                    connection.rollback();

                    if (e instanceof RuntimeException)
                    {
                        throw (RuntimeException) e;
                    }

                    throw new RuntimeException(e);
                }
                finally
                {
                    connection.setAutoCommit(true);
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to record fine payment.", e);
        }
    }

    private String emptyToNull(String value)
    {
        if (value == null || value.trim().isEmpty())
        {
            return null;
        }

        return value.trim();
    }

    private Fine mapFine(ResultSet result) throws SQLException
    {
        Integer borrowingId = result.getInt("borrowing_id");
        if (result.wasNull())
        {
            borrowingId = null;
        }

        Integer reportId = result.getInt("report_id");
        if (result.wasNull())
        {
            reportId = null;
        }

        BigDecimal total = result.getBigDecimal("total_amount");
        BigDecimal paid = result.getBigDecimal("paid_amount");

        return new Fine(
                result.getInt("id"),
                result.getInt("member_id"),
                borrowingId,
                reportId,
                result.getString("member_name"),
                result.getString("member_code"),
                result.getString("reason"),
                total,
                paid,
                total.subtract(paid),
                result.getString("status"),
                result.getTimestamp("created_at").toLocalDateTime()
        );
    }

    private FinePayment mapPayment(ResultSet result) throws SQLException
    {
        int recordedByValue = result.getInt("recorded_by");
        Integer recordedBy = result.wasNull() ? null : recordedByValue;

        Timestamp paymentTimestamp = result.getTimestamp("payment_date");

        return new FinePayment(
                result.getInt("id"),
                result.getInt("fine_id"),
                result.getBigDecimal("amount"),
                result.getString("payment_method"),
                result.getString("reference"),
                result.getString("notes"),
                recordedBy,
                result.getString("recorded_by_username"),
                paymentTimestamp.toLocalDateTime()
        );
    }
}