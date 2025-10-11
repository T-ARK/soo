package src;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDAO {
    public static boolean setFavorite(int userId, int recipeId, boolean fav) throws SQLException {
        try (Connection conn = DBHelper.connect()) {
            if (fav) {
                try (PreparedStatement ps = conn.prepareStatement("INSERT IGNORE INTO favorites(user_id, recipe_id) VALUES(?,?)")) {
                    ps.setInt(1, userId); ps.setInt(2, recipeId); ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM favorites WHERE user_id=? AND recipe_id=?")) {
                    ps.setInt(1, userId); ps.setInt(2, recipeId); ps.executeUpdate();
                }
            }
            return true;
        }
    }

    public static boolean isFavorite(int userId, int recipeId) throws SQLException {
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM favorites WHERE user_id=? AND recipe_id=?")) {
            ps.setInt(1, userId); ps.setInt(2, recipeId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static List<Recipe> listFavorites(int userId) throws SQLException {
        try (Connection conn = DBHelper.connect(); PreparedStatement ps = conn.prepareStatement("SELECT r.id,r.user_id,r.title,r.category,r.ingredients,r.steps,r.tags,r.image_path FROM recipes r JOIN favorites f ON r.id=f.recipe_id WHERE f.user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Recipe> out = new ArrayList<>();
                while (rs.next()) out.add(new Recipe(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8)));
                return out;
            }
        }
    }
}
