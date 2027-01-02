package dao;

import database.Mysqlconnection;
import model.User;
import model.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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

    private final Mysqlconnection db = new Mysqlconnection();

    public boolean findUser(String username, String password)
    {
        if (username == null || password == null
                || username.trim().isEmpty() || password.isEmpty())
        {
            return false;
        }

        String sql = "SELECT id, username, email, password, role, status "
                + "FROM users WHERE username = ? OR email = ?";

        try (Connection conn = db.openConnection())
        {
            int id;
            String dbUser;
            String email;
            String storedPass;
            String role;
            String status;

            try (PreparedStatement ps = conn.prepareStatement(sql))
            {
                ps.setString(1, username.trim());
                ps.setString(2, username.trim());

                try (ResultSet rs = ps.executeQuery())
                {
                    if (!rs.next())
                    {
                        return false;
                    }

                    id = rs.getInt("id");
                    dbUser = rs.getString("username");
                    email = rs.getString("email");
                    storedPass = rs.getString("password");
                    role = rs.getString("role");
                    status = rs.getString("status");
                }
            }

            if (!"ACTIVE".equalsIgnoreCase(status)
                    || storedPass == null || role == null)
            {
                return false;
            }

            boolean ok;

            if (PasswordUtil.isHashed(storedPass))
            {
                ok = PasswordUtil.verifyPassword(password, storedPass);
            }
            else
            {
                ok = storedPass.equals(password);

                if (ok)
                {
                    String hashed = PasswordUtil.hashPassword(password);

                    try (PreparedStatement upd = conn.prepareStatement(
                            "UPDATE users SET password = ? WHERE id = ?"))
                    {
                        upd.setString(1, hashed);
                        upd.setInt(2, id);
                        upd.executeUpdate();
                    }
                }
            }

            if (!ok)
            {
                return false;
            }

            UserSession.setCurrentUser(
                    new User(id, dbUser, email, null, role, status));
            return true;
        }
        catch (Exception e)
        {
            System.out.println("Authentication Error: " + e.getMessage());
            return false;
        }
    }

    public User findActiveUserByEmail(String email)
    {
        if (email == null || email.trim().isEmpty())
        {
            return null;
        }

        String sql = "SELECT id, username, email, role, status FROM users "
                + "WHERE LOWER(email) = LOWER(?) AND status = 'ACTIVE' LIMIT 1";

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            "",
                            rs.getString("role"),
                            rs.getString("status"));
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, PasswordUtil.hashPassword(newPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
        catch (Exception e)
        {
            System.out.println("Change Own Password After Verification Error: " + e.getMessage());
            return false;
        }
    }

    private void ensureLoginAttemptsTable(Connection conn) throws SQLException
    {
        String sql = "CREATE TABLE IF NOT EXISTS login_attempts ("
                + "lock_key VARCHAR(255) PRIMARY KEY, "
                + "failed_attempts INT NOT NULL DEFAULT 0, "
                + "lock_until BIGINT NOT NULL DEFAULT 0"
                + ") ENGINE=InnoDB";

        try (Statement st = conn.createStatement())
        {
            st.executeUpdate(sql);
        }
    }

    private String lockKeyFor(Connection conn, String identifier) throws SQLException
    {
        String normalized = identifier.trim().toLowerCase(Locale.ROOT);

        String sql = "SELECT id FROM users "
                + "WHERE LOWER(username) = ? OR LOWER(email) = ? LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, normalized);
            ps.setString(2, normalized);

            try (ResultSet rs = ps.executeQuery())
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

        try (Connection conn = db.openConnection())
        {
            ensureLoginAttemptsTable(conn);
            conn.setAutoCommit(false);

            try
            {
                String key = lockKeyFor(conn, identifier);
                String sql = "SELECT lock_until FROM login_attempts "
                        + "WHERE lock_key = ? FOR UPDATE";

                long lockUntil = 0;
                boolean hasRecord = false;

                try (PreparedStatement ps = conn.prepareStatement(sql))
                {
                    ps.setString(1, key);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (rs.next())
                        {
                            hasRecord = true;
                            lockUntil = rs.getLong("lock_until");
                        }
                    }
                }

                long now = System.currentTimeMillis();

                if (hasRecord && lockUntil > now)
                {
                    conn.commit();
                    return true;
                }

                if (hasRecord && lockUntil > 0)
                {
                    try (PreparedStatement upd = conn.prepareStatement(
                            "UPDATE login_attempts SET failed_attempts = 0, "
                            + "lock_until = 0 WHERE lock_key = ?"))
                    {
                        upd.setString(1, key);
                        upd.executeUpdate();
                    }
                }

                conn.commit();
                return false;
            }
            catch (Exception e)
            {
                conn.rollback();
                throw e;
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

        try (Connection conn = db.openConnection())
        {
            ensureLoginAttemptsTable(conn);

            String key = lockKeyFor(conn, identifier);
            String sql = "SELECT lock_until FROM login_attempts WHERE lock_key = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql))
            {
                ps.setString(1, key);

                try (ResultSet rs = ps.executeQuery())
                {
                    if (rs.next())
                    {
                        long remaining = rs.getLong("lock_until")
                                - System.currentTimeMillis();

                        return remaining > 0 ? (remaining + 999) / 1000 : 0;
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

        try (Connection conn = db.openConnection())
        {
            ensureLoginAttemptsTable(conn);
            conn.setAutoCommit(false);

            try
            {
                String key = lockKeyFor(conn, identifier);

                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT IGNORE INTO login_attempts "
                        + "(lock_key, failed_attempts, lock_until) "
                        + "VALUES (?, 0, 0)"))
                {
                    ins.setString(1, key);
                    ins.executeUpdate();
                }

                int failed;
                long lockUntil;

                try (PreparedStatement sel = conn.prepareStatement(
                        "SELECT failed_attempts, lock_until FROM login_attempts "
                        + "WHERE lock_key = ? FOR UPDATE"))
                {
                    sel.setString(1, key);

                    try (ResultSet rs = sel.executeQuery())
                    {
                        if (!rs.next())
                        {
                            conn.rollback();
                            return;
                        }

                        failed = rs.getInt("failed_attempts");
                        lockUntil = rs.getLong("lock_until");
                    }
                }

                long now = System.currentTimeMillis();

                if (lockUntil > now)
                {
                    conn.commit();
                    return;
                }

                if (lockUntil > 0)
                {
                    failed = 0;
                }

                failed++;
                long newLock = failed >= MAX_LOGIN_ATTEMPTS
                        ? now + LOGIN_LOCK_TIME : 0;

                try (PreparedStatement upd = conn.prepareStatement(
                        "UPDATE login_attempts SET failed_attempts = ?, "
                        + "lock_until = ? WHERE lock_key = ?"))
                {
                    upd.setInt(1, failed);
                    upd.setLong(2, newLock);
                    upd.setString(3, key);
                    upd.executeUpdate();
                }

                conn.commit();
            }
            catch (Exception e)
            {
                conn.rollback();
                throw e;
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

        try (Connection conn = db.openConnection())
        {
            ensureLoginAttemptsTable(conn);

            String key = lockKeyFor(conn, identifier);

            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM login_attempts WHERE lock_key = ?"))
            {
                ps.setString(1, key);
                ps.executeUpdate();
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                users.add(readUser(rs));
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    users.add(readUser(rs));
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Search Accounts Error: " + e.getMessage());
        }

        return users;
    }

    private User readUser(ResultSet rs) throws SQLException
    {
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("email"),
                "",
                rs.getString("role"),
                rs.getString("status"));
    }

    public boolean addUser(User user)
    {
        if (!UserSession.isAdmin() || user == null
                || !isValidUsername(user.getUsername())
                || !isValidEmail(user.getEmail())
                || !isValidPassword(user.getPassword())
                || !isValidRole(user.getRole()))
        {
            return false;
        }

        String sql = "INSERT INTO users(username, email, password, role, status) "
                + "VALUES (?, ?, ?, ?, 'ACTIVE')";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                lockAllUsers(conn);

                try (PreparedStatement ps = conn.prepareStatement(sql))
                {
                    ps.setString(1, user.getUsername().trim());
                    ps.setString(2, user.getEmail().trim());
                    ps.setString(3, PasswordUtil.hashPassword(user.getPassword()));
                    ps.setString(4, user.getRole().trim().toUpperCase());

                    boolean added = ps.executeUpdate() > 0;

                    if (added)
                    {
                        conn.commit();

                        ActivityLogDAO.log(
                                "ACCOUNT_CREATED",
                                "Created account '" + user.getUsername().trim()
                                        + "' | Email: " + user.getEmail().trim()
                                        + " | Role: "
                                        + user.getRole().trim().toUpperCase()
                                        + " | Status: ACTIVE");
                    }
                    else
                    {
                        conn.rollback();
                    }

                    return added;
                }
            }
            catch (Exception e)
            {
                conn.rollback();
                throw e;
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
        if (!UserSession.isAdmin() || user == null
                || user.getId() <= 0
                || !isValidUsername(user.getUsername())
                || !isValidEmail(user.getEmail())
                || !isValidStatus(user.getStatus()))
        {
            return false;
        }

        User current = UserSession.getCurrentUser();

        if (current != null && current.getId() == user.getId()
                && user.getStatus().equalsIgnoreCase("INACTIVE"))
        {
            return false;
        }

        String sql = "UPDATE users SET username = ?, email = ?, status = ? WHERE id = ?";

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                lockAllUsers(conn);

                String oldRole;
                String oldStatus;
                String oldUsername;
                String oldEmail;

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT username, email, role, status FROM users WHERE id = ?"))
                {
                    ps.setInt(1, user.getId());

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (!rs.next())
                        {
                            conn.rollback();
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
                    if (countActiveAdmins(conn) <= 1)
                    {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sql))
                {
                    ps.setString(1, user.getUsername().trim());
                    ps.setString(2, user.getEmail().trim());
                    ps.setString(3, user.getStatus().toUpperCase());
                    ps.setInt(4, user.getId());

                    boolean updated = ps.executeUpdate() > 0;

                    if (updated)
                    {
                        conn.commit();

                        StringBuilder diff = new StringBuilder();

                        noteChange(diff, "Username", oldUsername, user.getUsername().trim());
                        noteChange(diff, "Email", oldEmail, user.getEmail().trim());
                        noteChange(diff, "Status", oldStatus, user.getStatus().toUpperCase());

                        ActivityLogDAO.log(
                                "ACCOUNT_UPDATED",
                                "Updated account ID " + user.getId()
                                        + " ('" + oldUsername + "')"
                                        + (diff.length() == 0
                                                ? " — No field values changed."
                                                : " — Changes: " + diff));
                    }
                    else
                    {
                        conn.rollback();
                    }

                    return updated;
                }
            }
            catch (Exception e)
            {
                conn.rollback();
                throw e;
            }
        }
        catch (Exception e)
        {
            System.out.println("Update Account Error: " + e.getMessage());
            return false;
        }
    }

    private void noteChange(StringBuilder buf, String field, String oldVal, String newVal)
    {
        String a = oldVal == null ? "" : oldVal.trim();
        String b = newVal == null ? "" : newVal.trim();

        if (!a.equals(b))
        {
            if (buf.length() > 0)
            {
                buf.append("; ");
            }

            buf.append(field).append(" changed from '").append(a)
                    .append("' to '").append(b).append("'");
        }
    }

    public boolean deleteUser(int id)
    {
        if (!UserSession.isAdmin() || id <= 0)
        {
            return false;
        }

        User current = UserSession.getCurrentUser();

        if (current != null && current.getId() == id)
        {
            return false;
        }

        try (Connection conn = db.openConnection())
        {
            conn.setAutoCommit(false);

            try
            {
                lockAllUsers(conn);

                String role;
                String status;
                String username;
                String email;

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT username, email, role, status FROM users WHERE id = ?"))
                {
                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery())
                    {
                        if (!rs.next())
                        {
                            conn.rollback();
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
                        && countActiveAdmins(conn) <= 1)
                {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement del = conn.prepareStatement(
                        "DELETE FROM users WHERE id = ?"))
                {
                    del.setInt(1, id);

                    boolean deleted = del.executeUpdate() > 0;

                    if (deleted)
                    {
                        conn.commit();

                        ActivityLogDAO.log(
                                "ACCOUNT_DELETED",
                                "Deleted account '" + username
                                        + "' (ID: " + id
                                        + ", Email: " + email
                                        + ", Role: " + role + ")");
                    }
                    else
                    {
                        conn.rollback();
                    }

                    return deleted;
                }
            }
            catch (Exception e)
            {
                conn.rollback();
                throw e;
            }
        }
        catch (Exception e)
        {
            System.out.println("Delete Account Error: " + e.getMessage());
            return false;
        }
    }

    public boolean changeOwnPassword(String currentPassword, String newPassword)
    {
        User current = UserSession.getCurrentUser();

        if (current == null
                || currentPassword == null || currentPassword.isEmpty()
                || !isValidPassword(newPassword)
                || currentPassword.equals(newPassword))
        {
            return false;
        }

        String selectSql = "SELECT password FROM users WHERE id = ?";
        String updateSql = "UPDATE users SET password = ? WHERE id = ?";

        try (Connection conn = db.openConnection())
        {
            String stored;

            try (PreparedStatement ps = conn.prepareStatement(selectSql))
            {
                ps.setInt(1, current.getId());

                try (ResultSet rs = ps.executeQuery())
                {
                    if (!rs.next())
                    {
                        return false;
                    }

                    stored = rs.getString("password");
                }
            }

            if (stored == null)
            {
                return false;
            }

            boolean ok = PasswordUtil.isHashed(stored)
                    ? PasswordUtil.verifyPassword(currentPassword, stored)
                    : stored.equals(currentPassword);

            if (!ok)
            {
                return false;
            }

            try (PreparedStatement upd = conn.prepareStatement(updateSql))
            {
                upd.setString(1, PasswordUtil.hashPassword(newPassword));
                upd.setInt(2, current.getId());

                boolean changed = upd.executeUpdate() > 0;

                if (changed)
                {
                    ActivityLogDAO.log(
                            "PASSWORD_CHANGED",
                            "User '" + current.getUsername()
                                    + "' changed their own password");
                }

                return changed;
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

        try (Connection conn = db.openConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    return readUser(rs);
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Get Account Error: " + e.getMessage());
        }

        return null;
    }

    private void lockAllUsers(Connection conn) throws SQLException
    {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id FROM users ORDER BY id FOR UPDATE"))
        {
            while (rs.next())
            {
                rs.getInt("id");
            }
        }
    }

    private int countActiveAdmins(Connection conn) throws SQLException
    {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) FROM users WHERE role = 'ADMIN' AND status = 'ACTIVE'"))
        {
            return rs.next() ? rs.getInt(1) : 0;
        }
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

        boolean upper = false, lower = false, digit = false;

        for (char c : password.toCharArray())
        {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
        }

        return upper && lower && digit;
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
