package perpustakaan.dao;

import java.sql.SQLException;
import perpustakaan.model.Pengguna;

public interface PenggunaDao {

    // Mencari pengguna berdasarkan username; null kalau tidak ada.
    Pengguna cariByUsername(String username) throws SQLException;
}