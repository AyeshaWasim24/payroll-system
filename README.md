# Employee Payroll System (Java OOP project)

GUI-based payroll system: Java + Swing + MySQL (JDBC).

## Setup (every team member, once)
1. Install MySQL and DBeaver. Keep the MySQL root password the same for everyone (see below).
2. Open `schema.sql` in DBeaver and run the whole script (Alt + X).
3. Clone this repo and open it in NetBeans.
4. Add `lib/mysql-connector-j-*.jar` to the project (Properties -> Libraries -> Add JAR/Folder).
5. Check the password in `src/db/DBConnection.java` matches your MySQL root password.

## Project structure
- `src/model/`  Employee, FullTimeEmployee, PartTimeEmployee, Manager, User
- `src/db/`     DBConnection, EmployeeDAO (all database code lives here)
- `src/gui/`    Swing windows (login, admin, employee)
- `src/ConsoleMain.java`  old console version, kept for reference

## Team rules
- Never push directly to `main`. Work on your own branch (`feature/db`, `feature/login`, `feature/admin-gui`, `feature/employee-gui`) and open a Pull Request.
- Run `git pull` before you start working each day.
- GUI code never writes SQL. It only calls `EmployeeDAO` methods.
- Model classes never print or show dialogs. They only throw exceptions.
- Only the project leader changes `schema.sql`. If it changes, everyone re-runs it.

## Default logins (from schema.sql)
- admin / 1234
- ali / ali123, sara / sara123, ahmed / ahmed123
