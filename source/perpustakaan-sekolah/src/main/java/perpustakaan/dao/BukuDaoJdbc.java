package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.model.Buku;
import perpustakaan.util.KoneksiDatabase;

public class BukuDaoJdbc implements BukuDao {

    private static final String SELECT =
            "SELECT b.id_buku, b.judul, b.pengarang, b.penerbit, b.tahun_terbit, "
            + "b.id_kategori, k.nama_kategori "
            + "FROM buku b JOIN kategori k ON k.id_kategori = b.id_kategori ";

    @Override
    public void simpan(Buku buku) throws SQLException {
        String sql = "INSERT INTO buku (judul, pengarang, penerbit, tahun_terbit, id_kategori) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiKolom(ps, buku);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Buku gagal disimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    buku.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Buku buku) throws SQLException {
        String sql = "UPDATE buku SET judul = ?, pengarang = ?, penerbit = ?, tahun_terbit = ?, "
                + "id_kategori = ? WHERE id_buku = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            isiKolom(ps, buku);
            ps.setInt(6, buku.getId());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Buku dengan id " + buku.getId() + " tidak ditemukan.");
            }
        }
    }

    @Override
    public List<Buku> cariSemua() throws SQLException {
        return jalankan(SELECT + "ORDER BY b.judul", null);
    }

    @Override
    public List<Buku> cari(String kata) throws SQLException {
        String pola = polaLike(kata);
        return jalankan(SELECT + "WHERE b.judul LIKE ? OR b.pengarang LIKE ? ORDER BY b.judul", pola);
    }

    private static void isiKolom(PreparedStatement ps, Buku buku) throws SQLException {
        ps.setString(1, buku.getJudul());
        ps.setString(2, buku.getPengarang());
        ps.setString(3, buku.getPenerbit());
        if (buku.getTahunTerbit() == null) {
            ps.setNull(4, Types.INTEGER);
        } else {
            ps.setInt(4, buku.getTahunTerbit());
        }
        ps.setInt(5, buku.getIdKategori());
    }

    private static List<Buku> jalankan(String sql, String pola) throws SQLException {
        List<Buku> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            if (pola != null) {
                ps.setString(1, pola);
                ps.setString(2, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int tahun = rs.getInt("tahun_terbit");
                    hasil.add(new Buku(rs.getInt("id_buku"), rs.getString("judul"),
                            rs.getString("pengarang"), rs.getString("penerbit"),
                            rs.wasNull() ? null : tahun, rs.getInt("id_kategori"),
                            rs.getString("nama_kategori")));
                }
            }
        }
        return hasil;
    }

    static String polaLike(String kata) {
        String aman = kata.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + aman + "%";
    }
}