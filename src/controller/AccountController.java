package controller;

import model.User;
import model.UserSession;
import view.MainWindow;
import view.LoginFrame;
import view.AccountsPanel;
import view.ManageAccountsPanel;

import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class AccountController
{
    private final MainWindow parent;
    private final AccountsPanel accountsOptions;
    private final UserController userController;

    private JDialog manageAccountsDialog;
    private ManageAccountsPanel manageAccountsPanel;

    public AccountController(
            MainWindow parent,
            AccountsPanel accountsOptions)
    {
        this.parent = parent;
        this.accountsOptions = accountsOptions;
        userController = new UserController();

        initializeListeners();
    }

    private void initializeListeners()
    {
        accountsOptions.addManageAccountsListener(
                e -> openManageAccounts()
        );

        accountsOptions.addChangePasswordListener(
                e -> changeOwnPassword()
        );

        accountsOptions.addLogoutListener(
                e -> logout()
        );
    }

    private void openManageAccounts()
    {
        if (!userController.isAdministrator())
        {
            JOptionPane.showMessageDialog(
                    parent,
                    "Access denied. Administrator access required.",
                    "Permission Denied",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (manageAccountsDialog != null
                && manageAccountsDialog.isShowing())
        {
            manageAccountsDialog.toFront();
            return;
        }

        manageAccountsPanel = new ManageAccountsPanel();

        manageAccountsPanel.addAddListener(e -> addAccount());
        manageAccountsPanel.addEditListener(e -> editAccount());
        manageAccountsPanel.addDeleteListener(e -> deleteAccount());
        manageAccountsPanel.addRefreshListener(e -> loadAccounts());

        loadAccounts();

        manageAccountsDialog = new JDialog(
                parent,
                "Manage Accounts",
                true
        );

        manageAccountsDialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        manageAccountsDialog.setContentPane(manageAccountsPanel);
        manageAccountsDialog.setSize(820, 740);
        manageAccountsDialog.setLocationRelativeTo(parent);

        manageAccountsDialog.addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosed(WindowEvent e)
            {
                manageAccountsDialog = null;
                manageAccountsPanel = null;
            }
        });

        manageAccountsDialog.setVisible(true);
    }

    private void addAccount()
    {
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        JComboBox<String> roleBox = new JComboBox<>(
                new String[]{"LIBRARIAN", "ADMIN"}
        );

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleBox);

        int result = JOptionPane.showConfirmDialog(
                manageAccountsPanel,
                panel,
                "Add Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        if (!userController.isValidUsername(username))
        {
            showMessage("Username must contain 3–20 letters, numbers, or underscores.");
            return;
        }

        if (!userController.isValidEmail(email))
        {
            showMessage("Please enter a valid email address.");
            return;
        }

        if (!userController.isValidPassword(password))
        {
            showMessage("Password must be at least 8 characters and contain uppercase, lowercase, and a number.");
            return;
        }

        User user = new User(
                0,
                username,
                email,
                password,
                role
        );

        if (userController.addUser(user))
        {
            showMessage("Account added successfully.");
            loadAccounts();
        }
        else
        {
            showMessage("Could not add account. Username or email may already exist.");
        }
    }

    private void editAccount()
    {
        User selectedUser = manageAccountsPanel.getSelectedUser();

        if (selectedUser == null)
        {
            showMessage("Please select an account first.");
            return;
        }

        JTextField usernameField = new JTextField(selectedUser.getUsername());
        JTextField emailField = new JTextField(selectedUser.getEmail());

        JComboBox<String> statusBox = new JComboBox<>(
                new String[]{"ACTIVE", "INACTIVE"}
        );

        statusBox.setSelectedItem(selectedUser.getStatus());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Status:"));
        panel.add(statusBox);

        int result = JOptionPane.showConfirmDialog(
                manageAccountsPanel,
                panel,
                "Edit Account",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String status = (String) statusBox.getSelectedItem();

        if (!userController.isValidUsername(username))
        {
            showMessage("Username must contain 3–20 letters, numbers, or underscores.");
            return;
        }

        if (!userController.isValidEmail(email))
        {
            showMessage("Please enter a valid email address.");
            return;
        }

        selectedUser.setUsername(username);
        selectedUser.setEmail(email);
        selectedUser.setStatus(status);

        if (userController.updateUser(selectedUser))
        {
            showMessage("Account updated successfully.");
            loadAccounts();
        }
        else
        {
            showMessage("Could not update account. You cannot deactivate your own account or the last active administrator.");
        }
    }

    private void deleteAccount()
    {
        User selectedUser = manageAccountsPanel.getSelectedUser();

        if (selectedUser == null)
        {
            showMessage("Please select an account first.");
            return;
        }

        int result = JOptionPane.showConfirmDialog(
                manageAccountsPanel,
                "Are you sure you want to delete account: "
                        + selectedUser.getUsername() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.YES_OPTION)
        {
            return;
        }

        if (userController.deleteUser(selectedUser.getId()))
        {
            showMessage("Account deleted successfully.");
            loadAccounts();
        }
        else
        {
            showMessage("Could not delete account. You cannot delete your own account or the last active administrator.");
        }
    }

    private void changeOwnPassword()
    {
        if (!userController.isLoggedIn())
        {
            showMessage("You must be logged in to change your password.");
            return;
        }

        JPasswordField currentPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Current Password:"));
        panel.add(currentPasswordField);
        panel.add(new JLabel("New Password:"));
        panel.add(newPasswordField);
        panel.add(new JLabel("Confirm New Password:"));
        panel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Change Own Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION)
        {
            return;
        }

        String currentPassword = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (!userController.isValidPassword(newPassword))
        {
            showMessage("New password must be at least 8 characters and contain uppercase, lowercase, and a number.");
            return;
        }

        if (!newPassword.equals(confirmPassword))
        {
            showMessage("New password and confirmation do not match.");
            return;
        }

        if (userController.changeOwnPassword(currentPassword, newPassword))
        {
            showMessage("Your password has been changed successfully.");
        }
        else
        {
            showMessage("Password change failed. Check your current password and ensure your new password is different.");
        }
    }

    private void logout()
    {
        int result = JOptionPane.showConfirmDialog(
                parent,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (result != JOptionPane.YES_OPTION)
        {
            return;
        }

        UserSession.logout();

        parent.dispose();

        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }

    private void loadAccounts()
    {
        if (manageAccountsPanel == null)
        {
            return;
        }

        if (!userController.isAdministrator())
        {
            JOptionPane.showMessageDialog(
                    parent,
                    "Access denied.",
                    "Permission Denied",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        manageAccountsPanel.setUsers(
                userController.getAllUsers()
        );
    }

    private void showMessage(String message)
    {
        JOptionPane.showMessageDialog(
                parent,
                message,
                "Account Management",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
