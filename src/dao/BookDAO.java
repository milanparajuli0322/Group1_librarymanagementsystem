```java
package dao;

import database.Mysqlconnection;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // 1. Load all books
    public List<Book> getAllBooks() {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books";

        try {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    Book book = new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("isbn"),
                        rs.getString("category"),
                        rs.getString("publication_date"),
                        rs.getInt("quantity"),
                        rs.getString("status")
                    );

                    books.add(book);
                }
            }

        } catch (Exception e) {
            System.out.println("Load Books Error: " + e.getMessage());
        }

        return books;
    }

    // 2. Add book
    public boolean addBook(Book book) {

        String sql = "INSERT INTO books "
                + "(title, author, isbn, category, publication_date, quantity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, book.title);
                statement.setString(2, book.author);
                statement.setString(3, book.isbn);
                statement.setString(4, book.category);
                statement.setString(5, book.publicationDate);
                statement.setInt(6, book.qty);
                statement.setString(7, book.qty > 0 ? "Available" : "Unavailable");

                return statement.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Add Book Error: " + e.getMessage());
            return false;
        }
    }

    // 3. Update book
    public boolean updateBook(Book book) {

        String sql = "UPDATE books SET title=?, author=?, isbn=?, "
                + "category=?, publication_date=?, quantity=?, status=? WHERE id=?";

        try {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, book.title);
                statement.setString(2, book.author);
                statement.setString(3, book.isbn);
                statement.setString(4, book.category);
                statement.setString(5, book.publicationDate);
                statement.setInt(6, book.qty);
                statement.setString(7, book.qty > 0 ? "Available" : "Unavailable");
                statement.setInt(8, book.id);

                return statement.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Update Book Error: " + e.getMessage());
            return false;
        }
    }

    // 4. Delete book
    public boolean deleteBook(int id) {

        String sql = "DELETE FROM books WHERE id=?";

        try {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, id);

                return statement.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Delete Book Error: " + e.getMessage());
            return false;
        }
    }

    // 5. Search books
    public List<Book> searchBooks(String keyword) {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books WHERE title LIKE ? "
                + "OR author LIKE ? OR isbn LIKE ? OR category LIKE ?";

        try {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                String search = "%" + keyword + "%";

                statement.setString(1, search);
                statement.setString(2, search);
                statement.setString(3, search);
                statement.setString(4, search);

                try (ResultSet rs = statement.executeQuery()) {

                    while (rs.next()) {
                        books.add(new Book(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("isbn"),
                            rs.getString("category"),
                            rs.getString("publication_date"),
                            rs.getInt("quantity"),
                            rs.getString("status")
                        ));
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Search Books Error: " + e.getMessage());
        }

        return books;
    }

    // 6. Check available quantity
    public boolean hasEnoughQuantity(int bookId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql = "SELECT quantity FROM books WHERE id = ?";

        try {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, bookId);

                try (ResultSet rs = statement.executeQuery()) {
                    return rs.next() && rs.getInt("quantity") >= quantity;
                }
            }

        } catch (Exception e) {
            System.out.println("Quantity Check Error: " + e.getMessage());
            return false;
        }
    }

    // 7. Report lost or damaged books
    public boolean reportLostOrDamaged(int bookId, String reportType,
                                       int quantity, String description) {

        if (quantity <= 0 || reportType == null ||
                (!reportType.equals("Lost") && !reportType.equals("Damaged"))) {
            return false;
        }

        String insertSQL = """
            INSERT INTO book_reports
            (book_id, report_type, quantity, report_date, description)
            VALUES (?, ?, ?, CURDATE(), ?)
        """;

        String updateSQL = """
            UPDATE books
            SET quantity = quantity - ?,
                status = CASE
                    WHEN quantity - ? = 0 THEN 'Unavailable'
                    ELSE 'Available'
                END
            WHERE id = ? AND quantity >= ?
        """;

        try {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection()) {

                connection.setAutoCommit(false);

                try {

                    // Reduce book quantity and update status
                    try (PreparedStatement update = connection.prepareStatement(updateSQL)) {

                        update.setInt(1, quantity);
                        update.setInt(2, quantity);
                        update.setInt(3, bookId);
                        update.setInt(4, quantity);

                        if (update.executeUpdate() == 0) {
                            connection.rollback();
                            return false;
                        }
                    }

                    // Save lost or damaged report
                    try (PreparedStatement insert = connection.prepareStatement(insertSQL)) {

                        insert.setInt(1, bookId);
                        insert.setString(2, reportType);
                        insert.setInt(3, quantity);
                        insert.setString(4, description);

                        insert.executeUpdate();
                    }

                    connection.commit();
                    return true;

                } catch (Exception e) {
                    connection.rollback();
                    throw e;

                } finally {
                    connection.setAutoCommit(true);
                }
            }

        } catch (Exception e) {
            System.out.println("Report Error: " + e.getMessage());
            return false;
        }
    }
}
