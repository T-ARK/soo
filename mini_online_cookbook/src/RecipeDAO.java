package src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeDAO {
    public static boolean addRecipe(Recipe r) throws SQLException {
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("INSERT INTO recipes(user_id, title, category, ingredients, steps, tags) VALUES(?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getUserId());
            ps.setString(2, r.getTitle());
            ps.setString(3, r.getCategory());
            ps.setString(4, r.getIngredients());
            ps.setString(5, r.getSteps());
            ps.setString(6, r.getTags());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) return false;
            throw e;
        }
    }

    public static boolean updateRecipe(Recipe r) throws SQLException {
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("UPDATE recipes SET title=?, category=?, ingredients=?, steps=?, tags=? WHERE id=? AND user_id=?")) {
            ps.setString(1, r.getTitle());
            ps.setString(2, r.getCategory());
            ps.setString(3, r.getIngredients());
            ps.setString(4, r.getSteps());
            ps.setString(5, r.getTags());
            ps.setInt(6, r.getId());
            ps.setInt(7, r.getUserId());
            int upd = ps.executeUpdate();
            return upd > 0;
        }
    }

    public static boolean deleteRecipe(int recipeId, int userId) throws SQLException {
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("DELETE FROM recipes WHERE id=? AND user_id=?")) {
            ps.setInt(1, recipeId);
            ps.setInt(2, userId);
            int del = ps.executeUpdate();
            return del > 0;
        }
    }

    public static Recipe getRecipeById(int id) throws SQLException {
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("SELECT id,user_id,title,category,ingredients,steps,tags FROM recipes WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Recipe(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7));
            }
        }
    }

    public static List<Recipe> search(int userId, String qName, String qCategory, String qIngredient) throws SQLException {
        // Build flexible query
        StringBuilder sb = new StringBuilder("SELECT id,user_id,title,category,ingredients,steps,tags FROM recipes WHERE user_id = ?");
        List<String> params = new ArrayList<>();
        if (qName != null && !qName.isEmpty()) {
            sb.append(" AND title LIKE ?");
            params.add("%" + qName + "%");
        }
        if (qCategory != null && !qCategory.isEmpty()) {
            sb.append(" AND category LIKE ?");
            params.add("%" + qCategory + "%");
        }
        if (qIngredient != null && !qIngredient.isEmpty()) {
            sb.append(" AND ingredients LIKE ?");
            params.add("%" + qIngredient + "%");
        }
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            ps.setInt(1, userId);
            for (int i = 0; i < params.size(); i++) ps.setString(2 + i, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Recipe> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new Recipe(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)));
                }
                return out;
            }
        }
    }

    public static List<Recipe> listByUser(int userId) throws SQLException {
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("SELECT id,user_id,title,category,ingredients,steps,tags FROM recipes WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Recipe> out = new ArrayList<>();
                while (rs.next()) out.add(new Recipe(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)));
                return out;
            }
        }
    }
}
