package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import perpustakaan.model.Pengguna;
import perpustakaan.model.Role;
import perpustakaan.util.KoneksiDatabase;

public class PenggunaDaoJdbc implements PenggunaDao {

    @Override
    public Pengguna cariByUsername(String username) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, nama, role "
                + "FROM pengguna WHERE username = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Pengguna(rs.getInt("id_pengguna"), rs.getString("username"),
                        rs.getString("password_hash"), rs.getString("nama"),
                        Role.valueOf(rs.getString("role").toUpperCase(Locale.ROOT)));
            }
        }
    }
}