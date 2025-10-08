package src;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class LoginPanel extends JPanel {
    private JTextField userField = new JTextField(20);
    private JPasswordField passField = new JPasswordField(20);
    private JButton loginBtn = new JButton("Login");
    private JButton signupBtn = new JButton("Sign up");
    private JLabel feedback = new JLabel(" ");
    private java.util.function.Consumer<User> onLogin;
    private java.util.function.Consumer<User> onSignup;

    public LoginPanel(java.util.function.Consumer<User> onLogin, java.util.function.Consumer<User> onSignup) {
        this.onLogin = onLogin; this.onSignup = onSignup;
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; add(new JLabel("Mini Online CookBook"), c);
        c.gridwidth = 1; c.gridy++;
        add(new JLabel("Username:"), c); c.gridx=1; add(userField, c);
        c.gridx=0; c.gridy++; add(new JLabel("Password:"), c); c.gridx=1; add(passField, c);
        c.gridy++; c.gridx=0; add(loginBtn, c); c.gridx=1; add(signupBtn, c);
        c.gridy++; c.gridx=0; c.gridwidth=2; add(feedback, c);

        loginBtn.addActionListener(e -> doLogin());
        signupBtn.addActionListener(e -> doSignup());
    }

    private void doLogin() {
        String uname = userField.getText().trim();
        char[] pwd = passField.getPassword();
        if (uname.isEmpty() || pwd.length == 0) { feedback.setText("Enter username and password."); return; }
        try {
            User u = AuthManager.login(uname, pwd);
            if (u == null) {
                feedback.setText("Login failed. Check credentials or you may be locked out after 3 failed attempts.");
            } else {
                feedback.setText("Login successful.");
                onLogin.accept(u);
            }
        } catch (SQLException ex) {
            ex.printStackTrace(); feedback.setText("Database error: " + ex.getMessage());
        }
    }

    private void doSignup() {
        String uname = userField.getText().trim();
        char[] pwd = passField.getPassword();
        if (uname.isEmpty() || pwd.length == 0) { feedback.setText("Enter username and password to sign up."); return; }
        try {
            boolean ok = AuthManager.signup(uname, pwd);
            if (!ok) { feedback.setText("Username already exists."); }
            else {
                // auto-login after signup
                User u = AuthManager.login(uname, pwd);
                feedback.setText("Signup successful.");
                onSignup.accept(u);
            }
        } catch (SQLException ex) {
            ex.printStackTrace(); feedback.setText("DB error: " + ex.getMessage());
        }
    }

    public void reset() {
        userField.setText(""); passField.setText(""); feedback.setText(" ");
    }
}
