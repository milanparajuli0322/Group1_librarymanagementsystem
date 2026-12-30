package dao;

import model.Membership;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MembershipDAO extends BaseDAO<Membership>
{
    @Override
    protected String tableName()
    {
        return "membership_types";
    }

    @Override
    protected String entityName()
    {
        return "membership type";
    }

    @Override
    protected Membership mapRow(ResultSet rs) throws SQLException
    {
        return new Membership(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("borrow_limit"),
                rs.getInt("loan_days"));
    }

    public List<Membership> getAllMemberships()
    {
        List<Membership> memberships = new ArrayList<>();
        String sql = "SELECT id, name, borrow_limit, loan_days "
                + "FROM membership_types ORDER BY id ASC";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                memberships.add(mapRow(rs));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Membership types could not be loaded.", e);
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name.trim());
            ps.setInt(2, borrowLimit);
            ps.setInt(3, loanDays);

            boolean added = ps.executeUpdate() > 0;

            if (added)
            {
                ActivityLogDAO.log(
                        "MEMBERSHIP_ADDED",
                        "Added membership type '" + name.trim()
                                + "' | Borrow Limit: " + borrowLimit
                                + " | Loan Days: " + loanDays);
            }

            return added;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not add the membership type.", e);
        }
    }

    public boolean updateMembership(int id, String name, int borrowLimit, int loanDays)
    {
        if (id <= 0 || !isValid(name, borrowLimit, loanDays) || isNameExists(name, id))
        {
            return false;
        }

        Optional<Membership> existing = fetchById(id);

        if (existing.isEmpty())
        {
            return false;
        }

        int maximumActiveBorrowings = getMaximumActiveBorrowings(id);

        if (borrowLimit < maximumActiveBorrowings)
        {
            return false;
        }

        Membership old = existing.get();

        String sql = "UPDATE membership_types SET name=?, borrow_limit=?, "
                + "loan_days=? WHERE id=?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name.trim());
            ps.setInt(2, borrowLimit);
            ps.setInt(3, loanDays);
            ps.setInt(4, id);

            boolean updated = ps.executeUpdate() > 0;

            if (updated)
            {
                StringBuilder diff = new StringBuilder();

                noteChange(diff, "Name", old.getTypeName(), name);
                noteChange(diff, "Borrow Limit",
                        String.valueOf(old.getBorrowLimit()), String.valueOf(borrowLimit));
                noteChange(diff, "Loan Days",
                        String.valueOf(old.getLoanDays()), String.valueOf(loanDays));

                ActivityLogDAO.log(
                        "MEMBERSHIP_UPDATED",
                        "Updated membership type ID " + id
                                + " ('" + old.getTypeName() + "')"
                                + (diff.length() == 0
                                        ? " — No field values changed."
                                        : " — Changes: " + diff));
            }

            return updated;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Membership type update failed.", e);
        }
    }

    public int getMaximumActiveBorrowings(int membershipId)
    {
        if (membershipId <= 0)
        {
            return 0;
        }

        String sql = "SELECT COALESCE(MAX(active_count), 0) AS maximum_count "
                + "FROM ("
                + "SELECT COUNT(b.id) AS active_count "
                + "FROM members m "
                + "LEFT JOIN borrowings b "
                + "ON b.member_id = m.id AND b.status = 'BORROWED' "
                + "WHERE m.membership_id = ? "
                + "GROUP BY m.id"
                + ") AS member_counts";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, membershipId);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return rs.getInt("maximum_count");
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Could not check active borrowings for this membership type.", e);
        }

        return 0;
    }

    private Optional<Membership> fetchById(int id)
    {
        String sql = "SELECT id, name, borrow_limit, loan_days "
                + "FROM membership_types WHERE id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not read membership type " + id + ".", e);
        }

        return Optional.empty();
    }

    private void noteChange(StringBuilder buf, String field, String oldVal, String newVal)
    {
        String a = oldVal == null ? "" : oldVal.trim();
        String b = newVal == null ? "" : newVal.trim();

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

    public boolean deleteMembership(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        Optional<Membership> existing = fetchById(id);

        if (existing.isEmpty())
        {
            return false;
        }

        Membership old = existing.get();
        boolean deleted = deleteById(id);

        if (deleted)
        {
            ActivityLogDAO.log(
                    "MEMBERSHIP_DELETED",
                    "Deleted membership type '" + old.getTypeName()
                            + "' (ID: " + id
                            + ", Borrow Limit: " + old.getBorrowLimit()
                            + ", Loan Days: " + old.getLoanDays() + ")");
        }

        return deleted;
    }

    private boolean isNameExists(String name, int excludedId)
    {
        String sql = "SELECT id FROM membership_types "
                + "WHERE LOWER(name) = LOWER(?) AND id <> ? LIMIT 1";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name.trim());
            ps.setInt(2, excludedId);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not verify membership name uniqueness.", e);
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
