package src;

import java.sql.SQLException;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            DBHelper.init();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Failed to initialize database: " + e.getMessage());
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> new AppFrame());
    }
}
