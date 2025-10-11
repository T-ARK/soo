package src;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class RegisterDialog extends JDialog {
    private JTextField nameField = new JTextField(20);
    private JTextField userField = new JTextField(20);
    private JPasswordField passField = new JPasswordField(20);
    private JButton registerBtn = new JButton("Register");
    private JButton cancelBtn = new JButton("Cancel");
    private java.util.function.Consumer<User> onRegistered;

    public RegisterDialog(Window owner, java.util.function.Consumer<User> onRegistered) {
        super(owner, "Register", ModalityType.APPLICATION_MODAL);
        this.onRegistered = onRegistered;
        setLayout(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(5,5,5,5); c.anchor = GridBagConstraints.WEST;
        c.gridx=0; c.gridy=0; add(new JLabel("Name:"), c); c.gridx=1; add(nameField, c);
        c.gridx=0; c.gridy++; add(new JLabel("Username:"), c); c.gridx=1; add(userField, c);
        c.gridx=0; c.gridy++; add(new JLabel("Password:"), c); c.gridx=1; add(passField, c);
        c.gridx=0; c.gridy++; JPanel p = new JPanel(); p.add(registerBtn); p.add(cancelBtn); add(p, c);

        registerBtn.addActionListener(e -> doRegister());
        cancelBtn.addActionListener(e -> { setVisible(false); dispose(); });

        pack(); setLocationRelativeTo(owner);
    }

    private void doRegister() {
        String name = nameField.getText().trim();
        String uname = userField.getText().trim();
        char[] pwd = passField.getPassword();
        if (uname.isEmpty() || pwd.length == 0) { JOptionPane.showMessageDialog(this, "Enter username and password."); return; }
        try {
            boolean ok = AuthManager.signup(uname, pwd, name);
            if (!ok) { JOptionPane.showMessageDialog(this, "Username already exists."); return; }
            User u = AuthManager.login(uname, pwd);
            JOptionPane.showMessageDialog(this, "Registration successful.");
            setVisible(false); dispose(); onRegistered.accept(u);
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage()); }
    }
}
