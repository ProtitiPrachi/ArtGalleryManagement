package ArtGallery;

public class Artwork {
    private int id;
    private String title = "";
    private String year = "";
    private String imagePath = "";
    private String thumbPath = "";
    private String descImagePath = "";
    private String description = "";
    private boolean visible = true;

    public Artwork() { }

    public Artwork(int id, String title, String year, String imagePath, String thumbPath,
            String descImagePath, String description, boolean visible) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.imagePath = imagePath;
        this.thumbPath = thumbPath;
        this.descImagePath = descImagePath;
        this.description = description;
        this.visible = visible;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getYear() { return year; }
    public String getImagePath() { return imagePath; }
    public String getDescImagePath() { return descImagePath; }
    public String getDescription() { return description; }
    public boolean isVisible() { return visible; }

    // Built-in artworks have a smaller pre-resized picture for the grid; new ones reuse the main picture.
    public String getThumbPath() { return thumbPath.isEmpty() ? imagePath : thumbPath; }
    public String getRawThumbPath() { return thumbPath; }

    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setYear(String year) { this.year = year; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setThumbPath(String thumbPath) { this.thumbPath = thumbPath; }
    public void setDescImagePath(String descImagePath) { this.descImagePath = descImagePath; }
    public void setDescription(String description) { this.description = description; }
    public void setVisible(boolean visible) { this.visible = visible; }

    public String getDisplayTitle() {
        return year.isEmpty() ? title : title + " (" + year + ")";
    }

    public Artwork copy() {
        return new Artwork(id, title, year, imagePath, thumbPath, descImagePath, description, visible);
    }

    // Shown in the admin dashboard drop-down.
    @Override
    public String toString() {
        return getDisplayTitle() + (visible ? "" : "   [Hidden]");
    }
}
