package controller;

import dao.BorrowingDAO;
import model.Borrowing;
import view.OverduePanel;

import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class OverdueController
{
    private final OverduePanel view;
    private final BorrowingDAO borrowingDAO;
    private final Timer filterTimer;
    private boolean clearingFilters;

    public OverdueController(OverduePanel view)
    {
        this.view = view;
        borrowingDAO = new BorrowingDAO();

        filterTimer = new Timer(350, e -> loadOverdueBorrowings());
        filterTimer.setRepeats(false);

        initializeListeners();
        loadOverdueBorrowings();
    }

    private void initializeListeners()
    {
        view.addRefreshListener(e -> loadOverdueBorrowings());
        view.addClearListener(e -> clearFilters());
        view.addExportListener(e -> exportCSV());
        view.addPrintListener(this::printOverdueRecords);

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

        view.getMemberFilterField().getDocument().addDocumentListener(listener);
        view.getFromDateField().getDocument().addDocumentListener(listener);
        view.getToDateField().getDocument().addDocumentListener(listener);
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
            String fromText = view.getFromDateField().getText().trim();
            String toText = view.getToDateField().getText().trim();

            LocalDate fromDate = parseLiveDate(fromText);
            LocalDate toDate = parseLiveDate(toText);

            if (isCompleteDate(fromText) && fromDate == null
                    || isCompleteDate(toText) && toDate == null)
            {
                view.setNoResultsVisible(false);
                return;
            }

            if (fromDate != null && toDate != null
                    && fromDate.isAfter(toDate))
            {
                view.setNoResultsVisible(false);
                return;
            }

            String keyword = view.getMemberFilterField().getText().trim();

            List<Borrowing> borrowings =
                    borrowingDAO.getOverdueBorrowings(
                            keyword,
                            fromDate,
                            toDate
                    );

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

                model.addRow(new Object[]{
                    borrowing.getId(),
                    borrowing.getMemberName()
                    + " (" + borrowing.getMemberCode() + ")",
                    borrowing.getBookTitle(),
                    borrowing.getBorrowDate(),
                    borrowing.getDueDate(),
                    daysLate,
                    ""
                });
            }

            boolean filterActive = !keyword.isEmpty()
                    || !fromText.isEmpty()
                    || !toText.isEmpty();

            view.setNoResultsVisible(
                    filterActive && borrowings.isEmpty()
            );
        }
        catch (RuntimeException e)
        {
            view.setNoResultsVisible(false);
        }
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
            for (int column = 0; column < table.getColumnCount(); column++)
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
                for (int column = 0; column < table.getColumnCount(); column++)
                {
                    if (column > 0)
                    {
                        writer.append(",");
                    }

                    Object value = table.getValueAt(row, column);
                    writer.append(csvValue(value == null ? "" : value.toString()));
                }

                writer.append("\n");
            }

            JOptionPane.showMessageDialog(
                    view,
                    "Overdue records exported successfully.",
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (IOException e)
        {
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
            boolean printed = view.getOverdueTable().print();

            if (printed)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Overdue records printed successfully.",
                        "Print",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
        catch (Exception e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to print overdue records: " + e.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
