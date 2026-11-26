package Shop;
import javax.swing.*;
import ArtGallery.ArtTem;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

// One shop window for all sections (replaces the old DecorFrame, PrintFrame and FashionFrame copies).
public class ShopFrame extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final int COLUMNS = 3;
    private static final int IMG_WIDTH = 260;
    private static final int IMG_HEIGHT = 220;

    private JPanel panel, gridPanel;
    private Color color1;
    private JLabel emptyLabel;
    private JButton PrintButton, DecorButton, FashionButton, cartButton, backButton;
    private final List<JButton> viewButtons = new ArrayList<>();
    private final List<Product> shownProducts = new ArrayList<>();
    private String category = ShopStorage.DECOR;
    private JFrame returnTo;

    public ShopFrame() {
        super("ART");
        super.setBounds(310, 150, 1090, 750);
        super.setLocationRelativeTo(null);
        super.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        color1 = new Color(194, 178, 128);

        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(color1);

        PrintButton = topButton("PRINTS", 340, 110);
        DecorButton = topButton("DECOR", 465, 110);
        FashionButton = topButton("FASHION", 590, 120);

        cartButton = new JButton("CART");
        cartButton.setBounds(915, 20, 100, 32);
        cartButton.setFont(new Font("Verdana", Font.BOLD, 13));
        cartButton.addActionListener(this);
        panel.add(cartButton);

        gridPanel = new JPanel();
        gridPanel.setLayout(null);
        gridPanel.setBackground(color1);
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBounds(0, 65, 1075, 580);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(color1);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        panel.add(scrollPane);

        emptyLabel = new JLabel("No products in this section yet.", SwingConstants.CENTER);
        emptyLabel.setFont(new Font("Verdana", Font.BOLD, 20));

        backButton = new JButton("Back");
        backButton.setBounds(495, 655, 100, 32);
        backButton.setFont(new Font("Verdana", Font.BOLD, 13));
        backButton.addActionListener(this);
        backButton.setVisible(false);
        panel.add(backButton);

        super.add(panel);
        setVisibleFrames();
    }

    private JButton topButton(String text, int x, int width) {
        JButton button = new JButton(text);
        button.setBounds(x, 20, width, 32);
        button.setFont(new Font("Verdana", Font.BOLD, 14));
        button.addActionListener(this);
        panel.add(button);
        return button;
    }

    // Shows the shop and remembers which page opened it, so Back returns there (gallery or admin dashboard).
    public void openFrom(JFrame from) {
        returnTo = from;
        backButton.setVisible(from != null);
        setVisibleFrames();
        setVisible(true);
        if (from != null) {
            from.setVisible(false);
        }
    }

    // Rebuilds the grid for the current section. Visible products are packed together, so there are no gaps.
    public void setVisibleFrames() {
        gridPanel.removeAll();
        viewButtons.clear();
        shownProducts.clear();

        for (Product product : ShopStorage.getVisibleProducts(category)) {
            int i = shownProducts.size();
            int x = 75 + (i % COLUMNS) * 340;
            int y = 10 + (i / COLUMNS) * 290;

            JLabel image = new JLabel(ShopStorage.loadScaledIcon(product.getImagePath(), IMG_WIDTH, IMG_HEIGHT));
            image.setBounds(x, y, IMG_WIDTH, IMG_HEIGHT);
            image.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            image.setToolTipText(product.getName());
            gridPanel.add(image);

            JButton view = new JButton("View");
            view.setBounds(x + 90, y + 230, 80, 24);
            view.setFont(new Font("Verdana", Font.BOLD, 13));
            view.addActionListener(this);
            gridPanel.add(view);

            viewButtons.add(view);
            shownProducts.add(product);
        }

        if (shownProducts.isEmpty()) {
            emptyLabel.setBounds(0, 220, 1050, 40);
            gridPanel.add(emptyLabel);
        }
        int rows = (shownProducts.size() + COLUMNS - 1) / COLUMNS;
        // last row: 220 px picture + 34 px for its View button, plus 10 px margin top and bottom
        gridPanel.setPreferredSize(new Dimension(1050, Math.max(rows * 290 - 16, 300)));

        PrintButton.setEnabled(!ShopStorage.PRINTS.equals(category));
        DecorButton.setEnabled(!ShopStorage.DECOR.equals(category));
        FashionButton.setEnabled(!ShopStorage.FASHION.equals(category));
        cartButton.setVisible(ShopStorage.getCurrentUser() != null);
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    public void actionPerformed(ActionEvent me) {
        int index = viewButtons.indexOf(me.getSource());
        if (index >= 0) {
            new ProductDetail(this, shownProducts.get(index)).setVisible(true);
            this.setVisible(false);
        } else if (me.getSource() == PrintButton) {
            category = ShopStorage.PRINTS;
            setVisibleFrames();
        } else if (me.getSource() == DecorButton) {
            category = ShopStorage.DECOR;
            setVisibleFrames();
        } else if (me.getSource() == FashionButton) {
            category = ShopStorage.FASHION;
            setVisibleFrames();
        } else if (me.getSource() == cartButton) {
            ShopStorage.showCart(this);
        } else if (me.getSource() == backButton && returnTo != null) {
            if (returnTo instanceof ArtTem) {
                ((ArtTem) returnTo).setVisibleFrames();
            }
            returnTo.setVisible(true);
            this.setVisible(false);
        }
    }
}
