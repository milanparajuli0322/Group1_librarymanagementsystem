package controller;

import dao.BookDAO;
import dao.BorrowingDAO;
import dao.MemberDAO;
import model.Book;
import model.Borrowing;
import model.Member;
import view.BorrowingPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.print.DocFlavor;
import javax.print.PrintService;
import javax.print.ServiceUI;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import java.awt.print.PrinterJob;

public class BorrowingController
{
    private final BorrowingPanel view;
    private final BorrowingDAO borrowingDAO;
    private final BookDAO bookDAO;
    private final MemberDAO memberDAO;
    private final Runnable refreshBooksCallback;
    private final Timer filterTimer;

    private boolean clearingFilters;
    private String lastNoResultsQuery = "";

    public BorrowingController(BorrowingPanel view)
    {
        this(view, null);
    }

    public BorrowingController(
            BorrowingPanel view,
            Runnable refreshBooksCallback)
    {
        this.view = view;
        this.refreshBooksCallback = refreshBooksCallback;

        borrowingDAO = new BorrowingDAO();
        bookDAO = new BookDAO();
        memberDAO = new MemberDAO();

        filterTimer = new Timer(350, e -> loadBorrowings());
        filterTimer.setRepeats(false);

        wireListeners();
        styleTableForTranslucency();
        loadBorrowings();
    }

    public void refreshBorrowings()
    {
        filterTimer.stop();
        loadBorrowings();
    }

    private void styleTableForTranslucency()
    {
        JTable table = view.getBorrowingTable();

        table.setBackground(new Color(0, 0, 0, 0));
        table.setSelectionBackground(new Color(71, 85, 105));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(148, 163, 184, 100));
        table.setShowGrid(true);
        table.setFillsViewportHeight(true);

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
                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                if (isSelected)
                {
                    setOpaque(true);
                    setBackground(new Color(71, 85, 105));
                    setForeground(Color.WHITE);
                }
                else
                {
                    setOpaque(false);
                    setForeground(new Color(248, 250, 252));
                }

                return this;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);

        JTableHeader header = table.getTableHeader();

        if (header != null)
        {
            header.setOpaque(true);
            header.setBackground(new Color(30, 41, 59));
            header.setForeground(Color.WHITE);

            DefaultTableCellRenderer headerRenderer =
                    new DefaultTableCellRenderer();

            headerRenderer.setHorizontalAlignment(JLabel.CENTER);
            headerRenderer.setOpaque(true);
            headerRenderer.setBackground(new Color(30, 41, 59));
            headerRenderer.setForeground(Color.WHITE);

            header.setDefaultRenderer(headerRenderer);
        }

        if (table.getParent() instanceof JViewport)
        {
            JViewport viewport = (JViewport) table.getParent();
            viewport.setOpaque(false);
            viewport.setBackground(new Color(0, 0, 0, 0));

            if (viewport.getParent() instanceof JScrollPane)
            {
                JScrollPane scrollPane =
                        (JScrollPane) viewport.getParent();

                scrollPane.setOpaque(false);
                scrollPane.setBackground(new Color(0, 0, 0, 0));
                scrollPane.getViewport().setOpaque(false);
                scrollPane.getViewport().setBackground(
                        new Color(0, 0, 0, 0));
            }
        }
    }

    private void wireListeners()
    {
        view.addIssueListener(this::issueBook);
        view.addReturnListener(this::returnBook);
        view.addRenewListener(this::renewBorrowing);

        view.addRefreshListener(e ->
        {
            SoundManager.playClick();
            refreshBorrowings();
        });

        view.addClearListener(e ->
        {
            SoundManager.playClick();
            clearFilters();
        });

        view.addExportListener(e ->
        {
            SoundManager.playClick();
            exportCSV();
        });

        view.addPrintListener(e ->
        {
            SoundManager.playClick();
            printBorrowings(e);
        });

        view.addMemberFilterClickListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        view.addFromDateClickListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        view.addToDateClickListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        view.getStatusComboBox().addActionListener(e ->
        {
            if (!clearingFilters)
            {
                SoundManager.playClick();
                loadBorrowings();
            }
        });

        view.getBorrowingTable().addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    JTable table = view.getBorrowingTable();
                    int row = table.rowAtPoint(e.getPoint());

                    if (row >= 0)
                    {
                        table.setRowSelectionInterval(row, row);
                        showBorrowingDetails(row);
                    }
                }
            }
        });

        DocumentListener listener = new DocumentListener()
        {
            @Override
            public void insertUpdate(DocumentEvent e)
            {
                scheduleFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e)
            {
                scheduleFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e)
            {
                scheduleFilter();
            }
        };

        view.getMemberFilterField().getDocument()
                .addDocumentListener(listener);

        view.getFromDateField().getDocument()
                .addDocumentListener(listener);

        view.getToDateField().getDocument()
                .addDocumentListener(listener);
    }

    private void showBorrowingDetails(int selectedRow)
    {
        JTable table = view.getBorrowingTable();
        int modelRow = table.convertRowIndexToModel(selectedRow);

        int borrowingId = Integer.parseInt(
                table.getModel().getValueAt(modelRow, 0).toString());

        String memberInfo =
                table.getModel().getValueAt(modelRow, 1).toString();

        String bookTitle =
                table.getModel().getValueAt(modelRow, 2).toString();

        String borrowDate =
                table.getModel().getValueAt(modelRow, 3).toString();

        String dueDate =
                table.getModel().getValueAt(modelRow, 4).toString();

        String status =
                table.getModel().getValueAt(modelRow, 5).toString();

        LocalDate due = LocalDate.parse(dueDate);
        LocalDate today = LocalDate.now();

        long daysLate = due.isBefore(today)
                ? java.time.temporal.ChronoUnit.DAYS.between(due, today)
                : 0;

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addDetail(panel, "Borrowing ID:", String.valueOf(borrowingId));
        addDetail(panel, "Member:", memberInfo);
        addDetail(panel, "Book:", bookTitle);
        addDetail(panel, "Borrowed Date:", borrowDate);
        addDetail(panel, "Due Date:", dueDate);
        addDetail(panel, "Status:", status);

        addDetail(
                panel,
                "Days Late:",
                daysLate > 0 ? String.valueOf(daysLate) : "Not overdue");

        JOptionPane.showMessageDialog(
                view,
                panel,
                "Borrowing Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void addDetail(JPanel panel, String label, String value)
    {
        panel.add(new JLabel(label));
        panel.add(new JLabel(
                value == null || value.trim().isEmpty()
                        ? "Not assigned"
                        : value));
    }

    private void scheduleFilter()
    {
        if (!clearingFilters)
        {
            filterTimer.restart();
        }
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

        List<Member> availableMembers = new ArrayList<>(members);
        List<Book> availableBooks = new ArrayList<>();

        for (Book book : books)
        {
            if (book.getQuantity() > 0)
            {
                availableBooks.add(book);
            }
        }

        if (availableMembers.isEmpty())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "There are no registered members available.",
                    "No Members",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (availableBooks.isEmpty())
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "There are no books currently available.",
                    "No Available Books",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<MemberOption> memberCombo = new JComboBox<>();

        for (Member member : availableMembers)
        {
            memberCombo.addItem(new MemberOption(member));
        }

        JComboBox<BookOption> bookCombo = new JComboBox<>();

        for (Book book : availableBooks)
        {
            bookCombo.addItem(new BookOption(book));
        }

        memberCombo.addActionListener(e -> SoundManager.playClick());
        bookCombo.addActionListener(e -> SoundManager.playClick());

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
                JOptionPane.PLAIN_MESSAGE);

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
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a valid member and book.",
                    "Invalid Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Member member = selectedMember.member;
        Book book = selectedBook.book;

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Issue \"" + book.getTitle() + "\" to "
                + member.getName() + "?",
                "Confirm Issue",
                JOptionPane.YES_NO_OPTION);

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        BorrowingDAO.IssueResult issueResult =
                borrowingDAO.issueBookWithResult(
                        member.getId(),
                        book.getId());

        switch (issueResult)
        {
            case SUCCESS:
                SoundManager.playSuccess();

                JOptionPane.showMessageDialog(
                        view,
                        "Book issued successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                loadBorrowings();
                refreshBooks();
                break;

            case SUCCESS_LIMIT_REACHED:
                SoundManager.playSuccess();

                JOptionPane.showMessageDialog(
                        view,
                        "Book issued successfully.\n\n"
                        + "This member has now reached their borrowing limit.\n"
                        + "They must return a borrowed book before borrowing another.",
                        "Borrowing Limit Reached",
                        JOptionPane.WARNING_MESSAGE);

                loadBorrowings();
                refreshBooks();
                break;

            case MEMBER_ALREADY_HAS_BOOK:
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "This member has already borrowed this book.\n\n"
                        + "Please return it before borrowing the same book again.",
                        "Book Already Borrowed",
                        JOptionPane.WARNING_MESSAGE);
                break;

            case MEMBER_INACTIVE:
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "This member is inactive and cannot borrow books.\n"
                        + "Reactivate the member before issuing a book.",
                        "Member Inactive",
                        JOptionPane.WARNING_MESSAGE);
                break;

            case BORROW_LIMIT_REACHED:
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "This member has reached their borrowing limit.\n"
                        + "Return an existing borrowed book before issuing another.",
                        "Borrowing Limit Reached",
                        JOptionPane.WARNING_MESSAGE);
                break;

            case BOOK_UNAVAILABLE:
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "This book is no longer available.",
                        "Book Unavailable",
                        JOptionPane.WARNING_MESSAGE);
                break;

            case MEMBER_NOT_FOUND:
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The selected member could not be found.",
                        "Member Not Found",
                        JOptionPane.WARNING_MESSAGE);
                break;

            case MEMBERSHIP_NOT_FOUND:
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The member's membership type could not be found.",
                        "Membership Not Found",
                        JOptionPane.WARNING_MESSAGE);
                break;

            case BOOK_NOT_FOUND:
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The selected book could not be found.",
                        "Book Not Found",
                        JOptionPane.WARNING_MESSAGE);
                break;

            case INVALID_INPUT:
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Invalid member or book selection.",
                        "Invalid Selection",
                        JOptionPane.WARNING_MESSAGE);
                break;

            default:
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The book could not be issued.",
                        "Issue Failed",
                        JOptionPane.WARNING_MESSAGE);
                break;
        }
    }

    private void renewBorrowing(ActionEvent event)
    {
        JTable table = view.getBorrowingTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a borrowing record to renew.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        Object idValue = table.getModel().getValueAt(modelRow, 0);

        if (idValue == null || !idValue.toString().matches("\\d+"))
        {
            SoundManager.playError();
            return;
        }

        int borrowingId = Integer.parseInt(idValue.toString());

        BorrowingDAO.RenewalInfo info =
                borrowingDAO.getRenewalInfo(borrowingId);

        if (info == null)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "The borrowing record could not be found.",
                    "Record Not Found",
                    JOptionPane.WARNING_MESSAGE);
            loadBorrowings();
            return;
        }

        if (info.getRenewalCount() > 0)
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "This book has already been renewed.",
                    "Already Renewed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!"BORROWED".equalsIgnoreCase(info.getStatus()))
        {
            SoundManager.playWarning();

            JOptionPane.showMessageDialog(
                    view,
                    "Only active borrowings can be renewed.",
                    "Renewal Not Allowed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (info.getLoanDays() <= 0)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "The member's membership type has an invalid loan duration.",
                    "Invalid Loan Duration",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate newDueDate = info.getNewDueDate();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addDetail(panel, "Book:", info.getBookTitle());

        addDetail(
                panel,
                "Member:",
                info.getMemberName() + " (" + info.getMemberCode() + ")");

        addDetail(
                panel,
                "Current Due Date:",
                info.getCurrentDueDate().toString());

        addDetail(
                panel,
                "Additional Duration:",
                info.getLoanDays() + " days");

        addDetail(
                panel,
                "New Due Date:",
                newDueDate.toString());

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Confirm Borrowing Renewal",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        BorrowingDAO.RenewalResult result =
                borrowingDAO.renewBorrowing(borrowingId);

        switch (result)
        {
            case SUCCESS -> {
                SoundManager.playSuccess();

                JOptionPane.showMessageDialog(
                        view,
                        """
                        Borrowing renewed successfully.
                        New due date: """ + newDueDate,
                        "Renewal Successful",
                        JOptionPane.INFORMATION_MESSAGE);

                loadBorrowings();
            }

            case ALREADY_RENEWED -> {
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "This book has already been renewed.",
                        "Already Renewed",
                        JOptionPane.WARNING_MESSAGE);

                loadBorrowings();
            }

            case NOT_FOUND -> {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The borrowing record could not be found.",
                        "Record Not Found",
                        JOptionPane.WARNING_MESSAGE);

                loadBorrowings();
            }

            case NOT_ACTIVE -> {
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "Only active borrowings can be renewed.",
                        "Renewal Not Allowed",
                        JOptionPane.WARNING_MESSAGE);

                loadBorrowings();
            }

            case MEMBERSHIP_NOT_FOUND -> {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The member's membership type could not be found.",
                        "Membership Not Found",
                        JOptionPane.WARNING_MESSAGE);
            }

            case INVALID_LOAN_PERIOD -> {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The membership loan duration is invalid.",
                        "Invalid Loan Duration",
                        JOptionPane.WARNING_MESSAGE);
            }

            default -> {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "The borrowing could not be renewed.",
                        "Renewal Failed",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void returnBook(ActionEvent event)
    {
        JTable table = view.getBorrowingTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a borrowing record to return.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        Object idValue = table.getModel().getValueAt(modelRow, 0);
        Object statusValue = table.getModel().getValueAt(modelRow, 5);

        if (idValue == null || !idValue.toString().matches("\\d+"))
        {
            SoundManager.playError();
            return;
        }

        String status = statusValue == null
                ? ""
                : statusValue.toString().trim();

        if (!"BORROWED".equalsIgnoreCase(status)
                && !"RENEWED".equalsIgnoreCase(status))
        {
            SoundManager.playWarning();

            String message;

            if ("LOST".equalsIgnoreCase(status))
            {
                message = "This book has already been reported as lost. "
                        + "It cannot be returned through the normal return process.";
            }
            else if ("DAMAGED".equalsIgnoreCase(status))
            {
                message = "This book has already been reported as damaged. "
                        + "It cannot be returned through the normal return process.";
            }
            else
            {
                message = "This borrowing record is not currently active.";
            }

            JOptionPane.showMessageDialog(
                    view,
                    message,
                    "Return Not Allowed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int borrowingId = Integer.parseInt(idValue.toString());

        String memberName =
                table.getModel().getValueAt(modelRow, 1).toString();

        String bookTitle =
                table.getModel().getValueAt(modelRow, 2).toString();

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Confirm return of \"" + bookTitle
                + "\" borrowed by " + memberName + "?",
                "Confirm Return",
                JOptionPane.YES_NO_OPTION);

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        boolean success = borrowingDAO.returnBook(borrowingId);

        if (success)
        {
            SoundManager.playSuccess();

            JOptionPane.showMessageDialog(
                    view,
                    "Book returned successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadBorrowings();
            refreshBooks();
        }
        else
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "The book could not be returned. "
                    + "It may already have been returned or reported as lost or damaged.",
                    "Return Failed",
                    JOptionPane.WARNING_MESSAGE);

            loadBorrowings();
        }
    }

    private void loadBorrowings()
    {
        try
        {
            String fromText =
                    view.getFromDateField().getText().trim();

            String toText =
                    view.getToDateField().getText().trim();

            LocalDate fromDate = parseLiveDate(fromText);
            LocalDate toDate = parseLiveDate(toText);

            if ((isCompleteDate(fromText) && fromDate == null)
                    || (isCompleteDate(toText) && toDate == null))
            {
                clearTable();
                return;
            }

            if (fromDate != null && toDate != null
                    && fromDate.isAfter(toDate))
            {
                clearTable();
                return;
            }

            String keyword =
                    view.getMemberFilterField().getText().trim();

            String selectedStatus =
                    view.getStatusComboBox().getSelectedItem() == null
                    ? "All"
                    : view.getStatusComboBox()
                            .getSelectedItem().toString().trim();

            if (selectedStatus.isEmpty())
            {
                selectedStatus = "All";
            }

            List<Borrowing> borrowings =
                    borrowingDAO.getBorrowingsByStatus(
                            keyword,
                            fromDate,
                            toDate,
                            selectedStatus);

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

            boolean filterActive =
                    !keyword.isEmpty()
                    || !fromText.isEmpty()
                    || !toText.isEmpty()
                    || !"All".equalsIgnoreCase(selectedStatus);

            if (filterActive && borrowings.isEmpty())
            {
                String queryKey = keyword + "|"
                        + fromText + "|"
                        + toText + "|"
                        + selectedStatus;

                if (!queryKey.equals(lastNoResultsQuery))
                {
                    lastNoResultsQuery = queryKey;

                    JOptionPane.showMessageDialog(
                            view,
                            "No results found.",
                            "No Results",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            }
            else
            {
                lastNoResultsQuery = "";
            }
        }
        catch (RuntimeException e)
        {
            clearTable();
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to load borrowing records.",
                    "Loading Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearTable()
    {
        DefaultTableModel model =
                (DefaultTableModel) view.getBorrowingTable().getModel();

        model.setRowCount(0);
    }

    private boolean isCompleteDate(String value)
    {
        return value.matches("\\d{4}-\\d{2}-\\d{2}");
    }

    private LocalDate parseLiveDate(String value)
    {
        if (!isCompleteDate(value))
        {
            return null;
        }

        try
        {
            return LocalDate.parse(value);
        }
        catch (DateTimeParseException e)
        {
            return null;
        }
    }

    private void clearFilters()
    {
        clearingFilters = true;
        filterTimer.stop();

        view.getMemberFilterField().setText("");
        view.getFromDateField().setText("");
        view.getToDateField().setText("");
        view.getStatusComboBox().setSelectedIndex(0);

        clearingFilters = false;
        lastNoResultsQuery = "";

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
            for (int column = 0;
                    column < table.getColumnCount();
                    column++)
            {
                if (column > 0)
                {
                    writer.append(",");
                }

                writer.append(csvValue(table.getColumnName(column)));
            }

            writer.append("\n");

            for (int row = 0; row < table.getRowCount(); row++)
            {
                for (int column = 0;
                        column < table.getColumnCount();
                        column++)
                {
                    if (column > 0)
                    {
                        writer.append(",");
                    }

                    Object value = table.getValueAt(row, column);

                    writer.append(csvValue(
                            value == null ? "" : value.toString()));
                }

                writer.append("\n");
            }

            SoundManager.playSuccess();

            JOptionPane.showMessageDialog(
                    view,
                    "Borrowing records exported successfully.",
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        catch (IOException e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Failed to export borrowing records: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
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
            PrinterJob job = PrinterJob.getPrinterJob();
            PrintService[] services = PrinterJob.lookupPrintServices();

            if (services.length == 0)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "No printers are available.",
                        "Print Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            PrintRequestAttributeSet attributes =
                    new HashPrintRequestAttributeSet();

            GraphicsConfiguration configuration =
                    GraphicsEnvironment.getLocalGraphicsEnvironment()
                            .getDefaultScreenDevice()
                            .getDefaultConfiguration();

            Rectangle bounds = configuration.getBounds();

            int x = bounds.x + Math.max(0, (bounds.width - 600) / 2);
            int y = bounds.y + Math.max(0, (bounds.height - 450) / 2);

            PrintService selectedService = ServiceUI.printDialog(
                    configuration,
                    x,
                    y,
                    services,
                    job.getPrintService() == null
                            ? services[0]
                            : job.getPrintService(),
                    DocFlavor.SERVICE_FORMATTED.PRINTABLE,
                    attributes);

            if (selectedService == null)
            {
                return;
            }

            job.setPrintService(selectedService);

            job.setPrintable(
                    view.getBorrowingTable().getPrintable(
                            JTable.PrintMode.FIT_WIDTH,
                            null,
                            null));

            job.print(attributes);

            SoundManager.playSuccess();

            JOptionPane.showMessageDialog(
                    view,
                    "Borrowing records printed successfully.",
                    "Print",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        catch (Exception e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to print borrowing records: " + e.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE);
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
            String status = member.getStatus();

            if (!"ACTIVE".equalsIgnoreCase(status))
            {
                return member.getMemberId()
                        + " - " + member.getName()
                        + " (INACTIVE - Borrowing blocked)";
            }

            return member.getMemberId()
                    + " - " + member.getName()
                    + " (ACTIVE)";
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
