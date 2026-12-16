package controller;

import dao.BookDAO;
import dao.BorrowingDAO;
import dao.MemberDAO;
import model.Book;
import model.Borrowing;
import model.Member;
import view.BorrowingPanel;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class BorrowingController
{
    private final BorrowingPanel view;
    private final BorrowingDAO borrowingDAO;
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final Runnable refreshBooksCallback;

    public BorrowingController(BorrowingPanel view)
    {
        this(view, null);
    }

    public BorrowingController(BorrowingPanel view, Runnable refreshBooksCallback)
    {
        this.view = view;
        this.refreshBooksCallback = refreshBooksCallback;
        borrowingDAO = new BorrowingDAO();
        bookDAO = new BookDAO();
        memberDAO = new MemberDAO();

        initializeListeners();
        loadBorrowings();
    }

    private void initializeListeners()
    {
        view.addIssueListener(this::issueBook);
        view.addReturnListener(this::returnBook);
        view.addRefreshListener(e -> loadBorrowings());
        view.addClearListener(e -> clearFilters());
        view.addExportListener(e -> exportCSV());
        view.addPrintListener(e -> printBorrowings(e));
    }

    private void refreshBooks()
    {
        if (refreshBooksCallback != null)
        {
            refreshBooksCallback.run();
        }
    }

    private void issueBook(ActionEvent event)
    {
        List<Member> members = memberDAO.getAllMembers();
        List<Book> books = bookDAO.getAllBooks();

        List<Member> activeMembers = new ArrayList<>();

        for (Member member : members)
        {
            if ("ACTIVE".equalsIgnoreCase(member.getStatus()))
            {
                activeMembers.add(member);
            }
        }

        List<Book> availableBooks = new ArrayList<>();

        for (Book book : books)
        {
            if (book.getQuantity() > 0)
            {
                availableBooks.add(book);
            }
        }

        if (activeMembers.isEmpty())
        {
            JOptionPane.showMessageDialog(
                    view,
                    "There are no active members available.",
                    "No Members",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (availableBooks.isEmpty())
        {
            JOptionPane.showMessageDialog(
                    view,
                    "There are no books currently available.",
                    "No Available Books",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JComboBox<MemberOption> memberCombo = new JComboBox<>();

        for (Member member : activeMembers)
        {
            memberCombo.addItem(new MemberOption(member));
        }

        JComboBox<BookOption> bookCombo = new JComboBox<>();

        for (Book book : availableBooks)
        {
            bookCombo.addItem(new BookOption(book));
        }

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));

        panel.add(new JLabel("Select Member:"));
        panel.add(memberCombo);
        panel.add(new JLabel("Select Book:"));
        panel.add(bookCombo);

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Issue Book",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        MemberOption selectedMember =
                (MemberOption) memberCombo.getSelectedItem();

        BookOption selectedBook =
                (BookOption) bookCombo.getSelectedItem();

        if (selectedMember == null || selectedBook == null)
        {
            return;
        }

        Member member = selectedMember.member;
        Book book = selectedBook.book;

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Issue \"" + book.getTitle() + "\" to "
                + member.getName() + "?",
                "Confirm Issue",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        BorrowingDAO.IssueResult issueResult =
                borrowingDAO.issueBookWithResult(
                        member.getId(),
                        book.getId()
                );

        switch (issueResult)
        {
            case SUCCESS:
                JOptionPane.showMessageDialog(
                        view,
                        "Book issued successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadBorrowings();
                refreshBooks();
                break;

            case SUCCESS_LIMIT_REACHED:
                JOptionPane.showMessageDialog(
                        view,
                        "Book issued successfully.\n\n"
                        + "This member has now reached their borrowing limit.\n"
                        + "They must return a borrowed book before borrowing another.",
                        "Borrowing Limit Reached",
                        JOptionPane.WARNING_MESSAGE
                );

                loadBorrowings();
                refreshBooks();
                break;

            case MEMBER_ALREADY_HAS_BOOK:
                JOptionPane.showMessageDialog(
                        view,
                        "This member has already borrowed this book.\n\n"
                        + "Please return it before borrowing the same book again.",
                        "Book Already Borrowed",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            case MEMBER_INACTIVE:
                JOptionPane.showMessageDialog(
                        view,
                        "This member is inactive and cannot borrow books.\n"
                        + "Reactivate the member before issuing a book.",
                        "Member Inactive",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            case BORROW_LIMIT_REACHED:
                JOptionPane.showMessageDialog(
                        view,
                        "This member has reached their borrowing limit.\n"
                        + "Return an existing borrowed book before issuing another.",
                        "Borrowing Limit Reached",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            case BOOK_UNAVAILABLE:
                JOptionPane.showMessageDialog(
                        view,
                        "This book is no longer available.",
                        "Book Unavailable",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            case MEMBER_NOT_FOUND:
                JOptionPane.showMessageDialog(
                        view,
                        "The selected member could not be found.",
                        "Member Not Found",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            case MEMBERSHIP_NOT_FOUND:
                JOptionPane.showMessageDialog(
                        view,
                        "The member's membership type could not be found.",
                        "Membership Not Found",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            case BOOK_NOT_FOUND:
                JOptionPane.showMessageDialog(
                        view,
                        "The selected book could not be found.",
                        "Book Not Found",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            case INVALID_INPUT:
                JOptionPane.showMessageDialog(
                        view,
                        "Invalid member or book selection.",
                        "Invalid Selection",
                        JOptionPane.WARNING_MESSAGE
                );
                break;

            default:
                JOptionPane.showMessageDialog(
                        view,
                        "The book could not be issued.",
                        "Issue Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                break;
        }
    }

    private void returnBook(ActionEvent event)
    {
        JTable table = view.getBorrowingTable();

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Please select a borrowing record to return.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        int borrowingId = Integer.parseInt(
                table.getModel().getValueAt(modelRow, 0).toString()
        );

        String memberName =
                table.getModel().getValueAt(modelRow, 1).toString();

        String bookTitle =
                table.getModel().getValueAt(modelRow, 2).toString();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Confirm return of \"" + bookTitle
                + "\" borrowed by " + memberName + "?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        boolean success = borrowingDAO.returnBook(borrowingId);

        if (success)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Book returned successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadBorrowings();
            refreshBooks();
        }
        else
        {
            JOptionPane.showMessageDialog(
                    view,
                    "The book could not be returned. "
                    + "The record may already have been returned.",
                    "Return Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void loadBorrowings()
    {
        try
        {
            LocalDate fromDate = parseDate(
                    view.getFromDateField().getText()
            );

            LocalDate toDate = parseDate(
                    view.getToDateField().getText()
            );

            if (fromDate != null && toDate != null
                    && fromDate.isAfter(toDate))
            {
                JOptionPane.showMessageDialog(
                        view,
                        "The From date cannot be after the To date.",
                        "Invalid Date Range",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String keyword =
                    view.getMemberFilterField().getText().trim();

            List<Borrowing> borrowings =
                    borrowingDAO.getActiveBorrowings(
                            keyword,
                            fromDate,
                            toDate
                    );

            DefaultTableModel model =
                    (DefaultTableModel) view.getBorrowingTable().getModel();

            model.setRowCount(0);

            for (Borrowing borrowing : borrowings)
            {
                model.addRow(new Object[]{
                    borrowing.getId(),
                    borrowing.getMemberName()
                    + " (" + borrowing.getMemberCode() + ")",
                    borrowing.getBookTitle(),
                    borrowing.getBorrowDate(),
                    borrowing.getDueDate(),
                    borrowing.getStatus()
                });
            }
        }
        catch (DateTimeParseException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Please enter dates using yyyy-MM-dd format.",
                    "Invalid Date",
                    JOptionPane.WARNING_MESSAGE
            );
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private LocalDate parseDate(String value)
    {
        if (value == null || value.trim().isEmpty())
        {
            return null;
        }

        return LocalDate.parse(value.trim());
    }

    private void clearFilters()
    {
        view.getMemberFilterField().setText("");
        view.getFromDateField().setText("");
        view.getToDateField().setText("");
        view.getStatusComboBox().setSelectedIndex(0);

        loadBorrowings();
    }

    private void exportCSV()
    {
        JTable table = view.getBorrowingTable();

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Borrowing Records");
        chooser.setSelectedFile(new File("borrowing_records.csv"));

        if (chooser.showSaveDialog(view) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv"))
        {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (FileWriter writer = new FileWriter(file))
        {
            for (int column = 0; column < table.getColumnCount(); column++)
            {
                if (column > 0)
                {
                    writer.append(",");
                }

                writer.append(csvValue(
                        table.getColumnName(column)
                ));
            }

            writer.append("\n");

            for (int row = 0; row < table.getRowCount(); row++)
            {
                for (int column = 0;
                        column < table.getColumnCount(); column++)
                {
                    if (column > 0)
                    {
                        writer.append(",");
                    }

                    Object value = table.getValueAt(row, column);

                    writer.append(csvValue(
                            value == null ? "" : value.toString()
                    ));
                }

                writer.append("\n");
            }

            JOptionPane.showMessageDialog(
                    view,
                    "Borrowing records exported successfully.",
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Failed to export borrowing records: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String csvValue(String value)
    {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void printBorrowings(ActionEvent event)
    {
        try
        {
            boolean printed = view.getBorrowingTable().print();

            if (printed)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Borrowing records printed successfully.",
                        "Print",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
        catch (Exception e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to print borrowing records: " + e.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static class MemberOption
    {
        private final Member member;

        private MemberOption(Member member)
        {
            this.member = member;
        }

        @Override
        public String toString()
        {
            return member.getMemberId() + " - " + member.getName();
        }
    }

    private static class BookOption
    {
        private final Book book;

        private BookOption(Book book)
        {
            this.book = book;
        }

        @Override
        public String toString()
        {
            return book.getTitle()
                    + " | ISBN: " + book.getIsbn()
                    + " | Available: " + book.getQuantity();
        }
    }
}
