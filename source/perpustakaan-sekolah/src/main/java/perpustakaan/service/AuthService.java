package perpustakaan.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;
import perpustakaan.dao.PenggunaDao;
import perpustakaan.dao.PenggunaDaoJdbc;
import perpustakaan.model.Pengguna;

public class AuthService {

    private final PenggunaDao penggunaDao;

    public AuthService() {
        this(new PenggunaDaoJdbc());
    }

    public AuthService(PenggunaDao penggunaDao) {
        this.penggunaDao = penggunaDao;
    }

    // Mengembalikan pengguna kalau cocok; null kalau username atau password salah.
    public Pengguna login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        Pengguna pengguna = penggunaDao.cariByUsername(username.trim());
        if (pengguna == null) {
            return null;
        }
        boolean cocok = MessageDigest.isEqual(
                hash(password).getBytes(StandardCharsets.UTF_8),
                pengguna.getPasswordHash().getBytes(StandardCharsets.UTF_8));
        return cocok ? pengguna : null;
    }

    public static String hash(String password) {
        try {
            byte[] hasil = MessageDigest.getInstance("SHA-256")
                    .digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hasil);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia di JVM ini.", e);
        }
    }
}