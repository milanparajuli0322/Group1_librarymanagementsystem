package controller;

import dao.FineDAO;
import model.Fine;
import model.FinePayment;
import view.FinesPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.Toolkit;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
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
        registerListeners();
        loadFines();
    }

    private void registerListeners()
    {
        view.addRefreshListener(e ->
        {
            SoundManager.playClick();
            refreshFines();
        });

        view.addRecordPaymentListener(e -> recordPayment());

        view.addViewHistoryListener(e ->
        {
            SoundManager.playClick();
            viewPaymentHistory();
        });
    }

    public void refreshFines()
    {
        loadFines();
    }

    private void configureTable()
    {
        JTable table = view.getFinesTable();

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
                    boolean selected,
                    boolean focused,
                    int row,
                    int column)
            {
                super.getTableCellRendererComponent(
                        table, value, selected, focused, row, column);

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
                        table, value, selected, focused, row, column);

                setOpaque(true);
                setBackground(new Color(30, 41, 59));
                setForeground(Color.WHITE);
                setHorizontalAlignment(CENTER);

                return this;
            }
        });

        if (table.getParent() instanceof JViewport)
        {
            ((JViewport) table.getParent()).setOpaque(false);
        }
    }

    private void loadFines()
    {
        try
        {
            fineDAO.synchronizeOverdueFines();

            List<Fine> fines = fineDAO.getAllFines();

            DefaultTableModel model =
                    (DefaultTableModel) view.getFinesTable().getModel();
            model.setRowCount(0);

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
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();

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
            SoundManager.playError();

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
                SoundManager.playError();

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
                SoundManager.playWarning();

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

            methodBox.addActionListener(e -> SoundManager.playClick());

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
                SoundManager.playError();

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
                SoundManager.playError();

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
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Payment cannot exceed the outstanding amount.",
                        "Invalid Payment",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playWarning();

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
                SoundManager.playSuccess();

                refreshFines();

                JOptionPane.showMessageDialog(
                        view,
                        "Payment recorded successfully.",
                        "Payment Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
            else
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Unable to record the payment.",
                        "Payment Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();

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
                SoundManager.playError();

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

            JPanel historyPanel = new JPanel(
                    new GridLayout(0, 1, 4, 5)
            );

            historyPanel.setBorder(
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
            );

            historyPanel.add(createSectionLabel("FINE INFORMATION"));
            historyPanel.add(createDetailLabel(
                    "Fine ID: " + fine.getId()
            ));
            historyPanel.add(createDetailLabel(
                    "Member: " + fine.getMemberName()
            ));
            historyPanel.add(createDetailLabel(
                    "Member ID: " + fine.getMemberCode()
            ));
            historyPanel.add(createDetailLabel(
                    "Reason: " + fine.getReason()
            ));
            historyPanel.add(createDetailLabel(
                    "Created On: " + fine.getCreatedAt()
            ));

            if (fine.getBorrowingId() != null)
            {
                historyPanel.add(createDetailLabel(
                        "Borrowing ID: " + fine.getBorrowingId()
                ));
            }

            if (fine.getReportId() != null)
            {
                historyPanel.add(createDetailLabel(
                        "Report ID: " + fine.getReportId()
                ));
            }

            historyPanel.add(createDetailLabel(
                    "Total Amount: NPR "
                    + fine.getTotalAmount().toPlainString()
            ));
            historyPanel.add(createDetailLabel(
                    "Total Paid: NPR "
                    + fine.getPaidAmount().toPlainString()
            ));
            historyPanel.add(createDetailLabel(
                    "Outstanding: NPR "
                    + fine.getOutstandingAmount().toPlainString()
            ));
            historyPanel.add(createDetailLabel(
                    "Current Status: " + fine.getStatus()
            ));

            historyPanel.add(createSectionLabel("PAYMENT HISTORY"));

            if (payments.isEmpty())
            {
                historyPanel.add(createDetailLabel(
                        "No payments have been recorded for this fine."
                ));
            }
            else
            {
                int paymentNumber = 1;

                for (FinePayment payment : payments)
                {
                    historyPanel.add(createDetailLabel(
                            "PAYMENT " + paymentNumber++
                    ));

                    historyPanel.add(createDetailLabel(
                            "Payment ID: " + payment.getId()
                    ));
                    historyPanel.add(createDetailLabel(
                            "Amount: NPR "
                            + payment.getAmount().toPlainString()
                    ));
                    historyPanel.add(createDetailLabel(
                            "Payment Method: " + payment.getPaymentMethod()
                    ));
                    historyPanel.add(createDetailLabel(
                            "Paid On: " + payment.getPaymentDate()
                    ));
                    historyPanel.add(createDetailLabel(
                            "Recorded By: "
                            + payment.getRecordedByUsername()
                    ));

                    if (payment.getReference() != null
                            && !payment.getReference().trim().isEmpty())
                    {
                        historyPanel.add(createDetailLabel(
                                "Reference: " + payment.getReference()
                        ));
                    }

                    if (payment.getNotes() != null
                            && !payment.getNotes().trim().isEmpty())
                    {
                        historyPanel.add(createDetailLabel(
                                "Notes: " + payment.getNotes()
                        ));
                    }

                    historyPanel.add(new JLabel(" "));
                }
            }

            JScrollPane scrollPane = new JScrollPane(historyPanel);

            scrollPane.setBorder(
                    BorderFactory.createEmptyBorder()
            );

            scrollPane.setHorizontalScrollBarPolicy(
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
            );

            Dimension screenSize =
                    Toolkit.getDefaultToolkit().getScreenSize();

            int preferredHeight =
                    historyPanel.getPreferredSize().height + 5;

            int preferredWidth = 430;

            int maximumHeight =
                    Math.max(250, screenSize.height - 160);

            int dialogHeight =
                    Math.min(preferredHeight, maximumHeight);

            scrollPane.setPreferredSize(
                    new Dimension(preferredWidth, dialogHeight)
            );

            Window parent = javax.swing.SwingUtilities.getWindowAncestor(view);

            JOptionPane optionPane = new JOptionPane(
                    scrollPane,
                    JOptionPane.INFORMATION_MESSAGE,
                    JOptionPane.DEFAULT_OPTION
            );

            javax.swing.JDialog dialog = optionPane.createDialog(
                    parent,
                    "Fine Payment History"
            );

            dialog.setResizable(false);
            dialog.setLocationRelativeTo(view);
            dialog.setVisible(true);
        }
        catch (RuntimeException e)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to retrieve payment history.\n" + e.getMessage(),
                    "History Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JLabel createSectionLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(
                java.awt.Font.BOLD, 13f
        ));
        label.setBorder(
                BorderFactory.createEmptyBorder(8, 0, 3, 0)
        );
        return label;
    }

    private JLabel createDetailLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(12f));
        return label;
    }
}
