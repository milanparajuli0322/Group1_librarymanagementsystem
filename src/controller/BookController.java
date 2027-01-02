package controller;

import dao.BookDAO;
import dao.BorrowingDAO;
import dao.CategoryDAO;
import model.Book;
import model.Borrowing;
import model.Category;
import model.UserSession;
import view.BooksPanel;

import com.toedter.calendar.JDateChooser;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class BookController
{
    private final BooksPanel view;
    private final BookDAO bookDAO;
    private final BorrowingDAO borrowingDAO;
    private final CategoryDAO categoryDAO;

    public BookController(BooksPanel view)
    {
        this.view = view;
        this.bookDAO = new BookDAO();
        this.borrowingDAO = new BorrowingDAO();
        this.categoryDAO = new CategoryDAO();

        styleTableForTranslucency();
        attachHandlers();
        loadBooks();
    }

    private void styleTableForTranslucency()
    {
        JTable table = view.getBooksTable();

        if (table.getParent() instanceof JViewport)
        {
            JViewport viewport = (JViewport) table.getParent();

            viewport.setOpaque(false);
            viewport.setBackground(new java.awt.Color(0, 0, 0, 0));

            if (viewport.getParent() instanceof JScrollPane)
            {
                JScrollPane scrollPane = (JScrollPane) viewport.getParent();

                scrollPane.setBackground(new java.awt.Color(0, 0, 0, 0));
                scrollPane.getViewport().setOpaque(false);
                scrollPane.getViewport().setBackground(new java.awt.Color(0, 0, 0, 0));
            }
        }

        table.setDefaultEditor(Object.class, null);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer()
        {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column)
            {
                Component component = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                setOpaque(isSelected);

                return component;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);

        table.setSelectionBackground(new java.awt.Color(71, 85, 105));
        table.setSelectionForeground(java.awt.Color.WHITE);

        table.setShowGrid(true);
        table.setGridColor(new java.awt.Color(148, 163, 184, 100));

        table.getTableHeader().setBackground(new java.awt.Color(30, 41, 59));
        table.getTableHeader().setForeground(java.awt.Color.WHITE);
    }

    private void attachHandlers()
    {
        view.addAddBookListener((ActionEvent e) -> addBook());
        view.addEditBookListener((ActionEvent e) -> editBook());
        view.addDeleteBookListener((ActionEvent e) -> deleteBook());

        view.addRefreshListener((ActionEvent e) ->
        {
            SoundManager.playClick();
            loadBooks();
        });

        view.addSearchListener((ActionEvent e) ->
        {
            SoundManager.playClick();
            searchBooks();
        });

        view.addClearListener((ActionEvent e) ->
        {
            SoundManager.playClick();
            clearSearch();
        });

        view.addReportLostListener((ActionEvent e) -> reportLostOrDamagedBook());

        view.addFilterChangeListener((ActionEvent e) ->
        {
            SoundManager.playClick();
            applyFiltersAndLoad();
        });

        view.addSortChangeListener((ActionEvent e) ->
        {
            SoundManager.playClick();
            applyFiltersAndLoad();
        });

        view.addSearchFieldClickListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        view.getBooksTable().addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    JTable table = view.getBooksTable();
                    int row = table.rowAtPoint(e.getPoint());

                    if (row >= 0)
                    {
                        table.setRowSelectionInterval(row, row);
                        showSelectedBookDetails();
                    }
                }
            }
        });
    }

    private void loadBooks()
    {
        applyFiltersAndLoad();
    }

    public void refreshBooks()
    {
        applyFiltersAndLoad();
    }

    private void searchBooks()
    {
        applyFiltersAndLoad();
    }

    private void clearSearch()
    {
        view.clearSearchField();
        view.resetFilters();
        applyFiltersAndLoad();
    }

    private void applyFiltersAndLoad()
    {
        String keyword = view.getSearchText();
        String filterType = view.getSelectedFilter();
        String sortBy = view.getSelectedSort();

        try
        {
            List<Book> books;

            if (keyword == null || keyword.trim().isEmpty())
            {
                books = bookDAO.getFilteredAndSortedBooks(filterType, sortBy);
            }
            else
            {
                books = bookDAO.searchBooks(keyword, filterType, sortBy);
            }

            renderBooks(books);

            if (keyword != null && !keyword.trim().isEmpty() && books.isEmpty())
            {
                showMessage("No results found.");
            }
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            showMessage("Unable to load books. Please check your database connection.");
        }
    }

    private void renderBooks(List<Book> books)
    {
        DefaultTableModel tableModel = (DefaultTableModel) view.getBooksTable().getModel();
        tableModel.setRowCount(0);

        for (Book book : books)
        {
            String status = book.getAvailabilityStatus();

            tableModel.addRow(new Object[]{
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                formatLocation(book),
                book.getQuantity(),
                status
            });
        }
    }

    private String formatLocation(Book book)
    {
        String shelf = book.getShelf();
        String rack = book.getRack();
        String section = book.getSection();

        boolean noLocation =
                (shelf == null || shelf.trim().isEmpty())
                && (rack == null || rack.trim().isEmpty())
                && (section == null || section.trim().isEmpty());

        if (noLocation)
        {
            return "Not assigned";
        }

        return formatLocationPart("Shelf", shelf)
                + " | "
                + formatLocationPart("Rack", rack)
                + " | "
                + formatLocationPart("Section", section);
    }

    private String formatLocationPart(String label, String value)
    {
        if (value == null || value.trim().isEmpty())
        {
            return label + " Not assigned";
        }

        String trimmedValue = value.trim();

        if (trimmedValue.toLowerCase().startsWith(label.toLowerCase()))
        {
            return trimmedValue;
        }

        return label + " " + trimmedValue;
    }

    private void showSelectedBookDetails()
    {
        JTable table = view.getBooksTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int bookId = Integer.parseInt(table.getModel().getValueAt(modelRow, 0).toString());

        showBookDetails(bookId);
    }

    public void showBookDetails(int bookId)
    {
        try
        {
            Book book = bookDAO.getBookById(bookId);

            if (book == null)
            {
                SoundManager.playError();
                showMessage("Book not found.");
                loadBooks();
                return;
            }

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

            addDetail(panel, "Book ID:", String.valueOf(book.getId()));
            addDetail(panel, "Title:", book.getTitle());
            addDetail(panel, "Author:", book.getAuthor());
            addDetail(panel, "ISBN:", book.getIsbn());
            addDetail(panel, "Category:", book.getCategory());
            addDetail(panel, "Publication Date:", book.getPublicationDate());
            addDetail(panel, "Available Copies:", String.valueOf(book.getQuantity()));
            addDetail(panel, "Borrowed Copies:", String.valueOf(book.getBorrowedCount()));
            addDetail(panel, "Shelf:", displayPart(book.getShelf()));
            addDetail(panel, "Rack:", displayPart(book.getRack()));
            addDetail(panel, "Section:", displayPart(book.getSection()));
            addDetail(panel, "Location:", formatLocation(book));
            addDetail(panel, "Status:", book.getAvailabilityStatus());

            JOptionPane.showMessageDialog(view, panel, "Book Details", JOptionPane.INFORMATION_MESSAGE);
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            showMessage("Unable to retrieve book details. Please check your database connection.");
        }
    }

    private void addDetail(JPanel panel, String label, String value)
    {
        panel.add(new JLabel(label));
        panel.add(new JLabel(value == null || value.trim().isEmpty() ? "Not assigned" : value));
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

            if (bookDAO.isIsbnExists(book.getIsbn(), 0))
            {
                SoundManager.playError();
                showMessage("A book with this ISBN already exists.");
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    view,
                    "Are you sure you want to add this book?",
                    "Confirm Add Book",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION)
            {
                return;
            }

            if (bookDAO.addBook(book))
            {
                SoundManager.playSuccess();
                showMessage("Book added successfully.");
                loadBooks();
            }
            else
            {
                SoundManager.playError();
                showMessage("Unable to add book.");
            }
        }
        catch (IllegalArgumentException e)
        {
            SoundManager.playError();
            showMessage(e.getMessage());
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            showMessage("Unable to add book. Check the ISBN and database constraints.");
        }
    }

    private void editBook()
    {
        Integer selectedId = getSelectedBookId();

        if (selectedId == null)
        {
            SoundManager.playError();
            showMessage("Please select a book to edit.");
            return;
        }

        try
        {
            Book selectedBook = bookDAO.getBookById(selectedId);

            if (selectedBook == null)
            {
                SoundManager.playError();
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

            if (bookDAO.isIsbnExists(updatedBook.getIsbn(), selectedBook.getId()))
            {
                SoundManager.playError();
                showMessage("Another book with this ISBN already exists.");
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    view,
                    "Are you sure you want to save these changes?",
                    "Confirm Edit Book",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION)
            {
                return;
            }

            if (bookDAO.updateBook(updatedBook))
            {
                SoundManager.playSuccess();
                showMessage("Book updated successfully.");
                loadBooks();
            }
            else
            {
                SoundManager.playError();
                showMessage("Unable to update book.");
            }
        }
        catch (IllegalArgumentException e)
        {
            SoundManager.playError();
            showMessage(e.getMessage());
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            showMessage("Unable to update book. Check the database constraints.");
        }
    }

    private void deleteBook()
    {
        if (!UserSession.isAdmin())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "Access denied. Only administrators can delete books.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Integer selectedId = getSelectedBookId();

        if (selectedId == null)
        {
            SoundManager.playError();
            showMessage("Please select a book to delete.");
            return;
        }

        try
        {
            Book selectedBook = bookDAO.getBookById(selectedId);

            if (selectedBook == null)
            {
                SoundManager.playError();
                showMessage("Book not found.");
                loadBooks();
                return;
            }

            SoundManager.playWarning();

            int confirmation = JOptionPane.showConfirmDialog(
                    view,
                    "Are you sure you want to delete \"" + selectedBook.getTitle() + "\"?",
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
                SoundManager.playSuccess();
                showMessage("Book deleted successfully.");
                loadBooks();
            }
            else
            {
                SoundManager.playError();
                showMessage("Unable to delete book.");
            }
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            showMessage("Unable to delete book. It may be referenced by another record.");
        }
    }

    private void reportLostOrDamagedBook()
    {
        Integer selectedId = getSelectedBookId();

        if (selectedId == null)
        {
            SoundManager.playError();
            showMessage("Please select a book to report.");
            return;
        }

        try
        {
            Book book = bookDAO.getBookById(selectedId);

            if (book == null)
            {
                SoundManager.playError();
                showMessage("Book not found.");
                loadBooks();
                return;
            }

            List<Borrowing> activeBorrowings =
                    borrowingDAO.getActiveBorrowingsForBook(selectedId);

            if (activeBorrowings.isEmpty())
            {
                SoundManager.playError();
                showMessage("This book hasn't been borrowed yet.");
                return;
            }

            JComboBox<Borrowing> memberField =
                    new JComboBox<>(activeBorrowings.toArray(new Borrowing[0]));

            memberField.addActionListener(e -> SoundManager.playClick());

            memberField.setRenderer(new DefaultListCellRenderer()
            {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus)
                {
                    super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus
                    );

                    if (value instanceof Borrowing)
                    {
                        Borrowing borrowing = (Borrowing) value;

                        setText(
                                borrowing.getMemberName()
                                + " (" + borrowing.getMemberCode() + ")"
                        );
                    }

                    return this;
                }
            });

            JComboBox<String> reportTypeField =
                    new JComboBox<>(new String[]{"LOST", "DAMAGED"});

            reportTypeField.addActionListener(e -> SoundManager.playClick());

            JTextArea descriptionField = new JTextArea(3, 20);
            descriptionField.setLineWrap(true);
            descriptionField.setWrapStyleWord(true);

            JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
            panel.setPreferredSize(new Dimension(380, 155));

            panel.add(new JLabel("Book:"));
            panel.add(new JLabel(book.getTitle()));

            panel.add(new JLabel("Borrowed By:"));
            panel.add(memberField);

            panel.add(new JLabel("Report Type:"));
            panel.add(reportTypeField);

            panel.add(new JLabel("Report Date:"));
            panel.add(new JLabel(LocalDate.now().toString()));

            panel.add(new JLabel("Description:"));
            panel.add(new JScrollPane(descriptionField));

            int result = JOptionPane.showConfirmDialog(
                    view,
                    panel,
                    "Report Lost/Damaged Book",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION)
            {
                return;
            }

            Borrowing selectedBorrowing =
                    (Borrowing) memberField.getSelectedItem();

            if (selectedBorrowing == null)
            {
                SoundManager.playError();
                showMessage("Please select a borrower.");
                return;
            }

            String reportType = reportTypeField.getSelectedItem().toString();
            String description = descriptionField.getText().trim();
            LocalDate reportDate = LocalDate.now();

            SoundManager.playWarning();

            int confirmation = JOptionPane.showConfirmDialog(
                    view,
                    "Confirm the following report?\n\n"
                    + "Book: " + book.getTitle() + "\n"
                    + "Borrower: " + selectedBorrowing.getMemberName()
                    + " (" + selectedBorrowing.getMemberCode() + ")\n"
                    + "Type: " + reportType + "\n"
                    + "Date: " + reportDate + "\n\n"
                    + "This borrowing will be closed and the copy will not be returned to available stock.",
                    "Confirm Book Report",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION)
            {
                return;
            }

            boolean recorded = bookDAO.recordBookReport(
                    selectedId,
                    selectedBorrowing.getId(),
                    selectedBorrowing.getMemberId(),
                    reportType,
                    Date.valueOf(reportDate),
                    description
            );

            if (recorded)
            {
                SoundManager.playSuccess();
                showMessage("Book report recorded successfully.");
                loadBooks();
            }
            else
            {
                SoundManager.playError();
                showMessage(
                        "Unable to record the report. This borrowing may no longer be active."
                );
                loadBooks();
            }
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();
            showMessage("Unable to record the book report. Please check your database connection.");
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
        return Integer.parseInt(table.getModel().getValueAt(modelRow, 0).toString());
    }

    private String[] promptBookDetails(Book book)
    {
        JTextField titleField = new JTextField(book == null ? "" : book.getTitle());
        JTextField authorField = new JTextField(book == null ? "" : book.getAuthor());
        JTextField isbnField = new JTextField(book == null ? "" : book.getIsbn());

        JComboBox<Category> categoryCombo = new JComboBox<>();
        List<Category> categories = categoryDAO.getAllCategories();

        for (Category category : categories)
        {
            categoryCombo.addItem(category);
        }

        if (book != null)
        {
            for (int i = 0; i < categoryCombo.getItemCount(); i++)
            {
                Category c = categoryCombo.getItemAt(i);

                if (c.getName().equalsIgnoreCase(book.getCategory()))
                {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        categoryCombo.addActionListener(e -> SoundManager.playClick());

        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");

        if (dateChooser.getDateEditor() != null)
        {
            if (dateChooser.getDateEditor().getUiComponent() instanceof JTextField)
            {
                JTextField editor = (JTextField) dateChooser.getDateEditor().getUiComponent();
                editor.setEditable(false);
            }
        }

        if (book != null && book.getPublicationDate() != null)
        {
            try
            {
                LocalDate localDate = LocalDate.parse(book.getPublicationDate());
                dateChooser.setDate(Date.valueOf(localDate));
            }
            catch (Exception ignored)
            {
            }
        }

        JTextField quantityField = new JTextField(book == null ? "0" : String.valueOf(book.getQuantity()));
        JTextField shelfField = new JTextField(book == null ? "" : book.getShelf());
        JTextField rackField = new JTextField(book == null ? "" : book.getRack());
        JTextField sectionField = new JTextField(book == null ? "" : book.getSection());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addInput(panel, "Book Title:", titleField);
        addInput(panel, "Author:", authorField);
        addInput(panel, "ISBN:", isbnField);

        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);

        panel.add(new JLabel("Publication Date:"));
        panel.add(dateChooser);

        addInput(panel, "Quantity:", quantityField);
        addInput(panel, "Shelf:", shelfField);
        addInput(panel, "Rack:", rackField);
        addInput(panel, "Section:", sectionField);

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                book == null ? "Add Book" : "Edit Book",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return null;
        }

        Category selectedCategory = (Category) categoryCombo.getSelectedItem();

        if (selectedCategory == null)
        {
            SoundManager.playError();
            showMessage("Please select a category.");
            return null;
        }

        java.util.Date selectedDate = dateChooser.getDate();

        if (selectedDate == null)
        {
            SoundManager.playError();
            showMessage("Please select a publication date from the calendar.");
            return null;
        }

        LocalDate localDate = selectedDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        if (localDate.isAfter(LocalDate.now()))
        {
            SoundManager.playError();
            showMessage("Publication date cannot be in the future.");
            return null;
        }

        return new String[]{
            titleField.getText().trim(),
            authorField.getText().trim(),
            isbnField.getText().trim(),
            selectedCategory.getName(),
            localDate.toString(),
            quantityField.getText().trim(),
            shelfField.getText().trim(),
            rackField.getText().trim(),
            sectionField.getText().trim()
        };
    }

    private void addInput(JPanel panel, String label, JTextField field)
    {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private Book createBook(int id, String[] details)
    {
        String title = details[0].trim();
        String author = details[1].trim();
        String isbn = details[2].trim();
        String category = details[3].trim();
        String publicationDate = details[4].trim();
        String shelf = details[6].trim();
        String rack = details[7].trim();
        String section = details[8].trim();

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()
                || category.isEmpty() || publicationDate.isEmpty()
                || details[5].trim().isEmpty())
        {
            throw new IllegalArgumentException("All book fields are required.");
        }

        if (shelf.isEmpty() || rack.isEmpty() || section.isEmpty())
        {
            throw new IllegalArgumentException(
                    "Shelf, Rack and Section are all required. None of these fields can be empty."
            );
        }

        validateLocationField("Shelf", shelf);
        validateLocationField("Rack", rack);
        validateLocationField("Section", section);

        String normalizedIsbn = normalizeISBN(isbn);

        if (!isValidISBN(normalizedIsbn))
        {
            throw new IllegalArgumentException("Enter a valid ISBN-10 or ISBN-13.");
        }

        int quantity;

        try
        {
            quantity = Integer.parseInt(details[5].trim());
        }
        catch (NumberFormatException e)
        {
            throw new IllegalArgumentException("Quantity must be a valid whole number.");
        }

        if (quantity < 0)
        {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        return new Book(id, title, author, normalizedIsbn, category, publicationDate,
                quantity, shelf, rack, section);
    }

    private void validateLocationField(String fieldName, String value)
    {
        if (!value.matches("[A-Za-z0-9]+"))
        {
            throw new IllegalArgumentException(
                    fieldName + " can contain only letters and numbers. Spaces and special characters are not allowed."
            );
        }

        if (value.matches("0+"))
        {
            throw new IllegalArgumentException(
                    fieldName + " cannot be zero. Enter letters, a positive number, or a combination of both."
            );
        }
    }

    private String normalizeISBN(String isbn)
    {
        String value = isbn.trim().replaceFirst("(?i)^ISBN(?:-1[03])?\\s*:?\\s*", "");
        return value.replaceAll("[\\s\\-‐-‒–—.()]", "").toUpperCase();
    }

    private boolean isValidISBN(String isbn)
    {
        if (isbn == null)
        {
            return false;
        }

        String value = isbn.replaceAll("[^0-9Xx]", "").toUpperCase();

        if (value.matches("\\d{9}[\\dX]"))
        {
            int sum = 0;

            for (int i = 0; i < 10; i++)
            {
                int digit = value.charAt(i) == 'X' ? 10 : Character.getNumericValue(value.charAt(i));
                sum += digit * (10 - i);
            }

            return sum % 11 == 0;
        }

        if (value.matches("\\d{13}"))
        {
            int sum = 0;

            for (int i = 0; i < 12; i++)
            {
                int digit = Character.getNumericValue(value.charAt(i));
                sum += digit * (i % 2 == 0 ? 1 : 3);
            }

            int checkDigit = (10 - (sum % 10)) % 10;
            return checkDigit == Character.getNumericValue(value.charAt(12));
        }

        return false;
    }

    private String displayPart(String value)
    {
        return value == null || value.trim().isEmpty() ? "Not assigned" : value;
    }

    private void showMessage(String message)
    {
        JOptionPane.showMessageDialog(view, message);
    }
}
