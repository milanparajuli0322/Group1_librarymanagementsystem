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
    // LOAD ALL ACCOUNTS
    public List<User> getAllUsers()
    {
        List<User> users = new ArrayList<>();

        if (!UserSession.isAdmin())
        {
            return users;
        }

        String sql = "SELECT id, username, email, role FROM users ORDER BY id";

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

    // SEARCH ACCOUNTS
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

    // ADD ACCOUNT
    public boolean addUser(User user)
    {
        if (!UserSession.isAdmin() || user == null)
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
                        PasswordUtil.hashPassword(user.getPassword()));
                statement.setString(4, user.getRole());

                return statement.executeUpdate() > 0;
            }
        }
        catch (Exception e)
        {
            System.out.println("Add Account Error: " + e.getMessage());
            return false;
        }
    }

    // UPDATE ACCOUNT DETAILS
    public boolean updateUser(User user)
    {
        if (!UserSession.isAdmin() || user == null)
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
                    // Protect the last administrator.
                    String checkSql = "SELECT role FROM users WHERE id = ?";

                    String oldRole;

                    try (PreparedStatement check =
                            connection.prepareStatement(checkSql))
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

                    if ("ADMIN".equalsIgnoreCase(oldRole)
                            && !"ADMIN".equalsIgnoreCase(user.getRole()))
                    {
                        String countSql =
                                "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";

                        try (PreparedStatement count =
                                connection.prepareStatement(countSql);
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
                        statement.setString(3, user.getRole());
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

    // DELETE ACCOUNT
    public boolean deleteUser(int id)
    {
        if (!UserSession.isAdmin())
        {
            return false;
        }

        User currentUser = UserSession.getCurrentUser();

        if (currentUser != null && currentUser.getId() == id)
        {
            return false;
        }

        String checkSql = "SELECT role FROM users WHERE id = ?";
        String countSql = "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'";
        String deleteSql = "DELETE FROM users WHERE id = ?";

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
                            connection.prepareStatement(checkSql))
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

                    if ("ADMIN".equalsIgnoreCase(role))
                    {
                        try (PreparedStatement count =
                                connection.prepareStatement(countSql);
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
                            connection.prepareStatement(deleteSql))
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

    // ADMIN CHANGES ANOTHER ACCOUNT'S PASSWORD
    public boolean updatePassword(int id, String password)
    {
        if (!UserSession.isAdmin() || password == null || password.isEmpty())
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
                statement.setString(1, PasswordUtil.hashPassword(password));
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

    // USER CHANGES THEIR OWN PASSWORD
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

                boolean valid;

                if (PasswordUtil.isHashed(storedPassword))
                {
                    valid = PasswordUtil.verifyPassword(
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
                            1, PasswordUtil.hashPassword(newPassword));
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

    // LOGIN AND PASSWORD VERIFICATION
    public boolean findUser(String username, String password)
    {
        if (username == null || password == null)
        {
            return false;
        }

        String sql = "SELECT id, username, email, password, role "
                + "FROM users WHERE username = ? OR email = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
                statement.setString(1, username.trim());
                statement.setString(2, username.trim());

                int id;
                String dbUsername;
                String email;
                String storedPassword;
                String role;

                try (ResultSet rs = statement.executeQuery())
                {
                    if (!rs.next())
                    {
                        return false;
                    }

                    id = rs.getInt("id");
                    dbUsername = rs.getString("username");
                    email = rs.getString("email");
                    storedPassword = rs.getString("password");
                    role = rs.getString("role");
                }

                boolean valid;

                if (PasswordUtil.isHashed(storedPassword))
                {
                    valid = PasswordUtil.verifyPassword(
                            password, storedPassword);
                }
                else
                {
                    valid = storedPassword != null
                            && storedPassword.equals(password);
                }

                if (!valid)
                {
                    return false;
                }

                // Upgrade an older plain-text password to a secure hash.
                if (!PasswordUtil.isHashed(storedPassword))
                {
                    String updateSql =
                            "UPDATE users SET password = ? WHERE id = ?";

                    try (PreparedStatement update =
                            connection.prepareStatement(updateSql))
                    {
                        update.setString(
                                1, PasswordUtil.hashPassword(password));
                        update.setInt(2, id);
                        update.executeUpdate();
                    }
                }

                User user = new User(
                        id, dbUsername, email, "", role);

                UserSession.setCurrentUser(user);

                return true;
            }
        }
        catch (Exception e)
        {
            System.out.println("Login Error: " + e.getMessage());
            return false;
        }
    }
        // GET ONE ACCOUNT BY ID
    public User getUserById(int id)
    {
        if (!UserSession.isAdmin())
        {
            return null;
        }

        String sql = "SELECT id, username, email, role FROM users WHERE id = ?";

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