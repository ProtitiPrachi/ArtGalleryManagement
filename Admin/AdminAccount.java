package Admin;

import ArtGallery.GalleryStorage;
import User.PasswordHasher;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

// The admin login lives in admin.txt as "id<TAB>password hash". It is created on first run, never hard-coded.
public class AdminAccount {
    public static final int MIN_PASSWORD_LENGTH = 6;
    private static final String ADMIN_FILE = "admin.txt";

    private AdminAccount() { }

    public static boolean exists() {
        return readRecord() != null;
    }

    public static boolean create(String id, String password) {
        String line = GalleryStorage.escape(id) + "\t" + PasswordHasher.hash(password);
        try {
            GalleryStorage.writeLines(ADMIN_FILE, Collections.singletonList(line));
            return true;
        } catch (IOException io) {
            io.printStackTrace();
            return false;
        }
    }

    public static boolean check(String id, String password) {
        String[] record = readRecord();
        return record != null && GalleryStorage.unescape(record[0]).equals(id) && PasswordHasher.verify(password, record[1]);
    }

    private static String[] readRecord() {
        try {
            List<String> lines = GalleryStorage.readLines(ADMIN_FILE);
            for (String line : lines) {
                String[] parts = line.split("\t", -1);
                if (parts.length >= 2 && PasswordHasher.isHashed(parts[1])) {
                    return parts;
                }
            }
        } catch (IOException io) {
            io.printStackTrace();
        }
        return null;
    }
}
