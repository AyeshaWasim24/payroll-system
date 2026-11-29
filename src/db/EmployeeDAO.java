package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import model.Employee;
import model.FullTimeEmployee;
import model.Manager;
import model.PartTimeEmployee;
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
    String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, username);
        ps.setString(2, password);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new User(rs.getString("username"),
                                rs.getString("password"),
                                rs.getString("role"),
                                rs.getInt("employee_id"));
            }
        }
    }
    return null;
}

    // Loads every row of the employees table as the right object type
    // (FullTimeEmployee, PartTimeEmployee or Manager, depending on emp_type).
    public ArrayList<Employee> getAllEmployees() throws SQLException {
    ArrayList<Employee> list = new ArrayList<>();
    String sql = "SELECT * FROM employees";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            list.add(buildEmployee(rs));
        }
    }
    return list;
}

private Employee buildEmployee(ResultSet rs) throws SQLException {
    int id = rs.getInt("id");
    String name = rs.getString("name");
    String type = rs.getString("emp_type");

    if (type.equals("FULLTIME")) {
        return new FullTimeEmployee(id, name,
                rs.getDouble("base_salary"), rs.getDouble("bonus"));
    } else if (type.equals("PARTTIME")) {
        return new PartTimeEmployee(id, name,
                rs.getDouble("hours_worked"), rs.getDouble("hourly_rate"));
    } else {
        return new Manager(id, name,
                rs.getDouble("base_salary"), rs.getDouble("bonus"),
                rs.getDouble("allowance"));
    }
}

    // Returns the employee with this id, or null if not found.
    public Employee getEmployeeById(int id) throws SQLException {
    String sql = "SELECT * FROM employees WHERE id = ?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, id);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return buildEmployee(rs);
            }
        }
    }
    return null;
}

    // Inserts into BOTH tables (employees and users). Returns true on success.
    public boolean addEmployee(Employee e, User u) throws SQLException {
    String empSql = "INSERT INTO employees (id, name, emp_type, base_salary, bonus, hours_worked, hourly_rate, allowance) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    String userSql = "INSERT INTO users (username, password, role, employee_id) VALUES (?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection()) {
        con.setAutoCommit(false);
        try (PreparedStatement ps = con.prepareStatement(empSql);
             PreparedStatement ps2 = con.prepareStatement(userSql)) {

            ps.setInt(1, e.getId());
            ps.setString(2, e.getName());

            if (e instanceof Manager) {
                Manager m = (Manager) e;
                ps.setString(3, "MANAGER");
                ps.setDouble(4, m.getBaseSalary());
                ps.setDouble(5, m.getBonus());
                ps.setNull(6, java.sql.Types.DOUBLE);
                ps.setNull(7, java.sql.Types.DOUBLE);
                ps.setDouble(8, m.getAllowance());
            } else if (e instanceof FullTimeEmployee) {
                FullTimeEmployee f = (FullTimeEmployee) e;
                ps.setString(3, "FULLTIME");
                ps.setDouble(4, f.getBaseSalary());
                ps.setDouble(5, f.getBonus());
                ps.setNull(6, java.sql.Types.DOUBLE);
                ps.setNull(7, java.sql.Types.DOUBLE);
                ps.setNull(8, java.sql.Types.DOUBLE);
            } else {
                PartTimeEmployee p = (PartTimeEmployee) e;
                ps.setString(3, "PARTTIME");
                ps.setNull(4, java.sql.Types.DOUBLE);
                ps.setNull(5, java.sql.Types.DOUBLE);
                ps.setDouble(6, p.getHoursWorked());
                ps.setDouble(7, p.getHourlyRate());
                ps.setNull(8, java.sql.Types.DOUBLE);
            }
            ps.executeUpdate();

            ps2.setString(1, u.getUsername());
            ps2.setString(2, u.getPassword());
            ps2.setString(3, u.getRole());
            ps2.setInt(4, e.getId());
            ps2.executeUpdate();

            con.commit();
            return true;
        } catch (SQLException ex) {
            con.rollback();
            throw ex;
        }
    }
}

    // Updates the employee's row (name, salary, bonus, hours, rate, allowance).
    public boolean updateEmployee(Employee e) throws SQLException {
    String sql = "UPDATE employees SET name=?, emp_type=?, base_salary=?, bonus=?, hours_worked=?, hourly_rate=?, allowance=? WHERE id=?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, e.getName());

        if (e instanceof Manager) {
            Manager m = (Manager) e;
            ps.setString(2, "MANAGER");
            ps.setDouble(3, m.getBaseSalary());
            ps.setDouble(4, m.getBonus());
            ps.setNull(5, java.sql.Types.DOUBLE);
            ps.setNull(6, java.sql.Types.DOUBLE);
            ps.setDouble(7, m.getAllowance());
        } else if (e instanceof FullTimeEmployee) {
            FullTimeEmployee f = (FullTimeEmployee) e;
            ps.setString(2, "FULLTIME");
            ps.setDouble(3, f.getBaseSalary());
            ps.setDouble(4, f.getBonus());
            ps.setNull(5, java.sql.Types.DOUBLE);
            ps.setNull(6, java.sql.Types.DOUBLE);
            ps.setNull(7, java.sql.Types.DOUBLE);
        } else {
            PartTimeEmployee p = (PartTimeEmployee) e;
            ps.setString(2, "PARTTIME");
            ps.setNull(3, java.sql.Types.DOUBLE);
            ps.setNull(4, java.sql.Types.DOUBLE);
            ps.setDouble(5, p.getHoursWorked());
            ps.setDouble(6, p.getHourlyRate());
            ps.setNull(7, java.sql.Types.DOUBLE);
        }

        ps.setInt(8, e.getId());
        return ps.executeUpdate() > 0;
    }
}

    // Changes the login username of the employee with this id.
   public boolean updateUsername(int employeeId, String newUsername) throws SQLException {
    String sql = "UPDATE users SET username = ? WHERE employee_id = ?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, newUsername);
        ps.setInt(2, employeeId);
        return ps.executeUpdate() > 0;
    }
}

    // Deletes the employee. The users row is removed automatically (ON DELETE CASCADE).
    public boolean deleteEmployee(int id) throws SQLException {
    String sql = "DELETE FROM employees WHERE id = ?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    }
}
}
