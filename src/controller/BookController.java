package controller;

import dao.BookDAO;
import model.Book;
import view.BooksPanel;

import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class BookController
{
    private final BooksPanel view;
    private final BookDAO bookDAO;

    public BookController(BooksPanel view)
    {
        this.view = view;
        this.bookDAO = new BookDAO();

        initializeListeners();
        loadBooks();
    }

    private void initializeListeners()
    {
        view.addAddBookListener((ActionEvent e) -> addBook());
        view.addEditBookListener((ActionEvent e) -> editBook());
        view.addDeleteBookListener((ActionEvent e) -> deleteBook());
        view.addRefreshListener((ActionEvent e) -> loadBooks());
        view.addClearListener((ActionEvent e) -> clearSearch());
        view.addSearchListener((ActionEvent e) -> searchBooks());
        view.addReportLostListener((ActionEvent e) -> reportLostOrDamaged());
        view.addFilterChangeListener((ActionEvent e) -> applyFiltersAndLoad());
        view.addSortChangeListener((ActionEvent e) -> applyFiltersAndLoad());
    }

    private void loadBooks()
    {
        applyFiltersAndLoad();
    }

    private void applyFiltersAndLoad()
    {
        String filterType = view.getSelectedFilter();
        String keyword = view.getSearchField().getText().trim();
        String sortBy = view.getSelectedSort();

        try
        {
            displayBooks(bookDAO.getFilteredAndSortedBooks(
                    filterType,
                    keyword,
                    sortBy
            ));
        }
        catch (RuntimeException e)
        {
            showMessage("Unable to load books.");
        }
    }

    private void searchBooks()
    {
        applyFiltersAndLoad();
    }

    private void clearSearch()
    {
        view.resetSearchAndSelections();
        loadBooks();
    }

    private void displayBooks(List<Book> books)
    {
        DefaultTableModel tableModel =
                (DefaultTableModel) view.getBooksTable().getModel();

        tableModel.setRowCount(0);

        for (Book book : books)
        {
            tableModel.addRow(new Object[]{
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                book.getQuantity(),
                book.getStatus()
            });
        }
    }

    private void addBook()
    {
        String[] details = promptBookDetails(null);

        if (details == null)
        {
            return;
        }

        try
        {
            Book book = createBook(0, details);

            if (bookDAO.addBook(book))
            {
                showMessage("Book added successfully.");
                loadBooks();
            }
            else
            {
                showMessage("Unable to add book.");
            }
        }
        catch (IllegalArgumentException e)
        {
            showMessage(e.getMessage());
        }
        catch (RuntimeException e)
        {
            showMessage("Unable to add book. Check the ISBN and database constraints.");
        }
    }

    private void editBook()
    {
        Integer selectedId = getSelectedBookId();

        if (selectedId == null)
        {
            showMessage("Please select a book to edit.");
            return;
        }

        try
        {
            Book selectedBook = bookDAO.getBookById(selectedId);

            if (selectedBook == null)
            {
                showMessage("Book not found.");
                loadBooks();
                return;
            }

            String[] details = promptBookDetails(selectedBook);

            if (details == null)
            {
                return;
            }

            Book updatedBook = createBook(selectedBook.getId(), details);

            if (bookDAO.updateBook(updatedBook))
            {
                showMessage("Book updated successfully.");
                loadBooks();
            }
            else
            {
                showMessage("Unable to update book.");
            }
        }
        catch (IllegalArgumentException e)
        {
            showMessage(e.getMessage());
        }
        catch (RuntimeException e)
        {
            showMessage("Unable to update book. Check the database constraints.");
        }
    }

    private void deleteBook()
    {
        Integer selectedId = getSelectedBookId();

        if (selectedId == null)
        {
            showMessage("Please select a book to delete.");
            return;
        }

        try
        {
            Book selectedBook = bookDAO.getBookById(selectedId);

            if (selectedBook == null)
            {
                showMessage("Book not found.");
                loadBooks();
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    view,
                    "Are you sure you want to delete \""
                    + selectedBook.getTitle() + "\"?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION)
            {
                return;
            }

            if (bookDAO.deleteBook(selectedId))
            {
                showMessage("Book deleted successfully.");
                loadBooks();
            }
            else
            {
                showMessage("Unable to delete book.");
            }
        }
        catch (RuntimeException e)
        {
            showMessage("Unable to delete book. It may be referenced by another record.");
        }
    }

    private void reportLostOrDamaged()
    {
        Integer selectedId = getSelectedBookId();

        if (selectedId == null)
        {
            showMessage("Please select a book first.");
            return;
        }

        try
        {
            Book selectedBook = bookDAO.getBookById(selectedId);

            if (selectedBook == null)
            {
                showMessage("Book not found.");
                loadBooks();
                return;
            }

            String[] options = {"Lost", "Damaged"};

            String reportType = (String) JOptionPane.showInputDialog(
                    view,
                    "Select report type:",
                    "Lost/Damaged Report",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (reportType == null)
            {
                return;
            }

            String quantityInput = JOptionPane.showInputDialog(
                    view,
                    "Enter number of " + reportType.toLowerCase() + " copies:"
            );

            if (quantityInput == null)
            {
                return;
            }

            int quantity;

            try
            {
                quantity = Integer.parseInt(quantityInput.trim());
            }
            catch (NumberFormatException e)
            {
                showMessage("Quantity must be a valid whole number.");
                return;
            }

            if (quantity <= 0)
            {
                showMessage("Quantity must be greater than zero.");
                return;
            }

            String description = JOptionPane.showInputDialog(
                    view,
                    "Enter description (optional):"
            );

            if (description == null)
            {
                return;
            }

            if (bookDAO.reportLostOrDamaged(
                    selectedId,
                    reportType,
                    quantity,
                    description.trim()))
            {
                showMessage("Report recorded successfully.");
                loadBooks();
            }
            else
            {
                showMessage("Insufficient book quantity or book not found.");
            }
        }
        catch (RuntimeException e)
        {
            showMessage("Unable to record the lost/damaged report.");
        }
    }

    private Integer getSelectedBookId()
    {
        JTable table = view.getBooksTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        return Integer.parseInt(
                table.getModel().getValueAt(modelRow, 0).toString()
        );
    }

    private String[] promptBookDetails(Book book)
    {
        String title = JOptionPane.showInputDialog(
                view,
                "Enter book title:",
                book == null ? "" : book.getTitle()
        );

        if (title == null) return null;

        String author = JOptionPane.showInputDialog(
                view,
                "Enter author:",
                book == null ? "" : book.getAuthor()
        );

        if (author == null) return null;

        String isbn = JOptionPane.showInputDialog(
                view,
                "Enter ISBN:",
                book == null ? "" : book.getIsbn()
        );

        if (isbn == null) return null;

        String category = JOptionPane.showInputDialog(
                view,
                "Enter category:",
                book == null ? "" : book.getCategory()
        );

        if (category == null) return null;

        String date = JOptionPane.showInputDialog(
                view,
                "Enter publication date (YYYY-MM-DD):",
                book == null ? "" : book.getPublicationDate()
        );

        if (date == null) return null;

        String quantity = JOptionPane.showInputDialog(
                view,
                "Enter quantity:",
                book == null ? "0" : String.valueOf(book.getQuantity())
        );

        if (quantity == null) return null;

        return new String[]{
            title.trim(),
            author.trim(),
            isbn.trim(),
            category.trim(),
            date.trim(),
            quantity.trim()
        };
    }

    private Book createBook(int id, String[] details)
    {
        String title = details[0];
        String author = details[1];
        String isbn = details[2];
        String category = details[3];
        String publicationDate = details[4];

        if (title.isEmpty()
                || author.isEmpty()
                || isbn.isEmpty()
                || category.isEmpty()
                || publicationDate.isEmpty())
        {
            throw new IllegalArgumentException("All book fields are required.");
        }

        try
        {
            LocalDate.parse(publicationDate);
        }
        catch (Exception e)
        {
            throw new IllegalArgumentException(
                    "Publication date must use YYYY-MM-DD format."
            );
        }

        int quantity;

        try
        {
            quantity = Integer.parseInt(details[5]);
        }
        catch (NumberFormatException e)
        {
            throw new IllegalArgumentException(
                    "Quantity must be a valid whole number."
            );
        }

        if (quantity < 0)
        {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative."
            );
        }

        String status = quantity > 0 ? "Available" : "Unavailable";

        return new Book(
                id,
                title,
                author,
                isbn,
                category,
                publicationDate,
                quantity,
                status
        );
    }

    private void showMessage(String message)
    {
        JOptionPane.showMessageDialog(view, message);
    }
}
