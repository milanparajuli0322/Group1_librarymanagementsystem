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
        String sql = "CREATE TABLE IF NOT EXISTS members ("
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

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             Statement statement = connection.createStatement())
        {
            statement.executeUpdate(sql);
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to create members table.", e);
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

            return statement.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update member.", e);
        }
    }

    public boolean deleteMember(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        String sql = "DELETE FROM members WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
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
