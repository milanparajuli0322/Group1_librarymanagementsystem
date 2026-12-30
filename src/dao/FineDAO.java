package dao;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FineDAO extends BaseDAO<Fine>
{
    @Override
    protected String tableName()
    {
        return "fines";
    }

    @Override
    protected String entityName()
    {
        return "fine";
    }

    @Override
    protected Fine mapRow(ResultSet rs) throws SQLException
    {
        return toFine(rs);
    }

    public int synchronizeOverdueFines()
    {
        ApplicationSettingsDAO settingsDAO = new ApplicationSettingsDAO();
        BigDecimal dailyRate = BigDecimal.valueOf(
                settingsDAO.getOverdueFinePerDay());

        String findOverdue =
                "SELECT b.id AS borrowing_id, b.member_id, "
                + "DATEDIFF(COALESCE(b.returned_at, CURRENT_DATE), "
                + "b.due_date) AS days_late "
                + "FROM borrowings b "
                + "WHERE b.status IN ('BORROWED', 'RETURNED') "
                + "AND COALESCE(b.returned_at, CURRENT_DATE) > b.due_date";

        String upsert =
                "INSERT INTO fines "
                + "(member_id, overdue_borrowing_id, reason, "
                + "total_amount, paid_amount, status, overdue_days_charged) "
                + "VALUES (?, ?, 'OVERDUE', ?, 0.00, 'UNPAID', ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "total_amount = total_amount + "
                + "GREATEST(VALUES(overdue_days_charged) - "
                + "overdue_days_charged, 0) * ?, "
                + "status = CASE "
                + "WHEN paid_amount >= total_amount THEN 'PAID' "
                + "WHEN paid_amount > 0 THEN 'PARTIALLY_PAID' "
                + "ELSE 'UNPAID' END, "
                + "overdue_days_charged = "
                + "GREATEST(overdue_days_charged, "
                + "VALUES(overdue_days_charged))";

        int count = 0;

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                try (PreparedStatement sel = conn.prepareStatement(findOverdue);
                     ResultSet rs = sel.executeQuery();
                     PreparedStatement up = conn.prepareStatement(upsert))
                {
                    while (rs.next())
                    {
                        int borrowingId = rs.getInt("borrowing_id");
                        int memberId = rs.getInt("member_id");
                        long daysLate = rs.getLong("days_late");

                        if (daysLate <= 0)
                        {
                            continue;
                        }

                        BigDecimal amount = dailyRate.multiply(
                                BigDecimal.valueOf(daysLate));

                        up.setInt(1, memberId);
                        up.setInt(2, borrowingId);
                        up.setBigDecimal(3, amount);
                        up.setLong(4, daysLate);
                        up.setBigDecimal(5, dailyRate);

                        up.executeUpdate();
                        count++;
                    }
                }

                conn.commit();
                return count;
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
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to synchronize overdue fines.", e);
        }
    }

    public Map<Integer, BigDecimal> getOverdueFineAmounts()
    {
        String sql = "SELECT overdue_borrowing_id, total_amount FROM fines "
                + "WHERE reason = 'OVERDUE' AND overdue_borrowing_id IS NOT NULL";

        Map<Integer, BigDecimal> result = new HashMap<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                result.put(
                        rs.getInt("overdue_borrowing_id"),
                        rs.getBigDecimal("total_amount"));
            }

            return result;
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve overdue fine amounts.", e);
        }
    }

    public List<Fine> getAllFines()
    {
        return listFines(
                "SELECT f.*, COALESCE(f.overdue_borrowing_id, f.borrowing_id) AS linked_borrowing_id, "
                + "m.name AS member_name, m.member_id AS member_code "
                + "FROM fines f JOIN members m ON f.member_id = m.id "
                + "ORDER BY f.created_at DESC, f.id DESC",
                -1);
    }

    public List<Fine> getFinesByMemberId(int memberId)
    {
        return listFines(
                "SELECT f.*, COALESCE(f.overdue_borrowing_id, f.borrowing_id) AS linked_borrowing_id, "
                + "m.name AS member_name, m.member_id AS member_code "
                + "FROM fines f JOIN members m ON f.member_id = m.id "
                + "WHERE f.member_id = ? ORDER BY f.created_at DESC, f.id DESC",
                memberId);
    }

    private List<Fine> listFines(String sql, int memberId)
    {
        List<Fine> out = new ArrayList<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            if (memberId > 0)
            {
                ps.setInt(1, memberId);
            }

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    out.add(mapRow(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve fines.", e);
        }

        return out;
    }

    public Fine getFineById(int fineId)
    {
        String sql = "SELECT f.*, COALESCE(f.overdue_borrowing_id, f.borrowing_id) "
                + "AS linked_borrowing_id, m.name AS member_name, "
                + "m.member_id AS member_code "
                + "FROM fines f JOIN members m ON f.member_id = m.id "
                + "WHERE f.id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, fineId);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return mapRow(rs);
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
        String sql = "SELECT * FROM fine_payments WHERE fine_id = ? "
                + "ORDER BY payment_date ASC, id ASC";

        List<FinePayment> out = new ArrayList<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, fineId);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    out.add(toPayment(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve payment history.", e);
        }

        return out;
    }

    public List<FinePayment> getPaymentsByMemberId(int memberId)
    {
        String sql = "SELECT p.* FROM fine_payments p "
                + "JOIN fines f ON p.fine_id = f.id "
                + "WHERE f.member_id = ? "
                + "ORDER BY p.payment_date DESC, p.id DESC";

        List<FinePayment> out = new ArrayList<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    out.add(toPayment(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve member payment history.", e);
        }

        return out;
    }

    public BigDecimal getOutstandingAmount(int memberId)
    {
        String sql = "SELECT COALESCE(SUM(total_amount - paid_amount), 0) "
                + "FROM fines WHERE member_id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getBigDecimal(1);
                }
            }

            return BigDecimal.ZERO;
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to retrieve outstanding fines.", e);
        }
    }

    public boolean hasFineRecordsForMember(int memberId)
    {
        String sql = "SELECT COUNT(*) FROM fines WHERE member_id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to check member fine records.", e);
        }
    }

    public int createFixedFineForReport(
            int reportId, int memberId, Integer borrowingId,
            String reportType, int quantity)
    {
        if (quantity <= 0)
        {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        String type = reportType == null
                ? "" : reportType.trim().toUpperCase();

        ApplicationSettingsDAO settingsDAO = new ApplicationSettingsDAO();

        BigDecimal unit;

        if ("LOST".equals(type))
        {
            unit = BigDecimal.valueOf(settingsDAO.getLostBookFine());
        }
        else if ("DAMAGED".equals(type))
        {
            unit = BigDecimal.valueOf(settingsDAO.getDamagedBookFine());
        }
        else
        {
            throw new IllegalArgumentException(
                    "Report type must be LOST or DAMAGED.");
        }

        BigDecimal total = unit.multiply(BigDecimal.valueOf(quantity));

        String sql = "INSERT INTO fines "
                + "(member_id, borrowing_id, report_id, reason, "
                + "total_amount, paid_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, 0.00, 'UNPAID')";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS))
        {
            ps.setInt(1, memberId);

            if (borrowingId == null)
            {
                ps.setNull(2, Types.INTEGER);
            }
            else
            {
                ps.setInt(2, borrowingId);
            }

            ps.setInt(3, reportId);
            ps.setString(4, type);
            ps.setBigDecimal(5, total);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys())
            {
                if (keys.next())
                {
                    ActivityLogDAO.log(
                            "FINE_CREATED",
                            type + " fine created for member ID "
                                    + memberId + ", amount NPR " + total);

                    return keys.getInt(1);
                }
            }

            throw new SQLException("Fine record could not be created.");
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to create fine record.", e);
        }
    }

    public boolean recordPayment(int fineId, BigDecimal amount,
            String paymentMethod, String reference, String notes)
    {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
        {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        if (paymentMethod == null || paymentMethod.trim().isEmpty())
        {
            throw new IllegalArgumentException(
                    "Payment method is required.");
        }

        if (amount.scale() > 2)
        {
            throw new IllegalArgumentException(
                    "Payment amount cannot have more than two decimal places.");
        }

        String lockSql = "SELECT total_amount, paid_amount FROM fines "
                + "WHERE id = ? FOR UPDATE";

        String insertPay = "INSERT INTO fine_payments "
                + "(fine_id, amount, payment_method, reference, notes, "
                + "recorded_by, recorded_by_username) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String updateFine = "UPDATE fines SET paid_amount = ?, status = ? WHERE id = ?";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                BigDecimal totalAmount;
                BigDecimal paidAmount;

                try (PreparedStatement ps = conn.prepareStatement(lockSql))
                {
                    ps.setInt(1, fineId);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (!rs.next())
                        {
                            throw new IllegalArgumentException(
                                    "Fine record was not found.");
                        }

                        totalAmount = rs.getBigDecimal("total_amount");
                        paidAmount = rs.getBigDecimal("paid_amount");
                    }
                }

                BigDecimal outstanding = totalAmount.subtract(paidAmount);

                if (amount.compareTo(outstanding) > 0)
                {
                    throw new IllegalArgumentException(
                            "Payment exceeds the outstanding amount of NPR "
                                    + outstanding.toPlainString());
                }

                BigDecimal newPaid = paidAmount.add(amount);

                String newStatus = (newPaid.compareTo(totalAmount) == 0)
                        ? "PAID" : "PARTIALLY_PAID";

                Integer uid = null;
                String who = "SYSTEM";

                if (UserSession.getCurrentUser() != null)
                {
                    uid = UserSession.getCurrentUser().getId();
                    who = UserSession.getCurrentUser().getUsername();
                }

                try (PreparedStatement ps = conn.prepareStatement(insertPay))
                {
                    ps.setInt(1, fineId);
                    ps.setBigDecimal(2, amount);
                    ps.setString(3, paymentMethod.trim());
                    ps.setString(4, emptyToNull(reference));
                    ps.setString(5, emptyToNull(notes));

                    if (uid == null)
                    {
                        ps.setNull(6, Types.INTEGER);
                    }
                    else
                    {
                        ps.setInt(6, uid);
                    }

                    ps.setString(7, who);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(updateFine))
                {
                    ps.setBigDecimal(1, newPaid);
                    ps.setString(2, newStatus);
                    ps.setInt(3, fineId);
                    ps.executeUpdate();
                }

                conn.commit();

                ActivityLogDAO.log(
                        "FINE_PAYMENT_RECORDED",
                        "Payment of NPR " + amount.toPlainString()
                                + " recorded for fine ID " + fineId);

                return true;
            }
            catch (Exception e)
            {
                conn.rollback();

                if (e instanceof RuntimeException)
                {
                    throw (RuntimeException) e;
                }

                throw new RuntimeException(e);
            }
            finally
            {
                conn.setAutoCommit(true);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Failed to record fine payment.", e);
        }
    }

    private String emptyToNull(String s)
    {
        if (s == null || s.trim().isEmpty())
        {
            return null;
        }

        return s.trim();
    }

    private Fine toFine(ResultSet rs) throws SQLException
    {
        int borrowRaw = rs.getInt("linked_borrowing_id");
        Integer borrowingId = rs.wasNull() ? null : borrowRaw;

        int reportRaw = rs.getInt("report_id");
        Integer reportId = rs.wasNull() ? null : reportRaw;

        BigDecimal total = rs.getBigDecimal("total_amount");
        BigDecimal paid = rs.getBigDecimal("paid_amount");

        return new Fine(
                rs.getInt("id"),
                rs.getInt("member_id"),
                borrowingId,
                reportId,
                rs.getString("member_name"),
                rs.getString("member_code"),
                rs.getString("reason"),
                total,
                paid,
                total.subtract(paid),
                rs.getString("status"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }

    private FinePayment toPayment(ResultSet rs) throws SQLException
    {
        int recordedRaw = rs.getInt("recorded_by");
        Integer recordedBy = rs.wasNull() ? null : recordedRaw;

        Timestamp ts = rs.getTimestamp("payment_date");

        return new FinePayment(
                rs.getInt("id"),
                rs.getInt("fine_id"),
                rs.getBigDecimal("amount"),
                rs.getString("payment_method"),
                rs.getString("reference"),
                rs.getString("notes"),
                recordedBy,
                rs.getString("recorded_by_username"),
                ts.toLocalDateTime());
    }
}
