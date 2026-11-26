import java.io.*;
import java.util.Enumeration;
import java.util.jar.*;

// Entry point for the browser live demo (CheerpJ).
// In the browser the working directory is /files/ (browser storage), which starts empty,
// so the pictures bundled in app.jar are copied there on the first visit.
public class WebLauncher {
	public static void main(String[] args) throws Exception {
		copyBundledFiles(args[0]);
		Start.main(args);
	}

	public static void copyBundledFiles(String jarPath) throws IOException {
		try (JarFile jar = new JarFile(jarPath)) {
			Enumeration<JarEntry> entries = jar.entries();
			while (entries.hasMoreElements()) {
				JarEntry e = entries.nextElement();
				String name = e.getName();
				if (e.isDirectory() || name.endsWith(".class")
						|| !(name.startsWith("ArtGallery/") || name.startsWith("Shop/") || name.startsWith("LoginInterface/"))) {
					continue;
				}
				File target = new File(name);
				if (target.exists()) {
					continue; // keep the visitor's own uploads from earlier visits
				}
				target.getParentFile().mkdirs();
				try (InputStream in = jar.getInputStream(e); OutputStream out = new FileOutputStream(target)) {
					byte[] buf = new byte[8192];
					int n;
					while ((n = in.read(buf)) > 0) {
						out.write(buf, 0, n);
					}
				}
			}
		}
	}
}
