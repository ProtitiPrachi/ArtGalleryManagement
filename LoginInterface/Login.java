package LoginInterface;
import Admin.*;
import ArtGallery.GalleryStorage;
import User.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class Login extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private JPanel panel;
    private JLabel label, background;
    private JButton adminButton, userButton, closeButton;

    public Login() {
        super("Art Gallery Management");
        super.setBounds(310, 150, 1090, 750);
        super.setLocationRelativeTo(null);
        super.setDefaultCloseOperation(EXIT_ON_CLOSE);
        Color customButtonColor = new Color(137, 207, 240);
        Color customLabelColor = new Color(0, 0, 0);
        Font buttonFont = new Font("Verdana", Font.BOLD, 13);

        panel = new JPanel();
        panel.setLayout(null);

        label = new JLabel("Welcome To VINCENT VAN GOGH Art Gallery");
        label.setBounds(100, 30, 870, 75);
        label.setForeground(customLabelColor);
        label.setFont(new Font("Verdana", Font.BOLD, 33));
        label.setOpaque(false);
        panel.add(label);

        adminButton = new JButton("ADMIN");
        adminButton.setBounds(430, 590, 100, 30);
        adminButton.setFont(buttonFont);
        adminButton.setBackground(customButtonColor);
        adminButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        adminButton.setForeground(Color.black);
        adminButton.setToolTipText("Click for Admin Login (or press Ctrl+Shift+A for direct Admin Login)");
        adminButton.addActionListener(this);
        panel.add(adminButton);

        userButton = new JButton("USER");
        userButton.setBounds(550, 590, 100, 30);
        userButton.setFont(buttonFont);
        userButton.setBackground(customButtonColor);
        userButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        userButton.setForeground(Color.black);
        userButton.setOpaque(true);
        userButton.addActionListener(this);
        panel.add(userButton);

        closeButton = new JButton("CLOSE");
        closeButton.setBounds(490, 630, 100, 30);
        closeButton.setFont(buttonFont);
        closeButton.setBackground(customButtonColor);
        closeButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        closeButton.setForeground(Color.black);
        closeButton.addActionListener(this);
        panel.add(closeButton);

        ImageIcon backgroundImage = GalleryStorage.loadScaledIcon("LoginInterface/Frame1.jpg", 1090, 750);
        background = new JLabel(backgroundImage);
        background.setBounds(0, 0, 1090, 750);
        panel.add(background);

        super.add(panel);
        AdminLogin.registerAdminShortcut(this, null);
    }

    public void actionPerformed(ActionEvent clicked) {
        if (clicked.getSource() == closeButton) {
            System.exit(0);
        } else if (clicked.getSource() == adminButton) {
            AdminLogin adminlogin = new AdminLogin();
            adminlogin.setVisible(true);
            this.dispose();
        } else if (clicked.getSource() == userButton) {
            UserLogin userLogin = new UserLogin(this);
            userLogin.setVisible(true);
            this.setVisible(false);
        }
    }
}
