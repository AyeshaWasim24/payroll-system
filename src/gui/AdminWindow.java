package gui;

import db.EmployeeDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import model.Employee;
import model.FullTimeEmployee;
import model.Manager;
import model.PartTimeEmployee;
import model.User;

/**
 * Admin dashboard. Same options as the admin menu in ConsoleMain:
 * add, show all, calculate pay of one, total payroll, edit, delete, log out.
 * All data goes through EmployeeDAO (MySQL).
 */
public class AdminWindow extends JFrame {

    private final EmployeeDAO dao = new EmployeeDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AdminWindow() {
        setTitle("Payroll Management System - Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ----- title -----
        JLabel title = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        add(title, BorderLayout.NORTH);

        // ----- table of employees (this is "Show all employees") -----
        tableModel = new DefaultTableModel(new String[]{"ID", "Type", "Name", "Pay"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 0));
        add(scroll, BorderLayout.CENTER);

        // ----- buttons on the right side -----
        JPanel side = new JPanel(new GridLayout(0, 1, 0, 10));
        side.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        side.add(makeButton("Add Employee", e -> addEmployee()));
        side.add(makeButton("Edit Employee", e -> editEmployee()));
        side.add(makeButton("Delete Employee", e -> deleteEmployee()));
        side.add(makeButton("Calculate Pay", e -> showOnePay()));
        side.add(makeButton("Total Payroll", e -> showTotalPayroll()));
        side.add(makeButton("Refresh List", e -> loadEmployees()));
        side.add(makeButton("Log Out", e -> logOut()));
        add(side, BorderLayout.EAST);

        loadEmployees();
    }

    // =====================================================
    // Small helpers
    // =====================================================
    private JButton makeButton(String text, ActionListener action) {
        JButton b = new JButton(text);
        b.setBackground(new Color(153, 51, 255));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.addActionListener(action);
        return b;
    }

    private void infoMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    private void errorMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void addRow(JPanel panel, String label, java.awt.Component field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private double parseNonNegative(JTextField f, String label) {
        double val = Double.parseDouble(f.getText().trim());
        if (Double.isNaN(val) || Double.isInfinite(val) || val < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return val;
    }

    private int typeIndexForEmployee(Employee e) {
        if (e instanceof PartTimeEmployee) {
            return 1;
        }
        if (e instanceof Manager) {
            return 2;
        }
        return 0; // FullTimeEmployee
    }

    // Returns the employee selected in the table, or null (and tells the admin).
    private Employee getSelectedEmployee() {
        int row = table.getSelectedRow();
        if (row == -1) {
            infoMsg("Please click an employee in the table first.");
            return null;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        try {
            Employee e = dao.getEmployeeById(id);
            if (e == null) {
                errorMsg("Employee not found. Click Refresh List.");
            }
            return e;
        } catch (SQLException ex) {
            errorMsg("Database error: " + ex.getMessage());
            return null;
        }
    }

    // =====================================================
    // 2. Show all employees
    // =====================================================
    private void loadEmployees() {
        new SwingWorker<ArrayList<Employee>, Void>() {
            private String dbError;

            @Override
            protected ArrayList<Employee> doInBackground() {
                try {
                    return dao.getAllEmployees();
                } catch (SQLException ex) {
                    dbError = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                if (dbError != null) {
                    errorMsg("Database error: " + dbError);
                    return;
                }
                try {
                    ArrayList<Employee> list = get();
                    tableModel.setRowCount(0);
                    if (list != null) {
                        for (Employee e : list) {
                            tableModel.addRow(new Object[]{
                                e.getId(), e.getType(), e.getName(),
                                String.format("%.2f", e.calculatePay())
                            });
                        }
                    }
                } catch (Exception ex) {
                    errorMsg("Failed to load employees: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // =====================================================
    // 1. Add employee
    // =====================================================
    private void addEmployee() {
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Full-Time", "Part-Time", "Manager"});
        JTextField idF = new JTextField();
        JTextField nameF = new JTextField();
        JTextField userF = new JTextField();
        JPasswordField passF = new JPasswordField();
        JTextField salaryF = new JTextField();
        JTextField bonusF = new JTextField();
        JTextField allowF = new JTextField();
        JTextField hoursF = new JTextField();
        JTextField rateF = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        addRow(panel, "Type:", typeBox);
        addRow(panel, "ID:", idF);
        addRow(panel, "Name:", nameF);
        addRow(panel, "Username:", userF);
        addRow(panel, "Password:", passF);
        addRow(panel, "Base salary:", salaryF);
        addRow(panel, "Bonus:", bonusF);
        addRow(panel, "Allowance (Manager):", allowF);
        addRow(panel, "Hours worked (Part-Time):", hoursF);
        addRow(panel, "Hourly rate (Part-Time):", rateF);

        // only enable the boxes that make sense for the chosen type
        Runnable updateFields = () -> {
            int t = typeBox.getSelectedIndex();   // 0 full, 1 part, 2 manager
            salaryF.setEnabled(t != 1);
            bonusF.setEnabled(t != 1);
            allowF.setEnabled(t == 2);
            hoursF.setEnabled(t == 1);
            rateF.setEnabled(t == 1);
        };
        typeBox.addActionListener(ev -> updateFields.run());
        updateFields.run();

        while (true) {
            int res = JOptionPane.showConfirmDialog(this, panel, "Add Employee",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                int id = Integer.parseInt(idF.getText().trim());
                if (id <= 0) {
                    throw new IllegalArgumentException("ID must be a positive number.");
                }
                String name = nameF.getText().trim();
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("Name cannot be empty.");
                }
                String username = userF.getText().trim();
                String password = new String(passF.getPassword()).trim();

                if (username.isEmpty() || password.isEmpty()) {
                    throw new IllegalArgumentException("Username and password cannot be empty!");
                }
                if (dao.getEmployeeById(id) != null) {
                    throw new IllegalArgumentException("An employee with this ID already exists.");
                }

                Employee emp;
                switch (typeBox.getSelectedIndex()) {
                    case 0:
                        emp = new FullTimeEmployee(
                                id, name,
                                parseNonNegative(salaryF, "Base salary"),
                                parseNonNegative(bonusF, "Bonus"));
                        break;
                    case 1:
                        emp = new PartTimeEmployee(
                                id, name,
                                parseNonNegative(hoursF, "Hours worked"),
                                parseNonNegative(rateF, "Hourly rate"));
                        break;
                    default:
                        emp = new Manager(
                                id, name,
                                parseNonNegative(salaryF, "Base salary"),
                                parseNonNegative(bonusF, "Bonus"),
                                parseNonNegative(allowF, "Allowance"));
                        break;
                }
                User u = new User(username, password, "EMPLOYEE", id);
                dao.addEmployee(emp, u);

                loadEmployees();
                infoMsg("Employee added successfully.");
                return;
            } catch (NumberFormatException ex) {
                errorMsg("Please enter valid numbers in the number boxes.");
            } catch (IllegalArgumentException ex) {
                errorMsg(ex.getMessage());
            } catch (SQLException ex) {
                errorMsg("Database error (maybe this username is already taken): " + ex.getMessage());
            }
        }
    }

    // =====================================================
    // 5. Edit employee (type, name, username, password, pay)
    // =====================================================
    private void editEmployee() {
        Employee e = getSelectedEmployee();
        if (e == null) {
            return;
        }

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Full-Time", "Part-Time", "Manager"});
        typeBox.setSelectedIndex(typeIndexForEmployee(e));

        JTextField nameF = new JTextField(e.getName());
        JTextField userF = new JTextField();
        JPasswordField passF = new JPasswordField();
        JTextField salaryF = new JTextField();
        JTextField bonusF = new JTextField();
        JTextField allowF = new JTextField();
        JTextField hoursF = new JTextField();
        JTextField rateF = new JTextField();

        // Pre-fill existing values where applicable
        if (e instanceof Manager) {
            Manager m = (Manager) e;
            salaryF.setText(String.valueOf(m.getBaseSalary()));
            bonusF.setText(String.valueOf(m.getBonus()));
            allowF.setText(String.valueOf(m.getAllowance()));
        } else if (e instanceof FullTimeEmployee) {
            FullTimeEmployee f = (FullTimeEmployee) e;
            salaryF.setText(String.valueOf(f.getBaseSalary()));
            bonusF.setText(String.valueOf(f.getBonus()));
        } else if (e instanceof PartTimeEmployee) {
            PartTimeEmployee p = (PartTimeEmployee) e;
            hoursF.setText(String.valueOf(p.getHoursWorked()));
            rateF.setText(String.valueOf(p.getHourlyRate()));
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        addRow(panel, "Type:", typeBox);
        addRow(panel, "Name:", nameF);
        addRow(panel, "New username (empty = keep):", userF);
        addRow(panel, "New password (empty = keep):", passF);
        addRow(panel, "Base salary:", salaryF);
        addRow(panel, "Bonus:", bonusF);
        addRow(panel, "Allowance (Manager):", allowF);
        addRow(panel, "Hours worked (Part-Time):", hoursF);
        addRow(panel, "Hourly rate (Part-Time):", rateF);

        Runnable updateFields = () -> {
            int t = typeBox.getSelectedIndex();   // 0 full, 1 part, 2 manager
            salaryF.setEnabled(t != 1);
            bonusF.setEnabled(t != 1);
            allowF.setEnabled(t == 2);
            hoursF.setEnabled(t == 1);
            rateF.setEnabled(t == 1);
        };
        typeBox.addActionListener(ev -> updateFields.run());
        updateFields.run();

        while (true) {
            int res = JOptionPane.showConfirmDialog(this, panel,
                    "Edit Employee (ID " + e.getId() + ")",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                return;
            }
            try {
                String updatedName = nameF.getText().trim();
                if (updatedName.isEmpty()) {
                    throw new IllegalArgumentException("Name cannot be empty.");
                }

                Employee updatedEmp;
                switch (typeBox.getSelectedIndex()) {
                    case 0:
                        updatedEmp = new FullTimeEmployee(
                                e.getId(),
                                updatedName,
                                parseNonNegative(salaryF, "Base salary"),
                                parseNonNegative(bonusF, "Bonus"));
                        break;
                    case 1:
                        updatedEmp = new PartTimeEmployee(
                                e.getId(),
                                updatedName,
                                parseNonNegative(hoursF, "Hours worked"),
                                parseNonNegative(rateF, "Hourly rate"));
                        break;
                    default:
                        updatedEmp = new Manager(
                                e.getId(),
                                updatedName,
                                parseNonNegative(salaryF, "Base salary"),
                                parseNonNegative(bonusF, "Bonus"),
                                parseNonNegative(allowF, "Allowance"));
                        break;
                }

                String newUsername = userF.getText().trim();
                String newPassword = new String(passF.getPassword()).trim();

                if (!newUsername.isEmpty()) {
                    try {
                        dao.updateUsername(e.getId(), newUsername);
                    } catch (SQLException ex) {
                        errorMsg("Failed to update username (it may already be in use): " + ex.getMessage());
                        continue;
                    }
                }

                if (!newPassword.isEmpty()) {
                    try {
                        dao.updatePassword(e.getId(), newPassword);
                    } catch (SQLException ex) {
                        errorMsg("Failed to update password: " + ex.getMessage());
                        continue;
                    }
                }

                try {
                    dao.updateEmployee(updatedEmp);
                } catch (SQLException ex) {
                    errorMsg("Failed to update employee record: " + ex.getMessage());
                    continue;
                }

                loadEmployees();
                infoMsg("Employee updated.");
                return;
            } catch (NumberFormatException ex) {
                errorMsg("Please enter valid numbers in the number boxes.");
            } catch (IllegalArgumentException ex) {
                errorMsg(ex.getMessage());
            }
        }
    }

    // =====================================================
    // 6. Delete employee
    // =====================================================
    private void deleteEmployee() {
        Employee e = getSelectedEmployee();
        if (e == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete " + e.getName() + " (ID " + e.getId() + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        new SwingWorker<Boolean, Void>() {
            private String dbError;

            @Override
            protected Boolean doInBackground() {
                try {
                    return dao.deleteEmployee(e.getId());
                } catch (SQLException ex) {
                    dbError = ex.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                if (dbError != null) {
                    errorMsg("Database error: " + dbError);
                    return;
                }
                loadEmployees();
                infoMsg("Employee deleted.");
            }
        }.execute();
    }

    // =====================================================
    // 3. Calculate pay of one employee
    // =====================================================
    private void showOnePay() {
        Employee e = getSelectedEmployee();
        if (e == null) {
            return;
        }
        infoMsg(e.getName() + " (" + e.getType() + ") earns: "
                + String.format("%.2f", e.calculatePay()));
    }

    // =====================================================
    // 4. Total payroll
    // =====================================================
    private void showTotalPayroll() {
        new SwingWorker<Double, Void>() {
            private String dbError;

            @Override
            protected Double doInBackground() {
                try {
                    double total = 0;
                    for (Employee e : dao.getAllEmployees()) {
                        total += e.calculatePay();
                    }
                    return total;
                } catch (SQLException ex) {
                    dbError = ex.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                if (dbError != null) {
                    errorMsg("Database error: " + dbError);
                    return;
                }
                try {
                    Double total = get();
                    infoMsg("Total payroll: " + String.format("%.2f", total != null ? total : 0.0));
                } catch (Exception ex) {
                    errorMsg("Failed to calculate total payroll: " + ex.getMessage());
                }
            }
        }.execute();
    }

    // =====================================================
    // 7. Log out
    // =====================================================
    private void logOut() {
        dispose();
        new LoginWindow().setVisible(true);
    }

    // So you can test this window alone: right-click file -> Run File
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new AdminWindow().setVisible(true));
    }
}

