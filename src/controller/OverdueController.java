package controller;

import dao.BorrowingDAO;
import dao.FineDAO;
import model.Borrowing;
import view.OverduePanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.JViewport;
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

public class OverdueController
{
    private final OverduePanel view;
    private final BorrowingDAO borrowingDAO;
    private final FineDAO fineDAO;
    private final Timer filterTimer;

    private boolean clearingFilters;
    private boolean reminderShown;
    private String lastNoResultsQuery = "";

    public OverdueController(OverduePanel view)
    {
        this.view = view;
        borrowingDAO = new BorrowingDAO();
        fineDAO = new FineDAO();

        filterTimer = new Timer(350, e -> loadOverdueBorrowings());
        filterTimer.setRepeats(false);

        styleTableForTranslucency();
        registerListeners();
        loadOverdueBorrowings();
    }

    private void styleTableForTranslucency()
    {
        JTable table = view.getOverdueTable();

        table.setBackground(new Color(0, 0, 0, 0));
        table.setSelectionBackground(new Color(71, 85, 105));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(148, 163, 184, 100));
        table.setFillsViewportHeight(true);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer()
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

                setOpaque(isSelected);

                if (isSelected)
                {
                    setBackground(new Color(71, 85, 105));
                    setForeground(Color.WHITE);
                }
                else
                {
                    setBackground(new Color(0, 0, 0, 0));
                    setForeground(Color.WHITE);
                }

                return this;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setOpaque(true);
        header.setBackground(new Color(30, 41, 59));
        header.setForeground(Color.WHITE);

        header.setDefaultRenderer(new DefaultTableCellRenderer()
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

                setOpaque(true);
                setBackground(new Color(30, 41, 59));
                setForeground(Color.WHITE);
                setHorizontalAlignment(CENTER);

                return this;
            }
        });

        if (table.getParent() instanceof JViewport)
        {
            JViewport viewport = (JViewport) table.getParent();
            viewport.setOpaque(false);

            if (viewport.getParent() instanceof JScrollPane)
            {
                JScrollPane scrollPane =
                        (JScrollPane) viewport.getParent();

                scrollPane.setOpaque(false);
                scrollPane.getViewport().setOpaque(false);
            }
        }
    }

    private void registerListeners()
    {
        view.addRefreshListener(e ->
        {
            SoundManager.playClick();
            loadOverdueBorrowings();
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
            printOverdueRecords(e);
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

        view.getOverdueTable().addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    JTable table = view.getOverdueTable();
                    int row = table.rowAtPoint(e.getPoint());

                    if (row >= 0)
                    {
                        table.setRowSelectionInterval(row, row);
                        showOverdueDetails(row);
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

    private void showOverdueDetails(int selectedRow)
    {
        JTable table = view.getOverdueTable();
        int modelRow = table.convertRowIndexToModel(selectedRow);

        String id = table.getModel().getValueAt(modelRow, 0).toString();
        String memberInfo =
                table.getModel().getValueAt(modelRow, 1).toString();
        String bookTitle =
                table.getModel().getValueAt(modelRow, 2).toString();
        String borrowDate =
                table.getModel().getValueAt(modelRow, 3).toString();
        String dueDate =
                table.getModel().getValueAt(modelRow, 4).toString();
        String daysLate =
                table.getModel().getValueAt(modelRow, 5).toString();
        String fine =
                table.getModel().getValueAt(modelRow, 6).toString();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addDetail(panel, "Borrowing ID:", id);
        addDetail(panel, "Member:", memberInfo);
        addDetail(panel, "Book:", bookTitle);
        addDetail(panel, "Borrowed Date:", borrowDate);
        addDetail(panel, "Due Date:", dueDate);
        addDetail(panel, "Days Late:", daysLate);
        addDetail(panel, "Calculated Fine:", fine);
        addDetail(panel, "Status:", "OVERDUE");

        JOptionPane.showMessageDialog(
                view,
                panel,
                "Overdue Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addDetail(JPanel panel, String label, String value)
    {
        panel.add(new JLabel(label));
        panel.add(new JLabel(
                value == null || value.trim().isEmpty()
                ? "Not assigned" : value));
    }

    private void scheduleFilter()
    {
        if (!clearingFilters)
        {
            filterTimer.restart();
        }
    }

    private void loadOverdueBorrowings()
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

            fineDAO.synchronizeOverdueFines();

            String keyword =
                    view.getMemberFilterField().getText().trim();

            List<Borrowing> borrowings =
                    borrowingDAO.getOverdueBorrowings(
                            keyword,
                            fromDate,
                            toDate
                    );

            Map<Integer, BigDecimal> fineAmounts =
                    fineDAO.getOverdueFineAmounts();

            DefaultTableModel model =
                    (DefaultTableModel) view.getOverdueTable().getModel();

            model.setRowCount(0);

            LocalDate today = LocalDate.now();

            for (Borrowing borrowing : borrowings)
            {
                long daysLate = ChronoUnit.DAYS.between(
                        borrowing.getDueDate(),
                        today
                );

                BigDecimal fineAmount = fineAmounts.getOrDefault(
                        borrowing.getId(),
                        BigDecimal.ZERO
                );

                model.addRow(new Object[]{
                    borrowing.getId(),
                    borrowing.getMemberName()
                    + " (" + borrowing.getMemberCode() + ")",
                    borrowing.getBookTitle(),
                    borrowing.getBorrowDate(),
                    borrowing.getDueDate(),
                    daysLate,
                    "NPR " + fineAmount.toPlainString()
                });
            }

            if (!reminderShown && fromText.isEmpty()
                    && toText.isEmpty() && keyword.isEmpty())
            {
                reminderShown = true;
                showOverdueReminder(borrowings, fineAmounts);
            }

            boolean filterActive =
                    !keyword.isEmpty()
                    || !fromText.isEmpty()
                    || !toText.isEmpty();

            if (filterActive && borrowings.isEmpty())
            {
                String queryKey =
                        keyword + "|" + fromText + "|" + toText;

                if (!queryKey.equals(lastNoResultsQuery))
                {
                    lastNoResultsQuery = queryKey;

                    JOptionPane.showMessageDialog(
                            view,
                            "No results found.",
                            "No Results",
                            JOptionPane.INFORMATION_MESSAGE
                    );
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
                    "Unable to load overdue records.\n" + e.getMessage(),
                    "Loading Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showOverdueReminder(
            List<Borrowing> borrowings,
            Map<Integer, BigDecimal> fineAmounts)
    {
        if (borrowings.isEmpty())
        {
            return;
        }

        Set<String> members = new HashSet<>();
        BigDecimal totalFine = BigDecimal.ZERO;

        for (Borrowing borrowing : borrowings)
        {
            members.add(
                    borrowing.getMemberName()
                    + " (" + borrowing.getMemberCode() + ")"
            );

            totalFine = totalFine.add(
                    fineAmounts.getOrDefault(
                            borrowing.getId(),
                            BigDecimal.ZERO
                    )
            );
        }

        StringBuilder message = new StringBuilder();

        message.append("Overdue borrowing reminder\n\n");
        message.append("Overdue books: ")
                .append(borrowings.size()).append("\n");
        message.append("Members affected: ")
                .append(members.size()).append("\n");
        message.append("Total calculated fines: NPR ")
                .append(totalFine.toPlainString());

        SoundManager.playReminder();

        JOptionPane.showMessageDialog(
                view,
                message.toString(),
                "Overdue Member Reminder",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void clearTable()
    {
        DefaultTableModel model =
                (DefaultTableModel) view.getOverdueTable().getModel();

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

        clearingFilters = false;
        lastNoResultsQuery = "";

        loadOverdueBorrowings();
    }

    private void exportCSV()
    {
        JTable table = view.getOverdueTable();

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Overdue Records");
        chooser.setSelectedFile(new File("overdue_records.csv"));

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

                writer.append(csvValue(
                        table.getColumnName(column)));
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
                    "Overdue records exported successfully.",
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (IOException e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Failed to export overdue records: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String csvValue(String value)
    {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void printOverdueRecords(ActionEvent event)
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
                        JOptionPane.ERROR_MESSAGE
                );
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
                    attributes
            );

            if (selectedService == null)
            {
                return;
            }

            job.setPrintService(selectedService);

            job.setPrintable(
                    view.getOverdueTable().getPrintable(
                            JTable.PrintMode.FIT_WIDTH,
                            null,
                            null
                    )
            );

            job.print(attributes);

            SoundManager.playSuccess();

            JOptionPane.showMessageDialog(
                    view,
                    "Overdue records printed successfully.",
                    "Print",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (Exception e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to print overdue records: " + e.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
