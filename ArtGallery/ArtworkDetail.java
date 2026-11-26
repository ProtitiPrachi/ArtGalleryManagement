package ArtGallery;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// One detail page for every artwork (replaces the old copy-paste classes Frame1 ... Frame8).
public class ArtworkDetail extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private JPanel panel;
    private Color color1;
    private JButton b1;
    private JLabel label, label1, label2;
    private Font f1;

    public ArtworkDetail(ArtTem artTem, Artwork artwork) {
        super("ART");
        super.setBounds(310, 150, 1090, 750);
        super.setLocationRelativeTo(null);
        GalleryStorage.returnOnClose(this, artTem);
        color1 = new Color(124, 144, 105);

        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(color1);

        label = new JLabel(artwork.getDisplayTitle().toUpperCase(), SwingConstants.CENTER);
        label.setBounds(518, 100, 550, 100);
        f1 = new Font("Dekko", Font.BOLD, 19);
        label.setFont(f1);
        panel.add(label);

        b1 = new JButton("EXIT");
        b1.setBounds(500, 655, 90, 30);
        b1.setFont(new Font("Cambria", Font.BOLD, 14));
        b1.setForeground(Color.black);
        b1.setBackground(Color.white);
        b1.addActionListener(this);
        panel.add(b1);

        label1 = new JLabel(GalleryStorage.loadScaledIcon(artwork.getImagePath(), 470, 570));
        label1.setBounds(25, 70, 470, 570);
        label1.setBorder(BorderFactory.createLineBorder(Color.BLACK, 4));
        panel.add(label1);

        // A typed description wins; otherwise show the description picture the built-in artworks ship with.
        if (!artwork.getDescription().isEmpty()) {
            JTextArea text = new JTextArea(artwork.getDescription());
            text.setEditable(false);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setOpaque(false);
            text.setFont(new Font("Cambria", Font.PLAIN, 19));
            JScrollPane scroll = new JScrollPane(text);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setBorder(null);
            scroll.setBounds(518, 185, 550, 390);
            panel.add(scroll);
        } else if (!artwork.getDescImagePath().isEmpty()) {
            label2 = new JLabel(GalleryStorage.loadScaledIcon(artwork.getDescImagePath(), 550, 390));
            label2.setBounds(518, 185, 550, 390);
            panel.add(label2);
        }

        super.add(panel);
    }

    public void actionPerformed(ActionEvent me) {
        if (me.getSource() == b1) {
            this.dispose(); // returnOnClose shows the gallery again
        }
    }
}
