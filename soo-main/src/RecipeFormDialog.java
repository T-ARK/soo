package src;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class RecipeFormDialog extends JDialog {
    private JTextField titleField = new JTextField(20);
    private JTextField categoryField = new JTextField(15);
    private JTextField tagsField = new JTextField(20);
    private JTextField imageField = new JTextField(30);
    private JButton chooseImageBtn = new JButton("Choose...");
    private JTextArea ingredientsArea = new JTextArea(8, 30);
    private JTextArea stepsArea = new JTextArea(8, 30);
    private JButton saveBtn = new JButton("Save");
    private JButton cancelBtn = new JButton("Cancel");
    private User user;
    private Recipe editRecipe; // null if add
    private java.util.function.Consumer<Boolean> onSaved;

    public RecipeFormDialog(Window owner, User user, Recipe r, java.util.function.Consumer<Boolean> onSaved) {
        super(owner, "Recipe", ModalityType.APPLICATION_MODAL);
        this.user = user; this.editRecipe = r; this.onSaved = onSaved;
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout()); GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(4,4,4,4); c.anchor = GridBagConstraints.WEST;
        c.gridx=0; c.gridy=0; form.add(new JLabel("Title:"), c); c.gridx=1; form.add(titleField, c);
        c.gridx=0; c.gridy++; form.add(new JLabel("Category:"), c); c.gridx=1; form.add(categoryField, c);
        c.gridx=0; c.gridy++; form.add(new JLabel("Tags (comma):"), c); c.gridx=1; form.add(tagsField, c);
    c.gridx=0; c.gridy++; form.add(new JLabel("Image (path or URL):"), c); c.gridx=1; JPanel imgp = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); imgp.add(imageField); imgp.add(chooseImageBtn); form.add(imgp, c);
        c.gridx=0; c.gridy++; form.add(new JLabel("Ingredients (one per line):"), c); c.gridx=1; form.add(new JScrollPane(ingredientsArea), c);
        c.gridx=0; c.gridy++; form.add(new JLabel("Steps (one per line):"), c); c.gridx=1; form.add(new JScrollPane(stepsArea), c);
        add(form, BorderLayout.CENTER);
        JPanel buttons = new JPanel(); buttons.add(saveBtn); buttons.add(cancelBtn); add(buttons, BorderLayout.SOUTH);

        if (r != null) {
            titleField.setText(r.getTitle()); categoryField.setText(r.getCategory()); tagsField.setText(r.getTags()); ingredientsArea.setText(r.getIngredients()); stepsArea.setText(r.getSteps());
            imageField.setText(r.getImagePath() != null ? r.getImagePath() : "");
        }

        saveBtn.addActionListener(e -> save());
        cancelBtn.addActionListener(e -> { setVisible(false); dispose(); });
        chooseImageBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            int rv = fc.showOpenDialog(this);
            if (rv == JFileChooser.APPROVE_OPTION) {
                imageField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        pack(); setLocationRelativeTo(owner);
    }

    private void save() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { JOptionPane.showMessageDialog(this, "Title required."); return; }
        String category = categoryField.getText().trim();
        String tags = tagsField.getText().trim();
    String imagePath = imageField.getText().trim();
        String ingredients = ingredientsArea.getText().trim();
        String steps = stepsArea.getText().trim();
        if (ingredients.isEmpty() || steps.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingredients and steps required."); return; }

        try {
            if (editRecipe == null) {
                Recipe r = new Recipe(user.getId(), title, category, ingredients, steps, tags);
                boolean ok = RecipeDAO.addRecipe(r);
                if (ok && imagePath.length() > 0) { r.setImagePath(imagePath); RecipeDAO.updateRecipe(r); }
                if (!ok) { JOptionPane.showMessageDialog(this, "A recipe with that title already exists."); return; }
                JOptionPane.showMessageDialog(this, "Recipe added successfully.");
            } else {
                editRecipe = new Recipe(editRecipe.getId(), user.getId(), title, category, ingredients, steps, tags, imagePath);
                boolean ok = RecipeDAO.updateRecipe(editRecipe);
                if (!ok) { JOptionPane.showMessageDialog(this, "Could not update recipe (duplicate title?)."); return; }
                JOptionPane.showMessageDialog(this, "Recipe updated successfully.");
            }
            setVisible(false); dispose(); onSaved.accept(true);
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + e.getMessage()); }
    }
}
