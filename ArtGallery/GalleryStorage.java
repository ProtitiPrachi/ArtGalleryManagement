package ArtGallery;

import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;

public class GalleryStorage {
    private static final String CATALOG_FILE = "gallery.txt";
    private static final String LEGACY_STATE_FILE = "gallery_state.txt";
    private static final String HEADER = "# id\ttitle\tyear\timage\tthumbnail\tdescriptionImage\tdescription\tvisible";

    private static List<Artwork> artworks = loadCatalog();

    public static File getProjectRoot() {
        File cwd = new File(".");
        if (new File(cwd, "ArtGallery").isDirectory() && new File(cwd, "Shop").isDirectory()) {
            return cwd;
        }
        try {
            File codeDir = new File(GalleryStorage.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (new File(codeDir, "ArtGallery").isDirectory()) {
                return codeDir;
            }
            File baseDir = codeDir.getParentFile();
            if (baseDir != null && new File(baseDir, "ArtGallery").isDirectory()) {
                return baseDir;
            }
        } catch (Exception ignored) {
        }
        return cwd;
    }

    public static String resolvePath(String relativePath) {
        File direct = new File(relativePath);
        if (direct.exists()) {
            return direct.getPath();
        }
        return new File(getProjectRoot(), relativePath).getPath();
    }

    public static ImageIcon loadScaledIcon(String relativePath, int width, int height) {
        ImageIcon icon = new ImageIcon(resolvePath(relativePath));
        if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
            Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }
        return icon;
    }

    // Closing a detail window with the title-bar X goes back to the page that opened it instead of quitting the app.
    public static void returnOnClose(JFrame child, final JFrame parent) {
        child.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        child.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                parent.setVisible(true);
            }
        });
    }

    // ---------- shared file helpers (used by the Shop, User and Admin packages too) ----------

    public static List<String> readLines(String relativePath) throws IOException {
        File file = new File(resolvePath(relativePath));
        if (!file.exists()) {
            return new ArrayList<>();
        }
        String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        if (text.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(text.split("\r?\n")));
    }

    // Writes a temp file first and then swaps it in, so a crash mid-write never leaves a half-written file.
    public static void writeLines(String relativePath, List<String> lines) throws IOException {
        File target = new File(resolvePath(relativePath)).getAbsoluteFile();
        File temp = new File(target.getParentFile(), target.getName() + ".tmp");
        Files.write(temp.toPath(), lines, StandardCharsets.UTF_8);
        try {
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicMoveNotSupported) {
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static void appendLine(String relativePath, String line) throws IOException {
        File target = new File(resolvePath(relativePath));
        Files.write(target.toPath(), Collections.singletonList(line), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    // Catalog files are tab separated, so tabs and new lines inside a value are escaped.
    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", "").replace("\n", "\\n");
    }

    public static String unescape(String value) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                sb.append(next == 't' ? '\t' : next == 'n' ? '\n' : next);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // Copies a picture the admin picked into the project folder and returns its project-relative path.
    public static String importImage(File source, String folder) throws IOException {
        String name = source.getName().toLowerCase();
        boolean supported = name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".gif");
        if (!supported || ImageIO.read(source) == null) {
            throw new IOException("Only PNG, JPG and GIF pictures are supported.");
        }
        File dir = new File(getProjectRoot(), folder);
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Cannot create folder " + dir.getPath());
        }
        String fileName = System.currentTimeMillis() + "_" + source.getName().replaceAll("[^A-Za-z0-9._-]", "_");
        Files.copy(source.toPath(), new File(dir, fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
        return folder + "/" + fileName;
    }

    // ---------- artwork catalog (create / read / update / delete) ----------

    public static List<Artwork> getArtworks() {
        List<Artwork> copies = new ArrayList<>();
        for (Artwork a : artworks) {
            copies.add(a.copy());
        }
        return copies;
    }

    public static List<Artwork> getVisibleArtworks() {
        List<Artwork> visible = new ArrayList<>();
        for (Artwork a : getArtworks()) {
            if (a.isVisible()) {
                visible.add(a);
            }
        }
        return visible;
    }

    public static boolean addArtwork(Artwork artwork) {
        int nextId = 1;
        for (Artwork a : artworks) {
            nextId = Math.max(nextId, a.getId() + 1);
        }
        List<Artwork> next = getArtworks();
        Artwork added = artwork.copy();
        added.setId(nextId);
        next.add(added);
        return commit(next);
    }

    public static boolean updateArtwork(Artwork artwork) {
        List<Artwork> next = getArtworks();
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).getId() == artwork.getId()) {
                next.set(i, artwork.copy());
                return commit(next);
            }
        }
        return false;
    }

    public static boolean deleteArtwork(int id) {
        List<Artwork> next = getArtworks();
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).getId() == id) {
                next.remove(i);
                return commit(next);
            }
        }
        return false;
    }

    public static boolean setArtworkVisible(int id, boolean visible) {
        for (Artwork a : getArtworks()) {
            if (a.getId() == id) {
                a.setVisible(visible);
                return updateArtwork(a);
            }
        }
        return false;
    }

    // The in-memory list only changes after the file was written, so a failed save loses nothing.
    private static boolean commit(List<Artwork> next) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Artwork a : next) {
            lines.add(a.getId() + "\t" + escape(a.getTitle()) + "\t" + escape(a.getYear()) + "\t"
                    + escape(a.getImagePath()) + "\t" + escape(a.getRawThumbPath()) + "\t"
                    + escape(a.getDescImagePath()) + "\t" + escape(a.getDescription()) + "\t" + a.isVisible());
        }
        try {
            writeLines(CATALOG_FILE, lines);
            artworks = next;
            return true;
        } catch (IOException io) {
            io.printStackTrace();
            return false;
        }
    }

    private static List<Artwork> loadCatalog() {
        if (!new File(resolvePath(CATALOG_FILE)).exists()) {
            return defaultCatalog();
        }
        List<Artwork> list = new ArrayList<>();
        try {
            for (String line : readLines(CATALOG_FILE)) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] f = line.split("\t", -1);
                try {
                    list.add(new Artwork(Integer.parseInt(f[0].trim()), unescape(f[1]), unescape(f[2]), unescape(f[3]),
                            unescape(f[4]), unescape(f[5]), unescape(f[6]), Boolean.parseBoolean(f[7].trim())));
                } catch (RuntimeException badLine) {
                    System.err.println("Skipping unreadable line in " + CATALOG_FILE + ": " + line);
                }
            }
        } catch (IOException io) {
            io.printStackTrace();
        }
        return list;
    }

    private static List<Artwork> defaultCatalog() {
        List<Artwork> list = new ArrayList<>();
        list.add(builtIn(1, "Vase with Garden Gladiolus", "1886", "op1.png", "pic 1.png", "text1.jpg"));
        list.add(builtIn(2, "Sunflowers", "1888", "op2.jpg", "pic 3.png", "text2.jpg"));
        list.add(builtIn(3, "Colors of Paris", "1887", "op3.png", "pic 5.png", "text3.jpg"));
        list.add(builtIn(4, "Self-Portrait with Pipe", "1887", "op4.jpg", "pic 7.jpg", "text4.png"));
        list.add(builtIn(5, "The Cafe Terrace at Night", "1888", "op5.jpg", "pic 11.jpg", "text5.png"));
        list.add(builtIn(6, "Van Gogh's Chair", "1888", "op6.jpg", "pic 13.jpg", "text6.png"));
        list.add(builtIn(7, "Church at Auvers", "1890", "op7.jpg", "pic 14.jpg", "text7.png"));
        list.add(builtIn(8, "Saint-Paul Asylum, Saint-Remy", "1889", "op8.jpg", "pic 15.jpg", "text8.png"));
        applyLegacyVisibility(list);
        return list;
    }

    private static Artwork builtIn(int id, String title, String year, String image, String thumb, String descImage) {
        return new Artwork(id, title, year, "ArtGallery/original size/" + image, "ArtGallery/resized pic/" + thumb,
                "ArtGallery/original size/" + descImage, "", true);
    }

    // Older versions saved only show/hide flags (one per built-in artwork) in gallery_state.txt.
    private static void applyLegacyVisibility(List<Artwork> list) {
        try {
            List<String> lines = readLines(LEGACY_STATE_FILE);
            if (lines.isEmpty()) {
                return;
            }
            String[] parts = lines.get(0).split(",");
            for (int i = 0; i < Math.min(parts.length, list.size()); i++) {
                list.get(i).setVisible(Boolean.parseBoolean(parts[i].trim()));
            }
        } catch (IOException io) {
            io.printStackTrace();
        }
    }
}
