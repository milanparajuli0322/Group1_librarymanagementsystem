package controller;

import dao.MembershipDAO;
import model.Membership;
import model.UserSession;
import view.MembershipPanel;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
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

public class MembershipController
{
    private final MembershipPanel view;
    private final MembershipDAO membershipDAO;

    public MembershipController(MembershipPanel view)
    {
        this.view = view;
        membershipDAO = new MembershipDAO();

        registerListeners();
        styleTableForTranslucency();
        loadMemberships();
    }

    private void styleTableForTranslucency()
    {
        JTable table = view.getMembershipTable();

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
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column
                );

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
                        new Color(0, 0, 0, 0)
                );
            }
        }
    }

    private void registerListeners()
    {
        view.addMembershipListener(e -> addMembership());
        view.editMembershipListener(e -> editMembership());
        view.deleteMembershipListener(e -> deleteMembership());

        view.refreshMembershipListener(e ->
        {
            SoundManager.playClick();
            loadMemberships();
        });

        view.getMembershipTable().addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (e.getClickCount() == 2)
                {
                    JTable table = view.getMembershipTable();
                    int row = table.rowAtPoint(e.getPoint());

                    if (row >= 0)
                    {
                        table.setRowSelectionInterval(row, row);
                        showMembershipDetails(row);
                    }
                }
            }
        });
    }

    private void showMembershipDetails(int selectedRow)
    {
        JTable table = view.getMembershipTable();
        int modelRow = table.convertRowIndexToModel(selectedRow);

        String typeName = table.getModel().getValueAt(modelRow, 0).toString();
        int borrowLimit = Integer.parseInt(
                table.getModel().getValueAt(modelRow, 1).toString()
        );
        int loanDays = Integer.parseInt(
                table.getModel().getValueAt(modelRow, 2).toString()
        );

        Membership membership = findMembership(typeName);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addDetail(
                panel,
                "Membership ID:",
                membership == null ? "N/A" : String.valueOf(membership.getId())
        );
        addDetail(panel, "Membership Type:", typeName);
        addDetail(panel, "Borrow Limit:", borrowLimit + " books");
        addDetail(panel, "Loan Days:", loanDays + " days");

        JOptionPane.showMessageDialog(
                view,
                panel,
                "Membership Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void addDetail(JPanel panel, String label, String value)
    {
        panel.add(new JLabel(label));
        panel.add(new JLabel(
                value == null || value.trim().isEmpty()
                        ? "Not assigned"
                        : value
        ));
    }

    private Membership findMembership(String typeName)
    {
        List<Membership> memberships = membershipDAO.getAllMemberships();

        for (Membership membership : memberships)
        {
            if (membership.getTypeName().equalsIgnoreCase(typeName))
            {
                return membership;
            }
        }

        return null;
    }

    private void loadMemberships()
    {
        try
        {
            List<Membership> memberships = membershipDAO.getAllMemberships();

            DefaultTableModel model =
                    (DefaultTableModel) view.getMembershipTable().getModel();
            model.setRowCount(0);

            for (Membership membership : memberships)
            {
                model.addRow(new Object[]{
                    membership.getTypeName(),
                    membership.getBorrowLimit(),
                    membership.getLoanDays()
                });
            }
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure("Failed to load membership types.", e);
        }
    }

    private void addMembership()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        JTextField nameField = new JTextField();
        JTextField borrowLimitField = new JTextField("3");
        JTextField loanDaysField = new JTextField("7");

        JPanel panel = buildMembershipForm(
                nameField,
                borrowLimitField,
                loanDaysField
        );

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Add Membership Type",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String name = nameField.getText().trim();

        try
        {
            int borrowLimit = Integer.parseInt(borrowLimitField.getText().trim());
            int loanDays = Integer.parseInt(loanDaysField.getText().trim());

            if (name.isEmpty() || borrowLimit <= 0 || loanDays <= 0)
            {
                warnInvalidInput();
                return;
            }

            if (!membershipDAO.addMembership(name, borrowLimit, loanDays))
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Membership type already exists or the entered values are invalid.",
                        "Add Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadMemberships();

            JOptionPane.showMessageDialog(
                    view,
                    "Membership type added successfully."
            );
        }
        catch (NumberFormatException e)
        {
            warnNumberFormat();
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure("Failed to add membership type.", e);
        }
    }

    private void editMembership()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        JTable table = view.getMembershipTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a membership type to edit."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        String oldName = table.getModel().getValueAt(modelRow, 0).toString();
        int borrowLimit = Integer.parseInt(
                table.getModel().getValueAt(modelRow, 1).toString()
        );
        int loanDays = Integer.parseInt(
                table.getModel().getValueAt(modelRow, 2).toString()
        );

        JTextField nameField = new JTextField(oldName);
        JTextField borrowLimitField = new JTextField(String.valueOf(borrowLimit));
        JTextField loanDaysField = new JTextField(String.valueOf(loanDays));

        JPanel panel = buildMembershipForm(
                nameField,
                borrowLimitField,
                loanDaysField
        );

        int result = JOptionPane.showConfirmDialog(
                view,
                panel,
                "Edit Membership Type",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String newName = nameField.getText().trim();

        try
        {
            int newBorrowLimit = Integer.parseInt(
                    borrowLimitField.getText().trim()
            );
            int newLoanDays = Integer.parseInt(
                    loanDaysField.getText().trim()
            );

            if (newName.isEmpty() || newBorrowLimit <= 0 || newLoanDays <= 0)
            {
                warnInvalidInput();
                return;
            }

            int membershipId = resolveMembershipId(oldName);

            if (membershipId <= 0)
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Membership type could not be found."
                );
                return;
            }

            int maximumActiveBorrowings =
                    membershipDAO.getMaximumActiveBorrowings(membershipId);

            if (newBorrowLimit < maximumActiveBorrowings)
            {
                SoundManager.playWarning();

                JOptionPane.showMessageDialog(
                        view,
                        "Cannot reduce the borrowing limit to "
                        + newBorrowLimit
                        + ". At least one member currently has "
                        + maximumActiveBorrowings
                        + " active borrowed books under this membership type.\n\n"
                        + "The limit can be reduced after the member returns enough books.",
                        "Borrowing Limit Restriction",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            if (!membershipDAO.updateMembership(
                    membershipId,
                    newName,
                    newBorrowLimit,
                    newLoanDays))
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Membership type already exists or the entered values are invalid.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadMemberships();

            JOptionPane.showMessageDialog(
                    view,
                    "Membership type updated successfully."
            );
        }
        catch (NumberFormatException e)
        {
            warnNumberFormat();
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure("Failed to update membership type.", e);
        }
    }

    private void deleteMembership()
    {
        if (!UserSession.isAdmin())
        {
            warnAdminRequired();
            return;
        }

        JTable table = view.getMembershipTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please select a membership type to delete."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String name = table.getModel().getValueAt(modelRow, 0).toString();

        SoundManager.playWarning();

        int confirmation = JOptionPane.showConfirmDialog(
                view,
                "Are you sure you want to delete the membership type '" + name + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            int membershipId = resolveMembershipId(name);

            if (membershipId <= 0 || !membershipDAO.deleteMembership(membershipId))
            {
                SoundManager.playError();

                JOptionPane.showMessageDialog(
                        view,
                        "Failed to delete membership type.",
                        "Delete Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            SoundManager.playSuccess();
            loadMemberships();

            JOptionPane.showMessageDialog(
                    view,
                    "Membership type deleted successfully."
            );
        }
        catch (RuntimeException e)
        {
            reportDatabaseFailure("Failed to delete membership type.", e);
        }
    }

    private JPanel buildMembershipForm(
            JTextField nameField,
            JTextField borrowLimitField,
            JTextField loanDaysField)
    {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel("Membership Type:"));
        panel.add(nameField);
        panel.add(new JLabel("Borrow Limit:"));
        panel.add(borrowLimitField);
        panel.add(new JLabel("Loan Days:"));
        panel.add(loanDaysField);

        return panel;
    }

    private int resolveMembershipId(String name)
    {
        List<Membership> memberships = membershipDAO.getAllMemberships();

        for (Membership membership : memberships)
        {
            if (membership.getTypeName().equalsIgnoreCase(name))
            {
                return membership.getId();
            }
        }

        return -1;
    }

    private void warnInvalidInput()
    {
        SoundManager.playError();

        JOptionPane.showMessageDialog(
                view,
                "Enter a valid name, borrow limit, and loan period.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void warnNumberFormat()
    {
        SoundManager.playError();

        JOptionPane.showMessageDialog(
                view,
                "Borrow limit and loan days must be valid numbers.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void warnAdminRequired()
    {
        SoundManager.playWarning();

        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void reportDatabaseFailure(String message, RuntimeException e)
    {
        SoundManager.playError();

        JOptionPane.showMessageDialog(
                view,
                message + "\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
