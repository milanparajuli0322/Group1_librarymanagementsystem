package dao;

import model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO extends BaseDAO<Category>
{
    @Override
    protected String tableName()
    {
        return "categories";
    }

    @Override
    protected String entityName()
    {
        return "category";
    }

    @Override
    protected Category mapRow(ResultSet rs) throws SQLException
    {
        return new Category(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"));
    }

    public List<Category> getAllCategories()
    {
        List<Category> out = new ArrayList<>();
        String q = "SELECT id, name, description FROM categories ORDER BY name ASC";

        Connection conn = null;

        try
        {
            conn = db.openConnection();

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(q))
            {
                while (rs.next())
                {
                    out.add(mapRow(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not load categories from database.", e);
        }
        finally
        {
            closeQuietly(conn);
        }

        return out;
    }

    public boolean addCategory(String name, String description)
    {
        if (!isValid(name, description) || isNameExists(name, 0))
        {
            return false;
        }

        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name.trim());
            ps.setString(2, description.trim());

            boolean ok = ps.executeUpdate() > 0;

            if (ok)
            {
                ActivityLogDAO.log(
                        "CATEGORY_ADDED",
                        "Added category '" + name.trim() + "'");
            }

            return ok;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not insert the category.", e);
        }
    }

    public boolean updateCategory(int id, String name, String description)
    {
        if (id <= 0 || !isValid(name, description) || isNameExists(name, id))
        {
            return false;
        }

        String sql = "UPDATE categories SET name = ?, description = ? WHERE id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name.trim());
            ps.setString(2, description.trim());
            ps.setInt(3, id);

            boolean changed = ps.executeUpdate() > 0;

            if (changed)
            {
                ActivityLogDAO.log(
                        "CATEGORY_UPDATED",
                        "Updated category ID " + id + " to '" + name.trim() + "'");
            }

            return changed;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Category update did not complete.", e);
        }
    }

    public boolean isCategoryUsedByBooks(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        String sql = "SELECT COUNT(*) "
                + "FROM books b "
                + "INNER JOIN categories c "
                + "ON LOWER(TRIM(b.category)) = LOWER(c.name) "
                + "WHERE c.id = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Could not check whether the category is being used by books.", e);
        }
    }

    public boolean deleteCategory(int id)
    {
        if (id <= 0 || isCategoryUsedByBooks(id))
        {
            return false;
        }

        boolean gone = deleteById(id);

        if (gone)
        {
            ActivityLogDAO.log("CATEGORY_DELETED", "Deleted category ID " + id);
        }

        return gone;
    }

    private boolean isNameExists(String name, int skipId)
    {
        String sql = "SELECT id FROM categories WHERE LOWER(name) = LOWER(?) AND id <> ? LIMIT 1";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, name.trim());
            ps.setInt(2, skipId);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not check if the category name already exists.", e);
        }
    }

    private boolean isValid(String name, String description)
    {
        return name != null && !name.trim().isEmpty() && name.trim().length() <= 100
                && description != null && !description.trim().isEmpty()
                && description.trim().length() <= 255;
    }

    private void closeQuietly(Connection conn)
    {
        if (conn != null)
        {
            try
            {
                conn.close();
            }
            catch (SQLException ignored)
            {
            }
        }
    }
}
