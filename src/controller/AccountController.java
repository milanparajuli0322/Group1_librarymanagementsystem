package controller;

import dao.ActivityLogDAO;
import model.UserSession;
import view.MainWindow;
import view.LoginFrame;
import view.AccountsPanel;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.GridLayout;

public class AccountController
{
    private final MainWindow parent;
    private final AccountsPanel accountsOptions;
    private final UserController userController;
    private final ManageAccountController manageAccountsController;

    public AccountController(
            MainWindow parent,
            AccountsPanel accountsOptions)
    {
        this.parent = parent;
        this.accountsOptions = accountsOptions;

        userController = new UserController();

        manageAccountsController = new ManageAccountController(
                parent,
                userController
        );

        initializeListeners();
    }

    private void initializeListeners()
    {
        accountsOptions.addManageAccountsListener(
                e -> manageAccountsController.openManageAccounts()
        );

        accountsOptions.addChangePasswordListener(
                e -> changeOwnPassword()
        );

        accountsOptions.addLogoutListener(
                e -> logout()
        );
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

        String username = UserSession.isLoggedIn()
                ? UserSession.getCurrentUser().getUsername()
                : "SYSTEM";

        Integer userId = UserSession.isLoggedIn()
                ? UserSession.getCurrentUser().getId()
                : null;

        ActivityLogDAO activityLogDAO = new ActivityLogDAO();

        activityLogDAO.logActivity(
                userId,
                username,
                "LOGOUT",
                "User logged out"
        );

        parent.stopSessionTimeout();

        UserSession.logout();

        parent.dispose();

        LoginFrame loginFrame = new LoginFrame();
        new LoginController(loginFrame);

        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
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
