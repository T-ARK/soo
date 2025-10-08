package src;

public class Recipe {
    private int id;
    private int userId;
    private String title;
    private String category;
    private String ingredients; // newline-separated
    private String steps; // newline-separated
    private String tags; // comma-separated

    public Recipe(int id, int userId, String title, String category, String ingredients, String steps, String tags) {
        this.id = id; this.userId = userId; this.title = title; this.category = category; this.ingredients = ingredients; this.steps = steps; this.tags = tags;
    }

    public Recipe(int userId, String title, String category, String ingredients, String steps, String tags) {
        this(-1, userId, title, category, ingredients, steps, tags);
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getIngredients() { return ingredients; }
    public String getSteps() { return steps; }
    public String getTags() { return tags; }

    public void setId(int id) { this.id = id; }
}
