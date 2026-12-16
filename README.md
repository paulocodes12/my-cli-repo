# Student Enrollment Management System (CS26)

A Java Swing desktop application with a MySQL backend for managing student profiles, courses, sections, and enrollment transactions with role-based access control.

## Project Team Roles

This project is developed through collaboration, with each member assigned specific responsibilities.

| Team Member | Assigned Role |
|---|---|
| Tero | UI Design |
| Berido | Backend Development |
| Butalid | SQL Database Management and Debugging |

Each member contributes to the development of the project by handling their assigned tasks and working together to achieve the project's goals.

## Prerequisites
- Java JDK 17+
- MySQL Server (e.g., XAMPP)
- MySQL Connector/J JAR (`lib/mysql-connector-j-*.jar`)

## Setup & Running
1. **Import the database schema:**
   - Open phpMyAdmin or MySQL CLI and import `sql/schema.sql`.
2. **Configure database credentials:**
   - Copy `db.properties.example` to `db.properties` in the project root.
   - Update `db.url`, `db.user`, and `db.password` to match your local MySQL setup.
3. **Compile and run (from the project root):**
   ```powershell
   javac -cp "lib/*" -d bin src/dao/*.java src/model/*.java src/ui/*.java
   java -cp "bin;lib/*" ui.LoginFrame