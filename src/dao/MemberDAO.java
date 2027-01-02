package dao;

import model.Member;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO extends BaseDAO<Member>
{
    public MemberDAO()
    {
        createTableIfNotExists();
    }

    @Override
    protected String tableName()
    {
        return "members";
    }

    @Override
    protected String entityName()
    {
        return "member";
    }

    @Override
    protected Member mapRow(ResultSet rs) throws SQLException
    {
        return new Member(
                rs.getInt("id"),
                rs.getString("member_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getInt("membership_id"),
                rs.getString("membership_type"),
                rs.getString("status"));
    }

    private void createTableIfNotExists()
    {
        String membersSQL = "CREATE TABLE IF NOT EXISTS members ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "member_id VARCHAR(30) UNIQUE, "
                + "name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(150) NOT NULL UNIQUE, "
                + "phone VARCHAR(20) NOT NULL, "
                + "address VARCHAR(255) NOT NULL DEFAULT '', "
                + "membership_id INT NOT NULL, "
                + "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "CONSTRAINT fk_members_membership "
                + "FOREIGN KEY (membership_id) "
                + "REFERENCES membership_types(id) "
                + "ON UPDATE CASCADE ON DELETE RESTRICT"
                + ") ENGINE=InnoDB";

        String historySQL = "CREATE TABLE IF NOT EXISTS member_status_history ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "member_id INT NOT NULL, "
                + "action VARCHAR(20) NOT NULL, "
                + "reason VARCHAR(255) NOT NULL DEFAULT '', "
                + "changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (member_id) REFERENCES members(id) "
                + "ON DELETE CASCADE"
                + ") ENGINE=InnoDB";

        try (Connection conn = db.openConnection();
             Statement st = conn.createStatement())
        {
            st.executeUpdate(membersSQL);
            st.executeUpdate(historySQL);
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to initialize member tables.", e);
        }
    }

    public List<Member> getAllMembers()
    {
        return find(null, "Filter", "Sort");
    }

    public List<Member> find(String keyword, String filterType, String sortBy)
    {
        List<Member> list = new ArrayList<>();
        List<Object> args = new ArrayList<>();

        StringBuilder q = new StringBuilder(
                "SELECT m.id, m.member_id, m.name, m.email, "
                + "m.phone, m.address, m.membership_id, "
                + "mt.name AS membership_type, m.status "
                + "FROM members m "
                + "INNER JOIN membership_types mt ON m.membership_id = mt.id "
                + "WHERE 1=1 ");

        String kw = keyword == null ? "" : keyword.trim();

        if (!kw.isEmpty())
        {
            String like = "%" + kw + "%";

            if ("Membership Type".equals(filterType))
            {
                q.append("AND mt.name LIKE ? ");
                args.add(like);
            }
            else if ("Account Status".equals(filterType))
            {
                q.append("AND m.status LIKE ? ");
                args.add(like);
            }
            else
            {
                q.append("AND (m.name LIKE ? OR m.email LIKE ? "
                        + "OR m.member_id LIKE ? OR m.phone LIKE ?) ");
                args.add(like);
                args.add(like);
                args.add(like);
                args.add(like);
            }
        }

        q.append(orderClause(sortBy));

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(q.toString()))
        {
            for (int i = 0; i < args.size(); i++)
            {
                ps.setObject(i + 1, args.get(i));
            }

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    list.add(mapRow(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Member lookup failed.", e);
        }

        return list;
    }

    private String orderClause(String sortBy)
    {
        if ("Name A-Z".equals(sortBy))
        {
            return "ORDER BY m.name ASC, m.id ASC";
        }

        if ("Name Z-A".equals(sortBy))
        {
            return "ORDER BY m.name DESC, m.id ASC";
        }

        if ("Date Newest".equals(sortBy))
        {
            return "ORDER BY m.created_at DESC, m.id ASC";
        }

        if ("Date Oldest".equals(sortBy))
        {
            return "ORDER BY m.created_at ASC, m.id ASC";
        }

        return "ORDER BY m.id ASC";
    }

    public boolean changeMemberStatus(int id, String newStatus, String reason)
    {
        if (id <= 0 || newStatus == null)
        {
            return false;
        }

        String status = newStatus.trim().toUpperCase();

        if (!status.equals("ACTIVE") && !status.equals("INACTIVE"))
        {
            return false;
        }

        String r = reason == null ? "" : reason.trim();

        if ("INACTIVE".equals(status)
                && (r.isEmpty() || r.length() > 255))
        {
            return false;
        }

        String selectSQL = "SELECT status, name, member_id "
                + "FROM members WHERE id=? FOR UPDATE";

        String updateSQL = "UPDATE members SET status=? WHERE id=?";

        String historySQL = "INSERT INTO member_status_history "
                + "(member_id, action, reason) VALUES (?, ?, ?)";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                String previous;
                String fullName;
                String code;

                try (PreparedStatement ps = conn.prepareStatement(selectSQL))
                {
                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (!rs.next())
                        {
                            conn.rollback();
                            return false;
                        }

                        previous = rs.getString("status");
                        fullName = rs.getString("name");
                        code = rs.getString("member_id");
                    }
                }

                if (!"ACTIVE".equalsIgnoreCase(previous)
                        && !"INACTIVE".equalsIgnoreCase(previous))
                {
                    conn.rollback();
                    return false;
                }

                if (previous.equalsIgnoreCase(status))
                {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSQL))
                {
                    ps.setString(1, status);
                    ps.setInt(2, id);

                    if (ps.executeUpdate() == 0)
                    {
                        conn.rollback();
                        return false;
                    }
                }

                String action = "INACTIVE".equals(status)
                        ? "SUSPENDED" : "REACTIVATED";

                try (PreparedStatement ps = conn.prepareStatement(historySQL))
                {
                    ps.setInt(1, id);
                    ps.setString(2, action);
                    ps.setString(3, r);
                    ps.executeUpdate();
                }

                conn.commit();

                ActivityLogDAO.log(
                        "MEMBER_" + action,
                        "Member '" + fullName
                                + "' (" + code + ", ID: " + id + ")"
                                + " | Status changed from '"
                                + previous + "' to '" + status + "'"
                                + (r.isEmpty() ? "" : " | Reason: " + r));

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
        catch (SQLException e)
        {
            throw new RuntimeException("Cannot change the member status.", e);
        }
    }

    public boolean addMember(String name, String email,
            String phone, String address, int membershipId)
    {
        if (name == null || name.trim().isEmpty()
                || name.trim().length() > 100)
        {
            throw new IllegalArgumentException("Invalid member name.");
        }

        if (email == null
                || !email.trim().matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                || email.trim().length() > 150)
        {
            throw new IllegalArgumentException("Invalid email format.");
        }

        if (phone == null
                || !phone.trim().matches("^(98|97)\\d{8}$"))
        {
            throw new IllegalArgumentException("Invalid phone number.");
        }

        if (address == null || address.trim().isEmpty()
                || address.trim().length() > 255)
        {
            throw new IllegalArgumentException("Invalid address.");
        }

        if (membershipId <= 0)
        {
            throw new IllegalArgumentException(
                    "Invalid membership ID: " + membershipId);
        }

        String cleanEmail = email.trim();

        if (isEmailExists(cleanEmail, 0))
        {
            throw new IllegalArgumentException(
                    "This email address is already registered.");
        }

        String insertSQL = "INSERT INTO members "
                + "(name, email, phone, address, membership_id, status) "
                + "VALUES (?, ?, ?, ?, ?, 'ACTIVE')";

        String codeSQL = "UPDATE members SET member_id=? WHERE id=?";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    insertSQL, Statement.RETURN_GENERATED_KEYS))
            {
                ps.setString(1, name.trim());
                ps.setString(2, cleanEmail);
                ps.setString(3, phone.trim());
                ps.setString(4, address.trim());
                ps.setInt(5, membershipId);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys())
                {
                    if (!keys.next())
                    {
                        throw new SQLException(
                                "Member ID could not be generated.");
                    }

                    int id = keys.getInt(1);
                    String code = String.format("MEM-%05d", id);

                    try (PreparedStatement upd = conn.prepareStatement(codeSQL))
                    {
                        upd.setString(1, code);
                        upd.setInt(2, id);
                        upd.executeUpdate();
                    }

                    conn.commit();

                    ActivityLogDAO.log(
                            "MEMBER_ADDED",
                            "Registered member '" + name.trim()
                                    + "' (" + code + ")"
                                    + " | Email: " + cleanEmail
                                    + " | Phone: " + phone.trim()
                                    + " | Address: " + address.trim()
                                    + " | Membership ID: " + membershipId);

                    return true;
                }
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
            throw new RuntimeException("Could not add the new member.", e);
        }
    }

    public boolean updateMember(int id, String name, String email,
            String phone, String address, int membershipId)
    {
        if (id <= 0 || !isValid(name, email, phone, address, membershipId)
                || isEmailExists(email, id))
        {
            return false;
        }

        Member old = readById(id);

        if (old == null)
        {
            return false;
        }

        String sql = "UPDATE members SET name=?, email=?, "
                + "phone=?, address=?, membership_id=? "
                + "WHERE id=? AND status IN ('ACTIVE', 'INACTIVE')";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name.trim());
            ps.setString(2, email.trim());
            ps.setString(3, phone.trim());
            ps.setString(4, address.trim());
            ps.setInt(5, membershipId);
            ps.setInt(6, id);

            boolean updated = ps.executeUpdate() > 0;

            if (updated)
            {
                StringBuilder changes = new StringBuilder();

                appendChange(changes, "Name", old.getName(), name);
                appendChange(changes, "Email", old.getEmail(), email);
                appendChange(changes, "Phone", old.getPhone(), phone);
                appendChange(changes, "Address", old.getAddress(), address);
                appendChange(changes, "Membership Type",
                        old.getMembershipType(), String.valueOf(membershipId));

                ActivityLogDAO.log(
                        "MEMBER_UPDATED",
                        "Updated member '" + old.getName()
                                + "' (" + old.getMemberId() + ")"
                                + (changes.length() == 0
                                        ? " — No field values changed."
                                        : " — Changes: " + changes));
            }

            return updated;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not update member record.", e);
        }
    }

    private Member readById(int id)
    {
        if (id <= 0)
        {
            return null;
        }

        String sql = "SELECT m.id, m.member_id, m.name, m.email, "
                + "m.phone, m.address, m.membership_id, "
                + "mt.name AS membership_type, m.status "
                + "FROM members m "
                + "INNER JOIN membership_types mt ON m.membership_id = mt.id "
                + "WHERE m.id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return mapRow(rs);
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Member read failed.", e);
        }

        return null;
    }

    private void appendChange(
            StringBuilder buf,
            String field,
            String oldValue,
            String newValue)
    {
        String a = oldValue == null ? "" : oldValue.trim();
        String b = newValue == null ? "" : newValue.trim();

        if (!a.equals(b))
        {
            if (buf.length() > 0)
            {
                buf.append("; ");
            }

            buf.append(field).append(" changed from '").append(a)
                    .append("' to '").append(b).append("'");
        }
    }

    public boolean hasActiveLoans(int memberId)
    {
        if (memberId <= 0)
        {
            return false;
        }

        String sql = "SELECT 1 FROM borrowings "
                + "WHERE member_id = ? AND status = 'BORROWED' LIMIT 1";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Active loan check failed.", e);
        }
    }

    public boolean deleteMember(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        String selectSQL = "SELECT id FROM members WHERE id = ? FOR UPDATE";

        String activeLoanSQL = "SELECT 1 FROM borrowings "
                + "WHERE member_id = ? AND status = 'BORROWED' LIMIT 1";

        String outstandingFineSQL = "SELECT total_amount, paid_amount "
                + "FROM fines WHERE member_id = ? FOR UPDATE";

        String deletePaymentsSQL =
                "DELETE p FROM fine_payments p "
                + "INNER JOIN fines f ON p.fine_id = f.id "
                + "WHERE f.member_id = ?";

        String deleteFinesSQL =
                "DELETE FROM fines WHERE member_id = ?";

        String deleteReservationsSQL =
                "DELETE FROM reservations WHERE member_id = ?";

        String deleteReportsSQL =
                "DELETE br FROM book_reports br "
                + "LEFT JOIN borrowings b ON br.borrowing_id = b.id "
                + "WHERE br.member_id = ? OR b.member_id = ?";

        String deleteBorrowingsSQL =
                "DELETE FROM borrowings WHERE member_id = ?";

        String deleteStatusHistorySQL =
                "DELETE FROM member_status_history WHERE member_id = ?";

        String deleteMemberSQL =
                "DELETE FROM members WHERE id = ?";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                try (PreparedStatement ps = conn.prepareStatement(selectSQL))
                {
                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (!rs.next())
                        {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(activeLoanSQL))
                {
                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (rs.next())
                        {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(outstandingFineSQL))
                {
                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        while (rs.next())
                        {
                            BigDecimal total = rs.getBigDecimal("total_amount");
                            BigDecimal paid = rs.getBigDecimal("paid_amount");

                            if (total == null || paid == null
                                    || total.compareTo(paid) > 0)
                            {
                                conn.rollback();
                                return false;
                            }
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(deletePaymentsSQL))
                {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(deleteFinesSQL))
                {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(deleteReservationsSQL))
                {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(deleteReportsSQL))
                {
                    ps.setInt(1, id);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(deleteBorrowingsSQL))
                {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(deleteStatusHistorySQL))
                {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(deleteMemberSQL))
                {
                    ps.setInt(1, id);

                    if (ps.executeUpdate() == 0)
                    {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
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
            throw new RuntimeException("Could not permanently delete member.", e);
        }

        ActivityLogDAO.log(
                "MEMBER_PERMANENTLY_DELETED",
                "A member profile and all associated records were permanently deleted. "
                        + "Member database ID: " + id);

        return true;
    }

    private boolean isEmailExists(String email, int skipId)
    {
        String sql = "SELECT id FROM members "
                + "WHERE LOWER(TRIM(email)) = LOWER(TRIM(?)) "
                + "AND id <> ? LIMIT 1";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, email.trim());
            ps.setInt(2, skipId);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Email uniqueness check failed.", e);
        }
    }

    private boolean isValid(
            String name,
            String email,
            String phone,
            String address,
            int membershipId)
    {
        return name != null
                && !name.trim().isEmpty()
                && name.trim().length() <= 100
                && email != null
                && email.trim().matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                && email.trim().length() <= 150
                && phone != null
                && phone.trim().matches("^(98|97)\\d{8}$")
                && address != null
                && !address.trim().isEmpty()
                && address.trim().length() <= 255
                && membershipId > 0;
    }
}
