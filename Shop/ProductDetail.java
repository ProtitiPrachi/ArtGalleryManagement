package Shop;
import javax.swing.*;
import ArtGallery.GalleryStorage;
import java.awt.*;
import java.awt.event.*;

// One detail page for every product (replaces the 17 old copy-paste classes such as Vase1, Mug and Watch).
public class ProductDetail extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private Product product;
    private JPanel panel;
    private Color color1;
    private JButton b1, b2;
    private JLabel label, label1, label2, label3;
    private Font f1;

    public ProductDetail(ShopFrame shopFrame, Product product) {
        super("ART");
        this.product = product;
        super.setBounds(350, 190, 900, 600);
        super.setLocationRelativeTo(null);
        GalleryStorage.returnOnClose(this, shopFrame);
        color1 = new Color(124, 144, 105);

        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(color1);
        f1 = new Font("Dekko", Font.BOLD, 20);

        label1 = new JLabel(ShopStorage.loadScaledIcon(product.getImagePath(), 280, 280));
        label1.setBounds(45, 115, 280, 280);
        label1.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        panel.add(label1);

        label = new JLabel(product.getName().toUpperCase(), SwingConstants.CENTER);
        label.setBounds(0, 0, 900, 100);
        label.setFont(f1);
        panel.add(label);

        label2 = new JLabel("Price : ৳ " + product.getPrice());
        label2.setBounds(460, 170, 400, 30);
        label2.setFont(f1);
        panel.add(label2);

        label3 = new JLabel("Description : ");
        label3.setBounds(460, 205, 400, 30);
        label3.setFont(f1);
        panel.add(label3);

        JTextArea details = new JTextArea(product.getDetails());
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setOpaque(false);
        details.setFont(f1);
        JScrollPane scroll = new JScrollPane(details);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setBounds(460, 245, 420, 240);
        panel.add(scroll);

        b1 = new JButton("SHOP");
        b1.setBounds(330, 500, 100, 30);
        b1.addActionListener(this);
        panel.add(b1);

        // The admin only previews the shop, so buying is offered to logged-in users only.
        b2 = new JButton("Add To Cart");
        b2.setBounds(460, 500, 130, 30);
        b2.addActionListener(this);
        b2.setVisible(ShopStorage.getCurrentUser() != null);
        panel.add(b2);

        super.add(panel);
    }

    public void actionPerformed(ActionEvent me) {
        if (me.getSource() == b1) {
            this.dispose(); // returnOnClose shows the shop again
        } else if (me.getSource() == b2) {
            ShopStorage.addToCart(this, product);
        }
    }
}
