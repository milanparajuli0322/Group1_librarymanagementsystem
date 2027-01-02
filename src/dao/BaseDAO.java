package dao;

import database.Mysqlconnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseDAO<T>
{
    protected final Mysqlconnection db = new Mysqlconnection();

    protected abstract String tableName();

    protected abstract String entityName();

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected String primaryKeyColumn()
    {
        return "id";
    }

    public boolean deleteById(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        String sql = "DELETE FROM " + tableName()
                + " WHERE " + primaryKeyColumn() + " = ?";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Could not delete " + entityName() + " " + id + ".", e);
        }
    }

    public List<T> findAllOrdered()
    {
        String sql = "SELECT * FROM " + tableName()
                + " ORDER BY " + primaryKeyColumn() + " ASC";

        List<T> out = new ArrayList<>();

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                out.add(mapRow(rs));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException(
                    "Could not list " + entityName() + " records.", e);
        }

        return out;
    }
}
