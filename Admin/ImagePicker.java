package Admin;

import ArtGallery.GalleryStorage;
import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

// "Browse..." field used by the artwork and product forms. The picked file is only copied when the form is saved.
class ImagePicker extends JPanel {

    private static final long serialVersionUID = 1L;
    private final JTextField pathField;
    private final String currentPath;
    private File chosen;

    ImagePicker(String currentPath) {
        super(new BorderLayout(5, 0));
        this.currentPath = currentPath == null ? "" : currentPath;
        pathField = new JTextField(this.currentPath, 24);
        pathField.setEditable(false);
        JButton browse = new JButton("Browse...");
        browse.addActionListener(e -> choose());
        add(pathField, BorderLayout.CENTER);
        add(browse, BorderLayout.EAST);
    }

    private void choose() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Pictures (png, jpg, gif)", "png", "jpg", "jpeg", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            chosen = chooser.getSelectedFile();
            pathField.setText(chosen.getPath());
        }
    }

    boolean hasImage() {
        return chosen != null || !currentPath.isEmpty();
    }

    // Returns the project-relative path to store: the newly imported picture, or the unchanged current one.
    String saveImage(String folder) throws IOException {
        if (chosen == null) {
            return currentPath;
        }
        return GalleryStorage.importImage(chosen, folder);
    }
}
