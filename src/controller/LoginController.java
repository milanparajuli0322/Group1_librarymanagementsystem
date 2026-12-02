
package controller;

import dao.UserDAO;

public class LoginController
{
    private final UserDAO userDAO;
    private final LoginSecurityManager securityManager;

    public LoginController()
    {
        userDAO = new UserDAO();
        securityManager = new LoginSecurityManager();
    }

    public boolean login(String username, String password)
    {
        if(username == null || username.trim().isEmpty()
                || password == null)
        {
            return false;
        }

        String cleanUsername = username.trim();

        // Stop login if account is locked
        if(securityManager.isLocked(cleanUsername))
        {
            return false;
        }

        // Check username and password
        boolean successful = userDAO.findUser(cleanUsername, password);

        if(successful)
        {
            securityManager.recordSuccessfulLogin(cleanUsername);
            return true;
        }
        else
        {
            securityManager.recordFailedAttempt(cleanUsername);
            return false;
        }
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
