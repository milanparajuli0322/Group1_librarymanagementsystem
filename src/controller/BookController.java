package controller;

import dao.BookDAO;
import model.Book;
import java.util.List;

public class BookController {

    private final BookDAO bookDAO = new BookDAO();

    public List<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    public boolean addBook(Book book) {
        return bookDAO.addBook(book);
    }

    public boolean updateBook(Book book) {
        return bookDAO.updateBook(book);
    }

    public boolean deleteBook(int id) {
        return bookDAO.deleteBook(id);
    }

    public List<Book> searchBooks(String keyword) {
        return bookDAO.searchBooks(keyword);
    }

    public boolean hasEnoughQuantity(int bookId, int quantity) {
        if (quantity <= 0) {
            return false;
        }

        return bookDAO.hasEnoughQuantity(bookId, quantity);
    }

    public boolean reportLostOrDamaged(int bookId, String reportType,
                                       int quantity, String description) {

        if (quantity <= 0 || reportType == null) {
            return false;
        }

        if (!reportType.equals("Lost") && !reportType.equals("Damaged")) {
            return false;
        }

        return bookDAO.reportLostOrDamaged(
                bookId, reportType, quantity, description
        );
    }
}
