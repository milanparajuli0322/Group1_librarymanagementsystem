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

    // Check administrator permission
    public boolean isAdministrator()
    {
        return UserSession.isAdmin();
    }

    // Check whether someone is logged in
    public boolean isLoggedIn()
    {
        return UserSession.isLoggedIn();
    }

    // ADMIN ONLY: View all accounts
    public List<User> getAllUsers()
    {
        if (!isAdministrator())
        {
            return List.of();
        }

        return userDAO.getAllUsers();
    }

    // ADMIN ONLY: Search accounts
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

    // ADMIN ONLY: Add accounts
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

        return userDAO.addUser(user);
    }

    // ADMIN ONLY: Edit accounts
    public boolean updateUser(User user)
    {
        if (!isAdministrator() || user == null)
        {
            return false;
        }

        if (user.getId() <= 0
                || !isValidUsername(user.getUsername())
                || !isValidEmail(user.getEmail())
                || !isValidRole(user.getRole()))
        {
            return false;
        }

        return userDAO.updateUser(user);
    }

    // ADMIN ONLY: Delete accounts
    public boolean deleteUser(int id)
    {
        if (!isAdministrator() || id <= 0)
        {
            return false;
        }

        return userDAO.deleteUser(id);
    }

    // ADMIN ONLY: Change another account's password
    public boolean updatePassword(int id, String password)
    {
        if (!isAdministrator()
                || id <= 0
                || !isValidPassword(password))
        {
            return false;
        }

        return userDAO.updatePassword(id, password);
    }

    // ADMIN AND LIBRARIAN: Change their own password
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

        return userDAO.changeOwnPassword(
                currentPassword, newPassword);
    }

    // Username validation
    public boolean isValidUsername(String username)
    {
        return username != null
                && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    // Email validation
    public boolean isValidEmail(String email)
    {
        return email != null
                && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    // Password validation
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

    // Role validation
    public boolean isValidRole(String role)
    {
        return role != null
                && (role.equalsIgnoreCase("ADMIN")
                || role.equalsIgnoreCase("LIBRARIAN"));
    }
}