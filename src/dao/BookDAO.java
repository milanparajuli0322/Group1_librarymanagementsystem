package dao;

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
import java.util.Optional;

public class BookDAO extends BaseDAO<Book>
{
    private static final String BASE_SELECT =
            "SELECT b.*, "
            + "(SELECT COUNT(*) FROM borrowings br "
            + "WHERE br.book_id = b.id AND br.status = 'BORROWED') "
            + "AS borrowed_count FROM books b";

    @Override
    protected String tableName()
    {
        return "books";
    }

    @Override
    protected String entityName()
    {
        return "book";
    }

    @Override
    protected Book mapRow(ResultSet rs) throws SQLException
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
                rs.getInt("borrowed_count"));
    }

    public List<Book> getAllBooks()
    {
        return getFilteredAndSortedBooks("Filter", "Sort");
    }

    public List<Book> searchBooks(String keyword, String filterType, String sortBy)
    {
        List<Book> books = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE ");

        String col = pickColumn(filterType);

        if (col != null)
        {
            sql.append("b.").append(col).append(" LIKE ?");
        }
        else
        {
            sql.append("(b.title LIKE ? OR b.author LIKE ? OR b.isbn LIKE ? "
                    + "OR b.category LIKE ? OR b.shelf LIKE ? "
                    + "OR b.rack LIKE ? OR b.section LIKE ?)");
        }

        appendSort(sql, sortBy);

        String searchVal = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString()))
        {
            int params = (col != null) ? 1 : 7;

            for (int i = 1; i <= params; i++)
            {
                ps.setString(i, searchVal);
            }

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    books.add(mapRow(rs));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Book search failed.", e);
        }

        return books;
    }

    private String pickColumn(String filterType)
    {
        if ("Category".equals(filterType)) return "category";
        if ("Author".equals(filterType)) return "author";
        if ("Shelf".equals(filterType)) return "shelf";
        if ("Rack".equals(filterType)) return "rack";
        if ("Section".equals(filterType)) return "section";
        return null;
    }

    public List<Book> getFilteredAndSortedBooks(String filterType, String sortBy)
    {
        List<Book> books = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT);

        appendSort(sql, sortBy);

        try (Connection conn = db.openConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql.toString()))
        {
            while (rs.next())
            {
                books.add(mapRow(rs));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Could not load the book list.", e);
        }

        return books;
    }

    private void appendSort(StringBuilder sql, String sortBy)
    {
        if ("Title A-Z".equals(sortBy)) sql.append(" ORDER BY b.title ASC");
        else if ("Title Z-A".equals(sortBy)) sql.append(" ORDER BY b.title DESC");
        else if ("Date Newest".equals(sortBy)) sql.append(" ORDER BY b.publication_date DESC");
        else if ("Date Oldest".equals(sortBy)) sql.append(" ORDER BY b.publication_date ASC");
    }

    public Book getBookById(int id)
    {
        if (id <= 0)
        {
            return null;
        }

        return findById(id).orElse(null);
    }

    private Optional<Book> findById(int id)
    {
        String sql = BASE_SELECT + " WHERE b.id=?";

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
            throw new RuntimeException("Unable to fetch book ID " + id + ".", e);
        }

        return Optional.empty();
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, isbn.replaceAll("[\\s-]", "").toUpperCase());
            ps.setInt(2, excludedBookId);

            try (ResultSet rs = ps.executeQuery())
            {
                return rs.next();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("ISBN lookup failed.", e);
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getCategory());
            ps.setString(5, book.getPublicationDate());
            ps.setInt(6, book.getQuantity());
            ps.setString(7, book.getShelf());
            ps.setString(8, book.getRack());
            ps.setString(9, book.getSection());

            boolean added = ps.executeUpdate() > 0;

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
                                + ", Section " + book.getSection());
            }

            return added;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Inserting the book failed.", e);
        }
    }

    public boolean updateBook(Book updatedBook)
    {
        if (updatedBook == null || updatedBook.getId() <= 0
                || updatedBook.getQuantity() < 0)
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, updatedBook.getTitle());
            ps.setString(2, updatedBook.getAuthor());
            ps.setString(3, updatedBook.getIsbn());
            ps.setString(4, updatedBook.getCategory());
            ps.setString(5, updatedBook.getPublicationDate());
            ps.setInt(6, updatedBook.getQuantity());
            ps.setString(7, updatedBook.getShelf());
            ps.setString(8, updatedBook.getRack());
            ps.setString(9, updatedBook.getSection());
            ps.setInt(10, updatedBook.getId());

            boolean updated = ps.executeUpdate() > 0;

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
                        String.valueOf(oldBook.getQuantity()),
                        String.valueOf(updatedBook.getQuantity()));
                appendChange(changes, "Shelf", oldBook.getShelf(), updatedBook.getShelf());
                appendChange(changes, "Rack", oldBook.getRack(), updatedBook.getRack());
                appendChange(changes, "Section", oldBook.getSection(), updatedBook.getSection());

                ActivityLogDAO.log(
                        "BOOK_UPDATED",
                        "Updated book '" + updatedBook.getTitle()
                                + "' (ID: " + updatedBook.getId() + ")"
                                + (changes.length() == 0
                                        ? " — No field values changed."
                                        : " — Changes: " + changes));
            }

            return updated;
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Updating the book failed.", e);
        }
    }

    private void appendChange(StringBuilder buf, String field, String oldVal, String newVal)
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

    public boolean recordBookReport(
            int bookId, int borrowingId, int memberId,
            String reportType, Date reportDate, String description)
    {
        if (bookId <= 0 || borrowingId <= 0 || memberId <= 0
                || reportDate == null || reportType == null
                || (!"LOST".equals(reportType) && !"DAMAGED".equals(reportType)))
        {
            return false;
        }

        ApplicationSettingsDAO settingsDAO = new ApplicationSettingsDAO();

        BigDecimal fineAmount = "LOST".equals(reportType)
                ? BigDecimal.valueOf(settingsDAO.getLostBookFine()).setScale(2)
                : BigDecimal.valueOf(settingsDAO.getDamagedBookFine()).setScale(2);

        String checkBorrowing = "SELECT id FROM borrowings "
                + "WHERE id=? AND book_id=? AND member_id=? "
                + "AND status='BORROWED' FOR UPDATE";

        String insertReport = "INSERT INTO book_reports "
                + "(book_id, borrowing_id, member_id, report_type, quantity, report_date, description) "
                + "VALUES (?, ?, ?, ?, 1, ?, ?)";

        String insertFine = "INSERT INTO fines "
                + "(member_id, borrowing_id, report_id, reason, "
                + "total_amount, paid_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, 0.00, 'UNPAID')";

        String closeBorrowing = "UPDATE borrowings SET status=?, returned_at=CURRENT_DATE "
                + "WHERE id=? AND status='BORROWED'";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                boolean active = false;

                try (PreparedStatement ps = conn.prepareStatement(checkBorrowing))
                {
                    ps.setInt(1, borrowingId);
                    ps.setInt(2, bookId);
                    ps.setInt(3, memberId);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        active = rs.next();
                    }
                }

                if (!active)
                {
                    conn.rollback();
                    return false;
                }

                int reportId;

                try (PreparedStatement ps = conn.prepareStatement(
                        insertReport, Statement.RETURN_GENERATED_KEYS))
                {
                    ps.setInt(1, bookId);
                    ps.setInt(2, borrowingId);
                    ps.setInt(3, memberId);
                    ps.setString(4, reportType);
                    ps.setDate(5, reportDate);
                    ps.setString(6, description);

                    if (ps.executeUpdate() <= 0)
                    {
                        conn.rollback();
                        return false;
                    }

                    try (ResultSet keys = ps.getGeneratedKeys())
                    {
                        if (!keys.next())
                        {
                            throw new SQLException(
                                    "Unable to retrieve the generated book report ID.");
                        }

                        reportId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertFine))
                {
                    ps.setInt(1, memberId);
                    ps.setInt(2, borrowingId);
                    ps.setInt(3, reportId);
                    ps.setString(4, reportType);
                    ps.setBigDecimal(5, fineAmount);

                    if (ps.executeUpdate() <= 0)
                    {
                        throw new SQLException(
                                "Unable to create the corresponding fine record.");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(closeBorrowing))
                {
                    ps.setString(1, reportType);
                    ps.setInt(2, borrowingId);

                    if (ps.executeUpdate() <= 0)
                    {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();

                ActivityLogDAO.log(
                        "BOOK_REPORTED_" + reportType,
                        "Book ID " + bookId
                                + " reported as " + reportType
                                + " | Borrowing ID: " + borrowingId
                                + " | Member ID: " + memberId
                                + " | Fine: NPR " + fineAmount
                                + (description == null || description.trim().isEmpty()
                                        ? ""
                                        : " | Description: " + description.trim()));

                return true;
            }
            catch (SQLException e)
            {
                conn.rollback();
                throw e;
            }
            finally
            {
                conn.setAutoCommit(true);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Recording the book report failed.", e);
        }
    }

    public boolean deleteBook(int id)
    {
        if (id <= 0)
        {
            return false;
        }

        Book old = getBookById(id);

        if (old == null)
        {
            return false;
        }

        boolean deleted = deleteById(id);

        if (deleted)
        {
            ActivityLogDAO.log(
                    "BOOK_DELETED",
                    "Deleted book '" + old.getTitle()
                            + "' (ID: " + id
                            + ", Author: " + old.getAuthor()
                            + ", ISBN: " + old.getIsbn()
                            + ", Category: " + old.getCategory() + ")");
        }

        return deleted;
    }
}
