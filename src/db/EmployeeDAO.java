package db;

import java.sql.SQLException;
import java.util.ArrayList;
import model.Employee;
import model.User;

/**
 * All database access goes through this class.
 * Method names and signatures are FIXED so the GUI team can code against them now.
 * Owner of the real implementation: Member A (database layer).
 * Every method below is a stub until then.
 */
public class EmployeeDAO {

    // Returns the User if username + password match, otherwise null.
    // Use PreparedStatement (never build SQL by joining strings).
    public User login(String username, String password) throws SQLException {
        // TODO Member A
        return null;
    }

    // Loads every row of the employees table as the right object type
    // (FullTimeEmployee, PartTimeEmployee or Manager, depending on emp_type).
    public ArrayList<Employee> getAllEmployees() throws SQLException {
        // TODO Member A
        return new ArrayList<>();
    }

    // Returns the employee with this id, or null if not found.
    public Employee getEmployeeById(int id) throws SQLException {
        // TODO Member A
        return null;
    }

    // Inserts into BOTH tables (employees and users). Returns true on success.
    public boolean addEmployee(Employee e, User u) throws SQLException {
        // TODO Member A
        return false;
    }

    // Updates the employee's row (name, salary, bonus, hours, rate, allowance).
    public boolean updateEmployee(Employee e) throws SQLException {
        // TODO Member A
        return false;
    }

    // Changes the login username of the employee with this id.
    public boolean updateUsername(int employeeId, String newUsername) throws SQLException {
        // TODO Member A
        return false;
    }

    // Deletes the employee. The users row is removed automatically (ON DELETE CASCADE).
    public boolean deleteEmployee(int id) throws SQLException {
        // TODO Member A
        return false;
    }
}
