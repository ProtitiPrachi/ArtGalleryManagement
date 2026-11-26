package ArtGallery;
import javax.swing.*;
import Admin.AdminDashboard;
import Shop.ShopFrame;
import Shop.ShopStorage;
import User.UserLogin;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ArtTem extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final int COLUMNS = 4;
    private static final int IMG_WIDTH = 230;
    private static final int IMG_HEIGHT = 200;
    private static final int H_GAP = 260;
    private static final int V_GAP = 270;

    private JPanel panel, gridPanel;
    private JLabel TitleLabel, emptyLabel;
    private JButton backButton, shopButton, closeButton;
    private final List<JButton> buttons = new ArrayList<>();
    private final List<Artwork> shownArtworks = new ArrayList<>();
    private AdminDashboard adminDashboard;
    private UserLogin userLogin;
    private ShopFrame shopFrame;

    public ArtTem() {
        super("ART");
        super.setBounds(310, 150, 1090, 750);
        super.setLocationRelativeTo(null);
        super.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Color background = new Color(143, 188, 139);
        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(background);

        TitleLabel = new JLabel("VAN GOGH ART GALLERY");
        TitleLabel.setBounds(345, 15, 420, 40);
        TitleLabel.setFont(new Font("Verdana", Font.BOLD, 28));
        panel.add(TitleLabel);

        // The grid scrolls, so the admin can add more artworks than fit on one screen.
        gridPanel = new JPanel();
        gridPanel.setLayout(null);
        gridPanel.setBackground(background);
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBounds(0, 65, 1075, 570);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(background);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        panel.add(scrollPane);

        emptyLabel = new JLabel("No artworks are on display right now.", SwingConstants.CENTER);
        emptyLabel.setFont(new Font("Verdana", Font.BOLD, 20));

        shopButton = new JButton("SHOP");
        shopButton.setBounds(920, 20, 90, 30);
        panel.add(shopButton);
        shopButton.setForeground(Color.BLACK);
        shopButton.setBackground(Color.WHITE);
        shopButton.addActionListener(this);

        closeButton = new JButton("Close");
        closeButton.setBounds(560, 645, 110, 35);
        panel.add(closeButton);
        closeButton.setForeground(Color.BLACK);
        closeButton.setBackground(Color.WHITE);
        closeButton.addActionListener(this);

        backButton = new JButton("Back");
        backButton.setBounds(410, 645, 110, 35);
        backButton.setForeground(Color.BLACK);
        backButton.setBackground(Color.WHITE);
        backButton.setVisible(false);
        backButton.addActionListener(this);
        panel.add(backButton);

        super.add(panel);
        super.setVisible(false);
        setVisibleFrames();
    }

    public void AdminBackButton(AdminDashboard adminDashboard) {
        this.adminDashboard = adminDashboard;
        this.userLogin = null;
        backButton.setText("Back");
        backButton.setVisible(adminDashboard != null);
    }

    public void UserBackButton(UserLogin userLogin) {
        this.userLogin = userLogin;
        this.adminDashboard = null;
        backButton.setText("Logout");
        backButton.setVisible(userLogin != null);
    }

    public void setShopFrame(ShopFrame shopFrame) {
        this.shopFrame = shopFrame;
    }

    // Rebuilds the grid from the catalog. Visible artworks are packed together, so hidden or deleted ones leave no gaps.
    public void setVisibleFrames() {
        gridPanel.removeAll();
        buttons.clear();
        shownArtworks.clear();

        for (Artwork artwork : GalleryStorage.getVisibleArtworks()) {
            int i = shownArtworks.size();
            int x = 35 + (i % COLUMNS) * H_GAP;
            int y = 10 + (i / COLUMNS) * V_GAP;

            JLabel image = new JLabel(GalleryStorage.loadScaledIcon(artwork.getThumbPath(), IMG_WIDTH, IMG_HEIGHT));
            image.setBounds(x, y, IMG_WIDTH, IMG_HEIGHT);
            image.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            image.setToolTipText(artwork.getDisplayTitle());
            gridPanel.add(image);

            JButton view = new JButton("VIEW");
            view.setBounds(x + 75, y + IMG_HEIGHT + 10, 80, 25);
            view.addActionListener(this);
            gridPanel.add(view);

            buttons.add(view);
            shownArtworks.add(artwork);
        }

        if (shownArtworks.isEmpty()) {
            emptyLabel.setBounds(0, 220, 1060, 40);
            gridPanel.add(emptyLabel);
        }
        int rows = (shownArtworks.size() + COLUMNS - 1) / COLUMNS;
        // last row: picture + VIEW button (IMG_HEIGHT + 35 px), plus 10 px margin top and bottom
        gridPanel.setPreferredSize(new Dimension(1060, Math.max(rows * V_GAP - 15, 300)));
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    public void actionPerformed(ActionEvent e) {
        int index = buttons.indexOf(e.getSource());
        if (index >= 0) {
            new ArtworkDetail(this, shownArtworks.get(index)).setVisible(true);
            this.setVisible(false);
            return;
        }
        if (e.getSource() == shopButton) {
            if (shopFrame == null) {
                shopFrame = new ShopFrame();
            }
            shopFrame.openFrom(this);
        } else if (e.getSource() == backButton) {
            if (adminDashboard != null) {
                adminDashboard.setVisible(true);
                this.setVisible(false);
            } else if (userLogin != null) {
                ShopStorage.logout();
                if (shopFrame != null) {
                    shopFrame.dispose();
                }
                userLogin.setVisible(true);
                this.dispose();
            }
        } else if (e.getSource() == closeButton) {
            System.exit(0);
        }
    }
}
