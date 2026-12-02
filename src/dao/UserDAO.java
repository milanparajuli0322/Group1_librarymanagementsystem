package dao;

import database.Mysqlconnection;
import model.User;
import model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserDAO
{
    // Authenticate user
    public boolean findUser(String username, String password)
    {
        if (username == null || password == null
                || username.trim().isEmpty() || password.isEmpty())
        {
            return false;
        }

        String sql = "SELECT id, username, email, password, role, status "
                + "FROM users WHERE username = ? OR email = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, username.trim());
                statement.setString(2, username.trim());

                try (ResultSet rs = statement.executeQuery())
                {
                    if (!rs.next())
                    {
                        return false;
                    }

                    int id = rs.getInt("id");
                    String dbUsername = rs.getString("username");
                    String email = rs.getString("email");
                    String storedPassword = rs.getString("password");
                    String role = rs.getString("role");
                    String status = rs.getString("status");

                    if (!"ACTIVE".equalsIgnoreCase(status)
                            || storedPassword == null || role == null)
                    {
                        return false;
                    }

                    boolean validPassword;

                    if (dao.PasswordUtil.isHashed(storedPassword))
                    {
                        validPassword = dao.PasswordUtil.verifyPassword(
                                password, storedPassword);
                    }
                    else
                    {
                        // Support existing accounts with legacy plaintext passwords.
                        validPassword = storedPassword.equals(password);

                        if (validPassword)
                        {
                            String hashedPassword =
                                    dao.PasswordUtil.hashPassword(password);

                            try (PreparedStatement update =
                                    connection.prepareStatement(
                                            "UPDATE users SET password = ? WHERE id = ?"))
                            {
                                update.setString(1, hashedPassword);
                                update.setInt(2, id);
                                update.executeUpdate();
                            }
                        }
                    }

                    if (!validPassword)
                    {
                        return false;
                    }

                    User user = new User(
                            id, dbUsername, email, null, role, status);

                    UserSession.setCurrentUser(user);

                    return true;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Authentication Error: " + e.getMessage());
        }

        return false;
    }

    // Get all users
    public List<User> getAllUsers()
    {
        List<User> users = new ArrayList<>();

        if (!UserSession.isAdmin())
        {
            return users;
        }

        String sql = "SELECT id, username, email, role "
                + "FROM users ORDER BY id";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rs = statement.executeQuery())
            {
                while (rs.next())
                {
                    users.add(new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            "",
                            rs.getString("role")
                    ));
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Load Accounts Error: " + e.getMessage());
        }

        return users;
    }

    // Search users
    public List<User> searchUsers(String keyword)
    {
        List<User> users = new ArrayList<>();

        if (!UserSession.isAdmin())
        {
            return users;
        }

        if (keyword == null)
        {
            keyword = "";
        }

        String sql = "SELECT id, username, email, role FROM users "
                + "WHERE username LIKE ? OR email LIKE ? OR role LIKE ? "
                + "ORDER BY id";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                String search = "%" + keyword.trim() + "%";

                statement.setString(1, search);
                statement.setString(2, search);
                statement.setString(3, search);

                try (ResultSet rs = statement.executeQuery())
                {
                    while (rs.next())
                    {
                        users.add(new User(
                                rs.getInt("id"),
                                rs.getString("username"),
                                rs.getString("email"),
                                "",
                                rs.getString("role")
                        ));
                    }
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Search Accounts Error: " + e.getMessage());
        }

        return users;
    }

    // Add user
    public boolean addUser(User user)
    {
        if (!UserSession.isAdmin() || user == null
                || user.getUsername() == null
                || user.getUsername().trim().isEmpty()
                || user.getEmail() == null
                || user.getEmail().trim().isEmpty()
                || user.getPassword() == null
                || user.getPassword().isEmpty()
                || user.getRole() == null
                || user.getRole().trim().isEmpty())
        {
            return false;
        }

        String sql = "INSERT INTO users(username, email, password, role) "
                + "VALUES (?, ?, ?, ?)";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, user.getUsername().trim());
                statement.setString(2, user.getEmail().trim());
                statement.setString(3,
                        dao.PasswordUtil.hashPassword(user.getPassword()));
                statement.setString(4, user.getRole().trim());

                return statement.executeUpdate() > 0;
            }
        }
        catch (Exception e)
        {
            System.out.println("Add Account Error: " + e.getMessage());
            return false;
        }
    }

    // Update user details
    public boolean updateUser(User user)
    {
        if (!UserSession.isAdmin() || user == null
                || user.getId() <= 0
                || user.getUsername() == null
                || user.getUsername().trim().isEmpty()
                || user.getEmail() == null
                || user.getEmail().trim().isEmpty()
                || user.getRole() == null
                || user.getRole().trim().isEmpty())
        {
            return false;
        }

        String sql = "UPDATE users SET username = ?, email = ?, role = ? "
                + "WHERE id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                connection.setAutoCommit(false);

                try
                {
                    String oldRole;

                    try (PreparedStatement check =
                            connection.prepareStatement(
                                    "SELECT role FROM users WHERE id = ?"))
                    {
                        check.setInt(1, user.getId());

                        try (ResultSet rs = check.executeQuery())
                        {
                            if (!rs.next())
                            {
                                connection.rollback();
                                return false;
                            }

                            oldRole = rs.getString("role");
                        }
                    }

                    // Prevent removal of the last administrator.
                    if ("ADMIN".equalsIgnoreCase(oldRole)
                            && !"ADMIN".equalsIgnoreCase(user.getRole()))
                    {
                        try (PreparedStatement count =
                                connection.prepareStatement(
                                        "SELECT COUNT(*) FROM users "
                                        + "WHERE role = 'ADMIN'");
                             ResultSet rs = count.executeQuery())
                        {
                            if (rs.next() && rs.getInt(1) <= 1)
                            {
                                connection.rollback();
                                return false;
                            }
                        }
                    }

                    try (PreparedStatement statement =
                            connection.prepareStatement(sql))
                    {
                        statement.setString(1, user.getUsername().trim());
                        statement.setString(2, user.getEmail().trim());
                        statement.setString(3, user.getRole().trim());
                        statement.setInt(4, user.getId());

                        boolean updated = statement.executeUpdate() > 0;

                        if (updated)
                        {
                            connection.commit();
                        }
                        else
                        {
                            connection.rollback();
                        }

                        return updated;
                    }
                }
                catch (Exception e)
                {
                    connection.rollback();
                    throw e;
                }
                finally
                {
                    connection.setAutoCommit(true);
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Update Account Error: " + e.getMessage());
            return false;
        }
    }

    // Delete user
    public boolean deleteUser(int id)
    {
        if (!UserSession.isAdmin() || id <= 0)
        {
            return false;
        }

        User currentUser = UserSession.getCurrentUser();

        // Prevent an administrator from deleting their own account.
        if (currentUser != null && currentUser.getId() == id)
        {
            return false;
        }

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                connection.setAutoCommit(false);

                try
                {
                    String role;

                    try (PreparedStatement check =
                            connection.prepareStatement(
                                    "SELECT role FROM users WHERE id = ?"))
                    {
                        check.setInt(1, id);

                        try (ResultSet rs = check.executeQuery())
                        {
                            if (!rs.next())
                            {
                                connection.rollback();
                                return false;
                            }

                            role = rs.getString("role");
                        }
                    }

                    // Prevent deletion of the last administrator.
                    if ("ADMIN".equalsIgnoreCase(role))
                    {
                        try (PreparedStatement count =
                                connection.prepareStatement(
                                        "SELECT COUNT(*) FROM users "
                                        + "WHERE role = 'ADMIN'");
                             ResultSet rs = count.executeQuery())
                        {
                            if (rs.next() && rs.getInt(1) <= 1)
                            {
                                connection.rollback();
                                return false;
                            }
                        }
                    }

                    try (PreparedStatement delete =
                            connection.prepareStatement(
                                    "DELETE FROM users WHERE id = ?"))
                    {
                        delete.setInt(1, id);

                        boolean deleted = delete.executeUpdate() > 0;

                        if (deleted)
                        {
                            connection.commit();
                        }
                        else
                        {
                            connection.rollback();
                        }

                        return deleted;
                    }
                }
                catch (Exception e)
                {
                    connection.rollback();
                    throw e;
                }
                finally
                {
                    connection.setAutoCommit(true);
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Delete Account Error: " + e.getMessage());
            return false;
        }
    }

    // Admin updates another user's password
    public boolean updatePassword(int id, String password)
    {
        if (!UserSession.isAdmin()
                || id <= 0
                || password == null
                || password.isEmpty())
        {
            return false;
        }

        String sql = "UPDATE users SET password = ? WHERE id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1,
                        dao.PasswordUtil.hashPassword(password));
                statement.setInt(2, id);

                return statement.executeUpdate() > 0;
            }
        }
        catch (Exception e)
        {
            System.out.println("Update Password Error: " + e.getMessage());
            return false;
        }
    }

    // User changes their own password
    public boolean changeOwnPassword(
            String currentPassword, String newPassword)
    {
        User currentUser = UserSession.getCurrentUser();

        if (currentUser == null
                || currentPassword == null
                || newPassword == null
                || newPassword.isEmpty())
        {
            return false;
        }

        String selectSql = "SELECT password FROM users WHERE id = ?";
        String updateSql = "UPDATE users SET password = ? WHERE id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                String storedPassword;

                try (PreparedStatement select =
                        connection.prepareStatement(selectSql))
                {
                    select.setInt(1, currentUser.getId());

                    try (ResultSet rs = select.executeQuery())
                    {
                        if (!rs.next())
                        {
                            return false;
                        }

                        storedPassword = rs.getString("password");
                    }
                }

                if (storedPassword == null)
                {
                    return false;
                }

                boolean valid;

                if (dao.PasswordUtil.isHashed(storedPassword))
                {
                    valid = dao.PasswordUtil.verifyPassword(
                            currentPassword, storedPassword);
                }
                else
                {
                    valid = storedPassword.equals(currentPassword);
                }

                if (!valid)
                {
                    return false;
                }

                try (PreparedStatement update =
                        connection.prepareStatement(updateSql))
                {
                    update.setString(
                            1, dao.PasswordUtil.hashPassword(newPassword));
                    update.setInt(2, currentUser.getId());

                    return update.executeUpdate() > 0;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Change Own Password Error: "
                    + e.getMessage());
            return false;
        }
    }

    // Get user by ID
    public User getUserById(int id)
    {
        if (!UserSession.isAdmin() || id <= 0)
        {
            return null;
        }

        String sql = "SELECT id, username, email, role "
                + "FROM users WHERE id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setInt(1, id);

                try (ResultSet rs = statement.executeQuery())
                {
                    if (rs.next())
                    {
                        return new User(
                                rs.getInt("id"),
                                rs.getString("username"),
                                rs.getString("email"),
                                "",
                                rs.getString("role")
                        );
                    }
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Get Account Error: " + e.getMessage());
        }

        return null;
    }
}
