package Admin;

import ArtGallery.Artwork;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// Create / edit form for one artwork.
public class ArtworkEditor {

    private ArtworkEditor() { }

    // Returns the filled-in artwork, or null if the admin cancelled. Nothing is saved here.
    public static Artwork showDialog(Component parent, Artwork existing) {
        Artwork result = existing == null ? new Artwork() : existing.copy();

        JTextField titleField = new JTextField(result.getTitle(), 24);
        JTextField yearField = new JTextField(result.getYear(), 6);
        ImagePicker imagePicker = new ImagePicker(result.getImagePath());
        JTextArea descArea = new JTextArea(result.getDescription(), 8, 36);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 4));
        fields.add(new JLabel("Title:"));
        fields.add(titleField);
        fields.add(new JLabel("Year (optional):"));
        fields.add(yearField);
        fields.add(new JLabel("Picture:"));
        fields.add(imagePicker);
        String descHint = result.getDescImagePath().isEmpty()
                ? "Description:"
                : "Description (leave empty to keep the built-in description picture):";
        fields.add(new JLabel(descHint));

        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.add(fields, BorderLayout.NORTH);
        form.add(new JScrollPane(descArea), BorderLayout.CENTER);

        String dialogTitle = existing == null ? "Add Artwork" : "Edit Artwork";
        while (true) {
            int choice = JOptionPane.showConfirmDialog(parent, form, dialogTitle, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return null;
            }
            String title = titleField.getText().trim();
            String year = yearField.getText().trim();
            String description = descArea.getText().trim();

            String error = null;
            if (title.isEmpty()) {
                error = "Please enter a title.";
            } else if (!year.isEmpty() && !year.matches("\\d{1,4}")) {
                error = "Year must be a number, for example 1889.";
            } else if (!imagePicker.hasImage()) {
                error = "Please choose a picture.";
            } else if (description.isEmpty() && result.getDescImagePath().isEmpty()) {
                error = "Please enter a description.";
            }
            if (error != null) {
                JOptionPane.showMessageDialog(parent, error);
                continue;
            }

            String imagePath;
            try {
                imagePath = imagePicker.saveImage("ArtGallery/uploads");
            } catch (IOException io) {
                JOptionPane.showMessageDialog(parent, "Could not use that picture: " + io.getMessage());
                continue;
            }
            if (!imagePath.equals(result.getImagePath())) {
                result.setImagePath(imagePath);
                result.setThumbPath(""); // the old pre-resized thumbnail belongs to the old picture
            }
            result.setTitle(title);
            result.setYear(year);
            result.setDescription(description);
            return result;
        }
    }
}
