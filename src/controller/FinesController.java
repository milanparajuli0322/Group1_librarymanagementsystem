package controller;

import dao.FineDAO;
import model.Fine;
import model.FinePayment;
import view.FinesPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class FinesController
{
    private final FinesPanel view;
    private final FineDAO fineDAO;

    public FinesController(FinesPanel view)
    {
        this.view = view;
        fineDAO = new FineDAO();

        configureTable();
        initializeListeners();
        loadFines();
    }

    private void initializeListeners()
    {
        view.addRefreshListener(e -> loadFines());
        view.addRecordPaymentListener(e -> recordPayment());
        view.addViewHistoryListener(e -> viewPaymentHistory());
    }

    private void configureTable()
    {
        JTable table = view.getFinesTable();

        table.setOpaque(false);
        table.setBackground(new Color(0, 0, 0, 0));
        table.setForeground(Color.WHITE);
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
                    boolean selected,
                    boolean focused,
                    int row,
                    int column)
            {
                super.getTableCellRendererComponent(
                        table,
                        value,
                        selected,
                        focused,
                        row,
                        column
                );

                setOpaque(selected);

                if (selected)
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
                    boolean selected,
                    boolean focused,
                    int row,
                    int column)
            {
                super.getTableCellRendererComponent(
                        table,
                        value,
                        selected,
                        focused,
                        row,
                        column
                );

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
        }
    }

    private void loadFines()
    {
        try
        {
            List<Fine> fines = fineDAO.getAllFines();

            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Member",
                        "Reason",
                        "Total",
                        "Paid",
                        "Outstanding",
                        "Status",
                        "Created"
                    },
                    0
            )
            {
                @Override
                public boolean isCellEditable(int row, int column)
                {
                    return false;
                }
            };

            for (Fine fine : fines)
            {
                model.addRow(new Object[]{
                    fine.getId(),
                    fine.getMemberName() + " (" + fine.getMemberCode() + ")",
                    fine.getReason(),
                    "NPR " + fine.getTotalAmount().toPlainString(),
                    "NPR " + fine.getPaidAmount().toPlainString(),
                    "NPR " + fine.getOutstandingAmount().toPlainString(),
                    fine.getStatus(),
                    fine.getCreatedAt().toLocalDate()
                });
            }

            view.getFinesTable().setModel(model);
            configureTable();
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to load fine records.\n" + e.getMessage(),
                    "Fine Loading Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private int getSelectedFineId()
    {
        JTable table = view.getFinesTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Please select a fine record first.",
                    "No Fine Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return -1;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        return Integer.parseInt(
                table.getModel().getValueAt(modelRow, 0).toString()
        );
    }

    private void recordPayment()
    {
        int fineId = getSelectedFineId();

        if (fineId == -1)
        {
            return;
        }

        try
        {
            Fine fine = fineDAO.getFineById(fineId);

            if (fine == null)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Fine record could not be found.",
                        "Fine Not Found",
                        JOptionPane.WARNING_MESSAGE
                );
                loadFines();
                return;
            }

            if (fine.getOutstandingAmount().compareTo(BigDecimal.ZERO) <= 0)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "This fine has already been paid in full.",
                        "Already Paid",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JTextField amountField = new JTextField();
            JComboBox<String> methodBox = new JComboBox<>(
                    new String[]{
                        "Cash",
                        "Bank Transfer",
                        "Card",
                        "Online Payment"
                    }
            );

            JTextField referenceField = new JTextField();
            JTextField notesField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

            panel.add(new JLabel("Fine ID: " + fine.getId()));
            panel.add(new JLabel("Member: " + fine.getMemberName()));
            panel.add(new JLabel(
                    "Outstanding: NPR "
                    + fine.getOutstandingAmount().toPlainString()
            ));

            panel.add(new JLabel("Payment Amount (NPR):"));
            panel.add(amountField);

            panel.add(new JLabel("Payment Method:"));
            panel.add(methodBox);

            panel.add(new JLabel("Reference (optional):"));
            panel.add(referenceField);

            panel.add(new JLabel("Notes (optional):"));
            panel.add(notesField);

            int result = JOptionPane.showConfirmDialog(
                    view,
                    panel,
                    "Record Fine Payment",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION)
            {
                return;
            }

            BigDecimal amount;

            try
            {
                amount = new BigDecimal(amountField.getText().trim());
            }
            catch (NumberFormatException e)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Enter a valid payment amount.",
                        "Invalid Amount",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (amount.compareTo(BigDecimal.ZERO) <= 0
                    || amount.scale() > 2)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Payment must be positive and have no more "
                        + "than two decimal places.",
                        "Invalid Amount",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (amount.compareTo(fine.getOutstandingAmount()) > 0)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Payment cannot exceed the outstanding amount.",
                        "Invalid Payment",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    view,
                    "Record payment of NPR " + amount.toPlainString()
                    + " for fine ID " + fineId + "?",
                    "Confirm Payment",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION)
            {
                return;
            }

            boolean success = fineDAO.recordPayment(
                    fineId,
                    amount,
                    methodBox.getSelectedItem().toString(),
                    referenceField.getText(),
                    notesField.getText()
            );

            if (success)
            {
                loadFines();

                JOptionPane.showMessageDialog(
                        view,
                        "Payment recorded successfully.",
                        "Payment Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to record payment.\n" + e.getMessage(),
                    "Payment Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void viewPaymentHistory()
    {
        int fineId = getSelectedFineId();

        if (fineId == -1)
        {
            return;
        }

        try
        {
            Fine fine = fineDAO.getFineById(fineId);

            if (fine == null)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Fine record could not be found.",
                        "Fine Not Found",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            List<FinePayment> payments =
                    fineDAO.getPaymentsByFineId(fineId);

            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{
                        "Payment ID",
                        "Amount",
                        "Method",
                        "Reference",
                        "Recorded By",
                        "Payment Date",
                        "Notes"
                    },
                    0
            )
            {
                @Override
                public boolean isCellEditable(int row, int column)
                {
                    return false;
                }
            };

            for (FinePayment payment : payments)
            {
                model.addRow(new Object[]{
                    payment.getId(),
                    "NPR " + payment.getAmount().toPlainString(),
                    payment.getPaymentMethod(),
                    payment.getReference() == null
                            ? ""
                            : payment.getReference(),
                    payment.getRecordedByUsername(),
                    payment.getPaymentDate(),
                    payment.getNotes() == null
                            ? ""
                            : payment.getNotes()
                });
            }

            JTable historyTable = new JTable(model);
            historyTable.setAutoCreateRowSorter(true);

            JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

            panel.add(new JLabel("Fine ID: " + fine.getId()));
            panel.add(new JLabel("Member: " + fine.getMemberName()));
            panel.add(new JLabel("Reason: " + fine.getReason()));
            panel.add(new JLabel(
                    "Total: NPR " + fine.getTotalAmount().toPlainString()
            ));
            panel.add(new JLabel(
                    "Paid: NPR " + fine.getPaidAmount().toPlainString()
            ));
            panel.add(new JLabel(
                    "Outstanding: NPR "
                    + fine.getOutstandingAmount().toPlainString()
            ));
            panel.add(new JLabel("Status: " + fine.getStatus()));
            panel.add(new JLabel("Payment Transactions"));

            JScrollPane scrollPane = new JScrollPane(historyTable);
            scrollPane.setPreferredSize(new java.awt.Dimension(750, 250));

            panel.add(scrollPane);

            JOptionPane.showMessageDialog(
                    view,
                    panel,
                    "Fine Payment History",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch (RuntimeException e)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to retrieve payment history.\n" + e.getMessage(),
                    "History Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}