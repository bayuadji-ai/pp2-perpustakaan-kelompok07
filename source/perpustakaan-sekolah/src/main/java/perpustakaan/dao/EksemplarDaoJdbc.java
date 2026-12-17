package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.util.KoneksiDatabase;

public class EksemplarDaoJdbc implements EksemplarDao {

    private static final int ERR_DUPLIKAT = 1062;      // kode_eksemplar sudah ada
    private static final int ERR_FK_TIDAK_ADA = 1452;  // id_buku tidak ada di tabel buku

    // JOIN dengan buku agar judul ikut terbaca untuk ditampilkan di form.
    private static final String SELECT_DASAR =
            "SELECT e.id_eksemplar, e.id_buku, e.kode_eksemplar, e.status, b.judul "
            + "FROM eksemplar e JOIN buku b ON b.id_buku = e.id_buku ";

    @Override
    public void simpan(Eksemplar eksemplar) throws SQLException {
        String sql = "INSERT INTO eksemplar (id_buku, kode_eksemplar, status) VALUES (?, ?, ?)";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, eksemplar.getIdBuku());
            ps.setString(2, eksemplar.getKodeEksemplar());
            ps.setString(3, keDb(eksemplar.getStatus()));

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Eksemplar gagal disimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    eksemplar.setId(kunci.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERR_DUPLIKAT) {
                throw new SQLException("Kode eksemplar \"" + eksemplar.getKodeEksemplar() + "\" sudah dipakai.",
                        e.getSQLState(), e.getErrorCode(), e);
            }
            if (e.getErrorCode() == ERR_FK_TIDAK_ADA) {
                throw new SQLException("Buku dengan id " + eksemplar.getIdBuku() + " tidak ditemukan.",
                        e.getSQLState(), e.getErrorCode(), e);
            }
            throw e;
        }
    }

    @Override
    public Eksemplar cariById(int idEksemplar) throws SQLException {
        String sql = SELECT_DASAR + "WHERE e.id_eksemplar = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idEksemplar);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    @Override
    public Eksemplar cariByKode(String kodeEksemplar) throws SQLException {
        String sql = SELECT_DASAR + "WHERE e.kode_eksemplar = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, kodeEksemplar);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    @Override
    public List<Eksemplar> cariByBuku(int idBuku) throws SQLException {
        return ambilDaftar(SELECT_DASAR + "WHERE e.id_buku = ? ORDER BY e.kode_eksemplar", idBuku);
    }

    @Override
    public List<Eksemplar> cariTersedia() throws SQLException {
        return ambilDaftar(SELECT_DASAR + "WHERE e.status = ? ORDER BY b.judul, e.kode_eksemplar",
                keDb(StatusEksemplar.TERSEDIA));
    }

    @Override
    public List<Eksemplar> cariTersediaByBuku(int idBuku) throws SQLException {
        return ambilDaftar(SELECT_DASAR + "WHERE e.id_buku = ? AND e.status = ? ORDER BY e.kode_eksemplar",
                idBuku, keDb(StatusEksemplar.TERSEDIA));
    }

    @Override
    public void ubahStatus(int idEksemplar, StatusEksemplar statusBaru) throws SQLException {
        String sql = "UPDATE eksemplar SET status = ? WHERE id_eksemplar = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, keDb(statusBaru));
            ps.setInt(2, idEksemplar);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Eksemplar dengan id " + idEksemplar + " tidak ditemukan.");
            }
        }
    }

    @Override
    public void ubahStatusJikaSaatIni(Connection koneksi, int idEksemplar,
                                      StatusEksemplar statusSaatIni, StatusEksemplar statusBaru) throws SQLException {
        // Syarat "status saat ini" ada di WHERE, jadi pengecekan dan perubahan terjadi dalam satu perintah.
        // Dengan begitu dua petugas tidak bisa meminjamkan eksemplar yang sama pada saat bersamaan.
        String sql = "UPDATE eksemplar SET status = ? WHERE id_eksemplar = ? AND status = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) { // koneksi milik pemanggil: JANGAN ditutup di sini
            ps.setString(1, keDb(statusBaru));
            ps.setInt(2, idEksemplar);
            ps.setString(3, keDb(statusSaatIni));

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Eksemplar dengan id " + idEksemplar + " tidak ditemukan atau tidak berstatus "
                        + keDb(statusSaatIni) + ".");
            }
        }
    }

    // Menjalankan SELECT yang hasilnya banyak baris. Nilai untuk tanda tanya (?) diberikan berurutan
    // lewat parameter; setObject memilih tipe yang cocok (angka atau teks) dari nilai yang dikirim.
    private List<Eksemplar> ambilDaftar(String sql, Object... parameter) throws SQLException {
        List<Eksemplar> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    private static Eksemplar petakan(ResultSet rs) throws SQLException {
        return new Eksemplar(rs.getInt("id_eksemplar"), rs.getInt("id_buku"), rs.getString("kode_eksemplar"),
                dariDb(rs.getString("status")), rs.getString("judul"));
    }

    private static String keDb(StatusEksemplar status) {
        return status.name().toLowerCase(Locale.ROOT);
    }

    private static StatusEksemplar dariDb(String nilai) {
        return StatusEksemplar.valueOf(nilai.toUpperCase(Locale.ROOT));
    }
}
