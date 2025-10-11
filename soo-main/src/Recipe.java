package src;

public class Recipe {
    private int id;
    private int userId;
    private String title;
    private String category;
    private String ingredients; // newline-separated
    private String steps; // newline-separated
    private String tags; // comma-separated
    private String imagePath; // optional path or URL to an image

    public Recipe(int id, int userId, String title, String category, String ingredients, String steps, String tags) {
        this(id, userId, title, category, ingredients, steps, tags, null);
    }
    public Recipe(int id, int userId, String title, String category, String ingredients, String steps, String tags, String imagePath) {
        this.id = id; this.userId = userId; this.title = title; this.category = category; this.ingredients = ingredients; this.steps = steps; this.tags = tags; this.imagePath = imagePath;
    }

    public Recipe(int userId, String title, String category, String ingredients, String steps, String tags) {
        this(-1, userId, title, category, ingredients, steps, tags, null);
    }

    public Recipe(int userId, String title, String category, String ingredients, String steps, String tags, String imagePath) {
        this(-1, userId, title, category, ingredients, steps, tags, imagePath);
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getIngredients() { return ingredients; }
    public String getSteps() { return steps; }
    public String getTags() { return tags; }

    public String getImagePath() { return imagePath; }

    public void setId(int id) { this.id = id; }

    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
