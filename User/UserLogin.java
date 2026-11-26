package User;
import Admin.AdminLogin;
import ArtGallery.*;
import LoginInterface.Login;
import Shop.ShopStorage;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class UserLogin extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;
    private JPanel panel;
    private JLabel titleLabel, label1, label2;
    private JTextField user;
    private JPasswordField password;
    private JButton signIn, signUpButton, backButton, closeButton, forgotButton;
    private Login loginFrame;

    public UserLogin() {
        this(null);
    }

    public UserLogin(Login loginFrame) {
        super("ArtGallery");
        this.loginFrame = loginFrame;
        super.setBounds(310, 150, 1090, 750);
        super.setLocationRelativeTo(null);
        super.setDefaultCloseOperation(EXIT_ON_CLOSE);

        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(162, 217, 206));

        titleLabel = new JLabel("User Login");
        titleLabel.setBounds(450, 100, 250, 50);
        titleLabel.setFont(new Font("Cambria", Font.BOLD, 34));
        titleLabel.setForeground(Color.BLACK);
        panel.add(titleLabel);

        label1 = new JLabel("User        :");
        label1.setBounds(400, 200, 100, 50);
        label1.setFont(new Font("Cambria", Font.BOLD, 20));
        label1.setForeground(Color.BLACK);
        panel.add(label1);

        label2 = new JLabel("Password:");
        label2.setBounds(400, 260, 100, 50);
        label2.setFont(new Font("Cambria", Font.BOLD, 20));
        label2.setForeground(Color.BLACK);
        panel.add(label2);

        user = new JTextField();
        user.setBounds(510, 210, 200, 30);
        user.setBackground(new Color(250, 249, 246));
        user.setForeground(Color.black);
        user.setFont(new Font("Cambria", Font.BOLD, 20));
        user.setBorder(null);
        user.setOpaque(true);
        panel.add(user);

        password = new JPasswordField();
        password.setBounds(510, 270, 200, 30);
        password.setBackground(new Color(250, 249, 246));
        password.setForeground(Color.black);
        password.setFont(new Font("Cambria", Font.BOLD, 20));
        password.setBorder(null);
        password.setOpaque(true);
        panel.add(password);

        forgotButton = new JButton("Forgot Password?");
        forgotButton.setBounds(510, 310, 200, 25);
        forgotButton.setForeground(Color.BLUE.darker());
        forgotButton.setFont(new Font("Cambria", Font.PLAIN, 16));
        forgotButton.setBorderPainted(false);
        forgotButton.setContentAreaFilled(false);
        forgotButton.addActionListener(this);
        panel.add(forgotButton);

        signIn = new JButton("Sign In");
        signIn.setBounds(490, 450, 130, 40);
        signIn.setForeground(Color.black);
        signIn.setFont(new Font("Cambria", Font.BOLD, 20));
        signIn.setOpaque(true);
        signIn.addActionListener(this);
        panel.add(signIn);

        signUpButton = new JButton("Sign Up");
        signUpButton.setBounds(490, 505, 130, 40);
        signUpButton.setForeground(Color.black);
        signUpButton.setFont(new Font("Cambria", Font.BOLD, 20));
        signUpButton.setOpaque(true);
        signUpButton.addActionListener(this);
        panel.add(signUpButton);

        backButton = new JButton("Back");
        backButton.setBounds(490, 560, 130, 40);
        backButton.setForeground(Color.black);
        backButton.setFont(new Font("Cambria", Font.BOLD, 20));
        backButton.setOpaque(true);
        backButton.addActionListener(this);
        panel.add(backButton);

        closeButton = new JButton("CLOSE");
        closeButton.setBounds(490, 615, 130, 40);
        closeButton.setForeground(Color.black);
        closeButton.setFont(new Font("Cambria", Font.BOLD, 20));
        closeButton.setOpaque(true);
        closeButton.addActionListener(this);
        panel.add(closeButton);

        super.add(panel);
        getRootPane().setDefaultButton(signIn);
        AdminLogin.registerAdminShortcut(this, () -> {
            if (this.loginFrame != null) {
                this.loginFrame.dispose();
            }
        });
    }

    public void actionPerformed(ActionEvent mouseClick) {
        if (mouseClick.getSource() == signIn) {
            String user1 = user.getText().trim();
            String pass = new String(password.getPassword());

            Account acc = new Account();
            if (user1.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please Input Credentials!!!");
            } else if (acc.checkAccount(user1, pass)) {
                JOptionPane.showMessageDialog(this, "        Login Successful!!!");
                ShopStorage.setCurrentUser(user1);
                // Clear the form so going back (logout) never leaves the credentials filled in.
                user.setText("");
                password.setText("");
                ArtTem obj1 = new ArtTem();
                obj1.UserBackButton(this);
                obj1.setVisibleFrames();
                obj1.setVisible(true);
                this.setVisible(false);
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect User or Password!!!");
                password.setText("");
            }
        } else if (mouseClick.getSource() == forgotButton) {
            resetPassword();
        } else if (mouseClick.getSource() == signUpButton) {
            Login parent = (loginFrame != null) ? loginFrame : new Login();
            UserSignUp signUp = new UserSignUp(parent);
            signUp.setVisible(true);
            this.dispose();
        } else if (mouseClick.getSource() == backButton) {
            Login parent = (loginFrame != null) ? loginFrame : new Login();
            parent.setVisible(true);
            this.dispose();
        } else if (mouseClick.getSource() == closeButton) {
            System.exit(0);
        }
    }

    // Lets a user set a new password after answering the security question chosen at sign-up.
    private void resetPassword() {
        String name = JOptionPane.showInputDialog(this, "Enter your username:", "Forgot Password", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        name = name.trim();
        Account acc = new Account();
        String question = acc.getSecurityQuestion(name);
        if (question == null || question.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No account found with that username.");
            return;
        }

        JTextField answer = new JTextField();
        JPasswordField newPass = new JPasswordField();
        JPasswordField confirmPass = new JPasswordField();
        Object[] form = {
            "Security question: " + question, answer,
            "New password (at least " + Account.MIN_PASSWORD_LENGTH + " characters):", newPass,
            "Confirm new password:", confirmPass
        };
        int choice = JOptionPane.showConfirmDialog(this, form, "Forgot Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String p1 = new String(newPass.getPassword());
        String p2 = new String(confirmPass.getPassword());
        if (!acc.checkSecurityAnswer(name, answer.getText())) {
            JOptionPane.showMessageDialog(this, "The security answer is incorrect.");
        } else if (p1.length() < Account.MIN_PASSWORD_LENGTH) {
            JOptionPane.showMessageDialog(this, "Password must be at least " + Account.MIN_PASSWORD_LENGTH + " characters.");
        } else if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
        } else if (acc.updatePassword(name, p1)) {
            JOptionPane.showMessageDialog(this, "Password changed. You can sign in now.");
        } else {
            JOptionPane.showMessageDialog(this, "Could not save the new password. Please try again.");
        }
    }
}
