package view;

import controller.BookController;
import model.Book;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class BooksPanel extends javax.swing.JPanel
{
    private final BookController controller = new BookController();

    public BooksPanel()
    {
        initComponents();
        loadBooks();

        booksaddbutton.addActionListener(e -> addBook());
        bookseditbutton.addActionListener(e -> editBook());
        booksdeletebutton.addActionListener(e -> deleteBook());
        booksrefreshbutton.addActionListener(e -> loadBooks());
        booksclearbutton.addActionListener(e -> clearSearch());
        booksreportlostbutton.addActionListener(e -> reportLostOrDamaged());
        bookssearchbutton.addActionListener(e -> searchBooks());
    }

    private void loadBooks()
    {
        displayBooks(controller.getAllBooks());
    }

    private void displayBooks(List<Book> books)
    {
        DefaultTableModel model = (DefaultTableModel) bookstable.getModel();
        model.setRowCount(0);

        for (Book book : books)
        {
            model.addRow(new Object[]{
                book.id,
                book.title,
                book.author,
                book.isbn,
                book.category,
                book.qty,
                book.status
            });
        }
    }

    private void searchBooks()
    {
        String keyword = bookssearchfield.getText().trim();

        if (keyword.isEmpty())
        {
            loadBooks();
            return;
        }

        displayBooks(controller.searchBooks(keyword));
    }

    private void clearSearch()
    {
        bookssearchfield.setText("");
        loadBooks();
    }

    private void reportLostOrDamaged()
    {
        int row = bookstable.getSelectedRow();

        if (row == -1)
        {
            JOptionPane.showMessageDialog(this, "Please select a book first.");
            return;
        }

        try
        {
            int bookId = Integer.parseInt(bookstable.getValueAt(row, 0).toString());
            String bookTitle = bookstable.getValueAt(row, 1).toString();

            String[] options = {"Lost", "Damaged"};

            String reportType = (String) JOptionPane.showInputDialog(
                    this,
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
                    this,
                    "Enter number of " + reportType.toLowerCase() + " copies:"
            );

            if (quantityInput == null)
            {
                return;
            }

            int quantity = Integer.parseInt(quantityInput.trim());

            if (quantity <= 0)
            {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.");
                return;
            }

            if (!controller.hasEnoughQuantity(bookId, quantity))
            {
                JOptionPane.showMessageDialog(this, "Insufficient book quantity!");
                return;
            }

            String description = JOptionPane.showInputDialog(
                    this,
                    "Enter description (optional):"
            );

            if (description == null)
            {
                description = "";
            }

            if (controller.reportLostOrDamaged(
                    bookId, reportType, quantity, description.trim()))
            {
                JOptionPane.showMessageDialog(
                        this,
                        reportType + " report submitted successfully for: " + bookTitle
                );

                loadBooks();
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Unable to submit report.");
            }
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "Please enter a valid quantity.");
        }
        catch (Exception e)
        {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void addBook()
    {
        try
        {
            String title = JOptionPane.showInputDialog(this, "Enter book title:");

            if (title == null)
            {
                return;
            }

            if (title.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Book title cannot be empty.");
                return;
            }

            String author = JOptionPane.showInputDialog(this, "Enter author:");

            if (author == null)
            {
                return;
            }

            if (author.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Author cannot be empty.");
                return;
            }

            String isbn = JOptionPane.showInputDialog(this, "Enter ISBN:");

            if (isbn == null)
            {
                return;
            }

            if (isbn.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "ISBN cannot be empty.");
                return;
            }

            String category = JOptionPane.showInputDialog(this, "Enter category:");

            if (category == null)
            {
                return;
            }

            if (category.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Category cannot be empty.");
                return;
            }

            String date = JOptionPane.showInputDialog(
                    this,
                    "Enter publication date (YYYY-MM-DD):"
            );

            if (date == null)
            {
                return;
            }

            date = date.trim();

            try
            {
                java.time.LocalDate.parse(date);
            }
            catch (java.time.format.DateTimeParseException e)
            {
                JOptionPane.showMessageDialog(this, "Invalid date! Use YYYY-MM-DD.");
                return;
            }

            String quantityInput = JOptionPane.showInputDialog(this, "Enter quantity:");

            if (quantityInput == null)
            {
                return;
            }

            int quantity = Integer.parseInt(quantityInput.trim());

            if (quantity <= 0)
            {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.");
                return;
            }

            Book book = new Book(
                    0,
                    title.trim(),
                    author.trim(),
                    isbn.trim(),
                    category.trim(),
                    date,
                    quantity,
                    "Available"
            );

            if (controller.addBook(book))
            {
                JOptionPane.showMessageDialog(this, "Book added successfully!");
                loadBooks();
            }
            else
            {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to add book. Check whether the ISBN already exists."
                );
            }
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "Quantity must be a valid whole number.");
        }
        catch (Exception e)
        {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void editBook()
    {
        int row = bookstable.getSelectedRow();

        if (row == -1)
        {
            JOptionPane.showMessageDialog(this, "Please select a book first.");
            return;
        }

        try
        {
            int id = Integer.parseInt(bookstable.getValueAt(row, 0).toString());

            String title = JOptionPane.showInputDialog(
                    this,
                    "Enter new title:",
                    bookstable.getValueAt(row, 1)
            );

            if (title == null)
            {
                return;
            }

            if (title.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Title cannot be empty.");
                return;
            }

            String author = JOptionPane.showInputDialog(
                    this,
                    "Enter new author:",
                    bookstable.getValueAt(row, 2)
            );

            if (author == null)
            {
                return;
            }

            if (author.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Author cannot be empty.");
                return;
            }

            String isbn = JOptionPane.showInputDialog(
                    this,
                    "Enter new ISBN:",
                    bookstable.getValueAt(row, 3)
            );

            if (isbn == null)
            {
                return;
            }

            if (isbn.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "ISBN cannot be empty.");
                return;
            }

            String category = JOptionPane.showInputDialog(
                    this,
                    "Enter new category:",
                    bookstable.getValueAt(row, 4)
            );

            if (category == null)
            {
                return;
            }

            if (category.trim().isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Category cannot be empty.");
                return;
            }

            String date = JOptionPane.showInputDialog(
                    this,
                    "Enter publication date (YYYY-MM-DD):"
            );

            if (date == null)
            {
                return;
            }

            date = date.trim();

            try
            {
                java.time.LocalDate.parse(date);
            }
            catch (java.time.format.DateTimeParseException e)
            {
                JOptionPane.showMessageDialog(this, "Invalid date! Use YYYY-MM-DD.");
                return;
            }

            String quantityInput = JOptionPane.showInputDialog(
                    this,
                    "Enter quantity:",
                    bookstable.getValueAt(row, 5)
            );

            if (quantityInput == null)
            {
                return;
            }

            int quantity = Integer.parseInt(quantityInput.trim());

            if (quantity <= 0)
            {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.");
                return;
            }

            Book book = new Book(
                    id,
                    title.trim(),
                    author.trim(),
                    isbn.trim(),
                    category.trim(),
                    date,
                    quantity,
                    "Available"
            );

            if (controller.updateBook(book))
            {
                JOptionPane.showMessageDialog(this, "Book updated successfully!");
                loadBooks();
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Unable to update book.");
            }
        }
        catch (NumberFormatException e)
        {
            JOptionPane.showMessageDialog(this, "Quantity must be a valid number.");
        }
        catch (Exception e)
        {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteBook()
    {
        int row = bookstable.getSelectedRow();

        if (row == -1)
        {
            JOptionPane.showMessageDialog(this, "Please select a book first.");
            return;
        }

        int id = Integer.parseInt(bookstable.getValueAt(row, 0).toString());
        String title = bookstable.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + title + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION)
        {
            if (controller.deleteBook(id))
            {
                JOptionPane.showMessageDialog(this, "Book deleted successfully!");
                loadBooks();
            }
            else
            {
                JOptionPane.showMessageDialog(this, "Unable to delete book. Please try again.");
            }
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bookstoppanel = new javax.swing.JPanel();
        bookslabel = new javax.swing.JLabel();
        booksdescriptionlabel = new javax.swing.JLabel();
        booksreportlostbutton = new javax.swing.JButton();
        booksdeletebutton = new javax.swing.JButton();
        bookseditbutton = new javax.swing.JButton();
        booksaddbutton = new javax.swing.JButton();
        bookssearchbutton = new javax.swing.JButton();
        bookcataloguelabel = new javax.swing.JLabel();
        booksbottompanel = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        bookstable = new javax.swing.JTable();
        booksclearbutton = new javax.swing.JButton();
        booksrefreshbutton = new javax.swing.JButton();
        bookssearchfield = new javax.swing.JTextField();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(780, 680));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookstoppanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        bookstoppanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookslabel.setFont(new java.awt.Font("Liberation Sans", 1, 30)); // NOI18N
        bookslabel.setText("Books");
        bookstoppanel.add(bookslabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        booksdescriptionlabel.setText("Manage the book Catalogue.");
        bookstoppanel.add(booksdescriptionlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 200, -1));
        add(bookstoppanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 760, 80));

        booksreportlostbutton.setText("Report Lost/Damaged");
        booksreportlostbutton.setFocusPainted(false);
        add(booksreportlostbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 110, 180, 30));

        booksdeletebutton.setText("Delete");
        booksdeletebutton.setFocusPainted(false);
        add(booksdeletebutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 110, 90, 30));

        bookseditbutton.setText("Edit");
        bookseditbutton.setFocusPainted(false);
        add(bookseditbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 110, 90, 30));

        booksaddbutton.setText("+Add");
        booksaddbutton.setFocusPainted(false);
        add(booksaddbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 110, 90, 30));

        bookssearchbutton.setText("Search");
        bookssearchbutton.setFocusPainted(false);
        add(bookssearchbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 150, 90, 30));

        bookcataloguelabel.setFont(new java.awt.Font("Liberation Sans", 0, 18)); // NOI18N
        bookcataloguelabel.setText("Book Catalogue");
        add(bookcataloguelabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 140, 30));

        booksbottompanel.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        booksbottompanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        bookstable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Title", "Author", "ISBN", "Category", "Qty", "Status"
            }
        ));
        jScrollPane1.setViewportView(bookstable);

        booksbottompanel.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, 720, 440));

        add(booksbottompanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 760, 480));

        booksclearbutton.setText("Clear");
        booksclearbutton.setFocusPainted(false);
        add(booksclearbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 150, 90, 30));

        booksrefreshbutton.setText("Refresh");
        booksrefreshbutton.setFocusPainted(false);
        add(booksrefreshbutton, new org.netbeans.lib.awtextra.AbsoluteConstraints(690, 110, 90, 30));
        add(bookssearchfield, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 560, 30));
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bookcataloguelabel;
    private javax.swing.JButton booksaddbutton;
    private javax.swing.JPanel booksbottompanel;
    private javax.swing.JButton booksclearbutton;
    private javax.swing.JButton booksdeletebutton;
    private javax.swing.JLabel booksdescriptionlabel;
    private javax.swing.JButton bookseditbutton;
    private javax.swing.JLabel bookslabel;
    private javax.swing.JButton booksrefreshbutton;
    private javax.swing.JButton booksreportlostbutton;
    private javax.swing.JButton bookssearchbutton;
    private javax.swing.JTextField bookssearchfield;
    private javax.swing.JTable bookstable;
    private javax.swing.JPanel bookstoppanel;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
