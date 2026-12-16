package dao;

import database.Mysqlconnection;
import model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO
{
    public MemberDAO()
    {
        createTableIfNotExists();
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

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             Statement statement = connection.createStatement())
        {
            statement.executeUpdate(membersSQL);
            statement.executeUpdate(historySQL);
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
        List<Member> members = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT m.id, m.member_id, m.name, m.email, "
                + "m.phone, m.address, m.membership_id, "
                + "mt.name AS membership_type, m.status "
                + "FROM members m "
                + "INNER JOIN membership_types mt "
                + "ON m.membership_id = mt.id "
                + "WHERE 1=1 ");

        if (keyword != null && !keyword.trim().isEmpty())
        {
            String q = "%" + keyword.trim() + "%";

            if ("Membership Type".equals(filterType))
            {
                sql.append("AND mt.name LIKE ? ");
                params.add(q);
            }
            else if ("Account Status".equals(filterType))
            {
                sql.append("AND m.status LIKE ? ");
                params.add(q);
            }
            else
            {
                sql.append("AND (m.name LIKE ? "
                        + "OR m.email LIKE ? "
                        + "OR m.member_id LIKE ? "
                        + "OR m.phone LIKE ?) ");
                params.add(q);
                params.add(q);
                params.add(q);
                params.add(q);
            }
        }

        String trimmedSort = sortBy == null ? "" : sortBy.trim();

        if ("Name A-Z".equals(trimmedSort))
        {
            sql.append("ORDER BY m.name ASC, m.id ASC");
        }
        else if ("Name Z-A".equals(trimmedSort))
        {
            sql.append("ORDER BY m.name DESC, m.id ASC");
        }
        else if ("Date Newest".equals(trimmedSort))
        {
            sql.append("ORDER BY m.created_at DESC, m.id ASC");
        }
        else if ("Date Oldest".equals(trimmedSort))
        {
            sql.append("ORDER BY m.created_at ASC, m.id ASC");
        }
        else
        {
            sql.append("ORDER BY m.id ASC");
        }

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString()))
        {
            for (int i = 0; i < params.size(); i++)
            {
                statement.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = statement.executeQuery())
            {
                while (rs.next())
                {
                    members.add(new Member(
                            rs.getInt("id"),
                            rs.getString("member_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("address"),
                            rs.getInt("membership_id"),
                            rs.getString("membership_type"),
                            rs.getString("status")
                    ));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve members.", e);
        }

        return members;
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

        String trimmedReason = reason == null ? "" : reason.trim();

        if (status.equals("INACTIVE")
                && (trimmedReason.isEmpty() || trimmedReason.length() > 255))
        {
            return false;
        }

        String selectSQL = "SELECT status, name, member_id FROM members WHERE id=? FOR UPDATE";
        String updateSQL = "UPDATE members SET status=? WHERE id=?";
        String historySQL = "INSERT INTO member_status_history "
                + "(member_id, action, reason) VALUES (?, ?, ?)";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                String currentStatus;
                String memberName;
                String memberCode;

                try (PreparedStatement selectStatement =
                        connection.prepareStatement(selectSQL))
                {
                    selectStatement.setInt(1, id);

                    try (ResultSet rs = selectStatement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return false;
                        }

                        currentStatus = rs.getString("status");
                        memberName = rs.getString("name");
                        memberCode = rs.getString("member_id");
                    }
                }

                if (currentStatus != null
                        && currentStatus.equalsIgnoreCase(status))
                {
                    connection.rollback();
                    return false;
                }

                try (PreparedStatement updateStatement =
                        connection.prepareStatement(updateSQL))
                {
                    updateStatement.setString(1, status);
                    updateStatement.setInt(2, id);

                    if (updateStatement.executeUpdate() == 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                String action = status.equals("INACTIVE")
                        ? "SUSPENDED"
                        : "REACTIVATED";

                try (PreparedStatement historyStatement =
                        connection.prepareStatement(historySQL))
                {
                    historyStatement.setInt(1, id);
                    historyStatement.setString(2, action);
                    historyStatement.setString(3, trimmedReason);
                    historyStatement.executeUpdate();
                }

                connection.commit();

                ActivityLogDAO.log(
                        "MEMBER_" + action,
                        "Member '" + memberName
                                + "' (" + memberCode + ", ID: " + id + ")"
                                + " | Status changed from '"
                                + (currentStatus == null ? "" : currentStatus)
                                + "' to '" + status + "'"
                                + (trimmedReason.isEmpty()
                                        ? ""
                                        : " | Reason: " + trimmedReason)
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
            throw new RuntimeException("Failed to change member status.", e);
        }
    }

    public boolean addMember(String name, String email,
            String phone, String address, int membershipId)
    {
        if (!isValid(name, email, phone, address, membershipId)
                || isEmailExists(email, 0))
        {
            return false;
        }

        String insertSQL = "INSERT INTO members "
                + "(name, email, phone, address, membership_id) "
                + "VALUES (?, ?, ?, ?, ?)";

        String updateSQL = "UPDATE members SET member_id=? WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try (PreparedStatement insertStatement =
                    connection.prepareStatement(
                            insertSQL,
                            Statement.RETURN_GENERATED_KEYS))
            {
                insertStatement.setString(1, name.trim());
                insertStatement.setString(2, email.trim());
                insertStatement.setString(3, phone.trim());
                insertStatement.setString(4, address.trim());
                insertStatement.setInt(5, membershipId);

                insertStatement.executeUpdate();

                try (ResultSet keys = insertStatement.getGeneratedKeys())
                {
                    if (!keys.next())
                    {
                        throw new SQLException("Member ID could not be generated.");
                    }

                    int id = keys.getInt(1);
                    String memberId = String.format("MEM-%05d", id);

                    try (PreparedStatement updateStatement =
                            connection.prepareStatement(updateSQL))
                    {
                        updateStatement.setString(1, memberId);
                        updateStatement.setInt(2, id);
                        updateStatement.executeUpdate();
                    }

                    connection.commit();

                    ActivityLogDAO.log(
                            "MEMBER_ADDED",
                            "Registered member '" + name.trim()
                                    + "' (" + memberId + ")"
                                    + " | Email: " + email.trim()
                                    + " | Phone: " + phone.trim()
                                    + " | Address: " + address.trim()
                                    + " | Membership ID: " + membershipId
                    );

                    return true;
                }
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to add member.", e);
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

        Member oldMember = getMemberById(id);

        if (oldMember == null)
        {
            return false;
        }

        String sql = "UPDATE members SET name=?, email=?, "
                + "phone=?, address=?, membership_id=? WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, name.trim());
            statement.setString(2, email.trim());
            statement.setString(3, phone.trim());
            statement.setString(4, address.trim());
            statement.setInt(5, membershipId);
            statement.setInt(6, id);

            boolean updated = statement.executeUpdate() > 0;

            if (updated)
            {
                StringBuilder changes = new StringBuilder();

                appendChange(changes, "Name", oldMember.getName(), name);
                appendChange(changes, "Email", oldMember.getEmail(), email);
                appendChange(changes, "Phone", oldMember.getPhone(), phone);
                appendChange(changes, "Address", oldMember.getAddress(), address);
                appendChange(changes, "Membership Type",
                        oldMember.getMembershipType(),
                        String.valueOf(membershipId));

                ActivityLogDAO.log(
                        "MEMBER_UPDATED",
                        "Updated member '" + oldMember.getName()
                                + "' (" + oldMember.getMemberId() + ")"
                                + (changes.length() == 0
                                        ? " — No field values changed."
                                        : " — Changes: " + changes)
                );
            }

            return updated;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update member.", e);
        }
    }

    private Member getMemberById(int id)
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

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery())
            {
                if (rs.next())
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
                            rs.getString("status")
                    );
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve member.", e);
        }

        return null;
    }

    private void appendChange(StringBuilder changes, String field, String oldValue, String newValue)
    {
        String oldSafe = oldValue == null ? "" : oldValue.trim();
        String newSafe = newValue == null ? "" : newValue.trim();

        if (!oldSafe.equals(newSafe))
        {
            if (changes.length() > 0)
            {
                changes.append("; ");
            }

            changes.append(field)
                    .append(" changed from '")
                    .append(oldSafe)
                    .append("' to '")
                    .append(newSafe)
                    .append("'");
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

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, memberId);

            try (ResultSet rs = statement.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to check member active loans.", e);
        }
    }

    public boolean deleteMember(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        Member oldMember = getMemberById(id);

        if (oldMember == null)
        {
            return false;
        }

        String sql = "DELETE FROM members WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            boolean deleted = statement.executeUpdate() > 0;

            if (deleted)
            {
                ActivityLogDAO.log(
                        "MEMBER_DELETED",
                        "Deleted member '" + oldMember.getName()
                                + "' (" + oldMember.getMemberId() + ")"
                                + " | Email: " + oldMember.getEmail()
                                + " | Phone: " + oldMember.getPhone()
                                + " | Membership: " + oldMember.getMembershipType()
                );
            }

            return deleted;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to delete member.", e);
        }
    }

    private boolean isEmailExists(String email, int excludedId)
    {
        String sql = "SELECT id FROM members "
                + "WHERE LOWER(email)=LOWER(?) AND id<>? LIMIT 1";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, email.trim());
            statement.setInt(2, excludedId);

            try (ResultSet rs = statement.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to check member email.", e);
        }
    }

    private boolean isValid(String name, String email,
            String phone, String address, int membershipId)
    {
        return name != null
                && !name.trim().isEmpty()
                && name.trim().length() <= 100
                && email != null
                && email.trim().matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                && email.trim().length() <= 150
                && phone != null
                && phone.trim().matches("[0-9+() -]{7,20}")
                && address != null
                && !address.trim().isEmpty()
                && address.trim().length() <= 255
                && membershipId > 0;
    }
}
