package controller;

import dao.ActivityLogDAO;
import model.UserSession;
import view.MainWindow;
import view.LoginFrame;
import view.AccountsPanel;

import javax.swing.JOptionPane;

public class AccountController
{
    private final MainWindow parent;
    private final AccountsPanel accountsOptions;
    private final UserController userController;
    private final ManageAccountController manageAccountsController;
    private final ChangePasswordController changePasswordController;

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

        changePasswordController = new ChangePasswordController(parent);

        initializeListeners();
    }

    private void initializeListeners()
    {
        accountsOptions.addManageAccountsListener(
                e -> manageAccountsController.openManageAccounts()
        );

        accountsOptions.addChangePasswordListener(
                e -> changePasswordController.startChangePassword()
        );

        accountsOptions.addLogoutListener(
                e -> logout()
        );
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
}
