package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.StatusDenda;
import perpustakaan.util.KoneksiDatabase;

// Dibantu oleh AI (Grok di Cursor) untuk akses JDBC tabel peminjaman dan detail_peminjaman.
public class PeminjamanDaoJdbc implements PeminjamanDao {

    private static final int ERR_FK_TIDAK_ADA = 1452;

    private static final String HITUNG_MASIH_DIPINJAM =
            "SELECT COUNT(d.id_detail) "
            + "FROM detail_peminjaman d "
            + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
            + "LEFT JOIN pengembalian g ON g.id_peminjaman = p.id_peminjaman "
            + "WHERE p.id_anggota = ? AND g.id_pengembalian IS NULL";

    private static final String ADA_DENDA_BELUM_LUNAS =
            "SELECT COUNT(dn.id_denda) "
            + "FROM denda dn "
            + "JOIN pengembalian g ON g.id_pengembalian = dn.id_pengembalian "
            + "JOIN peminjaman p ON p.id_peminjaman = g.id_peminjaman "
            + "WHERE p.id_anggota = ? AND dn.status = ?";

    @Override
    public void simpan(Connection koneksi, Peminjaman peminjaman, List<Integer> idEksemplar) throws SQLException {
        String sqlHeader = "INSERT INTO peminjaman (id_anggota, id_pengguna, tgl_pinjam, tgl_jatuh_tempo) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, peminjaman.getIdAnggota());
            ps.setInt(2, peminjaman.getIdPengguna());
            ps.setDate(3, Date.valueOf(peminjaman.getTglPinjam()));
            ps.setDate(4, Date.valueOf(peminjaman.getTglJatuhTempo()));
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Peminjaman gagal disimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (!kunci.next()) {
                    throw new SQLException("Gagal mengambil id peminjaman.");
                }
                peminjaman.setId(kunci.getInt(1));
            }
        } catch (SQLException e) {
            throw terjemahkanFk(e, "Petugas atau anggota pada peminjaman tidak ditemukan.");
        }

        String sqlDetail = "INSERT INTO detail_peminjaman (id_peminjaman, id_eksemplar) VALUES (?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sqlDetail, Statement.RETURN_GENERATED_KEYS)) {
            for (int idEksemplarSatu : idEksemplar) {
                ps.setInt(1, peminjaman.getId());
                ps.setInt(2, idEksemplarSatu);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Detail peminjaman gagal disimpan.");
                }
                try (ResultSet kunci = ps.getGeneratedKeys()) {
                    if (!kunci.next()) {
                        throw new SQLException("Gagal mengambil id detail peminjaman.");
                    }
                    peminjaman.tambahDetail(new DetailPeminjaman(
                            kunci.getInt(1), peminjaman.getId(), idEksemplarSatu, null, null));
                }
            }
        } catch (SQLException e) {
            throw terjemahkanFk(e, "Eksemplar pada detail peminjaman tidak ditemukan.");
        }
    }

    @Override
    public Peminjaman cariById(int idPeminjaman) throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_anggota, a.nama AS nama_anggota, p.id_pengguna, "
                + "p.tgl_pinjam, p.tgl_jatuh_tempo "
                + "FROM peminjaman p JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "WHERE p.id_peminjaman = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Peminjaman peminjaman = petakanHeader(rs);
                muatDetail(koneksi, peminjaman);
                return peminjaman;
            }
        }
    }

    @Override
    public List<Peminjaman> cariBelumKembali() throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_anggota, a.nama AS nama_anggota, p.id_pengguna, "
                + "p.tgl_pinjam, p.tgl_jatuh_tempo "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "LEFT JOIN pengembalian g ON g.id_peminjaman = p.id_peminjaman "
                + "WHERE g.id_pengembalian IS NULL "
                + "ORDER BY p.tgl_pinjam, p.id_peminjaman";
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Peminjaman peminjaman = petakanHeader(rs);
                muatDetail(koneksi, peminjaman);
                hasil.add(peminjaman);
            }
        }
        return hasil;
    }

    @Override
    public int hitungEksemplarMasihDipinjam(int idAnggota) throws SQLException {
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            return hitungEksemplarMasihDipinjam(koneksi, idAnggota);
        }
    }

    @Override
    public int hitungEksemplarMasihDipinjam(Connection koneksi, int idAnggota) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(HITUNG_MASIH_DIPINJAM)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public boolean adaDendaBelumLunas(int idAnggota) throws SQLException {
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            return adaDendaBelumLunas(koneksi, idAnggota);
        }
    }

    @Override
    public boolean adaDendaBelumLunas(Connection koneksi, int idAnggota) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(ADA_DENDA_BELUM_LUNAS)) {
            ps.setInt(1, idAnggota);
            ps.setString(2, StatusDenda.BELUM_LUNAS.name().toLowerCase(Locale.ROOT));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public String kunciStatusAnggota(Connection koneksi, int idAnggota) throws SQLException {
        String sql = "SELECT status FROM anggota WHERE id_anggota = ? FOR UPDATE";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("status") : null;
            }
        }
    }

    private static void muatDetail(Connection koneksi, Peminjaman peminjaman) throws SQLException {
        String sql = "SELECT d.id_detail, d.id_peminjaman, d.id_eksemplar, e.kode_eksemplar, b.judul "
                + "FROM detail_peminjaman d "
                + "JOIN eksemplar e ON e.id_eksemplar = d.id_eksemplar "
                + "JOIN buku b ON b.id_buku = e.id_buku "
                + "WHERE d.id_peminjaman = ? "
                + "ORDER BY d.id_detail";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, peminjaman.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    peminjaman.tambahDetail(new DetailPeminjaman(
                            rs.getInt("id_detail"),
                            rs.getInt("id_peminjaman"),
                            rs.getInt("id_eksemplar"),
                            rs.getString("kode_eksemplar"),
                            rs.getString("judul")));
                }
            }
        }
    }

    private static Peminjaman petakanHeader(ResultSet rs) throws SQLException {
        Peminjaman peminjaman = new Peminjaman(
                rs.getInt("id_peminjaman"),
                rs.getInt("id_anggota"),
                rs.getInt("id_pengguna"),
                rs.getDate("tgl_pinjam").toLocalDate(),
                rs.getDate("tgl_jatuh_tempo").toLocalDate());
        peminjaman.setNamaAnggota(rs.getString("nama_anggota"));
        return peminjaman;
    }

    private static SQLException terjemahkanFk(SQLException e, String pesan) {
        if (e.getErrorCode() == ERR_FK_TIDAK_ADA) {
            return new SQLException(pesan, e.getSQLState(), e.getErrorCode(), e);
        }
        return e;
    }
}
