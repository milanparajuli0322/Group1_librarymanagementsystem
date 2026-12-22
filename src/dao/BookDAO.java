package dao;

import database.Mysqlconnection;
import model.Book;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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

            boolean added = statement.executeUpdate() > 0;

            if (added)
            {
                ActivityLogDAO.log(
                        "BOOK_ADDED",
                        "Added book '" + book.getTitle()
                                + "' | Author: " + book.getAuthor()
                                + " | ISBN: " + book.getIsbn()
                                + " | Category: " + book.getCategory()
                                + " | Published: " + book.getPublicationDate()
                                + " | Quantity: " + book.getQuantity()
                                + " | Location: Shelf " + book.getShelf()
                                + ", Rack " + book.getRack()
                                + ", Section " + book.getSection()
                );
            }

            return added;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to add book.", e);
        }
    }

    public boolean updateBook(Book updatedBook)
    {
        if (updatedBook == null || updatedBook.getId() <= 0 || updatedBook.getQuantity() < 0)
        {
            return false;
        }

        if (isIsbnExists(updatedBook.getIsbn(), updatedBook.getId()))
        {
            return false;
        }

        Book oldBook = getBookById(updatedBook.getId());

        if (oldBook == null)
        {
            return false;
        }

        String sql = "UPDATE books SET title=?, author=?, isbn=?, category=?, "
                + "publication_date=?, quantity=?, shelf=?, rack=?, section=? WHERE id=?";
        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, updatedBook.getTitle());
            statement.setString(2, updatedBook.getAuthor());
            statement.setString(3, updatedBook.getIsbn());
            statement.setString(4, updatedBook.getCategory());
            statement.setString(5, updatedBook.getPublicationDate());
            statement.setInt(6, updatedBook.getQuantity());
            statement.setString(7, updatedBook.getShelf());
            statement.setString(8, updatedBook.getRack());
            statement.setString(9, updatedBook.getSection());
            statement.setInt(10, updatedBook.getId());

            boolean updated = statement.executeUpdate() > 0;

            if (updated)
            {
                StringBuilder changes = new StringBuilder();

                appendChange(changes, "Title", oldBook.getTitle(), updatedBook.getTitle());
                appendChange(changes, "Author", oldBook.getAuthor(), updatedBook.getAuthor());
                appendChange(changes, "ISBN", oldBook.getIsbn(), updatedBook.getIsbn());
                appendChange(changes, "Category", oldBook.getCategory(), updatedBook.getCategory());
                appendChange(changes, "Publication Date",
                        oldBook.getPublicationDate(), updatedBook.getPublicationDate());
                appendChange(changes, "Quantity",
                        String.valueOf(oldBook.getQuantity()), String.valueOf(updatedBook.getQuantity()));
                appendChange(changes, "Shelf", oldBook.getShelf(), updatedBook.getShelf());
                appendChange(changes, "Rack", oldBook.getRack(), updatedBook.getRack());
                appendChange(changes, "Section", oldBook.getSection(), updatedBook.getSection());

                ActivityLogDAO.log(
                        "BOOK_UPDATED",
                        "Updated book '" + updatedBook.getTitle()
                                + "' (ID: " + updatedBook.getId() + ")"
                                + (changes.length() == 0
                                        ? " — No field values changed."
                                        : " — Changes: " + changes)
                );
            }

            return updated;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to update book.", e);
        }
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

    public boolean recordBookReport(
            int bookId,
            int borrowingId,
            int memberId,
            String reportType,
            Date reportDate,
            String description)
    {
        if (bookId <= 0 || borrowingId <= 0 || memberId <= 0
                || reportDate == null || reportType == null
                || (!"LOST".equals(reportType) && !"DAMAGED".equals(reportType)))
        {
            return false;
        }

        BigDecimal fineAmount = "LOST".equals(reportType)
                ? new BigDecimal("1000.00")
                : new BigDecimal("500.00");

        String selectBorrowingSQL =
                "SELECT id FROM borrowings "
                + "WHERE id=? AND book_id=? AND member_id=? "
                + "AND status='BORROWED' FOR UPDATE";

        String insertReportSQL =
                "INSERT INTO book_reports "
                + "(book_id, borrowing_id, member_id, report_type, quantity, report_date, description) "
                + "VALUES (?, ?, ?, ?, 1, ?, ?)";

        String insertFineSQL =
                "INSERT INTO fines "
                + "(member_id, borrowing_id, report_id, reason, "
                + "total_amount, paid_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, 0.00, 'UNPAID')";

        String updateBorrowingSQL =
                "UPDATE borrowings SET status=?, returned_at=CURRENT_DATE "
                + "WHERE id=? AND status='BORROWED'";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection())
        {
            connection.setAutoCommit(false);

            try
            {
                boolean activeBorrowingExists;

                try (PreparedStatement statement =
                        connection.prepareStatement(selectBorrowingSQL))
                {
                    statement.setInt(1, borrowingId);
                    statement.setInt(2, bookId);
                    statement.setInt(3, memberId);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        activeBorrowingExists = rs.next();
                    }
                }

                if (!activeBorrowingExists)
                {
                    connection.rollback();
                    return false;
                }

                int reportId;

                try (PreparedStatement statement =
                        connection.prepareStatement(
                                insertReportSQL,
                                Statement.RETURN_GENERATED_KEYS))
                {
                    statement.setInt(1, bookId);
                    statement.setInt(2, borrowingId);
                    statement.setInt(3, memberId);
                    statement.setString(4, reportType);
                    statement.setDate(5, reportDate);
                    statement.setString(6, description);

                    if (statement.executeUpdate() <= 0)
                    {
                        connection.rollback();
                        return false;
                    }

                    try (ResultSet keys = statement.getGeneratedKeys())
                    {
                        if (!keys.next())
                        {
                            throw new SQLException(
                                    "Unable to retrieve the generated book report ID.");
                        }

                        reportId = keys.getInt(1);
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(insertFineSQL))
                {
                    statement.setInt(1, memberId);
                    statement.setInt(2, borrowingId);
                    statement.setInt(3, reportId);
                    statement.setString(4, reportType);
                    statement.setBigDecimal(5, fineAmount);

                    if (statement.executeUpdate() <= 0)
                    {
                        throw new SQLException(
                                "Unable to create the corresponding fine record.");
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(updateBorrowingSQL))
                {
                    statement.setString(1, reportType);
                    statement.setInt(2, borrowingId);

                    if (statement.executeUpdate() <= 0)
                    {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();

                ActivityLogDAO.log(
                        "BOOK_REPORTED_" + reportType,
                        "Book ID " + bookId
                                + " reported as " + reportType
                                + " | Borrowing ID: " + borrowingId
                                + " | Member ID: " + memberId
                                + " | Fine: NPR " + fineAmount
                                + (description == null || description.trim().isEmpty()
                                        ? ""
                                        : " | Description: " + description.trim())
                );

                return true;
            }
            catch (SQLException e)
            {
                connection.rollback();
                throw e;
            }
            finally
            {
                connection.setAutoCommit(true);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Failed to record book report and fine.", e);
        }
    }

    public boolean deleteBook(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        Book oldBook = getBookById(id);

        if (oldBook == null)
        {
            return false;
        }

        String sql = "DELETE FROM books WHERE id=?";
        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setInt(1, id);

            boolean deleted = statement.executeUpdate() > 0;

            if (deleted)
            {
                ActivityLogDAO.log(
                        "BOOK_DELETED",
                        "Deleted book '" + oldBook.getTitle()
                                + "' (ID: " + id
                                + ", Author: " + oldBook.getAuthor()
                                + ", ISBN: " + oldBook.getIsbn()
                                + ", Category: " + oldBook.getCategory()
                                + ")"
                );
            }

            return deleted;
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
