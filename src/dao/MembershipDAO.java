package dao;

import database.Mysqlconnection;
import model.Membership;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MembershipDAO
{
    public List<Membership> getAllMemberships()
    {
        List<Membership> memberships = new ArrayList<>();

        String sql = "SELECT id, name, borrow_limit, loan_days "
                + "FROM membership_types ORDER BY id ASC";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery())
        {
            while (rs.next())
            {
                memberships.add(new Membership(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("borrow_limit"),
                        rs.getInt("loan_days")
                ));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve membership types.", e);
        }

        return memberships;
    }

    public boolean addMembership(String name, int borrowLimit, int loanDays)
    {
        if (!isValid(name, borrowLimit, loanDays) || isNameExists(name, 0))
        {
            return false;
        }

        String sql = "INSERT INTO membership_types "
                + "(name, borrow_limit, loan_days) VALUES (?, ?, ?)";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, name.trim());
            statement.setInt(2, borrowLimit);
            statement.setInt(3, loanDays);

            boolean added = statement.executeUpdate() > 0;

            if (added)
            {
                ActivityLogDAO.log(
                        "MEMBERSHIP_ADDED",
                        "Added membership type '" + name.trim()
                                + "' | Borrow Limit: " + borrowLimit
                                + " | Loan Days: " + loanDays
                );
            }

            return added;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to add membership type.", e);
        }
    }

    public boolean updateMembership(int id, String name, int borrowLimit, int loanDays)
    {
        if (id <= 0 || !isValid(name, borrowLimit, loanDays)
                || isNameExists(name, id))
        {
            return false;
        }

        Membership old = getMembershipById(id);

        if (old == null)
        {
            return false;
        }

        String sql = "UPDATE membership_types SET name=?, borrow_limit=?, "
                + "loan_days=? WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, name.trim());
            statement.setInt(2, borrowLimit);
            statement.setInt(3, loanDays);
            statement.setInt(4, id);

            boolean updated = statement.executeUpdate() > 0;

            if (updated)
            {
                StringBuilder changes = new StringBuilder();

                appendChange(changes, "Name", old.getTypeName(), name);
                appendChange(changes, "Borrow Limit",
                        String.valueOf(old.getBorrowLimit()), String.valueOf(borrowLimit));
                appendChange(changes, "Loan Days",
                        String.valueOf(old.getLoanDays()), String.valueOf(loanDays));

                ActivityLogDAO.log(
                        "MEMBERSHIP_UPDATED",
                        "Updated membership type ID " + id
                                + " ('" + old.getTypeName() + "')"
                                + (changes.length() == 0
                                        ? " — No field values changed."
                                        : " — Changes: " + changes)
                );
            }

            return updated;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update membership type.", e);
        }
    }

    private Membership getMembershipById(int id)
    {
        String sql = "SELECT id, name, borrow_limit, loan_days "
                + "FROM membership_types WHERE id = ?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery())
            {
                if (rs.next())
                {
                    return new Membership(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("borrow_limit"),
                            rs.getInt("loan_days")
                    );
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve membership type.", e);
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

    public boolean deleteMembership(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        Membership old = getMembershipById(id);

        if (old == null)
        {
            return false;
        }

        String sql = "DELETE FROM membership_types WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            boolean deleted = statement.executeUpdate() > 0;

            if (deleted)
            {
                ActivityLogDAO.log(
                        "MEMBERSHIP_DELETED",
                        "Deleted membership type '" + old.getTypeName()
                                + "' (ID: " + id
                                + ", Borrow Limit: " + old.getBorrowLimit()
                                + ", Loan Days: " + old.getLoanDays()
                                + ")"
                );
            }

            return deleted;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to delete membership type.", e);
        }
    }

    private boolean isNameExists(String name, int excludedId)
    {
        String sql = "SELECT id FROM membership_types "
                + "WHERE LOWER(name) = LOWER(?) AND id <> ? LIMIT 1";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, name.trim());
            statement.setInt(2, excludedId);

            try (ResultSet rs = statement.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to check membership type name.", e);
        }
    }

    private boolean isValid(String name, int borrowLimit, int loanDays)
    {
        return name != null
                && !name.trim().isEmpty()
                && name.trim().length() <= 50
                && borrowLimit > 0
                && loanDays > 0;
    }
}
