
import model.*;
import java.util.ArrayList;   
import java.util.Scanner;     

public class ConsoleMain {

    static Scanner sc = new Scanner(System.in);
    
    static ArrayList<Employee> employees = new ArrayList<>();
    static ArrayList<User> users = new ArrayList<>();
    // ---------- helper methods for safe input ----------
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

    // ---------- menu actions ----------
    static User login() {
    String username = readText("Username: ");
    String password = readText("Password: ");
    for (User u : users) {
        if (u.getUsername().equals(username) && u.checkPassword(password)) {
            return u;
        }
    }
    return null;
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
    static Employee findById(int id) {
        for (Employee e : employees) {      
            if (e.getId() == id) {
                return e;
            }
        }
        return null;                        
    }
    static User findUserByUsername(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }
    static User findUserByEmployeeId(int employeeId) {
    for (User u : users) {
        if (u.getEmployeeId() == employeeId) {
            return u;
        }
    }
    return null;
}
static void addEmployee() {
        System.out.println("\n1. Full-Time  2. Part-Time  3. Manager");
        int type;
        while(true){
            type = readInt("Choose type: ");
            if (type < 1 || type > 3) {
                System.out.println("Invalid type.");
            } else {
                break;
            }
        }
        
        int id;
        while(true){
        id = readInt("Enter ID: ");
        if (id <= 0) {
            System.out.println("ID must be positive.");
        } else if (findById(id) != null) {
            System.out.println("An employee with this ID already exists.");
        } else {
            break;
            }
        }
        
        String name;
        while(true){
            name = readText("Enter name: ");
            if (name == null || name.trim().isEmpty()) {
                System.out.println("This field cannot be empty! Please try again.");
            } else {
                name = name.trim();
                break;
            }
        }
        String username;
        while (true) {
            username = readText("Enter username for this employee: ");
            if (username.isEmpty()) {
                System.out.println("Username cannot be empty!");
            } else if (findUserByUsername(username) != null) {
                System.out.println("This username is already taken.");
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
                switch (type) {
                    case 1: {
                        double salary = readDouble("Base salary: ");
                        double bonus = readDouble("Bonus: ");
                        employees.add(new FullTimeEmployee(id, name, salary, bonus));
                        break;
                    }
                    case 2: {
                        double hours = readDouble("Hours worked: ");
                        double rate = readDouble("Hourly rate: ");
                        employees.add(new PartTimeEmployee(id, name, hours, rate));
                        break;
                    }
                    case 3: {
                        double salary = readDouble("Base salary: ");
                        double bonus = readDouble("Bonus: ");
                        double allowance = readDouble("Allowance: ");
                        employees.add(new Manager(id, name, salary, bonus, allowance));
                        break;
                    }
                }
                users.add(new User(username, password, "EMPLOYEE", id));
                System.out.println("Employee added successfully.");
                break;
                
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage() + " \n");
            }
        }
    }

    static void showAll() {
        if (employees.isEmpty()) {
            System.out.println("No employees added yet.");
            return;
        }
        for (Employee e : employees) {
            System.out.println(e.getId() + " | " + e.getType() + " | "
                    + e.getName() + " | " + e.calculatePay());
        }
    }

    static void showOnePay() {
        int id = readInt("Enter employee ID: ");
        Employee e = findById(id);
        if (e == null) {
            System.out.println("Employee not found.");
        } else {
            System.out.println(e.getName() + " (" + e.getType() + ") earns: " + e.calculatePay());
        }
    }

    static void totalPayroll() {
        double total = 0;
        for (Employee e : employees) {
            total += e.calculatePay();
        }
        System.out.println("Total payroll: " + total);
    }
    static void deleteEmployee() {
    int id = readInt("Enter ID of employee to delete: ");
    Employee e = findById(id);
    if (e == null) {
        System.out.println("Employee not found.");
        return;
    }

    String answer = readText("Delete " + e.getName() + "? (y/n): ");
    if (!answer.equalsIgnoreCase("y")) {
        System.out.println("Cancelled.");
        return;
    }

    employees.remove(e);

    User account = null;
    for (User u : users) {
        if (u.getEmployeeId() == id) {
            account = u;
        }
    }
    if (account != null) {
        users.remove(account);
    }
    System.out.println("Employee deleted.");
        }
    static void editEmployee() {
    int id = readInt("Enter ID of employee to edit: ");
    Employee e = findById(id);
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
                while (true) {
                    String newName = readText("Enter new name: ");
                    try {
                        e.setName(newName);
                        System.out.println("Name updated.");
                        break;
                    } catch (IllegalArgumentException ex) {
                        System.out.println("Error: " + ex.getMessage());
                    }
                }               User account = findUserByEmployeeId(id);
                if (account != null) {
                    while (true) {
                        String newUsername = readText("Enter new username (current: " + account.getUsername() + "): ");
                        User other = findUserByUsername(newUsername);
                        if (newUsername.isEmpty()) {
                            System.out.println("Username cannot be empty!");
                        } else if (other != null && other != account) {
                            System.out.println("This username is already taken.");
                        } else {
                            account.setUsername(newUsername);
                            System.out.println("Username updated.");
                            break;
                        }
                    }
                }           break;
            case 2:
                editPayDetails(e);
                break;
            default:
                System.out.println("Cancelled.");
                break;
        }
    }
    static void editPayDetails(Employee e) {
    while (true) {
    if (e instanceof Manager) {
        Manager m = (Manager) e;
        System.out.println("1. Base salary  2. Bonus  3. Allowance  0.Done");
        int c = readInt("What do you want to change: ");
        if (c == 0) return;    
        while (true) {
            try {
                switch (c) {
                    case 1:
                        m.setBaseSalary(readDouble("New base salary: "));
                        break;
                    case 2:
                        m.setBonus(readDouble("New bonus: "));
                        break;
                    case 3:
                        m.setAllowance(readDouble("New allowance: "));
                        break;
                    default:
                        System.out.println("Invalid choice.");
                        return;
                }
                System.out.println("Updated.");
                break;
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    } else if (e instanceof FullTimeEmployee) {
        FullTimeEmployee f = (FullTimeEmployee) e;
        System.out.println("1. Base salary  2. Bonus    0. Done");
        int c = readInt("What do you want to change: ");
        if (c == 0) return;     
        while (true) {
            try {
                switch (c) {                
                    case 1:
                        f.setBaseSalary(readDouble("New base salary: "));
                        break;
                    case 2:
                        f.setBonus(readDouble("New bonus: "));
                        break;
                    default:
                        System.out.println("Invalid choice.");
                        return;
                }
                System.out.println("Updated.");
                break;
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    } else if (e instanceof PartTimeEmployee) {
        PartTimeEmployee p = (PartTimeEmployee) e;
        System.out.println("1. Hours worked  2. Hourly rate 0. Done");
        int c = readInt("What do you want to change: ");
        if (c == 0) return;     
        while (true) {
            try {
                switch (c) {
                    case 1:
                        p.setHoursWorked(readDouble("New hours worked: "));
                        break;
                    case 2:
                        p.setHourlyRate(readDouble("New hourly rate: "));
                        break;
                    default:
                        System.out.println("Invalid choice.");
                        return;
                }
                System.out.println("Updated.");
                break;
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}
    }
    
    // ---------- main ----------
    public static void main(String[] args) {
    users.add(new User("admin", "1234", "ADMIN", 0));

    boolean running = true;
    while (running) {
        System.out.println("\n1. Login   2. Exit");
        int option = readInt("Enter choice: ");

        switch (option) {
            case 1:
                User current = loginWithAttempts();
                if (current == null) {
                    System.out.println("Too many failed attempts.");
                } else if (current.getRole().equals("ADMIN")) {
                    adminMenu();
                } else {
                    employeeMenu(current);
                }   break;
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
    static void adminMenu(){
        int choice;
        do{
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
        }while(choice != 7);
                }
    static void employeeMenu(User user) {
    Employee me = findById(user.getEmployeeId());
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
}
    
}
