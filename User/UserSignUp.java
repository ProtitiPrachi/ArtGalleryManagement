package User;
import ArtGallery.GalleryStorage;
import LoginInterface.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class UserSignUp extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JPanel panel;
	private Color color1;
	private JLabel label1, label4, label5, label6Left, label6Right, label6Caption, label7, label8;
	private Font font1, font2, font3, font4, font5;
	private JLabel l1, l2, l3, l4, l5, l6;
	private JTextField text1, text2, text3, text4;
	private JRadioButton radiob1, radiob2;
	private ButtonGroup bg;
	private JPasswordField pass, pass1;
	private JComboBox<String> securityQ;
	private JButton button1, button2, button3, button4;
	private Login loginFrame;

	public UserSignUp(Login loginFrame) {
		super("Art Gallery");
		this.loginFrame = loginFrame;
		super.setBounds(310, 150, 1090, 750);
		super.setLocationRelativeTo(null);
		super.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		panel = new JPanel();
		panel.setLayout(null);
		color1 = new Color(162, 217, 206);
		panel.setBackground(color1);
		super.add(panel);

		label1 = new JLabel("Sign Up");
		label1.setBounds(500, 35, 150, 50);
		panel.add(label1);
		font1 = new Font("Cambria", Font.BOLD, 37);
		label1.setFont(font1);
		label1.setForeground(Color.BLACK);

		label4 = new JLabel("Your name");
		label4.setBounds(60, 100, 130, 60);
		panel.add(label4);
		font2 = new Font("Cambria", Font.PLAIN, 22);
		label4.setFont(font2);
		label4.setForeground(Color.black);

		text1 = new JTextField();
		text1.setBounds(70, 135, 200, 50);
		text1.setForeground(Color.black);
		font3 = new Font("Cambria", Font.PLAIN, 20);
		text1.setFont(font3);
		text1.setBorder(null);
		text1.setOpaque(false);
		panel.add(text1);

		l1 = new JLabel("________________________________");
		l1.setBounds(60, 140, 230, 60);
		panel.add(l1);

		label4 = new JLabel("Email");
		label4.setBounds(60, 175, 130, 60);
		panel.add(label4);
		label4.setFont(font2);
		label4.setForeground(Color.black);

		text2 = new JTextField();
		text2.setBounds(70, 210, 290, 50);
		text2.setForeground(Color.black);
		text2.setFont(font3);
		text2.setBorder(null);
		text2.setOpaque(false);
		panel.add(text2);

		l2 = new JLabel("_____________________________________________");
		l2.setBounds(60, 215, 350, 60);
		panel.add(l2);

		label4 = new JLabel("Gender");
		label4.setBounds(60, 250, 130, 60);
		panel.add(label4);
		label4.setFont(font2);
		label4.setForeground(Color.black);

		radiob1 = new JRadioButton("Male");
		radiob1.setBounds(60, 315, 70, 20);
		font4 = new Font("Cambria", Font.PLAIN, 19);
		radiob1.setFont(font4);
		radiob1.setContentAreaFilled(false);
		panel.add(radiob1);

		radiob2 = new JRadioButton("Female");
		radiob2.setBounds(180, 315, 100, 20);
		radiob2.setFont(font4);
		radiob2.setContentAreaFilled(false);
		panel.add(radiob2);

		bg = new ButtonGroup();
		bg.add(radiob1);
		bg.add(radiob2);

		label4 = new JLabel("Date of Birth (dd/mm/yyyy)");
		label4.setBounds(60, 340, 280, 60);
		panel.add(label4);
		label4.setFont(font2);
		label4.setForeground(Color.black);

		text3 = new JTextField();
		text3.setBounds(70, 380, 200, 50);
		text3.setForeground(Color.black);
		text3.setFont(font3);
		text3.setBorder(null);
		text3.setOpaque(false);
		panel.add(text3);

		l3 = new JLabel("________________________________");
		l3.setBounds(60, 385, 290, 60);
		panel.add(l3);

		label4 = new JLabel("Password");
		label4.setBounds(60, 423, 280, 60);
		panel.add(label4);
		label4.setFont(font2);
		label4.setForeground(Color.black);

		l4 = new JLabel("________________________________");
		l4.setBounds(60, 467, 290, 60);
		panel.add(l4);

		pass = new JPasswordField();
		pass.setBounds(70, 460, 200, 50);
		pass.setBorder(null);
		pass.setOpaque(false);
		panel.add(pass);

		label5 = new JLabel("Confirm Password");
		label5.setBounds(60, 498, 280, 60);
		panel.add(label5);
		label5.setFont(font2);
		label5.setForeground(Color.black);

		l5 = new JLabel("________________________________");
		l5.setBounds(60, 542, 290, 60);
		panel.add(l5);

		pass1 = new JPasswordField();
		pass1.setBounds(70, 535, 200, 50);
		pass1.setBorder(null);
		pass1.setOpaque(false);
		panel.add(pass1);

		// Van Gogh artwork showcase on Sign Up page
		ImageIcon leftImg = GalleryStorage.loadScaledIcon("ArtGallery/original size/op2.jpg", 205, 255);
		label6Left = new JLabel(leftImg);
		label6Left.setBounds(545, 95, 205, 255);
		label6Left.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
		panel.add(label6Left);

		ImageIcon rightImg = GalleryStorage.loadScaledIcon("ArtGallery/original size/op5.jpg", 205, 255);
		label6Right = new JLabel(rightImg);
		label6Right.setBounds(775, 95, 205, 255);
		label6Right.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
		panel.add(label6Right);

		label6Caption = new JLabel("VINCENT VAN GOGH ART GALLERY", SwingConstants.CENTER);
		label6Caption.setBounds(545, 355, 435, 25);
		label6Caption.setFont(new Font("Cambria", Font.BOLD, 16));
		label6Caption.setForeground(Color.BLACK);
		panel.add(label6Caption);

		label7 = new JLabel("Security Questions");
		label7.setBounds(520, 400, 300, 40);
		label7.setForeground(Color.black);
		label7.setFont(font2);
		panel.add(label7);

		String arr[] = new String[] { "Choose a Security Question", "what's your father's name?", "what's your mother's name?",
				"whats your favourite pet name?", "what's your favorite sports?", "what's your favourite movie?" };
		securityQ = new JComboBox<>(arr);
		securityQ.setBounds(706, 407, 250, 28);
		securityQ.setBackground(Color.white);
		panel.add(securityQ);

		label8 = new JLabel("Answer");
		label8.setBounds(520, 447, 200, 30);
		label8.setForeground(Color.black);
		label8.setFont(font2);
		panel.add(label8);

		text4 = new JTextField();
		text4.setBounds(525, 480, 200, 30);
		text4.setForeground(Color.black);
		text4.setFont(font3);
		text4.setBorder(null);
		text4.setOpaque(false);
		panel.add(text4);

		l6 = new JLabel("______________________________");
		l6.setBounds(520, 485, 220, 40);
		l6.setForeground(Color.black);
		panel.add(l6);

		button1 = new JButton("Sign up");
		button1.setBounds(490, 590, 95, 35);
		panel.add(button1);
		button1.setForeground(Color.black);
		font5 = new Font("Cambria", Font.BOLD, 17);
		button1.setFont(font5);

		button2 = new JButton("Close");
		button2.setBounds(620, 590, 95, 35);
		panel.add(button2);
		button2.setForeground(Color.black);
		button2.setFont(font5);

		button3 = new JButton("Back");
		button3.setBounds(360, 590, 95, 35);
		panel.add(button3);
		button3.setForeground(Color.black);
		button3.setFont(font5);

		button4 = new JButton("Login");
		button4.setBounds(490, 640, 95, 35);
		panel.add(button4);
		button4.setForeground(Color.black);
		button4.setFont(font5);

		button1.addActionListener(this);
		button2.addActionListener(this);
		button3.addActionListener(this);
		button4.addActionListener(this);
	}

	// dd/mm/yyyy, a real calendar date (no 31/02), and not in the future.
	private static boolean isValidDob(String dob) {
		if (!dob.matches("\\d{2}/\\d{2}/\\d{4}")) {
			return false;
		}
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
		format.setLenient(false);
		try {
			return format.parse(dob).before(new Date());
		} catch (ParseException e) {
			return false;
		}
	}

	public void actionPerformed(ActionEvent ae) {
		if (ae.getSource() == button2) {
			System.exit(0);
		} else if (ae.getSource() == button1) {
			String s1 = text1.getText().trim(); // user
			String s2 = text2.getText().trim(); // email
			String s3 = text3.getText().trim(); // dob
			String s4 = text4.getText().trim(); // ans
			String s5 = new String(pass.getPassword()); // pass
			String s6 = new String(pass1.getPassword()); // confirm pass
			String s7 = (String) securityQ.getSelectedItem();
			String gender = radiob1.isSelected() ? "Male" : (radiob2.isSelected() ? "Female" : "");

			if (s1.isEmpty() || s2.isEmpty() || s3.isEmpty() || s4.isEmpty() || s5.isEmpty() || s6.isEmpty() || gender.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Please fill up all the information");
			} else if (!s2.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
				JOptionPane.showMessageDialog(this, "Please enter a valid email address, for example name@example.com");
			} else if (!isValidDob(s3)) {
				JOptionPane.showMessageDialog(this, "Please enter a real date of birth in the past, as dd/mm/yyyy");
			} else if (s5.length() < Account.MIN_PASSWORD_LENGTH) {
				JOptionPane.showMessageDialog(this, "Password must be at least " + Account.MIN_PASSWORD_LENGTH + " characters.");
			} else if (!s5.equals(s6)) {
				JOptionPane.showMessageDialog(this, "Passwords do not match. Please re-enter.");
				pass.setText("");
				pass1.setText("");
			} else if ("Choose a Security Question".equals(s7)) {
				JOptionPane.showMessageDialog(this, "Please select a security question");
			} else {
				Account acc = new Account(s1, s5, s7, s4, s2, gender, s3);
				if (acc.userExists(s1)) {
					JOptionPane.showMessageDialog(this, "Username already exists! Please choose another.");
				} else if (!acc.addAccount()) {
					JOptionPane.showMessageDialog(this, "Could not save your account. Please try again.");
				} else {
					JOptionPane.showMessageDialog(this, "Registration Successful");
					text1.setText("");
					text2.setText("");
					text3.setText("");
					text4.setText("");
					pass.setText("");
					pass1.setText("");
					bg.clearSelection();
					securityQ.setSelectedIndex(0);

					UserLogin userLogin = new UserLogin(loginFrame);
					userLogin.setVisible(true);
					this.dispose();
				}
			}
		} else if (ae.getSource() == button3) {
			Login target = (loginFrame != null) ? loginFrame : new Login();
			target.setVisible(true);
			this.dispose();
		} else if (ae.getSource() == button4) {
			UserLogin userLogin = new UserLogin(loginFrame);
			userLogin.setVisible(true);
			this.dispose();
		}
	}
}
