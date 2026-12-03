package dao;

import database.Mysqlconnection;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO
{
    public List<Book> getAllBooks()
    {
        return getFilteredAndSortedBooks("Filter", "", "Sort");
    }

    public List<Book> getFilteredAndSortedBooks(
            String filterType,
            String keyword,
            String sortBy)
    {
        List<Book> books = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT * FROM books WHERE 1=1");
        List<String> parameters = new ArrayList<>();

        String search = keyword == null ? "" : keyword.trim();

        if (!search.isEmpty())
        {
            String like = "%" + search + "%";

            if ("Category".equals(filterType))
            {
                sql.append(" AND category LIKE ?");
                parameters.add(like);
            }
            else if ("Author".equals(filterType))
            {
                sql.append(" AND author LIKE ?");
                parameters.add(like);
            }
            else
            {
                sql.append(" AND (title LIKE ? OR author LIKE ? "
                        + "OR isbn LIKE ? OR category LIKE ?)");

                parameters.add(like);
                parameters.add(like);
                parameters.add(like);
                parameters.add(like);
            }
        }

        if ("Title A-Z".equals(sortBy))
        {
            sql.append(" ORDER BY title ASC");
        }
        else if ("Title Z-A".equals(sortBy))
        {
            sql.append(" ORDER BY title DESC");
        }
        else if ("Date Newest".equals(sortBy))
        {
            sql.append(" ORDER BY publication_date DESC");
        }
        else if ("Date Oldest".equals(sortBy))
        {
            sql.append(" ORDER BY publication_date ASC");
        }

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString()))
        {
            for (int i = 0; i < parameters.size(); i++)
            {
                statement.setString(i + 1, parameters.get(i));
            }

            try (ResultSet rs = statement.executeQuery())
            {
                while (rs.next())
                {
                    books.add(mapBook(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to filter and sort books.", e);
        }

        return books;
    }

    public Book getBookById(int id)
    {
        if (id <= 0)
        {
            return null;
        }

        String sql = "SELECT * FROM books WHERE id=?";
        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery())
            {
                if (rs.next())
                {
                    return mapBook(rs);
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve book.", e);
        }

        return null;
    }

    public boolean addBook(Book book)
    {
        if (book == null || book.getQuantity() < 0)
        {
            return false;
        }

        String sql = "INSERT INTO books "
                + "(title, author, isbn, category, publication_date, quantity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getIsbn());
            statement.setString(4, book.getCategory());
            statement.setString(5, book.getPublicationDate());
            statement.setInt(6, book.getQuantity());
            statement.setString(7, book.getQuantity() > 0 ? "Available" : "Unavailable");

            return statement.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to add book.", e);
        }
    }

    public boolean updateBook(Book book)
    {
        if (book == null || book.getId() <= 0 || book.getQuantity() < 0)
        {
            return false;
        }

        String sql = "UPDATE books SET title=?, author=?, isbn=?, "
                + "category=?, publication_date=?, quantity=?, status=? "
                + "WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getAuthor());
            statement.setString(3, book.getIsbn());
            statement.setString(4, book.getCategory());
            statement.setString(5, book.getPublicationDate());
            statement.setInt(6, book.getQuantity());
            statement.setString(7, book.getQuantity() > 0 ? "Available" : "Unavailable");
            statement.setInt(8, book.getId());

            return statement.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update book.", e);
        }
    }

    public boolean deleteBook(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        String sql = "DELETE FROM books WHERE id=?";
        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to delete book.", e);
        }
    }

    public List<Book> searchBooks(String keyword)
    {
        return getFilteredAndSortedBooks("Filter", keyword, "Sort");
    }

    public boolean hasEnoughQuantity(int bookId, int quantity)
    {
        if (bookId <= 0 || quantity <= 0)
        {
            return false;
        }

        String sql = "SELECT quantity FROM books WHERE id=?";
        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, bookId);

            try (ResultSet rs = statement.executeQuery())
            {
                return rs.next() && rs.getInt("quantity") >= quantity;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to check book quantity.", e);
        }
    }

    public boolean reportLostOrDamaged(
            int bookId,
            String reportType,
            int quantity,
            String description)
    {
        if (bookId <= 0 || quantity <= 0 || reportType == null
                || (!reportType.equals("Lost") && !reportType.equals("Damaged")))
        {
            return false;
        }

        String updateSQL = "UPDATE books "
                + "SET quantity = quantity - ?, "
                + "status = CASE "
                + "WHEN quantity - ? = 0 THEN 'Unavailable' "
                + "ELSE 'Available' END "
                + "WHERE id = ? AND quantity >= ?";

        String insertSQL = "INSERT INTO book_reports "
                + "(book_id, report_type, quantity, report_date, description) "
                + "VALUES (?, ?, ?, CURDATE(), ?)";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                try (PreparedStatement update = connection.prepareStatement(updateSQL))
                {
                    update.setInt(1, quantity);
                    update.setInt(2, quantity);
                    update.setInt(3, bookId);
                    update.setInt(4, quantity);

                    if (update.executeUpdate() == 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement insert = connection.prepareStatement(insertSQL))
                {
                    insert.setInt(1, bookId);
                    insert.setString(2, reportType);
                    insert.setInt(3, quantity);
                    insert.setString(4, description == null ? "" : description);

                    insert.executeUpdate();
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
            throw new RuntimeException("Failed to report lost or damaged book.", e);
        }
    }

    private Book mapBook(ResultSet rs) throws SQLException
    {
        return new Book(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("isbn"),
                rs.getString("category"),
                rs.getString("publication_date"),
                rs.getInt("quantity"),
                rs.getString("status")
        );
    }
}
