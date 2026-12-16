package controller;

import dao.UserDAO;
import model.User;
import model.UserSession;

import java.util.List;
import java.util.regex.Pattern;

public class UserController
{
    private final UserDAO userDAO;

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public UserController()
    {
        userDAO = new UserDAO();
    }

    public boolean isAdministrator()
    {
        return UserSession.isAdmin();
    }

    public boolean isLoggedIn()
    {
        return UserSession.isLoggedIn();
    }

    public List<User> getAllUsers()
    {
        if (!isAdministrator())
        {
            return List.of();
        }

        return userDAO.getAllUsers();
    }

    public List<User> searchUsers(String keyword)
    {
        if (!isAdministrator())
        {
            return List.of();
        }

        if (keyword == null)
        {
            keyword = "";
        }

        return userDAO.searchUsers(keyword);
    }

    public boolean addUser(User user)
    {
        if (!isAdministrator() || user == null)
        {
            return false;
        }

        if (!isValidUsername(user.getUsername())
                || !isValidEmail(user.getEmail())
                || !isValidPassword(user.getPassword())
                || !isValidRole(user.getRole()))
        {
            return false;
        }

        // Activity logging is performed inside UserDAO.addUser(...)
        return userDAO.addUser(user);
    }

    public boolean updateUser(User user)
    {
        if (!isAdministrator() || user == null)
        {
            return false;
        }

        if (user.getId() <= 0
                || !isValidUsername(user.getUsername())
                || !isValidEmail(user.getEmail())
                || !isValidStatus(user.getStatus()))
        {
            return false;
        }

        // Activity logging is performed inside UserDAO.updateUser(...)
        return userDAO.updateUser(user);
    }

    public boolean deleteUser(int id)
    {
        if (!isAdministrator() || id <= 0)
        {
            return false;
        }

        // Activity logging is performed inside UserDAO.deleteUser(...)
        return userDAO.deleteUser(id);
    }

    public boolean changeOwnPassword(
            String currentPassword, String newPassword)
    {
        if (!isLoggedIn()
                || currentPassword == null
                || currentPassword.isEmpty()
                || !isValidPassword(newPassword)
                || currentPassword.equals(newPassword))
        {
            return false;
        }

        // Activity logging is performed inside UserDAO.changeOwnPassword(...)
        return userDAO.changeOwnPassword(currentPassword, newPassword);
    }

    public boolean isValidUsername(String username)
    {
        return username != null
                && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public boolean isValidEmail(String email)
    {
        return email != null
                && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public boolean isValidStatus(String status)
    {
        return status != null
                && (status.equalsIgnoreCase("ACTIVE")
                || status.equalsIgnoreCase("INACTIVE"));
    }

    public boolean isValidPassword(String password)
    {
        if (password == null || password.length() < 8)
        {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;

        for (char c : password.toCharArray())
        {
            if (Character.isUpperCase(c))
            {
                hasUppercase = true;
            }
            else if (Character.isLowerCase(c))
            {
                hasLowercase = true;
            }
            else if (Character.isDigit(c))
            {
                hasDigit = true;
            }
        }

        return hasUppercase && hasLowercase && hasDigit;
    }

    public boolean isValidRole(String role)
    {
        return role != null
                && (role.equalsIgnoreCase("ADMIN")
                || role.equalsIgnoreCase("LIBRARIAN"));
    }
}
