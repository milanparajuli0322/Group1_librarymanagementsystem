package dao;

import database.Mysqlconnection;
import model.Book;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO
{
    private static final String BOOK_SELECT =
            "SELECT b.*, "
            + "(SELECT COUNT(*) FROM borrowings br "
            + "WHERE br.book_id = b.id AND br.status = 'BORROWED') "
            + "AS borrowed_count FROM books b";

    public List<Book> getAllBooks()
    {
        return getFilteredAndSortedBooks("Filter", "Sort");
    }

    public List<Book> searchBooks(String keyword, String filterType, String sortBy)
    {
        List<Book> books = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BOOK_SELECT + " WHERE ");

        if ("Category".equals(filterType))
        {
            sql.append("b.category LIKE ?");
        }
        else if ("Author".equals(filterType))
        {
            sql.append("b.author LIKE ?");
        }
        else if ("Shelf".equals(filterType))
        {
            sql.append("b.shelf LIKE ?");
        }
        else if ("Rack".equals(filterType))
        {
            sql.append("b.rack LIKE ?");
        }
        else if ("Section".equals(filterType))
        {
            sql.append("b.section LIKE ?");
        }
        else
        {
            sql.append("(b.title LIKE ? OR b.author LIKE ? OR b.isbn LIKE ? OR b.category LIKE ? "
                    + "OR b.shelf LIKE ? OR b.rack LIKE ? OR b.section LIKE ?)");
        }

        appendSort(sql, sortBy);

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString()))
        {
            String searchValue = "%" + (keyword == null ? "" : keyword.trim()) + "%";

            if ("Category".equals(filterType) || "Author".equals(filterType)
                    || "Shelf".equals(filterType) || "Rack".equals(filterType)
                    || "Section".equals(filterType))
            {
                statement.setString(1, searchValue);
            }
            else
            {
                for (int i = 1; i <= 7; i++)
                {
                    statement.setString(i, searchValue);
                }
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
            throw new RuntimeException("Failed to search books.", e);
        }

        return books;
    }

    public List<Book> getFilteredAndSortedBooks(String filterType, String sortBy)
    {
        List<Book> books = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BOOK_SELECT);

        appendSort(sql, sortBy);

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString());
             ResultSet rs = statement.executeQuery())
        {
            while (rs.next())
            {
                books.add(mapBook(rs));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to retrieve books.", e);
        }

        return books;
    }

    private void appendSort(StringBuilder sql, String sortBy)
    {
        if ("Title A-Z".equals(sortBy))
        {
            sql.append(" ORDER BY b.title ASC");
        }
        else if ("Title Z-A".equals(sortBy))
        {
            sql.append(" ORDER BY b.title DESC");
        }
        else if ("Date Newest".equals(sortBy))
        {
            sql.append(" ORDER BY b.publication_date DESC");
        }
        else if ("Date Oldest".equals(sortBy))
        {
            sql.append(" ORDER BY b.publication_date ASC");
        }
    }

    public Book getBookById(int id)
    {
        if (id <= 0)
        {
            return null;
        }

        String sql = BOOK_SELECT + " WHERE b.id=?";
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

    public boolean isIsbnExists(String isbn, int excludedBookId)
    {
        if (isbn == null || isbn.trim().isEmpty())
        {
            return false;
        }

        String sql = "SELECT id FROM books WHERE "
                + "REPLACE(REPLACE(UPPER(isbn), '-', ''), ' ', '') = ? "
                + "AND id <> ? LIMIT 1";
        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            String normalizedIsbn = isbn.replaceAll("[\\s-]", "").toUpperCase();
            statement.setString(1, normalizedIsbn);
            statement.setInt(2, excludedBookId);

            try (ResultSet rs = statement.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to check ISBN.", e);
        }
    }

    public boolean addBook(Book book)
    {
        if (book == null || book.getQuantity() < 0)
        {
            return false;
        }

        if (isIsbnExists(book.getIsbn(), 0))
        {
            return false;
        }

        String sql = "INSERT INTO books "
                + "(title, author, isbn, category, publication_date, quantity, shelf, rack, section) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
            statement.setString(7, book.getShelf());
            statement.setString(8, book.getRack());
            statement.setString(9, book.getSection());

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

        if (isIsbnExists(book.getIsbn(), book.getId()))
        {
            return false;
        }

        String sql = "UPDATE books SET title=?, author=?, isbn=?, category=?, "
                + "publication_date=?, quantity=?, shelf=?, rack=?, section=? WHERE id=?";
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
            statement.setString(7, book.getShelf());
            statement.setString(8, book.getRack());
            statement.setString(9, book.getSection());
            statement.setInt(10, book.getId());

            return statement.executeUpdate() > 0;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update book.", e);
        }
    }

    public boolean recordBookReport(int bookId, String reportType, int quantity,
            Date reportDate, String description)
    {
        if (bookId <= 0 || quantity <= 0 || reportDate == null
                || reportType == null
                || (!"LOST".equals(reportType) && !"DAMAGED".equals(reportType)))
        {
            return false;
        }

        String selectSql = "SELECT quantity FROM books WHERE id=? FOR UPDATE";
        String insertSql = "INSERT INTO book_reports "
                + "(book_id, report_type, quantity, report_date, description) "
                + "VALUES (?, ?, ?, ?, ?)";
        String updateSql = "UPDATE books SET quantity=quantity-? WHERE id=?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                int availableQuantity;

                try (PreparedStatement selectStatement = connection.prepareStatement(selectSql))
                {
                    selectStatement.setInt(1, bookId);

                    try (ResultSet rs = selectStatement.executeQuery())
                    {
                        if (!rs.next())
                        {
                            connection.rollback();
                            return false;
                        }

                        availableQuantity = rs.getInt("quantity");
                    }
                }

                if (quantity > availableQuantity)
                {
                    connection.rollback();
                    return false;
                }

                try (PreparedStatement insertStatement = connection.prepareStatement(insertSql))
                {
                    insertStatement.setInt(1, bookId);
                    insertStatement.setString(2, reportType);
                    insertStatement.setInt(3, quantity);
                    insertStatement.setDate(4, reportDate);
                    insertStatement.setString(5, description);

                    if (insertStatement.executeUpdate() <= 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement updateStatement = connection.prepareStatement(updateSql))
                {
                    updateStatement.setInt(1, quantity);
                    updateStatement.setInt(2, bookId);

                    if (updateStatement.executeUpdate() <= 0)
                    {
                        connection.rollback();
                        return false;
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
            throw new RuntimeException("Failed to record book report.", e);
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
                rs.getString("shelf"),
                rs.getString("rack"),
                rs.getString("section"),
                rs.getInt("borrowed_count")
        );
    }
}
