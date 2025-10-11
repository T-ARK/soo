package src;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JSplitPane;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.ImageIcon;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

public class DashboardPanel extends JPanel {
    private User user;
    private JButton logoutBtn = new JButton("Logout");
    private JLabel welcome = new JLabel(" ");
    private JTextField searchName = new JTextField(20);
    private JButton searchBtn = new JButton("Search");
    private JButton refreshBtn = new JButton("Refresh");
    private JButton addBtn = new JButton("Add Recipe");
    private JButton favoritesBtn = new JButton("Favorites");
    private JButton allBtn = new JButton("All Recipes");
    private RecipeTableModel tableModel = new RecipeTableModel();
    private JTable recipeTable = new JTable(tableModel);
    private JTextArea detailsArea = new JTextArea();
    private JButton updateBtn = new JButton("Update");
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
    controls.add(searchBtn); controls.add(refreshBtn);
    left.add(controls, BorderLayout.NORTH);
    recipeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    recipeTable.setRowHeight(64);
    recipeTable.getColumnModel().getColumn(0).setPreferredWidth(70); // image
    recipeTable.getColumnModel().getColumn(1).setPreferredWidth(180); // title
    recipeTable.getColumnModel().getColumn(2).setPreferredWidth(120); // category
    recipeTable.getColumnModel().getColumn(3).setPreferredWidth(120); // tags
    recipeTable.getColumnModel().getColumn(4).setPreferredWidth(300); // ingredients
    recipeTable.setDefaultRenderer(ImageIcon.class, new ImageRenderer());
    left.add(new JScrollPane(recipeTable), BorderLayout.CENTER);
    JPanel leftBottom = new JPanel(); leftBottom.add(addBtn); leftBottom.add(favoritesBtn); leftBottom.add(allBtn); left.add(leftBottom, BorderLayout.SOUTH);

        detailsArea.setEditable(false); detailsArea.setLineWrap(true); detailsArea.setWrapStyleWord(true);
        JPanel right = new JPanel(new BorderLayout()); right.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
    JPanel actions = new JPanel(); actions.add(updateBtn); actions.add(deleteBtn); actions.add(favToggleBtn); right.add(actions, BorderLayout.SOUTH);

    // Make left and right panels adjustable by the user
    JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
    split.setResizeWeight(0.35); // left takes ~35%, right 65% by default
    split.setOneTouchExpandable(true);
    add(split, BorderLayout.CENTER);

    logoutBtn.addActionListener(e -> onLogout.run());
        searchBtn.addActionListener(e -> doSearch());
        refreshBtn.addActionListener(e -> loadAll());
        addBtn.addActionListener(e -> openRecipeForm(null));
    favoritesBtn.addActionListener(e -> showFavorites());
    allBtn.addActionListener(e -> loadAllRecipes());
    recipeTable.getSelectionModel().addListSelectionListener(e -> showDetails());
        updateBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        favToggleBtn.addActionListener(e -> toggleFavorite());

        // Double-click on table row to open update form
        recipeTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editSelected();
            }
        });
    }

    public void setUser(User user) {
        this.user = user; welcome.setText("Welcome, " + user.getUsername());
        loadAll();
    }

    private void loadAll() {
        tableModel.clear();
        try {
            List<Recipe> list = RecipeDAO.listByUser(user.getId());
            for (Recipe r: list) tableModel.addRecipe(r);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void doSearch() {
        tableModel.clear();
        try {
            List<Recipe> list = RecipeDAO.searchAllByName(searchName.getText().trim());
            for (Recipe r: list) tableModel.addRecipe(r);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void showDetails() {
        int selRow = recipeTable.getSelectedRow();
        Recipe sel = selRow >= 0 ? tableModel.getRecipeAt(selRow) : null;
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
        int selRow = recipeTable.getSelectedRow(); if (selRow < 0) return;
        Recipe sel = tableModel.getRecipeAt(selRow);
        openRecipeForm(sel);
    }

    private void deleteSelected() {
        int selRow = recipeTable.getSelectedRow(); if (selRow < 0) return;
        Recipe sel = tableModel.getRecipeAt(selRow);
        int ans = JOptionPane.showConfirmDialog(this, "Delete recipe?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ans != JOptionPane.YES_OPTION) return;
        try {
            boolean ok = RecipeDAO.deleteRecipe(sel.getId(), user.getId());
            if (ok) { JOptionPane.showMessageDialog(this, "Recipe deleted successfully."); loadAll(); }
            else JOptionPane.showMessageDialog(this, "Could not delete (maybe you don't own it).");
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void toggleFavorite() {
        int selRow = recipeTable.getSelectedRow(); if (selRow < 0) return;
        Recipe sel = tableModel.getRecipeAt(selRow);
        try {
            boolean cur = FavoriteDAO.isFavorite(user.getId(), sel.getId());
            FavoriteDAO.setFavorite(user.getId(), sel.getId(), !cur);
            JOptionPane.showMessageDialog(this, !cur ? "Added to favorites." : "Removed from favorites.");
            showDetails();
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void showFavorites() {
        tableModel.clear();
        try {
            List<Recipe> list = FavoriteDAO.listFavorites(user.getId());
            for (Recipe r: list) tableModel.addRecipe(r);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    private void loadAllRecipes() {
        tableModel.clear();
        try {
            List<Recipe> list = RecipeDAO.listAll();
            for (Recipe r: list) tableModel.addRecipe(r);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }

    // Table model and renderers
    private static class RecipeTableModel extends AbstractTableModel {
        private java.util.List<Recipe> rows = new java.util.ArrayList<>();
    private final String[] cols = {"Image","Title","Category","Tags","Ingredients"};
        public void clear() { rows.clear(); fireTableDataChanged(); }
        public void addRecipe(Recipe r) { rows.add(r); fireTableRowsInserted(rows.size()-1, rows.size()-1); }
        public Recipe getRecipeAt(int i) { return rows.get(i); }
        public int getRowCount() { return rows.size(); }
        public int getColumnCount() { return cols.length; }
        public String getColumnName(int c) { return cols[c]; }
        public Class<?> getColumnClass(int c) { if (c==0) return ImageIcon.class; return String.class; }
        public Object getValueAt(int r, int c) {
            Recipe rc = rows.get(r);
            switch(c) {
                case 0:
                    String p = rc.getImagePath();
                    if (p == null || p.isEmpty()) return null;
                    try { ImageIcon ic = new ImageIcon(new java.net.URL(p)); Image img = ic.getImage().getScaledInstance(64,64,Image.SCALE_SMOOTH); return new ImageIcon(img); } catch (Exception ex) {
                        java.io.File f = new java.io.File(p);
                        if (f.exists()) { ImageIcon ic = new ImageIcon(p); Image img = ic.getImage().getScaledInstance(64,64,Image.SCALE_SMOOTH); return new ImageIcon(img); }
                        return null;
                    }
                case 1: return rc.getTitle();
                case 2: return rc.getCategory();
                case 3: return rc.getTags();
                case 4: return rc.getIngredients();
            }
            return null;
        }
    }

    private static class ImageRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = new JLabel(); lbl.setOpaque(true);
            if (value instanceof ImageIcon) lbl.setIcon((ImageIcon)value);
            if (isSelected) lbl.setBackground(table.getSelectionBackground()); else lbl.setBackground(table.getBackground());
            return lbl;
        }
    }
}
