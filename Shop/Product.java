package Shop;

public class Product {
    private int id;
    private String category = ShopStorage.DECOR;
    private String name = "";
    private int price;
    private String imagePath = "";
    private String details = "";
    private boolean visible = true;

    public Product() { }

    public Product(int id, String category, String name, int price, String imagePath, String details, boolean visible) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.price = price;
        this.imagePath = imagePath;
        this.details = details;
        this.visible = visible;
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getImagePath() { return imagePath; }
    // One detail per line, for example "Weight : 155 grams".
    public String getDetails() { return details; }
    public boolean isVisible() { return visible; }

    public void setId(int id) { this.id = id; }
    public void setCategory(String category) { this.category = category; }
    public void setName(String name) { this.name = name; }
    public void setPrice(int price) { this.price = price; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setDetails(String details) { this.details = details; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public Product copy() {
        return new Product(id, category, name, price, imagePath, details, visible);
    }

    // Shown in the admin dashboard drop-down.
    @Override
    public String toString() {
        return name + "  -  ৳ " + price + (visible ? "" : "   [Hidden]");
    }
}
