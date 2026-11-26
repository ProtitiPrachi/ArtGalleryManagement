package Admin;
import LoginInterface.*;
import Shop.ShopStorage;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.*;

public class AdminLogin extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private JPanel panel;
    private JLabel idLabel, passLabel, title, setupHint, shortcutHint;
    private JTextField username;
    private JPasswordField password;
    private Color LabelForegroundColor, PanelColor;
    private JButton closeButton, loginButton, backButton;
    private boolean setupMode;

    public AdminLogin() {
        super("Art Gallery Management");
        super.setBounds(310, 150, 1090, 750);
        super.setLocationRelativeTo(null);
        super.setDefaultCloseOperation(EXIT_ON_CLOSE);
        LabelForegroundColor = new Color(245, 245, 220);
        PanelColor = new Color(95, 158, 160);
        Font titleFont = new Font("Verdana", Font.BOLD, 33);
        Font labelFont = new Font("Verdana", Font.BOLD, 23);
        Font buttonFont = new Font("Verdana", Font.BOLD, 13);
        Color customButtonColor = new Color(250, 249, 246);
        Color customTitleColor = new Color(240, 255, 255);

        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(PanelColor);

        title = new JLabel("Admin Login Interface");
        title.setBounds(310, 120, 600, 75);
        title.setFont(titleFont);
        title.setForeground(customTitleColor);
        panel.add(title);

        idLabel = new JLabel("ID:");
        idLabel.setBounds(350, 250, 160, 50);
        idLabel.setForeground(LabelForegroundColor);
        idLabel.setFont(labelFont);
        panel.add(idLabel);

        passLabel = new JLabel("PASSWORD:");
        passLabel.setBounds(350, 300, 160, 50);
        passLabel.setForeground(LabelForegroundColor);
        passLabel.setFont(labelFont);
        panel.add(passLabel);

        username = new JTextField();
        username.setBounds(515, 260, 160, 25);
        panel.add(username);

        password = new JPasswordField();
        password.setBounds(515, 310, 160, 25);
        password.setEchoChar('*');
        panel.add(password);

        loginButton = new JButton("LOGIN");
        loginButton.setBounds(490, 550, 100, 30);
        loginButton.setFont(buttonFont);
        loginButton.setBackground(customButtonColor);
        loginButton.setForeground(Color.black);
        loginButton.addActionListener(this);
        panel.add(loginButton);

        closeButton = new JButton("CLOSE");
        closeButton.setBounds(490, 590, 100, 30);
        closeButton.setFont(buttonFont);
        closeButton.setBackground(customButtonColor);
        closeButton.setForeground(Color.black);
        closeButton.addActionListener(this);
        panel.add(closeButton);

        backButton = new JButton("BACK");
        backButton.setBounds(490, 630, 100, 30);
        backButton.setFont(buttonFont);
        backButton.setBackground(customButtonColor);
        backButton.setForeground(Color.black);
        backButton.addActionListener(this);
        panel.add(backButton);

        // First run: there is no admin account yet, so this screen creates one instead of logging in.
        setupMode = !AdminAccount.exists();
        setupHint = new JLabel("First run: choose the admin ID and a password (at least "
                + AdminAccount.MIN_PASSWORD_LENGTH + " characters).", SwingConstants.CENTER);
        setupHint.setBounds(240, 200, 600, 25);
        setupHint.setFont(new Font("Verdana", Font.PLAIN, 13));
        setupHint.setForeground(customTitleColor);
        setupHint.setVisible(setupMode);
        panel.add(setupHint);
        shortcutHint = new JLabel("Shortcut: Press Ctrl + Shift + A for Direct Admin Login", SwingConstants.CENTER);
        shortcutHint.setBounds(290, 670, 500, 25);
        shortcutHint.setFont(new Font("Verdana", Font.PLAIN, 12));
        shortcutHint.setForeground(customTitleColor);
        panel.add(shortcutHint);

        if (setupMode) {
            title.setText("Create Admin Account");
            loginButton.setText("CREATE");
        }

        super.add(panel);
        getRootPane().setDefaultButton(loginButton);
        registerAdminShortcut(this, null);
    }

    // Ctrl+Shift+A on the start screen, user login or admin login opens the admin dashboard directly, without a password.
    // beforeOpen runs first, so a screen can close any other window it owns.
    public static void registerAdminShortcut(final JFrame frame, final Runnable beforeOpen) {
        KeyStroke shortcut = KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK);
        frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(shortcut, "directAdminLogin");
        frame.getRootPane().getActionMap().put("directAdminLogin", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (beforeOpen != null) {
                    beforeOpen.run();
                }
                ShopStorage.logout(); // the admin never shops, so no user's cart stays around
                new AdminDashboard().setVisible(true);
                frame.dispose();
            }
        });
    }

    private void openAdminDashboard() {
        ShopStorage.logout(); // the admin never shops, so no user's cart stays around
        AdminDashboard adminDashboard = new AdminDashboard();
        adminDashboard.setVisible(true);
        this.dispose();
    }

    public void actionPerformed(ActionEvent mouseClick) {
        if (mouseClick.getSource() == closeButton) {
            System.exit(0);
        } else if (mouseClick.getSource() == loginButton) {
            String name = username.getText().trim();
            String pass = new String(password.getPassword());

            if (name.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please Enter Login Credentials!");
            } else if (setupMode) {
                createAdmin(name, pass);
            } else if (AdminAccount.check(name, pass)) {
                openAdminDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin ID or Password!");
                password.setText("");
            }
        } else if (mouseClick.getSource() == backButton) {
            Login obj1 = new Login();
            obj1.setVisible(true);
            this.dispose();
        }
    }

    private void createAdmin(String name, String pass) {
        if (pass.length() < AdminAccount.MIN_PASSWORD_LENGTH) {
            JOptionPane.showMessageDialog(this, "Password must be at least " + AdminAccount.MIN_PASSWORD_LENGTH + " characters.");
            return;
        }
        JPasswordField confirm = new JPasswordField();
        Object[] form = { "Type the password again:", confirm };
        int choice = JOptionPane.showConfirmDialog(this, form, "Confirm Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        if (!pass.equals(new String(confirm.getPassword()))) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
        } else if (!AdminAccount.create(name, pass)) {
            JOptionPane.showMessageDialog(this, "Could not save the admin account.");
        } else {
            JOptionPane.showMessageDialog(this, "Admin account created.");
            openAdminDashboard();
        }
    }
}
