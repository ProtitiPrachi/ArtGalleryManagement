package Shop;

import ArtGallery.GalleryStorage;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

public class ShopStorage {
    public static final String DECOR = "Decor";
    public static final String PRINTS = "Prints";
    public static final String FASHION = "Fashion";
    public static final String[] CATEGORIES = { DECOR, PRINTS, FASHION };

    private static final String CATALOG_FILE = "shop.txt";
    private static final String LEGACY_STATE_FILE = "shop_state.txt";
    private static final String ORDERS_FILE = "orders.txt";
    private static final String HEADER = "# id\tcategory\tname\tprice\timage\tdetails\tvisible";

    private static List<Product> products = loadCatalog();

    // The cart belongs to whoever is logged in. It is emptied when the user logs out or another user logs in.
    private static String currentUser;
    private static final List<String> cartItems = new ArrayList<>();
    private static final List<Integer> cartPrices = new ArrayList<>();
    private static int cartTotal = 0;

    public static ImageIcon loadScaledIcon(String relativePath, int width, int height) {
        return GalleryStorage.loadScaledIcon(relativePath, width, height);
    }

    // ---------- product catalog (create / read / update / delete) ----------

    public static List<Product> getProducts(String category) {
        List<Product> copies = new ArrayList<>();
        for (Product p : products) {
            if (category == null || p.getCategory().equals(category)) {
                copies.add(p.copy());
            }
        }
        return copies;
    }

    public static List<Product> getVisibleProducts(String category) {
        List<Product> visible = new ArrayList<>();
        for (Product p : getProducts(category)) {
            if (p.isVisible()) {
                visible.add(p);
            }
        }
        return visible;
    }

    public static boolean addProduct(Product product) {
        int nextId = 1;
        for (Product p : products) {
            nextId = Math.max(nextId, p.getId() + 1);
        }
        List<Product> next = getProducts(null);
        Product added = product.copy();
        added.setId(nextId);
        next.add(added);
        return commit(next);
    }

    public static boolean updateProduct(Product product) {
        List<Product> next = getProducts(null);
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).getId() == product.getId()) {
                next.set(i, product.copy());
                return commit(next);
            }
        }
        return false;
    }

    public static boolean deleteProduct(int id) {
        List<Product> next = getProducts(null);
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i).getId() == id) {
                next.remove(i);
                return commit(next);
            }
        }
        return false;
    }

    public static boolean setProductVisible(int id, boolean visible) {
        for (Product p : getProducts(null)) {
            if (p.getId() == id) {
                p.setVisible(visible);
                return updateProduct(p);
            }
        }
        return false;
    }

    // The in-memory list only changes after the file was written, so a failed save loses nothing.
    private static boolean commit(List<Product> next) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Product p : next) {
            lines.add(p.getId() + "\t" + GalleryStorage.escape(p.getCategory()) + "\t" + GalleryStorage.escape(p.getName())
                    + "\t" + p.getPrice() + "\t" + GalleryStorage.escape(p.getImagePath()) + "\t"
                    + GalleryStorage.escape(p.getDetails()) + "\t" + p.isVisible());
        }
        try {
            GalleryStorage.writeLines(CATALOG_FILE, lines);
            products = next;
            return true;
        } catch (IOException io) {
            io.printStackTrace();
            return false;
        }
    }

    private static List<Product> loadCatalog() {
        if (!new File(GalleryStorage.resolvePath(CATALOG_FILE)).exists()) {
            return defaultCatalog();
        }
        List<Product> list = new ArrayList<>();
        try {
            for (String line : GalleryStorage.readLines(CATALOG_FILE)) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] f = line.split("\t", -1);
                try {
                    list.add(new Product(Integer.parseInt(f[0].trim()), GalleryStorage.unescape(f[1]),
                            GalleryStorage.unescape(f[2]), Integer.parseInt(f[3].trim()), GalleryStorage.unescape(f[4]),
                            GalleryStorage.unescape(f[5]), Boolean.parseBoolean(f[6].trim())));
                } catch (RuntimeException badLine) {
                    System.err.println("Skipping unreadable line in " + CATALOG_FILE + ": " + line);
                }
            }
        } catch (IOException io) {
            io.printStackTrace();
        }
        return list;
    }

    private static List<Product> defaultCatalog() {
        String postcard = "Length : 18 cm\nWidth : 12 cm\nWeight : 446 grams\nHeight : 3 cm";
        String vase = "Length : 24 cm\nWidth : 14 cm\nWeight : 155 grams\nHeight : 42 cm\nMaterial : Paper";
        String pillow = "Length : 40 cm\nWidth : 40 cm\nWeight : 150 grams\nMaterial : Cotton";
        String scent = "Vegan\nSustainably Sourced Ingredients\nAlcohol-free\nPlanet-Friendly Packaging";
        String tote = "Length : 35 cm\nWidth : 10 cm\nWeight : 350 grams\nHeight : 35 cm";

        List<Product> list = new ArrayList<>();
        list.add(new Product(1, DECOR, "Almond Blossom Theme Paper Vase", 1000, "Shop/decor/decor 1.png", vase, true));
        list.add(new Product(2, DECOR, "Sunflower Theme Paper Vase", 1000, "Shop/decor/decor2.png", vase, true));
        list.add(new Product(3, DECOR, "Seascape Themed Pillowcase", 1200, "Shop/decor/decor5.png", pillow, true));
        list.add(new Product(4, DECOR, "Sunflower Theme Floral Scent", 500, "Shop/decor/decor8.png", scent, true));
        list.add(new Product(5, DECOR, "Almond Blossom Theme Floral Scent", 500, "Shop/decor/decor4.png", scent, true));
        list.add(new Product(6, DECOR, "Sunflower Themed Pillowcase", 1200, "Shop/decor/decor3.png", pillow, true));

        list.add(new Product(7, PRINTS, "Postcards (Sunflower Theme)", 1200, "Shop/Prints/print1.png", postcard, true));
        list.add(new Product(8, PRINTS, "Irises Themed Mug", 1000, "Shop/Prints/print2.png",
                "Height : 9.5 cm\nDiameter : 8 cm\nWeight : 450 grams\nMaterial : Porcelain", true));
        list.add(new Product(9, PRINTS, "Postcards (Seascape Theme)", 1200, "Shop/Prints/print3.png", postcard, true));
        list.add(new Product(10, PRINTS, "Van Gogh Coaster", 960, "Shop/Prints/print4.png",
                "Length : 9.5 cm\nWidth : 9.5 cm\nWeight : 180 grams\nMaterial : Cork, paper", true));
        list.add(new Product(11, PRINTS, "Van Gogh Postcard Collections", 1400, "Shop/Prints/print5.png", postcard, true));

        list.add(new Product(12, FASHION, "Potato Eaters Theme Based Watch", 1200, "Shop/fashion/f2.png",
                "Length : 24 cm\nWidth : 1.4 cm\nWeight : 115 grams\nWater Resistance\nMaterial : steel, leather", true));
        list.add(new Product(13, FASHION, "Starry Night Theme Tote Bag", 800, "Shop/fashion/f3.png", tote, true));
        list.add(new Product(14, FASHION, "Sunflower Theme Tote Bag", 800, "Shop/fashion/f1.png", tote, true));
        list.add(new Product(15, FASHION, "Van Gogh Self-Portrait Inspired Glasses", 1000, "Shop/fashion/f4.png",
                "Length : 18 cm\nWidth : 14 cm\nWeight : 30 grams\nHeight : 5 cm\nMaterial : PC frame & temple", true));
        list.add(new Product(16, FASHION, "Almond Blossom Theme Schoolbag", 2000, "Shop/fashion/f5.png", postcard, true));
        list.add(new Product(17, FASHION, "Sunflower Theme Schoolbag", 2000, "Shop/fashion/f6.png", postcard, true));
        applyLegacyVisibility(list);
        return list;
    }

    // Older versions saved only show/hide flags in shop_state.txt: one line each for decor, prints and fashion.
    private static void applyLegacyVisibility(List<Product> list) {
        try {
            List<String> lines = GalleryStorage.readLines(LEGACY_STATE_FILE);
            for (int c = 0; c < Math.min(lines.size(), CATEGORIES.length); c++) {
                String[] parts = lines.get(c).split(",");
                int i = 0;
                for (Product p : list) {
                    if (p.getCategory().equals(CATEGORIES[c]) && i < parts.length) {
                        p.setVisible(Boolean.parseBoolean(parts[i++].trim()));
                    }
                }
            }
        } catch (IOException io) {
            io.printStackTrace();
        }
    }

    // ---------- cart and orders ----------

    public static void setCurrentUser(String user) {
        if (!Objects.equals(currentUser, user)) {
            clearCartData();
        }
        currentUser = user;
    }

    public static String getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        clearCartData();
        currentUser = null;
    }

    public static void addToCart(Component parent, Product product) {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(parent, "Please log in as a user to shop.");
            return;
        }
        cartItems.add(product.getName() + " - ৳ " + product.getPrice());
        cartPrices.add(product.getPrice());
        cartTotal += product.getPrice();
        JOptionPane.showMessageDialog(parent, product.getName() + " added to cart!\nItems in cart: " + cartItems.size() + "\nTotal: ৳ " + cartTotal);
    }

    private static void clearCartData() {
        cartItems.clear();
        cartPrices.clear();
        cartTotal = 0;
    }

    // Each order is one line in orders.txt: time, user, items, total.
    private static boolean saveOrder() {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String line = time + "\t" + GalleryStorage.escape(currentUser) + "\t"
                + GalleryStorage.escape(String.join("; ", cartItems)) + "\t" + cartTotal;
        try {
            GalleryStorage.appendLine(ORDERS_FILE, line);
            return true;
        } catch (IOException io) {
            io.printStackTrace();
            return false;
        }
    }

    public static void showCart(Component parent) {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(parent, "Please log in as a user to shop.");
            return;
        }
        while (true) {
            if (cartItems.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "Your cart is empty.");
                return;
            }

            DefaultListModel<String> listModel = new DefaultListModel<>();
            for (int i = 0; i < cartItems.size(); i++) {
                listModel.addElement((i + 1) + ". " + cartItems.get(i));
            }

            JList<String> itemList = new JList<>(listModel);
            itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            itemList.setSelectedIndex(0);
            itemList.setFont(new Font("Verdana", Font.PLAIN, 13));

            JScrollPane scrollPane = new JScrollPane(itemList);
            scrollPane.setPreferredSize(new Dimension(390, 170));

            JLabel totalLabel = new JLabel("Total: ৳ " + cartTotal + "   (Select an item to remove)");
            totalLabel.setFont(new Font("Verdana", Font.BOLD, 13));

            JPanel cartPanel = new JPanel(new BorderLayout(0, 10));
            cartPanel.add(new JLabel("Items in Cart (" + currentUser + "):"), BorderLayout.NORTH);
            cartPanel.add(scrollPane, BorderLayout.CENTER);
            cartPanel.add(totalLabel, BorderLayout.SOUTH);

            Object[] options = {"Checkout", "Remove Item", "Clear Cart", "Close"};
            int choice = JOptionPane.showOptionDialog(
                parent,
                cartPanel,
                "Shopping Cart",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[3]
            );

            if (choice == 0) {
                if (saveOrder()) {
                    JOptionPane.showMessageDialog(parent, "Order placed! Total paid: ৳ " + cartTotal);
                    clearCartData();
                    return;
                }
                JOptionPane.showMessageDialog(parent, "Could not save your order. Your cart was kept, please try again.");
            } else if (choice == 1) {
                int selectedIndex = itemList.getSelectedIndex();
                if (selectedIndex < 0 || selectedIndex >= cartItems.size()) {
                    JOptionPane.showMessageDialog(parent, "Please select an item to remove.");
                } else {
                    String removedItem = cartItems.remove(selectedIndex);
                    int removedPrice = cartPrices.remove(selectedIndex);
                    cartTotal = Math.max(0, cartTotal - removedPrice);
                    JOptionPane.showMessageDialog(parent, "Removed: " + removedItem);
                }
            } else if (choice == 2) {
                clearCartData();
                JOptionPane.showMessageDialog(parent, "Cart cleared.");
                return;
            } else {
                return;
            }
        }
    }
}
