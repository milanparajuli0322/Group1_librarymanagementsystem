package controller;

import dao.UserDAO;
import dao.ActivityLogDAO;
import model.User;
import model.UserSession;
import view.LoginFrame;
import view.MainWindow;

import javax.swing.JOptionPane;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginController
{
    private final LoginFrame view;
    private final UserDAO userDAO;
    private final ActivityLogDAO activityLogDAO;
    private final ForgotPasswordController forgotPasswordController;

    private User authenticatedUser;

    public LoginController(LoginFrame view)
    {
        this.view = view;
        this.userDAO = new UserDAO();
        this.activityLogDAO = new ActivityLogDAO();
        this.forgotPasswordController = new ForgotPasswordController(view);

        attachListeners();
    }

    private void attachListeners()
    {
        view.addLoginListener(e -> attemptSignIn());

        view.addClearListener(e ->
        {
            SoundManager.playClick();
            resetForm();
        });

        view.addUsernameEnterListener(e -> view.focusPassword());
        view.addPasswordEnterListener(e -> attemptSignIn());

        view.addUsernameClickListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        view.addPasswordClickListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                SoundManager.playClick();
            }
        });

        view.addForgotPasswordListener(e ->
        {
            SoundManager.playClick();
            forgotPasswordController.startForgotPassword();
        });
    }

    private void attemptSignIn()
    {
        String username = view.getUsername();
        String password = view.getPassword();

        if (username.isEmpty() || password.isEmpty())
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Please enter username and password."
            );
            return;
        }

        if (isAccountLocked(username))
        {
            SoundManager.playWarning();
            showLockedMessage(username);
            return;
        }

        if (login(username, password))
        {
            SoundManager.playAuthentication();

            JOptionPane.showMessageDialog(view, "Login successful!");

            MainWindow mainWindow = new MainWindow(authenticatedUser);

            MainWindowController mainWindowController =
                    new MainWindowController(mainWindow);

            mainWindow.setVisible(true);
            view.dispose();
        }
        else if (isAccountLocked(username))
        {
            SoundManager.playWarning();
            showLockedMessage(username);
        }
        else
        {
            SoundManager.playError();

            JOptionPane.showMessageDialog(
                    view,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showLockedMessage(String username)
    {
        long remaining = getRemainingLockTime(username);

        JOptionPane.showMessageDialog(
                view,
                "Too many failed attempts! Try again in "
                        + remaining + " seconds.",
                "Account Locked",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void resetForm()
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

        if (userDAO.isLoginLocked(cleanUsername))
        {
            activityLogDAO.logActivity(
                    null,
                    cleanUsername,
                    "LOCKED_LOGIN_ATTEMPT",
                    "Login attempted while account was locked"
            );

            return false;
        }

        boolean loginSuccessful = userDAO.findUser(cleanUsername, password);

        if (loginSuccessful)
        {
            authenticatedUser = UserSession.getCurrentUser();

            if (authenticatedUser == null)
            {
                return false;
            }

            userDAO.clearLoginAttempts(cleanUsername);

            activityLogDAO.logActivity(
                    authenticatedUser.getId(),
                    authenticatedUser.getUsername(),
                    "LOGIN",
                    "User logged in successfully"
            );

            return true;
        }

        userDAO.recordFailedLoginAttempt(cleanUsername);

        if (userDAO.isLoginLocked(cleanUsername))
        {
            activityLogDAO.logActivity(
                    null,
                    cleanUsername,
                    "ACCOUNT_LOCKED",
                    "Account locked after repeated failed login attempts"
            );
        }
        else
        {
            activityLogDAO.logActivity(
                    null,
                    cleanUsername,
                    "FAILED_LOGIN",
                    "Incorrect username or password"
            );
        }

        return false;
    }

    public User getAuthenticatedUser()
    {
        return authenticatedUser;
    }

    public boolean isAccountLocked(String username)
    {
        return userDAO.isLoginLocked(username);
    }

    public long getRemainingLockTime(String username)
    {
        return userDAO.getLoginLockRemainingSeconds(username);
    }
}
