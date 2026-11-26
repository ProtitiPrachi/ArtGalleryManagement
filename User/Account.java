package User;

import ArtGallery.GalleryStorage;
import java.io.*;
import java.util.*;

// data.txt holds one account per line, tab separated:
// user, password hash, security question, security answer hash, email, gender, date of birth
public class Account {
	public static final int MIN_PASSWORD_LENGTH = 6;
	private static final String DATA_FILE = "data.txt";
	private static final int COLUMNS = 7;

	private String user;
	private String pass;
	private String secQ;
	private String email;
	private String secA;
	private String gender;
	private String dob;

	public Account() { }

	public Account(String user, String pass, String secQ, String secA, String email) {
		this(user, pass, secQ, secA, email, "", "");
	}

	public Account(String user, String pass, String secQ, String secA, String email, String gender, String dob) {
		this.user = user;
		this.pass = pass;
		this.secQ = secQ;
		this.secA = secA;
		this.email = email;
		this.gender = gender;
		this.dob = dob;
	}

	public void setUser(String user) { this.user = user; }
	public void setPass(String pass) { this.pass = pass; }
	public void setSecQ(String secQ) { this.secQ = secQ; }
	public void setSecA(String secA) { this.secA = secA; }
	public void setEmail(String email) { this.email = email; }
	public void setGender(String gender) { this.gender = gender; }
	public void setDob(String dob) { this.dob = dob; }

	public String getUser() { return this.user; }
	public String getPass() { return this.pass; }
	public String getSecQ() { return this.secQ; }
	public String getSecA() { return this.secA; }
	public String getEmail() { return this.email; }
	public String getGender() { return this.gender; }
	public String getDob() { return this.dob; }

	private String sanitize(String s) {
		if (s == null) {
			return "";
		}
		return s.replace("\t", " ").replace("\n", " ").replace("\r", " ").trim();
	}

	// Security answers are compared without case or extra spaces, so "Papa" and " papa" both match.
	private static String normalizeAnswer(String answer) {
		return answer == null ? "" : answer.trim().toLowerCase(Locale.ROOT);
	}

	public boolean addAccount() {
		String line = sanitize(getUser()) + "\t"
				+ PasswordHasher.hash(getPass()) + "\t"
				+ sanitize(getSecQ()) + "\t"
				+ PasswordHasher.hash(normalizeAnswer(getSecA())) + "\t"
				+ sanitize(getEmail()) + "\t"
				+ sanitize(getGender()) + "\t"
				+ sanitize(getDob());
		try {
			GalleryStorage.appendLine(DATA_FILE, line);
			return true;
		} catch (IOException io) {
			io.printStackTrace();
			return false;
		}
	}

	public boolean userExists(String user) {
		return findRecord(user) != null;
	}

	public boolean checkAccount(String user, String pass) {
		String[] value = findRecord(user);
		if (value == null) {
			return false;
		}
		if (PasswordHasher.isHashed(value[1])) {
			return PasswordHasher.verify(pass, value[1]);
		}
		// Account saved by an older version in plain text: accept it once, then store it hashed.
		if (!value[1].equals(pass)) {
			return false;
		}
		value[1] = PasswordHasher.hash(pass);
		if (!value[3].isEmpty() && !PasswordHasher.isHashed(value[3])) {
			value[3] = PasswordHasher.hash(normalizeAnswer(value[3]));
		}
		updateRecord(user, value);
		return true;
	}

	public String getSecurityQuestion(String user) {
		String[] value = findRecord(user);
		return value == null ? null : value[2];
	}

	public boolean checkSecurityAnswer(String user, String answer) {
		String[] value = findRecord(user);
		if (value == null || value[3].isEmpty()) {
			return false;
		}
		String normalized = normalizeAnswer(answer);
		if (PasswordHasher.isHashed(value[3])) {
			return PasswordHasher.verify(normalized, value[3]);
		}
		return normalizeAnswer(value[3]).equals(normalized);
	}

	public boolean updatePassword(String user, String newPass) {
		String[] value = findRecord(user);
		if (value == null) {
			return false;
		}
		value[1] = PasswordHasher.hash(newPass);
		return updateRecord(user, value);
	}

	// Returns the account's columns (always COLUMNS long), or null if there is no such user.
	private String[] findRecord(String user) {
		try {
			for (String line : GalleryStorage.readLines(DATA_FILE)) {
				if (line.trim().isEmpty()) {
					continue;
				}
				String[] value = line.split("\t", -1);
				if (value[0].equals(user) && value.length >= 2) {
					String[] full = Arrays.copyOf(value, Math.max(COLUMNS, value.length));
					for (int i = 0; i < full.length; i++) {
						if (full[i] == null) {
							full[i] = "";
						}
					}
					return full;
				}
			}
		} catch (IOException io) {
			io.printStackTrace();
		}
		return null;
	}

	private boolean updateRecord(String user, String[] newValue) {
		try {
			List<String> lines = GalleryStorage.readLines(DATA_FILE);
			for (int i = 0; i < lines.size(); i++) {
				if (lines.get(i).split("\t", -1)[0].equals(user)) {
					lines.set(i, String.join("\t", newValue));
					GalleryStorage.writeLines(DATA_FILE, lines);
					return true;
				}
			}
		} catch (IOException io) {
			io.printStackTrace();
		}
		return false;
	}
}
