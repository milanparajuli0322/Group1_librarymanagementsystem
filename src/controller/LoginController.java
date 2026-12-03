package controller;

import dao.UserDAO;
import dao.ActivityLogDAO;
import model.User;
import model.UserSession;
import view.LoginFrame;
import view.MainWindow;
import javax.swing.JOptionPane;

public class LoginController
{
    private final LoginFrame view;
    private final UserDAO userDAO;
    private final ActivityLogDAO activityLogDAO;
    private final LoginSecurityManager securityManager;

    private User authenticatedUser;

    public LoginController(LoginFrame view)
    {
        this.view = view;
        userDAO = new UserDAO();
        activityLogDAO = new ActivityLogDAO();
        securityManager = new LoginSecurityManager();

        initializeListeners();
    }

    private void initializeListeners()
    {
        view.addLoginListener(e -> handleLogin());
        view.addClearListener(e -> handleClear());
        view.addUsernameEnterListener(e -> handleLogin());
        view.addPasswordEnterListener(e -> handleLogin());
    }

    private void handleLogin()
    {
        String username = view.getUsername();
        String password = view.getPassword();

        if (username.isEmpty() || password.isEmpty())
        {
            JOptionPane.showMessageDialog(
                    view,
                    "Please enter username and password."
            );
            return;
        }

        if (isAccountLocked(username))
        {
            long remaining = getRemainingLockTime(username);

            JOptionPane.showMessageDialog(
                    view,
                    "Account locked. Try again in " + remaining + " seconds.",
                    "Account Locked",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (login(username, password))
        {
            JOptionPane.showMessageDialog(view, "Login successful!");

            MainWindow mainWindow = new MainWindow(authenticatedUser);
            mainWindow.setVisible(true);
            view.dispose();
        }
        else
        {
            if (isAccountLocked(username))
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Too many failed attempts! Your account is locked for 5 minutes.",
                        "Account Locked",
                        JOptionPane.WARNING_MESSAGE
                );
            }
            else
            {
                JOptionPane.showMessageDialog(
                        view,
                        "Invalid username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void handleClear()
    {
        view.clearFields();
        view.focusUsername();
    }

    public boolean login(String username, String password)
    {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty())
        {
            return false;
        }

        String cleanUsername = username.trim();

        if (securityManager.isLocked(cleanUsername))
        {
            activityLogDAO.logActivity(
                    null,
                    cleanUsername,
                    "LOCKED_LOGIN_ATTEMPT",
                    "Login attempted while account was locked"
            );

            return false;
        }

        boolean loginSuccessful =
                userDAO.findUser(cleanUsername, password);

        if (loginSuccessful)
        {
            authenticatedUser = UserSession.getCurrentUser();

            if (authenticatedUser == null)
            {
                return false;
            }

            securityManager.recordSuccessfulLogin(cleanUsername);

            activityLogDAO.logActivity(
                    authenticatedUser.getId(),
                    authenticatedUser.getUsername(),
                    "LOGIN",
                    "User logged in successfully"
            );

            return true;
        }

        securityManager.recordFailedAttempt(cleanUsername);

        activityLogDAO.logActivity(
                null,
                cleanUsername,
                "FAILED_LOGIN",
                "Incorrect username or password"
        );

        return false;
    }

    public User getAuthenticatedUser()
    {
        return authenticatedUser;
    }

    public boolean isAccountLocked(String username)
    {
        return securityManager.isLocked(username);
    }

    public long getRemainingLockTime(String username)
    {
        return securityManager.getRemainingLockTime(username);
    }
}
