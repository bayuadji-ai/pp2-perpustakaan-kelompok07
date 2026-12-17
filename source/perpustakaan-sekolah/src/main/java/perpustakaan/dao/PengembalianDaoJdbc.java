package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.model.Pengembalian;
import perpustakaan.util.KoneksiDatabase;

public class PengembalianDaoJdbc implements PengembalianDao {

    @Override
    public int tambah(Connection koneksi, Pengembalian pengembalian) throws SQLException {
        String sql = "INSERT INTO pengembalian (id_peminjaman, id_pengguna, tgl_kembali) VALUES (?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pengembalian.getIdPeminjaman());
            ps.setInt(2, pengembalian.getIdPengguna());
            ps.setDate(3, Date.valueOf(pengembalian.getTglKembali()));

            int affected = ps.executeUpdate();
            if (affected != 1) {
                throw new SQLException("Gagal menambah pengembalian, baris terpengaruh: " + affected);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    pengembalian.setIdPengembalian(id);
                    return id;
                }
                throw new SQLException("Gagal mengambil id_pengembalian.");
            }
        }
    }

    @Override
    public Pengembalian cariById(int idPengembalian) throws SQLException {
        String sql = "SELECT id_pengembalian, id_peminjaman, id_pengguna, tgl_kembali "
                   + "FROM pengembalian WHERE id_pengembalian = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idPengembalian);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapRow(rs);
            }
        }
    }

    @Override
    public Pengembalian cariByIdPeminjaman(int idPeminjaman) throws SQLException {
        String sql = "SELECT id_pengembalian, id_peminjaman, id_pengguna, tgl_kembali "
                   + "FROM pengembalian WHERE id_peminjaman = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapRow(rs);
            }
        }
    }

    @Override
    public List<Pengembalian> ambilSemua() throws SQLException {
        String sql = "SELECT id_pengembalian, id_peminjaman, id_pengguna, tgl_kembali "
                   + "FROM pengembalian ORDER BY id_pengembalian ASC";
        List<Pengembalian> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    @Override
    public List<InfoPeminjamanAktif> ambilPeminjamanBelumKembali() throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_anggota, a.nama AS nama_anggota, p.tgl_pinjam, p.tgl_jatuh_tempo "
                   + "FROM peminjaman p "
                   + "JOIN anggota a ON p.id_anggota = a.id_anggota "
                   + "LEFT JOIN pengembalian pg ON p.id_peminjaman = pg.id_peminjaman "
                   + "WHERE pg.id_pengembalian IS NULL "
                   + "ORDER BY p.id_peminjaman ASC";
        List<InfoPeminjamanAktif> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idPeminjaman = rs.getInt("id_peminjaman");
                hasil.add(buildInfo(koneksi, rs, idPeminjaman));
            }
        }
        return hasil;
    }

    @Override
    public InfoPeminjamanAktif cariPeminjamanAktifById(Connection koneksi, int idPeminjaman) throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.id_anggota, a.nama AS nama_anggota, p.tgl_pinjam, p.tgl_jatuh_tempo "
                   + "FROM peminjaman p "
                   + "JOIN anggota a ON p.id_anggota = a.id_anggota "
                   + "LEFT JOIN pengembalian pg ON p.id_peminjaman = pg.id_peminjaman "
                   + "WHERE p.id_peminjaman = ? AND pg.id_pengembalian IS NULL";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return buildInfo(koneksi, rs, idPeminjaman);
            }
        }
    }

    private InfoPeminjamanAktif buildInfo(Connection koneksi, ResultSet rs, int idPeminjaman) throws SQLException {
        int idAnggota = rs.getInt("id_anggota");
        String namaAnggota = rs.getString("nama_anggota");
        Date dPinjam = rs.getDate("tgl_pinjam");
        Date dJatuhTempo = rs.getDate("tgl_jatuh_tempo");
        LocalDate tglPinjam = dPinjam != null ? dPinjam.toLocalDate() : null;
        LocalDate tglJatuhTempo = dJatuhTempo != null ? dJatuhTempo.toLocalDate() : null;
        List<Integer> idEksemplarList = ambilIdEksemplarByPeminjaman(koneksi, idPeminjaman);

        return new InfoPeminjamanAktif(
                idPeminjaman,
                idAnggota,
                namaAnggota,
                tglPinjam,
                tglJatuhTempo,
                idEksemplarList
        );
    }

    private List<Integer> ambilIdEksemplarByPeminjaman(Connection koneksi, int idPeminjaman) throws SQLException {
        String sql = "SELECT id_eksemplar FROM detail_peminjaman WHERE id_peminjaman = ? ORDER BY id_eksemplar ASC";
        List<Integer> list = new ArrayList<>();
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            ps.setQueryTimeout(5);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt("id_eksemplar"));
                }
            }
        }
        return list;
    }

    private Pengembalian mapRow(ResultSet rs) throws SQLException {
        Pengembalian p = new Pengembalian();
        p.setIdPengembalian(rs.getInt("id_pengembalian"));
        p.setIdPeminjaman(rs.getInt("id_peminjaman"));
        p.setIdPengguna(rs.getInt("id_pengguna"));
        Date tgl = rs.getDate("tgl_kembali");
        if (tgl != null) {
            p.setTglKembali(tgl.toLocalDate());
        }
        return p;
    }
}