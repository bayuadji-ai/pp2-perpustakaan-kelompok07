package perpustakaan.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Dibantu oleh Claude (Anthropic) untuk membaca konfigurasi koneksi dari config/db.properties
public class KoneksiDatabase {

    private KoneksiDatabase() {
    }

    public static Connection getConnection() throws SQLException {
        Properties config = muatKonfigurasi();
        String url = ambilWajib(config, "db.url");
        String user = ambilWajib(config, "db.user");
        String password = config.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties muatKonfigurasi() {
        Path lokasi = cariFileKonfigurasi();
        Properties config = new Properties();
        try (InputStream masuk = Files.newInputStream(lokasi)) {
            config.load(masuk);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca file konfigurasi: " + lokasi, e);
        }
        return config;
    }

    private static Path cariFileKonfigurasi() {
        Path awal = Paths.get("").toAbsolutePath();
        Path folder = awal;
        for (int i = 0; i < 4 && folder != null; i++) {
            Path calon = folder.resolve("config").resolve("db.properties");
            if (Files.isRegularFile(calon)) {
                return calon;
            }
            folder = folder.getParent();
        }
        throw new IllegalStateException("File config/db.properties tidak ditemukan "
                + "(dicari mulai dari " + awal + "). Salin config/db.properties.example "
                + "menjadi config/db.properties.");
    }

    private static String ambilWajib(Properties config, String kunci) {
        String nilai = config.getProperty(kunci);
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalStateException("Konfigurasi belum diisi: " + kunci);
        }
        return nilai.trim();
    }
}