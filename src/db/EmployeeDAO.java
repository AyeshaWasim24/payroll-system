package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import model.Employee;
import model.FullTimeEmployee;
import model.Manager;
import model.PartTimeEmployee;
import model.User;

public class EmployeeDAO {

    // Returns the User if username + password match, otherwise null.
    // Use PreparedStatement (never build SQL by joining strings).
public User login(String username, String password) throws SQLException {
    if (username == null || password == null) {
        return null;
    }
    String sql = "SELECT * FROM users WHERE username = ? AND BINARY password = ?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, username.trim());
        ps.setString(2, password);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new User(
                        rs.getString("username"),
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

        if ("FULLTIME".equals(type)) {
            return new FullTimeEmployee(id, name,
                    rs.getDouble("base_salary"), rs.getDouble("bonus"));
        } else if ("PARTTIME".equals(type)) {
            return new PartTimeEmployee(id, name,
                    rs.getDouble("hours_worked"), rs.getDouble("hourly_rate"));
        } else if ("MANAGER".equals(type)) {
            return new Manager(id, name,
                    rs.getDouble("base_salary"), rs.getDouble("bonus"),
                    rs.getDouble("allowance"));
        } else {
            throw new SQLException("Unknown employee type: " + type);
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
        if (e == null || u == null) {
            throw new IllegalArgumentException("Employee and User must not be null.");
        }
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
                    ps.setNull(6, Types.DOUBLE);
                    ps.setNull(7, Types.DOUBLE);
                    ps.setDouble(8, m.getAllowance());
                } else if (e instanceof FullTimeEmployee) {
                    FullTimeEmployee f = (FullTimeEmployee) e;
                    ps.setString(3, "FULLTIME");
                    ps.setDouble(4, f.getBaseSalary());
                    ps.setDouble(5, f.getBonus());
                    ps.setNull(6, Types.DOUBLE);
                    ps.setNull(7, Types.DOUBLE);
                    ps.setNull(8, Types.DOUBLE);
                } else if (e instanceof PartTimeEmployee) {
                    PartTimeEmployee p = (PartTimeEmployee) e;
                    ps.setString(3, "PARTTIME");
                    ps.setNull(4, Types.DOUBLE);
                    ps.setNull(5, Types.DOUBLE);
                    ps.setDouble(6, p.getHoursWorked());
                    ps.setDouble(7, p.getHourlyRate());
                    ps.setNull(8, Types.DOUBLE);
                } else {
                    throw new SQLException("Unsupported employee type: " + e.getClass().getSimpleName());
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
                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                throw ex;
            }
        }
    }

    // Updates the employee's row (name, salary, bonus, hours, rate, allowance).
    public boolean updateEmployee(Employee e) throws SQLException {
        if (e == null) {
            throw new IllegalArgumentException("Employee must not be null.");
        }
        String sql = "UPDATE employees SET name=?, emp_type=?, base_salary=?, bonus=?, hours_worked=?, hourly_rate=?, allowance=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getName());

            if (e instanceof Manager) {
                Manager m = (Manager) e;
                ps.setString(2, "MANAGER");
                ps.setDouble(3, m.getBaseSalary());
                ps.setDouble(4, m.getBonus());
                ps.setNull(5, Types.DOUBLE);
                ps.setNull(6, Types.DOUBLE);
                ps.setDouble(7, m.getAllowance());
            } else if (e instanceof FullTimeEmployee) {
                FullTimeEmployee f = (FullTimeEmployee) e;
                ps.setString(2, "FULLTIME");
                ps.setDouble(3, f.getBaseSalary());
                ps.setDouble(4, f.getBonus());
                ps.setNull(5, Types.DOUBLE);
                ps.setNull(6, Types.DOUBLE);
                ps.setNull(7, Types.DOUBLE);
            } else if (e instanceof PartTimeEmployee) {
                PartTimeEmployee p = (PartTimeEmployee) e;
                ps.setString(2, "PARTTIME");
                ps.setNull(3, Types.DOUBLE);
                ps.setNull(4, Types.DOUBLE);
                ps.setDouble(5, p.getHoursWorked());
                ps.setDouble(6, p.getHourlyRate());
                ps.setNull(7, Types.DOUBLE);
            } else {
                throw new SQLException("Unsupported employee type: " + e.getClass().getSimpleName());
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
    // Changes the login password of the employee with this id.
    public boolean updatePassword(int employeeId, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE employee_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, employeeId);
            return ps.executeUpdate() > 0;
            }
    }
}
