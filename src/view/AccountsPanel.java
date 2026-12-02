package view;

import controller.UserController;
import model.User;
import model.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AccountsPanel extends JPanel
{
    private final UserController controller;
    private JTable accountTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public AccountsPanel()
    {
        controller = new UserController();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        if (!controller.isAdministrator())
        {
            add(new JLabel(
                    "Access denied. Administrator access required."),
                    BorderLayout.CENTER);
            return;
        }

        createInterface();
        loadAccounts();
    }

    private void createInterface()
    {
        JLabel heading = new JLabel("Manage Accounts");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(heading, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Username", "Email", "Role"}, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };

        accountTable = new JTable(tableModel);
        accountTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(accountTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        JButton addButton = new JButton("Add Account");
        JButton editButton = new JButton("Edit Account");
        JButton deleteButton = new JButton("Delete Account");
        JButton changePasswordButton =
                new JButton("Change Password");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(changePasswordButton);

        add(buttonPanel, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> searchAccounts());
        searchField.addActionListener(e -> searchAccounts());

        refreshButton.addActionListener(e ->
        {
            searchField.setText("");
            loadAccounts();
        });

        addButton.addActionListener(e -> addAccount());
        editButton.addActionListener(e -> editAccount());
        deleteButton.addActionListener(e -> deleteAccount());

        changePasswordButton.addActionListener(
                e -> changeAccountPassword());
    }

    private void loadAccounts()
    {
        displayAccounts(controller.getAllUsers());
    }

    private void searchAccounts()
    {
        displayAccounts(
                controller.searchUsers(searchField.getText()));
    }

    private void displayAccounts(List<User> users)
    {
        tableModel.setRowCount(0);

        for (User user : users)
        {
            tableModel.addRow(new Object[]{
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
            });
        }
    }

    private void addAccount()
    {
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JComboBox<String> roleBox = new JComboBox<>(
                new String[]{"LIBRARIAN", "ADMIN"});

        Object[] fields = {
            "Username:", usernameField,
            "Email:", emailField,
            "Password:", passwordField,
            "Role:", roleBox
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Add Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password =
                new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (!validateUsername(username)
                || !validateEmail(email)
                || !validatePassword(password))
        {
            return;
        }

        User user = new User(
                0, username, email, password, role);

        if (controller.addUser(user))
        {
            showSuccess("Account created successfully.");
            loadAccounts();
        }
        else
        {
            showDatabaseError(
                    "Could not create account. Username or email may already exist.");
        }
    }

    private void editAccount()
    {
        int row = accountTable.getSelectedRow();

        if (row == -1)
        {
            showError("Please select an account first.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        String oldUsername =
                tableModel.getValueAt(row, 1).toString();

        String oldEmail =
                tableModel.getValueAt(row, 2).toString();

        String oldRole =
                tableModel.getValueAt(row, 3).toString();

        JTextField usernameField =
                new JTextField(oldUsername);

        JTextField emailField =
                new JTextField(oldEmail);

        JComboBox<String> roleBox = new JComboBox<>(
                new String[]{"LIBRARIAN", "ADMIN"});

        roleBox.setSelectedItem(oldRole);

        Object[] fields = {
            "Username:", usernameField,
            "Email:", emailField,
            "Role:", roleBox
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Edit Account",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String role = (String) roleBox.getSelectedItem();

        if (!validateUsername(username)
                || !validateEmail(email))
        {
            return;
        }

        User user = new User(
                id, username, email, "", role);

        if (controller.updateUser(user))
        {
            showSuccess("Account updated successfully.");
            loadAccounts();
        }
        else
        {
            showDatabaseError(
                    "Could not update account. Check the username, email and administrator role.");
        }
    }

    private void deleteAccount()
    {
        int row = accountTable.getSelectedRow();

        if (row == -1)
        {
            showError("Please select an account first.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        String username =
                tableModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete account: "
                        + username + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION)
        {
            return;
        }

        if (controller.deleteUser(id))
        {
            showSuccess("Account deleted successfully.");
            loadAccounts();
        }
        else
        {
            showError(
                    "Account could not be deleted. You cannot delete your own account or the last administrator.");
        }
    }

    // CHANGE ANOTHER ACCOUNT'S PASSWORD
    private void changeAccountPassword()
    {
        int row = accountTable.getSelectedRow();

        if (row == -1)
        {
            showError("Please select an account first.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        if (UserSession.getCurrentUser() == null
                || UserSession.getCurrentUser().getId() == id)
        {
            showError(
                    "Use the Change Password option in the sidebar to change your own password.");
            return;
        }

        String username =
                tableModel.getValueAt(row, 1).toString();

        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();

        Object[] fields = {
            "New password for " + username + ":",
            passwordField,
            "Confirm new password:",
            confirmField
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Change Account Password",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String password =
                new String(passwordField.getPassword());

        String confirmPassword =
                new String(confirmField.getPassword());

        if (!validatePassword(password))
        {
            return;
        }

        if (!password.equals(confirmPassword))
        {
            showError("Passwords do not match.");
            return;
        }

        if (controller.updatePassword(id, password))
        {
            showSuccess("Account password changed successfully.");
        }
        else
        {
            showError("Could not change account password.");
        }
    }

    private boolean validateUsername(String username)
    {
        if (username.isEmpty())
        {
            showError("Username is required.");
            return false;
        }

        if (!controller.isValidUsername(username))
        {
            showError(
                    "Username must be 3–20 characters and contain only letters, numbers or underscores.");
            return false;
        }

        return true;
    }

    private boolean validateEmail(String email)
    {
        if (email.isEmpty())
        {
            showError("Email is required.");
            return false;
        }

        if (!controller.isValidEmail(email))
        {
            showError("Please enter a valid email address.");
            return false;
        }

        return true;
    }

    private boolean validatePassword(String password)
    {
        if (password.isEmpty())
        {
            showError("Password is required.");
            return false;
        }

        if (!controller.isValidPassword(password))
        {
            showError(
                    "Password must have at least 8 characters, including uppercase, lowercase and a number.");
            return false;
        }

        return true;
    }

    private void showSuccess(String message)
    {
        JOptionPane.showMessageDialog(
                this, message, "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(
                this, message, "Validation Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showDatabaseError(String message)
    {
        JOptionPane.showMessageDialog(
                this, message, "Account Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
