# LIBRA – Library Management System

LIBRA is a desktop-based Library Management System built using Java Swing and MySQL as a group project.

The project focuses on handling everyday library operations, such as managing books and members, issuing and returning books, handling reservations, tracking fines, and generating reports.

The main goal was to bring these operations together into one application instead of managing them separately.

## Features

### Book Management
- Add, edit, delete, and view books.
- Organize books by category.
- Track book availability and quantity.
- Manage book locations, including shelves, racks, and sections.
- Validate ISBN-10 and ISBN-13 formats with checksum verification.
- Search, filter, and sort books by title, author, category, location, and date.
- Report lost or damaged books with automatic fine generation.

### Member Management
- Register and manage library members.
- Update member information.
- Manage membership types and status.
- Check borrowing eligibility.
- Suspend and reactivate members with recorded reasons.
- View member profiles with active loans, outstanding fines, and payment history.
- Validate phone numbers (10 digits starting with 98 or 97).

### Borrowing and Reservations
- Issue books to members.
- Record book returns.
- Track overdue books.
- Manage book reservations and cancellations.
- Enforce borrowing limits based on membership type.
- Prevent duplicate active borrowings and duplicate reservations.
- Support renewal of active borrowings.

### Fine Management
- Calculate and synchronize overdue fines.
- Track paid and outstanding fines.
- Record fine payments.
- View payment history.
- Configure overdue, lost, and damaged book fine rates.

### Dashboard and Reports
- Display library statistics.
- View borrowing and activity reports.
- Identify frequently borrowed books.
- Track active members.
- View recent activities.
- Export and print reports.
- Interactive JFreeChart bar charts with clickable bars.

### Authentication and Security
- Login system with password hashing (PBKDF2-HMAC-SHA256, 600,000 iterations, 16-byte salt).
- Role-based access for administrators and librarians.
- Account management.
- Password change and recovery through email OTP verification.
- Login attempt protection with temporary account lockout.
- Automatic session timeout with warning dialog.
- Activity logging.
- Prepared statements throughout to prevent SQL injection.

### Application Settings
- Configure session timeout.
- Manage application settings.
- Maintain application configurations.
- Configure overdue, lost, and damaged book fine rates.

### Audio Feedback System
- Dedicated SoundManager utility that loads and caches WAV clips in memory.
- Startup sound played once when the application launches.
- Click sound on every operational button and input action.
- Success sound for successful operations.
- Error sound for validation and operation failures.
- Warning sound for destructive or restricted actions.
- Reminder sound for overdue alerts and session timeout warnings.
- Authentication sound on successful login.

## Technologies Used

| Technology | Usage |
|---|---|
| Java | Application development |
| Java Swing | Graphical user interface |
| MySQL | Database management |
| JDBC | Database connectivity |
| JFreeChart | Charts and data visualization |
| Jakarta Mail | Email and OTP verification |
| SQL | Database queries |
| Java Sound API | Audio feedback and startup sound |

## Project Structure

The project is organized into separate packages to keep the interface, application logic, and database operations manageable.

    src/
    ├── controller/                    # Handles application logic
    ├── dao/                           # Database operations
    ├── database/                      # Database connection and initialization
    ├── model/                         # Data models
    ├── view/                          # Swing forms and interface
    ├── images/                        # Application images
    └── group1_librarymanagementsystem/
        └── Group1_librarymanagementsystem.java

## Architecture

The application follows the **Model-View-Controller (MVC)** architectural pattern with a dedicated DAO layer.

- `model` – Data models and entities
- `view` – Graphical user interface
- `controller` – Application logic and event handling
- `dao` – Database operations and transactions
- `database` – Database connection and initialization

### Object-Oriented Pillars

- **Encapsulation** – Private fields and public accessors across all model classes; private constructors in `UserSession` and `PasswordUtil`.
- **Abstraction** – `Dbconnection` interface and `BaseDAO<T>` abstract class with abstract `tableName()`, `entityName()`, and `mapRow()` methods.
- **Inheritance** – `CategoryDAO`, `MemberDAO`, `BookDAO`, `MembershipDAO`, `ReservationDAO`, and `FineDAO` extend `BaseDAO<T>`; `Mysqlconnection` implements `Dbconnection`.
- **Polymorphism** – `BaseDAO.deleteById()` and `findAllOrdered()` dispatch to overridden `tableName()` and `mapRow()` methods at runtime.

## Installation and Setup

### Requirements

Before running the project, make sure you have:

- JDK installed.
- MySQL Server installed and running.
- MySQL Connector/J.
- JFreeChart library.
- Jakarta Mail dependencies.

### 1. Clone the Repository

    git clone https://github.com/milanparajuli0322/Group1_librarymanagementsystem.git

Move into the project directory:

    cd Group1_librarymanagementsystem

### 2. Configure the Database

Create a `db.properties` file in the project's root directory.

Add the following configuration:

    # Database Configuration
    db.url=jdbc:mysql://localhost:3306/
    db.user=YOUR_MYSQL_USERNAME
    db.password=YOUR_MYSQL_PASSWORD
    db.database=jdbc:mysql://localhost:3306/librarymanagementsystem

    # Administrator Configuration
    admin.username=admin
    admin.email=admin@example.com
    admin.password=YOUR_ADMIN_PASSWORD

    # Email Configuration
    mail.smtp.host=smtp.gmail.com
    mail.smtp.port=587
    mail.username=YOUR_EMAIL
    mail.password=YOUR_GMAIL_APP_PASSWORD

Replace the placeholder values with your own credentials.

**Note:** The `db.properties` file is included in `.gitignore` and should not be uploaded to GitHub. For Gmail SMTP, use an App Password rather than your regular Gmail password.

### 3. Add Dependencies

Make sure the required external libraries are added to the project's classpath:

- MySQL Connector/J
- JFreeChart
- Jakarta Mail and its required dependencies

### 4. Run the Application

Open the project in your preferred Java IDE.

Find the main class:

    group1_librarymanagementsystem/
        Group1_librarymanagementsystem.java

Run the `main()` method to launch the application.

The application initializes the database and required tables during startup.

## Project Statistics

The following figures are based on the repository's Git history.

| Statistic | Count |
|---|---:|
| Total Commits | 251 |
| Additions | 45,927 |
| Deletions | 14,196 |
| Total Changes | 60,123 |

### Commits per Contributor

| Contributor | Commits |
|---|---:|
| Milan Prasad Parajuli | 176 |
| Mamita Gurung | 22 |
| Inchi Sherpa | 21 |
| Rabin Dahal | 17 |
| Manish Kumar Sharma | 15 |

### Additions and Deletions per Contributor

| Contributor | Additions | Deletions | Total Changes |
|---|---:|---:|---:|
| Milan Prasad Parajuli | 30,294 | 12,529 | 42,823 |
| Inchi Sherpa | 5,718 | 267 | 5,985 |
| Mamita Gurung | 4,000 | 310 | 4,310 |
| Rabin Dahal | 2,563 | 988 | 3,551 |
| Manish Kumar Sharma | 3,352 | 102 | 3,454 |

## Possible Future Improvements

- Improve database backup and recovery.
- Add more reporting and analytics options.
- Expand automated testing.
- Improve application deployment and distribution.

## Contributors

This project was developed collaboratively by:

1. Milan Prasad Parajuli
2. Mamita Gurung
3. Rabin Dahal
4. Inchi Sherpa
5. Manish Kumar Sharma

---

**LIBRA – Library Management System**