package studiofoto.util;

import studiofoto.exception.DataAksesException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya tempat yang tahu URL, user, dan password JDBC.
 * Nilai dibaca dari file db.properties (di folder kerja). Bila file tidak ada,
 * dipakai nilai bawaan di bawah.
 */
public final class KoneksiDatabase {
    private static String url = "jdbc:postgresql://localhost:5432/studio_foto";
    private static String user = "postgres";
    private static String password = "postgres";
    private static boolean termuat = false;

    private KoneksiDatabase() { }

    private static synchronized void muatKonfigurasi() {
        if (termuat) return;
        Path berkas = Paths.get("db.properties");
        if (Files.exists(berkas)) {
            try (InputStream in = Files.newInputStream(berkas)) {
                Properties p = new Properties();
                p.load(in);
                url = p.getProperty("db.url", url).trim();
                user = p.getProperty("db.user", user).trim();
                password = p.getProperty("db.password", password).trim();
            } catch (IOException e) {
                throw new DataAksesException("Gagal membaca db.properties", e);
            }
        }
        termuat = true;
    }

    public static Connection getConnection() throws SQLException {
        muatKonfigurasi();
        return DriverManager.getConnection(url, user, password);
    }
}
