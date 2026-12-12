import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;


    // login a user
    public LoginForm() {
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        emailField = new JTextField(20);

        setTitle("Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Email (to register):"));
        panel.add(emailField);
        panel.add(loginButton);
        panel.add(registerButton);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                String sql = "SELECT userID, role FROM appUser WHERE username = ? AND password = ?";

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setString(1, username);
                    stmt.setString(2, password);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            int userID = rs.getInt(1);
                            boolean isAdmin = "admin".equals(rs.getString(2));

                            MediaManagementForm menu = new MediaManagementForm(userID, isAdmin);
                            menu.setVisible(true);
                            dispose();
                        } else {
                            message("Invalid username or password.");
                        }
                    }
                } catch (SQLException ex) {
                    message("Database error: " + ex.getMessage());
                }
            }
        });


        // register a new user
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String user = usernameField.getText();
                String email = emailField.getText();
                String pass = new String(passwordField.getPassword());

                if (user.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                    message("Fill in all three fields.");
                    return;
                }

                // basic email check
                if (!email.contains("@") || !email.contains(".")) {
                    message("Enter a valid email address.");
                    return;
                }

                String sql = "INSERT INTO appUser(username, email, password) VALUES(?, ?, ?)";

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {

                    stmt.setString(1, user);
                    stmt.setString(2, email);
                    stmt.setString(3, pass);
                    stmt.executeUpdate();

                    message("Registered. You can now log in.");
                } catch (SQLException ex) {
                    if ("23505".equals(ex.getSQLState())) {
                        message("That username or email is already registered.");
                    } else {
                        message("Database error: " + ex.getMessage());
                    }
                }
            }
        });

        add(panel);
        pack();
        setLocationRelativeTo(null);
    }


    // for messages
    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

}
