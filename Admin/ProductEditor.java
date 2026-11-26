package Admin;

import Shop.Product;
import Shop.ShopStorage;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// Create / edit form for one shop product.
public class ProductEditor {
    private static final int MAX_PRICE = 10000000;

    private ProductEditor() { }

    // Returns the filled-in product, or null if the admin cancelled. Nothing is saved here.
    public static Product showDialog(Component parent, Product existing, String defaultCategory) {
        Product result = existing == null ? new Product() : existing.copy();
        if (existing == null) {
            result.setCategory(defaultCategory);
        }

        JComboBox<String> categoryBox = new JComboBox<>(ShopStorage.CATEGORIES);
        categoryBox.setSelectedItem(result.getCategory());
        JTextField nameField = new JTextField(result.getName(), 24);
        JTextField priceField = new JTextField(existing == null ? "" : String.valueOf(result.getPrice()), 8);
        ImagePicker imagePicker = new ImagePicker(result.getImagePath());
        JTextArea detailsArea = new JTextArea(result.getDetails(), 7, 36);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 4));
        fields.add(new JLabel("Section:"));
        fields.add(categoryBox);
        fields.add(new JLabel("Name:"));
        fields.add(nameField);
        fields.add(new JLabel("Price (৳, whole number):"));
        fields.add(priceField);
        fields.add(new JLabel("Picture:"));
        fields.add(imagePicker);
        fields.add(new JLabel("Details, one per line (for example  Weight : 155 grams):"));

        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.add(fields, BorderLayout.NORTH);
        form.add(new JScrollPane(detailsArea), BorderLayout.CENTER);

        String dialogTitle = existing == null ? "Add Product" : "Edit Product";
        while (true) {
            int choice = JOptionPane.showConfirmDialog(parent, form, dialogTitle, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return null;
            }
            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            int price = -1;
            if (priceText.matches("\\d{1,8}")) {
                price = Integer.parseInt(priceText);
            }

            String error = null;
            if (name.isEmpty()) {
                error = "Please enter a product name.";
            } else if (price < 1 || price > MAX_PRICE) {
                error = "Price must be a whole number between 1 and " + MAX_PRICE + ".";
            } else if (!imagePicker.hasImage()) {
                error = "Please choose a picture.";
            }
            if (error != null) {
                JOptionPane.showMessageDialog(parent, error);
                continue;
            }

            String imagePath;
            try {
                imagePath = imagePicker.saveImage("Shop/uploads");
            } catch (IOException io) {
                JOptionPane.showMessageDialog(parent, "Could not use that picture: " + io.getMessage());
                continue;
            }
            result.setCategory((String) categoryBox.getSelectedItem());
            result.setName(name);
            result.setPrice(price);
            result.setImagePath(imagePath);
            result.setDetails(detailsArea.getText().trim());
            return result;
        }
    }
}
