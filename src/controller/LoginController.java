package controller;

import dao.UserDAO;
import dao.ActivityLogDAO;
import model.User;
import model.UserSession;

public class LoginController
{
    private final UserDAO userDAO;
    private final ActivityLogDAO activityLogDAO;
    private final LoginSecurityManager securityManager;

    private User authenticatedUser;

    public LoginController()
    {
        userDAO = new UserDAO();
        activityLogDAO = new ActivityLogDAO();
        securityManager = new LoginSecurityManager();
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
