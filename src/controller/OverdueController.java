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
import javax.swing.table.DefaultTableModel;

public class OverdueController
{
    private final OverduePanel view;
    private final BorrowingDAO borrowingDAO;

    public OverdueController(OverduePanel view)
    {
        this.view = view;
        borrowingDAO = new BorrowingDAO();

        initializeListeners();
        loadOverdueBorrowings();
    }

    private void initializeListeners()
    {
        view.addRefreshListener(e -> loadOverdueBorrowings());
        view.addClearListener(e -> clearFilters());
        view.addExportListener(e -> exportCSV());
        view.addPrintListener(this::printOverdueRecords);
    }

    private void loadOverdueBorrowings()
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
                    daysLate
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
