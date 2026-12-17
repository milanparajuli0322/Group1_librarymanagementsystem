package dao;

import database.Mysqlconnection;
import model.User;
import model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class UserDAO
{
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final int MAX_LOGIN_ATTEMPTS = 10;
    private static final long LOGIN_LOCK_TIME = 5 * 60 * 1000;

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

            try (Connection connection = mysql.openConnection())
            {
                int id;
                String dbUsername;
                String email;
                String storedPassword;
                String role;
                String status;

                try (PreparedStatement statement = connection.prepareStatement(sql))
                {
                    statement.setString(1, username.trim());
                    statement.setString(2, username.trim());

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
                        status = rs.getString("status");
                    }
                }

                if (!"ACTIVE".equalsIgnoreCase(status)
                        || storedPassword == null || role == null)
                {
                    return false;
                }

                boolean validPassword;

                if (PasswordUtil.isHashed(storedPassword))
                {
                    validPassword = PasswordUtil.verifyPassword(
                            password, storedPassword);
                }
                else
                {
                    validPassword = storedPassword.equals(password);

                    if (validPassword)
                    {
                        String hashedPassword =
                                PasswordUtil.hashPassword(password);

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
        catch (Exception e)
        {
            System.out.println("Authentication Error: " + e.getMessage());
        }

        return false;
    }

    public User findActiveUserByEmail(String email)
    {
        if (email == null || email.trim().isEmpty())
        {
            return null;
        }

        String sql = "SELECT id, username, email, role, status FROM users "
                + "WHERE LOWER(email) = LOWER(?) AND status = 'ACTIVE' LIMIT 1";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, email.trim());

            try (ResultSet rs = statement.executeQuery())
            {
                if (rs.next())
                {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            "",
                            rs.getString("role"),
                            rs.getString("status")
                    );
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Find User By Email Error: " + e.getMessage());
        }

        return null;
    }

    public boolean changeOwnPasswordAfterVerification(int userId, String newPassword)
    {
        if (userId <= 0 || !isValidPassword(newPassword))
        {
            return false;
        }

        String sql = "UPDATE users SET password = ? WHERE id = ?";

        Mysqlconnection mysql = new Mysqlconnection();

        try (Connection connection = mysql.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql))
        {
            statement.setString(1, PasswordUtil.hashPassword(newPassword));
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        }
        catch (Exception e)
        {
            System.out.println("Change Own Password After Verification Error: " + e.getMessage());
            return false;
        }
    }

    private void ensureLoginAttemptsTable(Connection connection)
            throws Exception
    {
        String sql = "CREATE TABLE IF NOT EXISTS login_attempts ("
                + "lock_key VARCHAR(255) PRIMARY KEY, "
                + "failed_attempts INT NOT NULL DEFAULT 0, "
                + "lock_until BIGINT NOT NULL DEFAULT 0"
                + ") ENGINE=InnoDB";

        try (PreparedStatement statement =
                connection.prepareStatement(sql))
        {
            statement.executeUpdate();
        }
    }

    private String getLoginLockKey(
            Connection connection, String identifier) throws Exception
    {
        String normalized =
                identifier.trim().toLowerCase(Locale.ROOT);

        String sql = "SELECT id FROM users "
                + "WHERE LOWER(username) = ? OR LOWER(email) = ? "
                + "LIMIT 1";

        try (PreparedStatement statement =
                connection.prepareStatement(sql))
        {
            statement.setString(1, normalized);
            statement.setString(2, normalized);

            try (ResultSet rs = statement.executeQuery())
            {
                if (rs.next())
                {
                    return "USER:" + rs.getInt("id");
                }
            }
        }

        return "IDENTIFIER:" + normalized;
    }

    public boolean isLoginLocked(String identifier)
    {
        if (identifier == null || identifier.trim().isEmpty())
        {
            return false;
        }

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                ensureLoginAttemptsTable(connection);
                connection.setAutoCommit(false);

                try
                {
                    String key = getLoginLockKey(connection, identifier);

                    String sql = "SELECT lock_until FROM login_attempts "
                            + "WHERE lock_key = ? FOR UPDATE";

                    long lockUntil = 0;
                    boolean recordExists = false;

                    try (PreparedStatement statement =
                            connection.prepareStatement(sql))
                    {
                        statement.setString(1, key);

                        try (ResultSet rs = statement.executeQuery())
                        {
                            if (rs.next())
                            {
                                recordExists = true;
                                lockUntil = rs.getLong("lock_until");
                            }
                        }
                    }

                    long now = System.currentTimeMillis();

                    if (recordExists && lockUntil > now)
                    {
                        connection.commit();
                        return true;
                    }

                    if (recordExists && lockUntil > 0)
                    {
                        String updateSql = "UPDATE login_attempts "
                                + "SET failed_attempts = 0, lock_until = 0 "
                                + "WHERE lock_key = ?";

                        try (PreparedStatement update =
                                connection.prepareStatement(updateSql))
                        {
                            update.setString(1, key);
                            update.executeUpdate();
                        }
                    }

                    connection.commit();
                    return false;
                }
                catch (Exception e)
                {
                    connection.rollback();
                    throw e;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Login Lock Check Error: " + e.getMessage());
            return true;
        }
    }

    public long getLoginLockRemainingSeconds(String identifier)
    {
        if (identifier == null || identifier.trim().isEmpty())
        {
            return 0;
        }

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                ensureLoginAttemptsTable(connection);

                String key = getLoginLockKey(connection, identifier);

                String sql = "SELECT lock_until FROM login_attempts "
                        + "WHERE lock_key = ?";

                try (PreparedStatement statement =
                        connection.prepareStatement(sql))
                {
                    statement.setString(1, key);

                    try (ResultSet rs = statement.executeQuery())
                    {
                        if (rs.next())
                        {
                            long remaining = rs.getLong("lock_until")
                                    - System.currentTimeMillis();

                            return remaining > 0
                                    ? (remaining + 999) / 1000
                                    : 0;
                        }
                    }
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Login Lock Time Error: " + e.getMessage());
        }

        return 0;
    }

    public void recordFailedLoginAttempt(String identifier)
    {
        if (identifier == null || identifier.trim().isEmpty())
        {
            return;
        }

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                ensureLoginAttemptsTable(connection);
                connection.setAutoCommit(false);

                try
                {
                    String key = getLoginLockKey(connection, identifier);

                    String insertSql = "INSERT IGNORE INTO login_attempts "
                            + "(lock_key, failed_attempts, lock_until) "
                            + "VALUES (?, 0, 0)";

                    try (PreparedStatement insert =
                            connection.prepareStatement(insertSql))
                    {
                        insert.setString(1, key);
                        insert.executeUpdate();
                    }

                    int failedAttempts;
                    long lockUntil;

                    String selectSql = "SELECT failed_attempts, lock_until "
                            + "FROM login_attempts WHERE lock_key = ? FOR UPDATE";

                    try (PreparedStatement select =
                            connection.prepareStatement(selectSql))
                    {
                        select.setString(1, key);

                        try (ResultSet rs = select.executeQuery())
                        {
                            if (!rs.next())
                            {
                                connection.rollback();
                                return;
                            }

                            failedAttempts = rs.getInt("failed_attempts");
                            lockUntil = rs.getLong("lock_until");
                        }
                    }

                    long now = System.currentTimeMillis();

                    if (lockUntil > now)
                    {
                        connection.commit();
                        return;
                    }

                    if (lockUntil > 0)
                    {
                        failedAttempts = 0;
                    }

                    failedAttempts++;

                    long newLockUntil =
                            failedAttempts >= MAX_LOGIN_ATTEMPTS
                            ? now + LOGIN_LOCK_TIME
                            : 0;

                    String updateSql = "UPDATE login_attempts "
                            + "SET failed_attempts = ?, lock_until = ? "
                            + "WHERE lock_key = ?";

                    try (PreparedStatement update =
                            connection.prepareStatement(updateSql))
                    {
                        update.setInt(1, failedAttempts);
                        update.setLong(2, newLockUntil);
                        update.setString(3, key);
                        update.executeUpdate();
                    }

                    connection.commit();
                }
                catch (Exception e)
                {
                    connection.rollback();
                    throw e;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Record Failed Login Error: " + e.getMessage());
        }
    }

    public void clearLoginAttempts(String identifier)
    {
        if (identifier == null || identifier.trim().isEmpty())
        {
            return;
        }

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                ensureLoginAttemptsTable(connection);

                String key = getLoginLockKey(connection, identifier);

                String sql = "DELETE FROM login_attempts WHERE lock_key = ?";

                try (PreparedStatement statement =
                        connection.prepareStatement(sql))
                {
                    statement.setString(1, key);
                    statement.executeUpdate();
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Clear Login Attempts Error: " + e.getMessage());
        }
    }

    public List<User> getAllUsers()
    {
        List<User> users = new ArrayList<>();

        if (!UserSession.isAdmin())
        {
            return users;
        }

        String sql = "SELECT id, username, email, role, status "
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
                            rs.getString("role"),
                            rs.getString("status")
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

    public List<User> searchUsers(String keyword)
    {
        List<User> users = new ArrayList<>();

        if (!UserSession.isAdmin())
        {
            return users;
        }

        String sql = "SELECT id, username, email, role, status FROM users "
                + "WHERE username LIKE ? OR email LIKE ? OR role LIKE ? "
                + "ORDER BY id";

        String search = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection();
                 PreparedStatement statement = connection.prepareStatement(sql))
            {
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
                                rs.getString("role"),
                                rs.getString("status")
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

    public boolean addUser(User user)
    {
        if (!UserSession.isAdmin()
                || user == null
                || !isValidUsername(user.getUsername())
                || !isValidEmail(user.getEmail())
                || !isValidPassword(user.getPassword())
                || !isValidRole(user.getRole()))
        {
            return false;
        }

        String sql = "INSERT INTO users(username, email, password, role, status) "
                + "VALUES (?, ?, ?, ?, 'ACTIVE')";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                connection.setAutoCommit(false);

                try
                {
                    lockAllUsers(connection);

                    try (PreparedStatement statement =
                            connection.prepareStatement(sql))
                    {
                        statement.setString(1, user.getUsername().trim());
                        statement.setString(2, user.getEmail().trim());
                        statement.setString(
                                3, PasswordUtil.hashPassword(user.getPassword()));
                        statement.setString(
                                4, user.getRole().trim().toUpperCase());

                        boolean added = statement.executeUpdate() > 0;

                        if (added)
                        {
                            connection.commit();

                            ActivityLogDAO.log(
                                    "ACCOUNT_CREATED",
                                    "Created account '" + user.getUsername().trim()
                                            + "' | Email: " + user.getEmail().trim()
                                            + " | Role: "
                                            + user.getRole().trim().toUpperCase()
                                            + " | Status: ACTIVE"
                            );
                        }
                        else
                        {
                            connection.rollback();
                        }

                        return added;
                    }
                }
                catch (Exception e)
                {
                    connection.rollback();
                    throw e;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Add Account Error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateUser(User user)
    {
        if (!UserSession.isAdmin()
                || user == null
                || user.getId() <= 0
                || !isValidUsername(user.getUsername())
                || !isValidEmail(user.getEmail())
                || !isValidStatus(user.getStatus()))
        {
            return false;
        }

        User currentUser = UserSession.getCurrentUser();

        if (currentUser != null
                && currentUser.getId() == user.getId()
                && user.getStatus().equalsIgnoreCase("INACTIVE"))
        {
            return false;
        }

        String sql = "UPDATE users SET username = ?, email = ?, status = ? WHERE id = ?";

        try
        {
            Mysqlconnection mysql = new Mysqlconnection();

            try (Connection connection = mysql.openConnection())
            {
                connection.setAutoCommit(false);

                try
                {
                    lockAllUsers(connection);

                    String oldRole;
                    String oldStatus;
                    String oldUsername;
                    String oldEmail;

                    try (PreparedStatement check =
                            connection.prepareStatement(
                                    "SELECT username, email, role, status FROM users WHERE id = ?"))
                    {
                        check.setInt(1, user.getId());

                        try (ResultSet rs = check.executeQuery())
                        {
                            if (!rs.next())
                            {
                                connection.rollback();
                                return false;
                            }

                            oldUsername = rs.getString("username");
                            oldEmail = rs.getString("email");
                            oldRole = rs.getString("role");
                            oldStatus = rs.getString("status");
                        }
                    }

                    if ("ADMIN".equalsIgnoreCase(oldRole)
                            && "ACTIVE".equalsIgnoreCase(oldStatus)
                            && user.getStatus().equalsIgnoreCase("INACTIVE"))
                    {
                        if (countActiveAdmins(connection) <= 1)
                        {
                            connection.rollback();
                            return false;
                        }
                    }

                    try (PreparedStatement statement =
                            connection.prepareStatement(sql))
                    {
                        statement.setString(1, user.getUsername().trim());
                        statement.setString(2, user.getEmail().trim());
                        statement.setString(3, user.getStatus().toUpperCase());
                        statement.setInt(4, user.getId());

                        boolean updated = statement.executeUpdate() > 0;

                        if (updated)
                        {
                            connection.commit();

                            StringBuilder changes = new StringBuilder();

                            appendChange(changes, "Username", oldUsername, user.getUsername().trim());
                            appendChange(changes, "Email", oldEmail, user.getEmail().trim());
                            appendChange(changes, "Status", oldStatus, user.getStatus().toUpperCase());

                            ActivityLogDAO.log(
                                    "ACCOUNT_UPDATED",
                                    "Updated account ID " + user.getId()
                                            + " ('" + oldUsername + "')"
                                            + (changes.length() == 0
                                                    ? " — No field values changed."
                                                    : " — Changes: " + changes)
                            );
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
            }
        }
        catch (Exception e)
        {
            System.out.println("Update Account Error: " + e.getMessage());
            return false;
        }
    }

    private void appendChange(StringBuilder changes, String field, String oldValue, String newValue)
    {
        String oldSafe = oldValue == null ? "" : oldValue.trim();
        String newSafe = newValue == null ? "" : newValue.trim();

        if (!oldSafe.equals(newSafe))
        {
            if (changes.length() > 0)
            {
                changes.append("; ");
            }

            changes.append(field)
                    .append(" changed from '")
                    .append(oldSafe)
                    .append("' to '")
                    .append(newSafe)
                    .append("'");
        }
    }

    public boolean deleteUser(int id)
    {
        if (!UserSession.isAdmin() || id <= 0)
        {
            return false;
        }

        User currentUser = UserSession.getCurrentUser();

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
                    lockAllUsers(connection);

                    String role;
                    String status;
                    String username;
                    String email;

                    try (PreparedStatement check =
                            connection.prepareStatement(
                                    "SELECT username, email, role, status FROM users WHERE id = ?"))
                    {
                        check.setInt(1, id);

                        try (ResultSet rs = check.executeQuery())
                        {
                            if (!rs.next())
                            {
                                connection.rollback();
                                return false;
                            }

                            username = rs.getString("username");
                            email = rs.getString("email");
                            role = rs.getString("role");
                            status = rs.getString("status");
                        }
                    }

                    if ("ADMIN".equalsIgnoreCase(role)
                            && "ACTIVE".equalsIgnoreCase(status)
                            && countActiveAdmins(connection) <= 1)
                    {
                        connection.rollback();
                        return false;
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

                            ActivityLogDAO.log(
                                    "ACCOUNT_DELETED",
                                    "Deleted account '" + username
                                            + "' (ID: " + id
                                            + ", Email: " + email
                                            + ", Role: " + role
                                            + ")"
                            );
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
            }
        }
        catch (Exception e)
        {
            System.out.println("Delete Account Error: " + e.getMessage());
            return false;
        }
    }

    public boolean changeOwnPassword(
            String currentPassword, String newPassword)
    {
        User currentUser = UserSession.getCurrentUser();

        if (currentUser == null
                || currentPassword == null
                || currentPassword.isEmpty()
                || !isValidPassword(newPassword)
                || currentPassword.equals(newPassword))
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

                    boolean changed = update.executeUpdate() > 0;

                    if (changed)
                    {
                        ActivityLogDAO.log(
                                "PASSWORD_CHANGED",
                                "User '" + currentUser.getUsername()
                                        + "' changed their own password"
                        );
                    }

                    return changed;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Change Own Password Error: " + e.getMessage());
            return false;
        }
    }

    public User getUserById(int id)
    {
        if (!UserSession.isAdmin() || id <= 0)
        {
            return null;
        }

        String sql = "SELECT id, username, email, role, status "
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
                                rs.getString("role"),
                                rs.getString("status")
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

    private void lockAllUsers(Connection connection) throws Exception
    {
        String sql = "SELECT id FROM users ORDER BY id FOR UPDATE";

        try (PreparedStatement statement =
                connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery())
        {
            while (rs.next())
            {
                rs.getInt("id");
            }
        }
    }

    private int countActiveAdmins(Connection connection) throws Exception
    {
        String sql = "SELECT COUNT(*) FROM users "
                + "WHERE role = 'ADMIN' AND status = 'ACTIVE'";

        try (PreparedStatement statement =
                connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery())
        {
            if (rs.next())
            {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    private boolean isValidUsername(String username)
    {
        return username != null
                && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    private boolean isValidEmail(String email)
    {
        return email != null
                && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    private boolean isValidPassword(String password)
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

    private boolean isValidRole(String role)
    {
        return role != null
                && (role.equalsIgnoreCase("ADMIN")
                || role.equalsIgnoreCase("LIBRARIAN"));
    }

    private boolean isValidStatus(String status)
    {
        return status != null
                && (status.equalsIgnoreCase("ACTIVE")
                || status.equalsIgnoreCase("INACTIVE"));
    }
}
