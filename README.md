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

### Member Management
- Register and manage library members.
- Update member information.
- Manage membership types and status.
- Check borrowing eligibility.

### Borrowing and Reservations
- Issue books to members.
- Record book returns.
- Track overdue books.
- Manage book reservations and cancellations.

### Fine Management
- Calculate and synchronize overdue fines.
- Track paid and outstanding fines.
- Record fine payments.
- View payment history.

### Dashboard and Reports
- Display library statistics.
- View borrowing and activity reports.
- Identify frequently borrowed books.
- Track active members.
- View recent activities.
- Export and print reports.

### Authentication and Security
- Login system with password hashing.
- Role-based access for administrators and staff.
- Account management.
- Password change and recovery through email OTP.
- Login attempt protection.
- Automatic session timeout.
- Activity logging.

### Application Settings
- Configure session timeout.
- Manage application settings.
- Maintain application configurations.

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

## Project Structure

The project is organized into separate packages to keep the interface, application logic, and database operations manageable.

```text
src/
│
├── controller/       # Handles application logic
├── dao/              # Database operations
├── database/         # Database connection and initialization
├── model/            # Data models
├── view/             # Swing forms and interface
├── images/           # Application images
│
└── group1_librarymanagementsystem/
    └── Group1_librarymanagementsystem.java
```

## Installation and Setup

### Requirements

Before running the project, make sure you have:

- JDK installed.
- MySQL Server installed and running.
- MySQL Connector/J.
- JFreeChart library.
- Jakarta Mail dependencies.

### 1. Clone the Repository

```bash
git clone https://github.com/milanparajuli0322/Group1_librarymanagementsystem.git
```

Move into the project directory:

```bash
cd Group1_librarymanagementsystem
```

### 2. Configure the Database

Create a `db.properties` file in the project's root directory.

Add the following configuration:

```properties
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
```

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

```text
group1_librarymanagementsystem/
    Group1_librarymanagementsystem.java
```

Run the `main()` method to launch the application.

The application initializes the database and required tables during startup.

## Database

The application uses MySQL to store its data.

Database initialization handles:

- Creating the database if it does not exist.
- Creating the required tables.
- Initializing the administrator account when necessary.
- Checking and applying certain missing columns and constraints.

## Project Statistics

The following figures are based on the repository's Git history.

| Statistic | Count |
|---|---:|
| Total Commits | 220 |
| Additions | 40,894 |
| Deletions | 10,450 |
| Total Changes | 51,344 |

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