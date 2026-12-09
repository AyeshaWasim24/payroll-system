/*import db.EmployeeDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;
import model.Employee;
import model.FullTimeEmployee;
import model.Manager;
import model.PartTimeEmployee;
import model.User;

public class ConsoleMain {

    private static final Scanner sc = new Scanner(System.in);
    private static final EmployeeDAO dao = new EmployeeDAO();

    static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    static double readDouble(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    static String readText(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    static User login() {
        String username = readText("Username: ");
        String password = readText("Password: ");
        try {
            return dao.login(username, password);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return null;
        }
    }

    static User loginWithAttempts() {
        for (int i = 1; i <= 3; i++) {
            User u = login();
            if (u != null) {
                return u;
            }
            System.out.println("Wrong username or password. Attempt " + i + " of 3.");
        }
        return null;
    }

    static void addEmployee() {
        System.out.println("\n1. Full-Time  2. Part-Time  3. Manager");
        int type;
        while (true) {
            type = readInt("Choose type: ");
            if (type < 1 || type > 3) {
                System.out.println("Invalid type.");
            } else {
                break;
            }
        }

        int id;
        while (true) {
            id = readInt("Enter ID: ");
            if (id <= 0) {
                System.out.println("ID must be positive.");
            } else {
                try {
                    if (dao.getEmployeeById(id) != null) {
                        System.out.println("An employee with this ID already exists.");
                    } else {
                        break;
                    }
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                    return;
                }
            }
        }

        String name;
        while (true) {
            name = readText("Enter name: ");
            if (name.isEmpty()) {
                System.out.println("This field cannot be empty! Please try again.");
            } else {
                break;
            }
        }

        String username;
        while (true) {
            username = readText("Enter username for this employee: ");
            if (username.isEmpty()) {
                System.out.println("Username cannot be empty!");
            } else {
                break;
            }
        }

        String password;
        while (true) {
            password = readText("Enter password for this employee: ");
            if (password.isEmpty()) {
                System.out.println("Password cannot be empty!");
            } else {
                break;
            }
        }

        while (true) {
            try {
                Employee emp;
                switch (type) {
                    case 1:
                        emp = new FullTimeEmployee(id, name,
                                readDouble("Base salary: "), readDouble("Bonus: "));
                        break;
                    case 2:
                        emp = new PartTimeEmployee(id, name,
                                readDouble("Hours worked: "), readDouble("Hourly rate: "));
                        break;
                    default:
                        emp = new Manager(id, name,
                                readDouble("Base salary: "), readDouble("Bonus: "),
                                readDouble("Allowance: "));
                        break;
                }
                User u = new User(username, password, "EMPLOYEE", id);
                dao.addEmployee(emp, u);
                System.out.println("Employee added successfully.");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
                break;
            }
        }
    }

    static void showAll() {
        try {
            ArrayList<Employee> employees = dao.getAllEmployees();
            if (employees.isEmpty()) {
                System.out.println("No employees added yet.");
                return;
            }
            for (Employee e : employees) {
                System.out.println(e.getId() + " | " + e.getType() + " | "
                        + e.getName() + " | " + e.calculatePay());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void showOnePay() {
        int id = readInt("Enter employee ID: ");
        try {
            Employee e = dao.getEmployeeById(id);
            if (e == null) {
                System.out.println("Employee not found.");
            } else {
                System.out.println(e.getName() + " (" + e.getType() + ") earns: " + e.calculatePay());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void totalPayroll() {
        try {
            double total = 0;
            for (Employee e : dao.getAllEmployees()) {
                total += e.calculatePay();
            }
            System.out.println("Total payroll: " + total);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void deleteEmployee() {
        int id = readInt("Enter ID of employee to delete: ");
        try {
            Employee e = dao.getEmployeeById(id);
            if (e == null) {
                System.out.println("Employee not found.");
                return;
            }
            String answer = readText("Delete " + e.getName() + "? (y/n): ");
            if (!answer.equalsIgnoreCase("y")) {
                System.out.println("Cancelled.");
                return;
            }
            dao.deleteEmployee(id);
            System.out.println("Employee deleted.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void editEmployee() {
        int id = readInt("Enter ID of employee to edit: ");
        try {
            Employee e = dao.getEmployeeById(id);
            if (e == null) {
                System.out.println("Employee not found.");
                return;
            }

            System.out.println("Editing " + e.getName() + " (" + e.getType() + ")");
            System.out.println("1. Change name and username");
            System.out.println("2. Change pay details");
            System.out.println("3. Cancel");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    String newName = readText("Enter new name: ");
                    e.setName(newName);
                    dao.updateEmployee(e);
                    System.out.println("Name updated.");

                    String newUsername = readText("Enter new username (or leave blank to keep): ");
                    if (!newUsername.isEmpty()) {
                        dao.updateUsername(id, newUsername);
                        System.out.println("Username updated.");
                    }
                    break;
                case 2:
                    editPayDetails(e);
                    dao.updateEmployee(e);
                    System.out.println("Pay details updated.");
                    break;
                default:
                    System.out.println("Cancelled.");
                    break;
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void editPayDetails(Employee e) {
        while (true) {
            if (e instanceof Manager) {
                Manager m = (Manager) e;
                System.out.println("1. Base salary  2. Bonus  3. Allowance  0. Done");
                int c = readInt("What do you want to change: ");
                if (c == 0) {
                    return;
                }
                try {
                    if (c == 1) {
                        m.setBaseSalary(readDouble("New base salary: "));
                    } else if (c == 2) {
                        m.setBonus(readDouble("New bonus: "));
                    } else if (c == 3) {
                        m.setAllowance(readDouble("New allowance: "));
                    } else {
                        System.out.println("Invalid choice.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            } else if (e instanceof FullTimeEmployee) {
                FullTimeEmployee f = (FullTimeEmployee) e;
                System.out.println("1. Base salary  2. Bonus  0. Done");
                int c = readInt("What do you want to change: ");
                if (c == 0) {
                    return;
                }
                try {
                    if (c == 1) {
                        f.setBaseSalary(readDouble("New base salary: "));
                    } else if (c == 2) {
                        f.setBonus(readDouble("New bonus: "));
                    } else {
                        System.out.println("Invalid choice.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            } else if (e instanceof PartTimeEmployee) {
                PartTimeEmployee p = (PartTimeEmployee) e;
                System.out.println("1. Hours worked  2. Hourly rate  0. Done");
                int c = readInt("What do you want to change: ");
                if (c == 0) {
                    return;
                }
                try {
                    if (c == 1) {
                        p.setHoursWorked(readDouble("New hours worked: "));
                    } else if (c == 2) {
                        p.setHourlyRate(readDouble("New hourly rate: "));
                    } else {
                        System.out.println("Invalid choice.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println("\n1. Login   2. Exit");
            int option = readInt("Enter choice: ");

            switch (option) {
                case 1:
                    User current = loginWithAttempts();
                    if (current == null) {
                        System.out.println("Too many failed attempts.");
                    } else if ("ADMIN".equalsIgnoreCase(current.getRole())) {
                        adminMenu();
                    } else {
                        employeeMenu(current);
                    }
                    break;
                case 2:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice.");
                    break;
            }
        }
    }

    static void adminMenu() {
        int choice;
        do {
            System.out.println("1. Add employee");
            System.out.println("2. Show all employees");
            System.out.println("3. Calculate pay of one employee");
            System.out.println("4. Show total payroll");
            System.out.println("5. Edit employee");
            System.out.println("6. Delete employee");
            System.out.println("7. Log out");
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: addEmployee(); break;
                case 2: showAll(); break;
                case 3: showOnePay(); break;
                case 4: totalPayroll(); break;
                case 5: editEmployee(); break;
                case 6: deleteEmployee(); break;
                case 7: System.out.println("Logged out."); break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 7);
    }

    static void employeeMenu(User user) {
        try {
            Employee me = dao.getEmployeeById(user.getEmployeeId());
            if (me == null) {
                System.out.println("Your employee record was not found.");
                return;
            }

            int choice;
            do {
                System.out.println("\n===== Employee Menu =====");
                System.out.println("1. View my details");
                System.out.println("2. View my salary");
                System.out.println("3. Logout");
                choice = readInt("Enter choice: ");

                switch (choice) {
                    case 1:
                        System.out.println(me.getId() + " | " + me.getType() + " | " + me.getName());
                        break;
                    case 2:
                        System.out.println("Your salary: " + me.calculatePay());
                        break;
                    case 3:
                        System.out.println("Logged out.");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } while (choice != 3);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}*/
