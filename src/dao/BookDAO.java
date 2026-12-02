package dao;

import database.Mysqlconnection;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookDAO
{
    public List<Book> getAllBooks()
    {
        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery())
        {
            while (rs.next())
            {
                books.add(mapBook(rs));
            }
        }
        catch (Exception e)
        {
            System.out.println("Load Books Error: " + e.getMessage());
        }

        return books;
    }

    public boolean addBook(Book book)
    {
        if (book == null || book.qty < 0)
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
            statement.setString(1, book.title);
            statement.setString(2, book.author);
            statement.setString(3, book.isbn);
            statement.setString(4, book.category);
            statement.setString(5, book.publicationDate);
            statement.setInt(6, book.qty);
            statement.setString(7,
                    book.qty > 0 ? "Available" : "Unavailable");

            return statement.executeUpdate() > 0;
        }
        catch (Exception e)
        {
            System.out.println("Add Book Error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateBook(Book book)
    {
        if (book == null || book.id <= 0 || book.qty < 0)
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
            statement.setString(1, book.title);
            statement.setString(2, book.author);
            statement.setString(3, book.isbn);
            statement.setString(4, book.category);
            statement.setString(5, book.publicationDate);
            statement.setInt(6, book.qty);
            statement.setString(7,
                    book.qty > 0 ? "Available" : "Unavailable");
            statement.setInt(8, book.id);

            return statement.executeUpdate() > 0;
        }
        catch (Exception e)
        {
            System.out.println("Update Book Error: " + e.getMessage());
            return false;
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
        catch (Exception e)
        {
            System.out.println("Delete Book Error: " + e.getMessage());
            return false;
        }
    }

    public List<Book> searchBooks(String keyword)
    {
        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books WHERE title LIKE ? "
                + "OR author LIKE ? OR isbn LIKE ? OR category LIKE ?";

        String search = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            for (int i = 1; i <= 4; i++)
            {
                statement.setString(i, search);
            }

            try (ResultSet rs = statement.executeQuery())
            {
                while (rs.next())
                {
                    books.add(mapBook(rs));
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Search Books Error: " + e.getMessage());
        }

        return books;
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
        catch (Exception e)
        {
            System.out.println("Quantity Check Error: " + e.getMessage());
            return false;
        }
    }

    public boolean reportLostOrDamaged(int bookId, String reportType,
                                       int quantity, String description)
    {
        if (bookId <= 0 || quantity <= 0 || reportType == null
                || (!reportType.equals("Lost")
                && !reportType.equals("Damaged")))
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
                try (PreparedStatement update =
                        connection.prepareStatement(updateSQL))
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

                try (PreparedStatement insert =
                        connection.prepareStatement(insertSQL))
                {
                    insert.setInt(1, bookId);
                    insert.setString(2, reportType);
                    insert.setInt(3, quantity);
                    insert.setString(4, description);

                    insert.executeUpdate();
                }

                connection.commit();
                return true;
            }
            catch (Exception e)
            {
                connection.rollback();
                throw e;
            }
            finally
            {
                connection.setAutoCommit(true);
            }
        }
        catch (Exception e)
        {
            System.out.println("Report Error: " + e.getMessage());
            return false;
        }
    }

    private Book mapBook(ResultSet rs) throws Exception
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
