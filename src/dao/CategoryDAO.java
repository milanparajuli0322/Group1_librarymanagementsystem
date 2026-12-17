package dao;

import database.Mysqlconnection;
import model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO
{
    public List<Category> getAllCategories()
    {
        List<Category> categories = new ArrayList<>();

        String sql = "SELECT id, name, description FROM categories ORDER BY name ASC";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery())
        {
            while (rs.next())
            {
                categories.add(new Category(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description")
                ));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve categories.", e);
        }

        return categories;
    }

    public boolean addCategory(String name, String description)
    {
        if (!isValid(name, description) || isNameExists(name, 0))
        {
            return false;
        }

        String sql = "INSERT INTO categories (name, description) VALUES (?, ?)";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, name.trim());
            statement.setString(2, description.trim());

            boolean added = statement.executeUpdate() > 0;

            if (added)
            {
                ActivityLogDAO.log(
                        "CATEGORY_ADDED",
                        "Added category '" + name.trim() + "'"
                );
            }

            return added;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to add category.", e);
        }
    }

    public boolean updateCategory(int id, String name, String description)
    {
        if (id <= 0 || !isValid(name, description) || isNameExists(name, id))
        {
            return false;
        }

        String sql = "UPDATE categories SET name = ?, description = ? WHERE id = ?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, name.trim());
            statement.setString(2, description.trim());
            statement.setInt(3, id);

            boolean updated = statement.executeUpdate() > 0;

            if (updated)
            {
                ActivityLogDAO.log(
                        "CATEGORY_UPDATED",
                        "Updated category ID " + id + " to '" + name.trim() + "'"
                );
            }

            return updated;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update category.", e);
        }
    }

    public boolean deleteCategory(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        String sql = "DELETE FROM categories WHERE id = ?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            boolean deleted = statement.executeUpdate() > 0;

            if (deleted)
            {
                ActivityLogDAO.log(
                        "CATEGORY_DELETED",
                        "Deleted category ID " + id
                );
            }

            return deleted;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to delete category.", e);
        }
    }

    private boolean isNameExists(String name, int excludedId)
    {
        String sql = "SELECT id FROM categories WHERE LOWER(name) = LOWER(?) AND id <> ? LIMIT 1";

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
            throw new RuntimeException("Failed to check category name.", e);
        }
    }

    private boolean isValid(String name, String description)
    {
        return name != null
                && !name.trim().isEmpty()
                && name.trim().length() <= 100
                && description != null
                && !description.trim().isEmpty()
                && description.trim().length() <= 255;
    }
}
