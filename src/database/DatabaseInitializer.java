package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;

import dao.PasswordUtil;

public class DatabaseInitializer
{
    public static void initialize()
    {
        Mysqlconnection mysql = new Mysqlconnection();

        try
        {
            try (Connection connection = mysql.openConnection("db.url");
                 Statement statement = connection.createStatement())
            {
                statement.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS librarymanagementsystem"
                );
            }

            try (Connection connection = mysql.openConnection("db.database"))
            {
                try (Statement statement = connection.createStatement())
                {
                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS books ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "title VARCHAR(255) NOT NULL, "
                        + "author VARCHAR(255) NOT NULL, "
                        + "isbn VARCHAR(50) UNIQUE NOT NULL, "
                        + "category VARCHAR(100) NOT NULL, "
                        + "publication_date DATE, "
                        + "quantity INT NOT NULL, "
                        + "status VARCHAR(50) DEFAULT 'Available', "
                        + "shelf VARCHAR(50) NOT NULL DEFAULT '', "
                        + "rack VARCHAR(50) NOT NULL DEFAULT '', "
                        + "section VARCHAR(50) NOT NULL DEFAULT ''"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS membership_types ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "name VARCHAR(100) NOT NULL UNIQUE, "
                        + "borrow_limit INT NOT NULL, "
                        + "loan_days INT NOT NULL"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS members ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "member_id VARCHAR(30) UNIQUE, "
                        + "name VARCHAR(100) NOT NULL, "
                        + "email VARCHAR(150) NOT NULL UNIQUE, "
                        + "phone VARCHAR(20) NOT NULL, "
                        + "address VARCHAR(255) NOT NULL DEFAULT '', "
                        + "membership_id INT NOT NULL, "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "CONSTRAINT fk_member_membership "
                        + "FOREIGN KEY (membership_id) "
                        + "REFERENCES membership_types(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS book_reports ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "book_id INT NOT NULL, "
                        + "borrowing_id INT NULL, "
                        + "member_id INT NULL, "
                        + "report_type VARCHAR(20) NOT NULL, "
                        + "quantity INT NOT NULL, "
                        + "report_date DATE NOT NULL, "
                        + "description VARCHAR(255), "
                        + "FOREIGN KEY (book_id) REFERENCES books(id)"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS users ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "username VARCHAR(100) UNIQUE NOT NULL, "
                        + "email VARCHAR(100) UNIQUE NOT NULL, "
                        + "password VARCHAR(255) NOT NULL, "
                        + "role VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN', "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS activity_logs ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "user_id INT NULL, "
                        + "username VARCHAR(100) NOT NULL, "
                        + "action VARCHAR(100) NOT NULL, "
                        + "details TEXT, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS application_settings ("
                        + "setting_key VARCHAR(100) PRIMARY KEY, "
                        + "setting_value VARCHAR(255) NOT NULL"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS login_attempts ("
                        + "lock_key VARCHAR(255) PRIMARY KEY, "
                        + "failed_attempts INT NOT NULL DEFAULT 0, "
                        + "lock_until BIGINT NOT NULL DEFAULT 0"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS borrowings ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "member_id INT NOT NULL, "
                        + "book_id INT NOT NULL, "
                        + "borrow_date DATE NOT NULL, "
                        + "due_date DATE NOT NULL, "
                        + "returned_at DATE NULL, "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'BORROWED', "
                        + "renewal_count INT NOT NULL DEFAULT 0, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "CONSTRAINT fk_borrowing_member "
                        + "FOREIGN KEY (member_id) REFERENCES members(id) "
                        + "ON DELETE RESTRICT ON UPDATE CASCADE, "
                        + "CONSTRAINT fk_borrowing_book "
                        + "FOREIGN KEY (book_id) REFERENCES books(id) "
                        + "ON DELETE RESTRICT ON UPDATE CASCADE, "
                        + "INDEX idx_borrowing_member_status (member_id, status), "
                        + "INDEX idx_borrowing_book_status (book_id, status), "
                        + "INDEX idx_borrowing_due_date (due_date)"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS categories ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "name VARCHAR(100) NOT NULL UNIQUE, "
                        + "description VARCHAR(255) NOT NULL DEFAULT ''"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS reservations ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "member_id INT NOT NULL, "
                        + "book_id INT NOT NULL, "
                        + "reserved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', "
                        + "CONSTRAINT fk_reservation_member "
                        + "FOREIGN KEY (member_id) REFERENCES members(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT, "
                        + "CONSTRAINT fk_reservation_book "
                        + "FOREIGN KEY (book_id) REFERENCES books(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT, "
                        + "INDEX idx_reservation_member_book_status "
                        + "(member_id, book_id, status)"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS fines ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "member_id INT NOT NULL, "
                        + "borrowing_id INT NULL, "
                        + "overdue_borrowing_id INT NULL, "
                        + "overdue_days_charged INT NOT NULL DEFAULT 0, "
                        + "report_id INT NULL, "
                        + "reason VARCHAR(30) NOT NULL, "
                        + "total_amount DECIMAL(10,2) NOT NULL, "
                        + "paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00, "
                        + "status VARCHAR(20) NOT NULL DEFAULT 'UNPAID', "
                        + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                        + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP "
                        + "ON UPDATE CURRENT_TIMESTAMP, "
                        + "CONSTRAINT fk_fine_member "
                        + "FOREIGN KEY (member_id) REFERENCES members(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT, "
                        + "CONSTRAINT fk_fine_borrowing "
                        + "FOREIGN KEY (borrowing_id) REFERENCES borrowings(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT, "
                        + "CONSTRAINT fk_fine_overdue_borrowing "
                        + "FOREIGN KEY (overdue_borrowing_id) REFERENCES borrowings(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT, "
                        + "CONSTRAINT fk_fine_report "
                        + "FOREIGN KEY (report_id) REFERENCES book_reports(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT, "
                        + "UNIQUE KEY uq_fine_borrowing (borrowing_id), "
                        + "UNIQUE KEY uq_fine_overdue_borrowing (overdue_borrowing_id), "
                        + "UNIQUE KEY uq_fine_report (report_id), "
                        + "INDEX idx_fine_member (member_id), "
                        + "INDEX idx_fine_status (status)"
                        + ") ENGINE=InnoDB"
                    );

                    statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS fine_payments ("
                        + "id INT PRIMARY KEY AUTO_INCREMENT, "
                        + "fine_id INT NOT NULL, "
                        + "amount DECIMAL(10,2) NOT NULL, "
                        + "payment_method VARCHAR(50) NOT NULL, "
                        + "reference VARCHAR(100) NULL, "
                        + "notes VARCHAR(255) NULL, "
                        + "recorded_by INT NULL, "
                        + "recorded_by_username VARCHAR(100) NOT NULL DEFAULT 'SYSTEM', "
                        + "payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                        + "CONSTRAINT fk_payment_fine "
                        + "FOREIGN KEY (fine_id) REFERENCES fines(id) "
                        + "ON UPDATE CASCADE ON DELETE RESTRICT, "
                        + "INDEX idx_payment_fine (fine_id), "
                        + "INDEX idx_payment_date (payment_date)"
                        + ") ENGINE=InnoDB"
                    );
                }

                addColumnIfMissing(
                    connection,
                    "borrowings",
                    "renewal_count",
                    "ALTER TABLE borrowings "
                    + "ADD COLUMN renewal_count INT NOT NULL DEFAULT 0"
                );

                addColumnIfMissing(
                    connection,
                    "fines",
                    "overdue_borrowing_id",
                    "ALTER TABLE fines "
                    + "ADD COLUMN overdue_borrowing_id INT NULL"
                );

                addColumnIfMissing(
                    connection,
                    "fines",
                    "overdue_days_charged",
                    "ALTER TABLE fines "
                    + "ADD COLUMN overdue_days_charged INT NOT NULL DEFAULT 0"
                );

                try (Statement statement = connection.createStatement())
                {
                    statement.executeUpdate(
                        "UPDATE fines SET overdue_days_charged = "
                        + "FLOOR(total_amount / 100) "
                        + "WHERE reason = 'OVERDUE' "
                        + "AND overdue_days_charged = 0 "
                        + "AND total_amount > 0"
                    );
                }

                addForeignKeyIfMissing(
                    connection,
                    "fines",
                    "fk_fine_overdue_borrowing",
                    "ALTER TABLE fines "
                    + "ADD CONSTRAINT fk_fine_overdue_borrowing "
                    + "FOREIGN KEY (overdue_borrowing_id) "
                    + "REFERENCES borrowings(id) "
                    + "ON UPDATE CASCADE ON DELETE RESTRICT"
                );

                addUniqueKeyIfMissing(
                    connection,
                    "fines",
                    "uq_fine_overdue_borrowing",
                    "ALTER TABLE fines "
                    + "ADD UNIQUE KEY uq_fine_overdue_borrowing "
                    + "(overdue_borrowing_id)"
                );

                try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT IGNORE INTO application_settings "
                    + "(setting_key, setting_value) VALUES (?, ?)"))
                {
                    insert.setString(1, "session_timeout_minutes");
                    insert.setString(2, "5");
                    insert.executeUpdate();
                }

                try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT IGNORE INTO application_settings "
                    + "(setting_key, setting_value) VALUES (?, ?)"))
                {
                    insert.setString(1, "overdue_fine_per_day");
                    insert.setString(2, "100");
                    insert.executeUpdate();

                    insert.setString(1, "lost_book_fine");
                    insert.setString(2, "1000");
                    insert.executeUpdate();

                    insert.setString(1, "damaged_book_fine");
                    insert.setString(2, "500");
                    insert.executeUpdate();
                }

                addColumnIfMissing(
                    connection,
                    "users",
                    "role",
                    "ALTER TABLE users ADD COLUMN role VARCHAR(30) NOT NULL DEFAULT 'LIBRARIAN'"
                );

                addColumnIfMissing(
                    connection,
                    "users",
                    "status",
                    "ALTER TABLE users ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'"
                );

                addColumnIfMissing(
                    connection,
                    "members",
                    "address",
                    "ALTER TABLE members ADD COLUMN address VARCHAR(255) NOT NULL DEFAULT ''"
                );

                addColumnIfMissing(
                    connection,
                    "books",
                    "shelf",
                    "ALTER TABLE books ADD COLUMN shelf VARCHAR(50) NOT NULL DEFAULT ''"
                );

                addColumnIfMissing(
                    connection,
                    "books",
                    "rack",
                    "ALTER TABLE books ADD COLUMN rack VARCHAR(50) NOT NULL DEFAULT ''"
                );

                addColumnIfMissing(
                    connection,
                    "books",
                    "section",
                    "ALTER TABLE books ADD COLUMN section VARCHAR(50) NOT NULL DEFAULT ''"
                );

                addColumnIfMissing(
                    connection,
                    "book_reports",
                    "borrowing_id",
                    "ALTER TABLE book_reports ADD COLUMN borrowing_id INT NULL"
                );

                addColumnIfMissing(
                    connection,
                    "book_reports",
                    "member_id",
                    "ALTER TABLE book_reports ADD COLUMN member_id INT NULL"
                );

                addForeignKeyIfMissing(
                    connection,
                    "book_reports",
                    "fk_book_report_borrowing",
                    "ALTER TABLE book_reports "
                    + "ADD CONSTRAINT fk_book_report_borrowing "
                    + "FOREIGN KEY (borrowing_id) REFERENCES borrowings(id) "
                    + "ON UPDATE CASCADE ON DELETE RESTRICT"
                );

                addForeignKeyIfMissing(
                    connection,
                    "book_reports",
                    "fk_book_report_member",
                    "ALTER TABLE book_reports "
                    + "ADD CONSTRAINT fk_book_report_member "
                    + "FOREIGN KEY (member_id) REFERENCES members(id) "
                    + "ON UPDATE CASCADE ON DELETE RESTRICT"
                );

                try (Statement statement = connection.createStatement())
                {
                    statement.executeUpdate(
                        "ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL"
                    );
                }

                int userCount = 0;

                try (PreparedStatement check = connection.prepareStatement(
                        "SELECT COUNT(*) FROM users");
                     ResultSet result = check.executeQuery())
                {
                    if (result.next())
                    {
                        userCount = result.getInt(1);
                    }
                }

                if (userCount == 0)
                {
                    Properties props = new Properties();

                    try (FileInputStream input =
                            new FileInputStream("db.properties"))
                    {
                        props.load(input);
                    }

                    String adminUsername =
                            props.getProperty("admin.username");

                    String adminEmail =
                            props.getProperty("admin.email");

                    String adminPassword =
                            props.getProperty("admin.password");

                    if (adminUsername == null || adminEmail == null
                            || adminPassword == null
                            || adminUsername.trim().isEmpty()
                            || adminEmail.trim().isEmpty()
                            || adminPassword.trim().isEmpty())
                    {
                        throw new IllegalStateException(
                            "Admin configuration is missing in db.properties"
                        );
                    }

                    String sql = "INSERT INTO users "
                        + "(username, email, password, role, status) "
                        + "VALUES (?, ?, ?, 'ADMIN', 'ACTIVE')";

                    try (PreparedStatement insert =
                            connection.prepareStatement(sql))
                    {
                        insert.setString(1, adminUsername.trim());
                        insert.setString(2, adminEmail.trim());
                        insert.setString(
                                3,
                                PasswordUtil.hashPassword(adminPassword));
                        insert.executeUpdate();
                    }
                }
            }

            System.out.println("Database Ready");
        }
        catch (Exception e)
        {
            throw new RuntimeException(
                    "Database initialization failed.", e);
        }
    }

    private static void addColumnIfMissing(
        Connection connection,
        String tableName,
        String columnName,
        String sql
    ) throws SQLException
    {
        String checkSql =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
            + "WHERE TABLE_SCHEMA = DATABASE() "
            + "AND TABLE_NAME = ? AND COLUMN_NAME = ?";

        try (PreparedStatement check =
                connection.prepareStatement(checkSql))
        {
            check.setString(1, tableName);
            check.setString(2, columnName);

            try (ResultSet result = check.executeQuery())
            {
                if (result.next() && result.getInt(1) == 0)
                {
                    try (Statement statement =
                            connection.createStatement())
                    {
                        statement.executeUpdate(sql);
                    }
                }
            }
        }
    }

    private static void addForeignKeyIfMissing(
        Connection connection,
        String tableName,
        String constraintName,
        String sql
    ) throws SQLException
    {
        String checkSql =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS "
            + "WHERE CONSTRAINT_SCHEMA = DATABASE() "
            + "AND TABLE_NAME = ? "
            + "AND CONSTRAINT_NAME = ? "
            + "AND CONSTRAINT_TYPE = 'FOREIGN KEY'";

        try (PreparedStatement check =
                connection.prepareStatement(checkSql))
        {
            check.setString(1, tableName);
            check.setString(2, constraintName);

            try (ResultSet result = check.executeQuery())
            {
                if (result.next() && result.getInt(1) == 0)
                {
                    try (Statement statement =
                            connection.createStatement())
                    {
                        statement.executeUpdate(sql);
                    }
                }
            }
        }
    }

    private static void addUniqueKeyIfMissing(
        Connection connection,
        String tableName,
        String indexName,
        String sql
    ) throws SQLException
    {
        String checkSql =
            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS "
            + "WHERE TABLE_SCHEMA = DATABASE() "
            + "AND TABLE_NAME = ? "
            + "AND INDEX_NAME = ? "
            + "AND NON_UNIQUE = 0";

        try (PreparedStatement check =
                connection.prepareStatement(checkSql))
        {
            check.setString(1, tableName);
            check.setString(2, indexName);

            try (ResultSet result = check.executeQuery())
            {
                if (result.next() && result.getInt(1) == 0)
                {
                    try (Statement statement =
                            connection.createStatement())
                    {
                        statement.executeUpdate(sql);
                    }
                }
            }
        }
    }
}
