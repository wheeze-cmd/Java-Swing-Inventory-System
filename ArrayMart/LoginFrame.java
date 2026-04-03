import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("ArrayMart — Login");
        setSize(360, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        // Simple styling
        JPanel card = new JPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        card.add(new JLabel("Username:"), c);

        c.gridx = 1; c.gridy = 0;
        usernameField = new JTextField(14);
        card.add(usernameField, c);

        c.gridx = 0; c.gridy = 1;
        card.add(new JLabel("Password:"), c);

        c.gridx = 1; c.gridy = 1;
        passwordField = new JPasswordField(14);
        card.add(passwordField, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        JPanel btns = new JPanel();
        JButton loginBtn = new JButton("Login");
        JButton exitBtn = new JButton("Exit");

        loginBtn.addActionListener(e -> checkLogin());
        exitBtn.addActionListener(e -> System.exit(0));

        btns.add(loginBtn);
        btns.add(exitBtn);
        card.add(btns, c);

        add(card);
        setVisible(true);
    }

    private void checkLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Hardcoded credentials 
        if ("admin".equals(username) && "admin123".equals(password)) {
            // Open main app and close login
            new ArrayMart();
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            usernameField.setText("");
            passwordField.setText("");
            usernameField.requestFocus();
        }
    }

    public static void main(String[] args) {
        // Start UI on EDT
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
