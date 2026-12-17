package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.model.Kategori;
import perpustakaan.util.KoneksiDatabase;

public class KategoriDaoJdbc implements KategoriDao {

    // Kode galat MySQL yang kita kenali supaya pesannya mudah dipahami pengguna.
    private static final int ERR_DUPLIKAT = 1062;        // nilai UNIQUE sudah ada
    private static final int ERR_MASIH_DIPAKAI = 1451;   // baris induk masih dirujuk foreign key

    private static final String KOLOM = "id_kategori, nama_kategori";

    @Override
    public void simpan(Kategori kategori) throws SQLException {
        String sql = "INSERT INTO kategori (nama_kategori) VALUES (?)";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kategori.getNama());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Kategori gagal disimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    kategori.setId(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw terjemahkan(e, "Kategori \"" + kategori.getNama() + "\" sudah ada.");
        }
    }

    @Override
    public void ubah(Kategori kategori) throws SQLException {
        String sql = "UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, kategori.getNama());
            ps.setInt(2, kategori.getId());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Kategori dengan id " + kategori.getId() + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw terjemahkan(e, "Kategori \"" + kategori.getNama() + "\" sudah ada.");
        }
    }

    @Override
    public void hapus(int idKategori) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idKategori);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Kategori dengan id " + idKategori + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            throw terjemahkan(e, null);
        }
    }

    @Override
    public List<Kategori> cariSemua() throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM kategori ORDER BY nama_kategori";
        List<Kategori> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
        }
        return hasil;
    }

    @Override
    public Kategori cariById(int idKategori) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM kategori WHERE id_kategori = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    // Satu baris tabel menjadi satu objek Kategori.
    private static Kategori petakan(ResultSet rs) throws SQLException {
        return new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori"));
    }

    // Mengganti pesan galat MySQL yang teknis dengan pesan yang jelas; galat lain diteruskan apa adanya.
    private static SQLException terjemahkan(SQLException e, String pesanDuplikat) {
        if (e.getErrorCode() == ERR_DUPLIKAT && pesanDuplikat != null) {
            return new SQLException(pesanDuplikat, e.getSQLState(), e.getErrorCode(), e);
        }
        if (e.getErrorCode() == ERR_MASIH_DIPAKAI) {
            return new SQLException("Kategori masih dipakai buku, tidak bisa dihapus.",
                    e.getSQLState(), e.getErrorCode(), e);
        }
        return e;
    }
}
