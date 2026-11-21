package gui;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import model.User;

public class LoginWindow extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private int attempts = 0;

    public LoginWindow() {
        setTitle("Employee Payroll System - Login");
        setSize(350, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(exitButton);
        add(panel);

        // Button click handlers (event listeners)
        loginButton.addActionListener(e -> handleLogin());
        exitButton.addActionListener(e -> System.exit(0));
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username and password cannot be empty.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // TODO (Member B): jab Member A ka DAO tayyar ho jaye, is line ko badal do:
            //     User user = new db.EmployeeDAO().login(username, password);
            User user = dummyLogin(username, password);

            if (user == null) {
                attempts++;
                if (attempts >= 3) {
                    JOptionPane.showMessageDialog(this,
                            "Too many failed attempts. Login is locked.",
                            "Locked", JOptionPane.ERROR_MESSAGE);
                    loginButton.setEnabled(false);
                    usernameField.setEnabled(false);
                    passwordField.setEnabled(false);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Wrong username or password. Attempt " + attempts + " of 3.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    passwordField.setText("");
                }
                return;
            }

            // Login successful: open the window that matches the role
            attempts = 0;
            dispose();
            if (user.getRole().equals("ADMIN")) {
                // TODO: new AdminWindow().setVisible(true);   (Member C ki window)
                JOptionPane.showMessageDialog(null, "Admin window will open here.");
            } else {
                // TODO: new EmployeeWindow(user).setVisible(true);   (Member D ki window)
                JOptionPane.showMessageDialog(null, "Employee window will open here.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Temporary fake login, only for testing before the database is connected
    private User dummyLogin(String username, String password) {
        if (username.equals("admin") && password.equals("1234")) {
            return new User("admin", "1234", "ADMIN", 0);
        }
        if (username.equals("ali") && password.equals("ali123")) {
            return new User("ali", "ali123", "EMPLOYEE", 1);
        }
        return null;
    }

    // Only for testing this window by itself
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginWindow().setVisible(true));
    }
}
