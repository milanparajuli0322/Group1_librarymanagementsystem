package controller;

import dao.MembershipDAO;
import model.Membership;
import model.UserSession;
import view.MembershipPanel;

import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class MembershipController
{
    private final MembershipPanel view;
    private final MembershipDAO membershipDAO;

    public MembershipController(MembershipPanel view)
    {
        this.view = view;
        membershipDAO = new MembershipDAO();

        initializeListeners();
        loadMemberships();
    }

    private void initializeListeners()
    {
        view.addMembershipListener(e -> addMembership());
        view.editMembershipListener(e -> editMembership());
        view.deleteMembershipListener(e -> deleteMembership());
        view.refreshMembershipListener(e -> loadMemberships());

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
        int borrowLimit = Integer.parseInt(table.getModel().getValueAt(modelRow, 1).toString());
        int loanDays = Integer.parseInt(table.getModel().getValueAt(modelRow, 2).toString());

        Membership membership = findMembership(typeName);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        addDetail(panel, "Membership ID:", membership == null ? "N/A" : String.valueOf(membership.getId()));
        addDetail(panel, "Membership Type:", typeName);
        addDetail(panel, "Borrow Limit:", String.valueOf(borrowLimit) + " books");
        addDetail(panel, "Loan Days:", String.valueOf(loanDays) + " days");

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
        panel.add(new JLabel(value == null || value.trim().isEmpty() ? "Not assigned" : value));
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

            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"Type", "Borrow Limit", "Loan Days"}, 0)
            {
                @Override
                public boolean isCellEditable(int row, int column)
                {
                    return false;
                }
            };

            for (Membership membership : memberships)
            {
                model.addRow(new Object[]{
                    membership.getTypeName(),
                    membership.getBorrowLimit(),
                    membership.getLoanDays()
                });
            }

            view.setMembershipTableModel(model);
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to load membership types.", e);
        }
    }

    private void addMembership()
    {
        if (!UserSession.isAdmin())
        {
            showAdminAccessRequired();
            return;
        }

        JTextField nameField = new JTextField();
        JTextField borrowLimitField = new JTextField("3");
        JTextField loanDaysField = new JTextField("7");

        JPanel panel = createMembershipForm(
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
                showInvalidInputMessage();
                return;
            }

            if (!membershipDAO.addMembership(name, borrowLimit, loanDays))
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Membership type already exists or the entered values are invalid.",
                        "Add Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            loadMemberships();

            JOptionPane.showMessageDialog(
                    view,
                    "Membership type added successfully."
            );
        }
        catch (NumberFormatException e)
        {
            showNumberFormatMessage();
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to add membership type.", e);
        }
    }

    private void editMembership()
    {
        if (!UserSession.isAdmin())
        {
            showAdminAccessRequired();
            return;
        }

        JTable table = view.getMembershipTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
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

        JPanel panel = createMembershipForm(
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
            int newBorrowLimit = Integer.parseInt(borrowLimitField.getText().trim());
            int newLoanDays = Integer.parseInt(loanDaysField.getText().trim());

            if (newName.isEmpty() || newBorrowLimit <= 0 || newLoanDays <= 0)
            {
                showInvalidInputMessage();
                return;
            }

            int membershipId = findMembershipId(oldName);

            if (membershipId <= 0)
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Membership type could not be found."
                );
                return;
            }

            if (!membershipDAO.updateMembership(
                    membershipId,
                    newName,
                    newBorrowLimit,
                    newLoanDays))
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Membership type already exists or the entered values are invalid.",
                        "Update Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            loadMemberships();

            JOptionPane.showMessageDialog(
                    view,
                    "Membership type updated successfully."
            );
        }
        catch (NumberFormatException e)
        {
            showNumberFormatMessage();
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to update membership type.", e);
        }
    }

    private void deleteMembership()
    {
        if (!UserSession.isAdmin())
        {
            showAdminAccessRequired();
            return;
        }

        JTable table = view.getMembershipTable();
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1)
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Please select a membership type to delete."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String name = table.getModel().getValueAt(modelRow, 0).toString();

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
            int membershipId = findMembershipId(name);

            if (membershipId <= 0 || !membershipDAO.deleteMembership(membershipId))
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Failed to delete membership type.",
                        "Delete Failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            loadMemberships();

            JOptionPane.showMessageDialog(
                    view,
                    "Membership type deleted successfully."
            );
        }
        catch (RuntimeException e)
        {
            showDatabaseError("Failed to delete membership type.", e);
        }
    }

    private JPanel createMembershipForm(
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

    private int findMembershipId(String name)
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

    private void showInvalidInputMessage()
    {
        JOptionPane.showMessageDialog(
                view,
                "Enter a valid name, borrow limit, and loan period.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showNumberFormatMessage()
    {
        JOptionPane.showMessageDialog(
                view,
                "Borrow limit and loan days must be valid numbers.",
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showAdminAccessRequired()
    {
        JOptionPane.showMessageDialog(
                view,
                "Access denied. Administrator access required.",
                "Permission Denied",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showDatabaseError(String message, RuntimeException e)
    {
        JOptionPane.showMessageDialog(
                view,
                message + "\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
