# Hostel Management System

JavaFX + Maven hostel management application for a university project.

## Features

- Admin login
- Dashboard with living/leaved student and employee counts
- Register, update, and delete students
- Register, update, and delete employees
- Add and adjust rooms
- Receive mess bill, hostel fee, fine, and maintenance payments
- Search the complete student and employee database
- Scan/Search ID screen to retrieve registration details
- MySQL schema included for real database implementation

## Login

```text
Username: admin
Password: admin123
```

## Run The Application

1. Install Java JDK 24 or newer.
2. Install Maven.
3. Open this project folder in NetBeans, IntelliJ, VS Code, or a terminal.
4. Run:

```bash
mvn javafx:run
```

## MySQL Setup

The app starts in demo mode by default. To use MySQL, create the database first:

```sql
CREATE DATABASE hostel_management;
```

The app creates the required tables automatically. You can also inspect the SQL file:

```sql
source src/main/java/edu/university/hostel/service/MySqlSchema.sql;
```

Set these environment variables before running:

```text
HMS_DB_URL=jdbc:mysql://localhost:3306/hostel_management
HMS_DB_USER=root
HMS_DB_PASSWORD=your_password
```

Then run `mvn javafx:run`.

## Project Structure

```text
src/main/java/edu/university/hostel
  HostelManagementApp.java
  model/
  service/
  ui/
src/main/resources/styles.css
```
