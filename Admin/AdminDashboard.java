package Admin;
import javax.swing.*;
import ArtGallery.*;
import LoginInterface.Login;
import Shop.*;
import java.awt.*;
import java.awt.event.*;

// Admin create / read / update / delete for gallery artworks and shop products.
// "Hide / Show" takes an item off display without deleting it; "Delete" removes it for good.
public class AdminDashboard extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private JPanel panel;
    private JLabel galleryDashboard, shopDashboard;
    private JButton addArtButton, editArtButton, deleteArtButton, toggleArtButton, viewArtButton,
            addProductButton, editProductButton, deleteProductButton, toggleProductButton, viewShopButton, logoutButton;
    private JComboBox<Artwork> artworkBox;
    private JComboBox<String> categoryBox;
    private JComboBox<Product> productBox;
    private ArtTem artTem;
    private ShopFrame shopFrame;

    public AdminDashboard() {
        super("Art Gallery Management");
        super.setBounds(310, 150, 1090, 750);
        super.setLocationRelativeTo(null);
        super.setDefaultCloseOperation(EXIT_ON_CLOSE);
        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.GRAY);

        galleryDashboard = new JLabel(" Gallery Management ");
        galleryDashboard.setBounds(380, 70, 330, 50);
        galleryDashboard.setForeground(Color.WHITE);
        galleryDashboard.setFont(new Font("Verdana", Font.BOLD, 25));
        panel.add(galleryDashboard);

        addLabel("Artwork:", 50, 150, 110);
        artworkBox = new JComboBox<>();
        artworkBox.setBounds(170, 150, 595, 35);
        panel.add(artworkBox);

        addArtButton = addButton("Add New", 50, 200);
        editArtButton = addButton("Edit", 195, 200);
        deleteArtButton = addButton("Delete", 340, 200);
        toggleArtButton = addButton("Hide / Show", 485, 200);
        viewArtButton = addButton("View Art", 630, 200);

        shopDashboard = new JLabel(" Shop Management ");
        shopDashboard.setBounds(380, 300, 300, 50);
        shopDashboard.setForeground(Color.WHITE);
        shopDashboard.setFont(new Font("Verdana", Font.BOLD, 25));
        panel.add(shopDashboard);

        addLabel("Section:", 50, 380, 110);
        categoryBox = new JComboBox<>(ShopStorage.CATEGORIES);
        categoryBox.setBounds(170, 380, 150, 35);
        categoryBox.addActionListener(this);
        panel.add(categoryBox);

        addLabel("Product:", 340, 380, 100);
        productBox = new JComboBox<>();
        productBox.setBounds(445, 380, 470, 35);
        panel.add(productBox);

        addProductButton = addButton("Add New", 50, 430);
        editProductButton = addButton("Edit", 195, 430);
        deleteProductButton = addButton("Delete", 340, 430);
        toggleProductButton = addButton("Hide / Show", 485, 430);
        viewShopButton = addButton("View Shop", 630, 430);

        logoutButton = addButton("Logout", 450, 635);

        artTem = new ArtTem();
        shopFrame = new ShopFrame();
        artTem.AdminBackButton(this);
        artTem.setShopFrame(shopFrame);

        refreshArtworks(-1);
        refreshProducts(-1);
        super.add(panel);
    }

    private void addLabel(String text, int x, int y, int width) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, width, 35);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Verdana", Font.BOLD, 16));
        panel.add(label);
    }

    private JButton addButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 135, 35);
        button.addActionListener(this);
        panel.add(button);
        return button;
    }

    private void refreshArtworks(int selectId) {
        artworkBox.removeAllItems();
        for (Artwork a : GalleryStorage.getArtworks()) {
            artworkBox.addItem(a);
            if (a.getId() == selectId) {
                artworkBox.setSelectedItem(a);
            }
        }
    }

    private void refreshProducts(int selectId) {
        productBox.removeAllItems();
        for (Product p : ShopStorage.getProducts(selectedCategory())) {
            productBox.addItem(p);
            if (p.getId() == selectId) {
                productBox.setSelectedItem(p);
            }
        }
    }

    private String selectedCategory() {
        return (String) categoryBox.getSelectedItem();
    }

    private void saveFailed() {
        JOptionPane.showMessageDialog(this, "Could not save the change. Check that the project folder is writable.");
    }

    private boolean confirmDelete(String name) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + name + "\" permanently?\nThis cannot be undone. Use Hide / Show to take it off display instead.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    private void handleArtwork(Object source) {
        Artwork selected = (Artwork) artworkBox.getSelectedItem();
        if (source == addArtButton) {
            Artwork created = ArtworkEditor.showDialog(this, null);
            if (created == null) {
                return;
            }
            if (GalleryStorage.addArtwork(created)) {
                refreshArtworks(-1);
                artworkBox.setSelectedIndex(artworkBox.getItemCount() - 1);
                JOptionPane.showMessageDialog(this, "Artwork Added!");
            } else {
                saveFailed();
            }
            return;
        }
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please Select An Artwork!");
            return;
        }
        if (source == editArtButton) {
            Artwork edited = ArtworkEditor.showDialog(this, selected);
            if (edited == null) {
                return;
            }
            if (GalleryStorage.updateArtwork(edited)) {
                refreshArtworks(edited.getId());
                JOptionPane.showMessageDialog(this, "Artwork Updated!");
            } else {
                saveFailed();
            }
        } else if (source == deleteArtButton) {
            if (!confirmDelete(selected.getDisplayTitle())) {
                return;
            }
            if (GalleryStorage.deleteArtwork(selected.getId())) {
                refreshArtworks(-1);
                JOptionPane.showMessageDialog(this, "Artwork deleted!");
            } else {
                saveFailed();
            }
        } else if (source == toggleArtButton) {
            boolean show = !selected.isVisible();
            if (GalleryStorage.setArtworkVisible(selected.getId(), show)) {
                refreshArtworks(selected.getId());
                JOptionPane.showMessageDialog(this, show ? "Artwork is on display again." : "Artwork hidden from the gallery.");
            } else {
                saveFailed();
            }
        }
    }

    private void handleProduct(Object source) {
        Product selected = (Product) productBox.getSelectedItem();
        if (source == addProductButton) {
            Product created = ProductEditor.showDialog(this, null, selectedCategory());
            if (created == null) {
                return;
            }
            if (ShopStorage.addProduct(created)) {
                categoryBox.setSelectedItem(created.getCategory());
                refreshProducts(-1);
                productBox.setSelectedIndex(productBox.getItemCount() - 1);
                JOptionPane.showMessageDialog(this, "Product Added!");
            } else {
                saveFailed();
            }
            return;
        }
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please Select A Product!");
            return;
        }
        if (source == editProductButton) {
            Product edited = ProductEditor.showDialog(this, selected, selectedCategory());
            if (edited == null) {
                return;
            }
            if (ShopStorage.updateProduct(edited)) {
                categoryBox.setSelectedItem(edited.getCategory());
                refreshProducts(edited.getId());
                JOptionPane.showMessageDialog(this, "Product Updated!");
            } else {
                saveFailed();
            }
        } else if (source == deleteProductButton) {
            if (!confirmDelete(selected.getName())) {
                return;
            }
            if (ShopStorage.deleteProduct(selected.getId())) {
                refreshProducts(-1);
                JOptionPane.showMessageDialog(this, "Product removed!");
            } else {
                saveFailed();
            }
        } else if (source == toggleProductButton) {
            boolean show = !selected.isVisible();
            if (ShopStorage.setProductVisible(selected.getId(), show)) {
                refreshProducts(selected.getId());
                JOptionPane.showMessageDialog(this, show ? "Product is in the shop again." : "Product hidden from the shop.");
            } else {
                saveFailed();
            }
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == addArtButton || source == editArtButton || source == deleteArtButton || source == toggleArtButton) {
            handleArtwork(source);
        } else if (source == addProductButton || source == editProductButton || source == deleteProductButton
                || source == toggleProductButton) {
            handleProduct(source);
        } else if (source == categoryBox) {
            refreshProducts(-1);
        } else if (source == viewArtButton) {
            artTem.setVisibleFrames();
            artTem.setVisible(true);
            this.setVisible(false);
        } else if (source == viewShopButton) {
            shopFrame.openFrom(this);
        } else if (source == logoutButton) {
            artTem.dispose();
            shopFrame.dispose();
            Login login = new Login();
            login.setVisible(true);
            this.dispose();
        }
    }
}
