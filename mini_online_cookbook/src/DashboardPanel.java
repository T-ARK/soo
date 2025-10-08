package src;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

public class DashboardPanel extends JPanel {
    private User user;
    private JButton logoutBtn = new JButton("Logout");
    private JLabel welcome = new JLabel(" ");
    private JTextField searchName = new JTextField(12);
    private JTextField searchCategory = new JTextField(10);
    private JTextField searchIngredient = new JTextField(10);
    private JButton searchBtn = new JButton("Search");
    private JButton refreshBtn = new JButton("Refresh");
    private JButton addBtn = new JButton("Add Recipe");
    private JButton favoritesBtn = new JButton("Favorites");
    private DefaultListModel<Recipe> listModel = new DefaultListModel<>();
    private JList<Recipe> recipeList = new JList<>(listModel);
    private JTextArea detailsArea = new JTextArea();
    private JButton editBtn = new JButton("Edit");
    private JButton deleteBtn = new JButton("Delete");
    private JButton favToggleBtn = new JButton("Toggle Favorite");
    private Runnable onLogout;

    public DashboardPanel(Runnable onLogout) {
        this.onLogout = onLogout;
        setLayout(new BorderLayout());
        JPanel top = new JPanel();
        top.add(welcome);
        top.add(logoutBtn);
        add(top, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout());
        JPanel controls = new JPanel();
        controls.add(new JLabel("Name:")); controls.add(searchName);
        controls.add(new JLabel("Category:")); controls.add(searchCategory);
        controls.add(new JLabel("Ingredient:")); controls.add(searchIngredient);
        controls.add(searchBtn); controls.add(refreshBtn);
        left.add(controls, BorderLayout.NORTH);
        recipeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        left.add(new JScrollPane(recipeList), BorderLayout.CENTER);
        JPanel leftBottom = new JPanel(); leftBottom.add(addBtn); leftBottom.add(favoritesBtn); left.add(leftBottom, BorderLayout.SOUTH);

        detailsArea.setEditable(false); detailsArea.setLineWrap(true); detailsArea.setWrapStyleWord(true);
        JPanel right = new JPanel(new BorderLayout()); right.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        JPanel actions = new JPanel(); actions.add(editBtn); actions.add(deleteBtn); actions.add(favToggleBtn); right.add(actions, BorderLayout.SOUTH);

        add(left, BorderLayout.WEST); add(right, BorderLayout.CENTER);

    logoutBtn.addActionListener(e -> onLogout.run());
        searchBtn.addActionListener(e -> doSearch());
        refreshBtn.addActionListener(e -> loadAll());
        addBtn.addActionListener(e -> openRecipeForm(null));
        favoritesBtn.addActionListener(e -> showFavorites());
        recipeList.addListSelectionListener(e -> showDetails());
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        favToggleBtn.addActionListener(e -> toggleFavorite());
    }

    public void setUser(User user) {
        this.user = user; welcome.setText("Welcome, " + user.getUsername());
        loadAll();
    }

    private void loadAll() {
        listModel.clear();
        try {
            List<Recipe> list = RecipeDAO.listByUser(user.getId());
            for (Recipe r: list) listModel.addElement(r);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void doSearch() {
        listModel.clear();
        try {
            List<Recipe> list = RecipeDAO.search(user.getId(), searchName.getText().trim(), searchCategory.getText().trim(), searchIngredient.getText().trim());
            for (Recipe r: list) listModel.addElement(r);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void showDetails() {
        Recipe sel = recipeList.getSelectedValue();
        if (sel == null) { detailsArea.setText(""); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("Title: ").append(sel.getTitle()).append("\n");
        sb.append("Category: ").append(sel.getCategory()).append("\n");
        sb.append("Tags: ").append(sel.getTags()).append("\n\n");
        sb.append("Ingredients:\n").append(sel.getIngredients()).append("\n\n");
        sb.append("Steps:\n").append(sel.getSteps()).append("\n");
        try {
            boolean fav = FavoriteDAO.isFavorite(user.getId(), sel.getId());
            sb.append("\nFavorite: ").append(fav ? "Yes" : "No");
        } catch (SQLException e) { }
        detailsArea.setText(sb.toString());
    }

    private void openRecipeForm(Recipe r) {
        RecipeFormDialog dlg = new RecipeFormDialog(SwingUtilities.getWindowAncestor(this), user, r, saved -> { loadAll(); });
        dlg.setVisible(true);
    }

    private void editSelected() {
        Recipe sel = recipeList.getSelectedValue(); if (sel == null) return;
        openRecipeForm(sel);
    }

    private void deleteSelected() {
        Recipe sel = recipeList.getSelectedValue(); if (sel == null) return;
        int ans = JOptionPane.showConfirmDialog(this, "Delete recipe?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            boolean ok = RecipeDAO.deleteRecipe(sel.getId(), user.getId());
            if (ok) { JOptionPane.showMessageDialog(this, "Recipe deleted successfully."); loadAll(); }
            else JOptionPane.showMessageDialog(this, "Could not delete (maybe you don't own it).");
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void toggleFavorite() {
        Recipe sel = recipeList.getSelectedValue(); if (sel == null) return;
        try {
            boolean cur = FavoriteDAO.isFavorite(user.getId(), sel.getId());
            FavoriteDAO.setFavorite(user.getId(), sel.getId(), !cur);
            JOptionPane.showMessageDialog(this, !cur ? "Added to favorites." : "Removed from favorites.");
            showDetails();
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void showFavorites() {
        listModel.clear();
        try {
            List<Recipe> list = FavoriteDAO.listFavorites(user.getId());
            for (Recipe r: list) listModel.addElement(r);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }
}
