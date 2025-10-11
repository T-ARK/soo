package src;

import java.awt.*;
import javax.swing.*;

public class AppFrame extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel cardPanel = new JPanel(cards);
    private LoginPanel loginPanel;
    private DashboardPanel dashboardPanel;
    private User currentUser;

    public AppFrame() {
        super("Mini Online CookBook");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        loginPanel = new LoginPanel(this::onLogin, this::onSignup);
        dashboardPanel = new DashboardPanel(this::logout);

        cardPanel.add(loginPanel, "login");
        cardPanel.add(dashboardPanel, "dashboard");
        add(cardPanel);

        cards.show(cardPanel, "login");
        setVisible(true);
    }

    private void onLogin(User user) {
        this.currentUser = user;
        dashboardPanel.setUser(user);
        cards.show(cardPanel, "dashboard");
    }

    private void onSignup(User user) {
        this.currentUser = user;
        dashboardPanel.setUser(user);
        cards.show(cardPanel, "dashboard");
    }

    private void logout() {
        this.currentUser = null;
        loginPanel.reset();
        cards.show(cardPanel, "login");
    }
}
