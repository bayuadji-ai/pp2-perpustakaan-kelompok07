package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import perpustakaan.model.Anggota;
import perpustakaan.model.Guru;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;
import perpustakaan.util.KoneksiDatabase;

public class AnggotaDaoJdbc implements AnggotaDao {

    private static final String KOLOM =
            "id_anggota, no_induk, nama, tipe, kelas, status, tgl_daftar";

    @Override
    public void simpan(Anggota anggota) throws SQLException {
        String sql = "INSERT INTO anggota (no_induk, nama, tipe, kelas, status, tgl_daftar) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, anggota.getNoInduk());
            ps.setString(2, anggota.getNama());
            ps.setString(3, anggota instanceof Siswa ? "siswa" : "guru");
            if (anggota instanceof Siswa) {
                ps.setString(4, ((Siswa) anggota).getKelas());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, keDb(anggota.getStatus()));
            ps.setDate(6, Date.valueOf(anggota.getTglDaftar()));

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Anggota gagal disimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    anggota.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Anggota anggota) throws SQLException {
        String sql = "UPDATE anggota SET nama = ?, kelas = ?, status = ? WHERE id_anggota = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, anggota.getNama());
            if (anggota instanceof Siswa) {
                ps.setString(2, ((Siswa) anggota).getKelas());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setString(3, keDb(anggota.getStatus()));
            ps.setInt(4, anggota.getId());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Anggota dengan id " + anggota.getId() + " tidak ditemukan.");
            }
        }
    }

    @Override
    public void ubahStatus(int idAnggota, StatusAnggota statusBaru) throws SQLException {
        String sql = "UPDATE anggota SET status = ? WHERE id_anggota = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, keDb(statusBaru));
            ps.setInt(2, idAnggota);

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Anggota dengan id " + idAnggota + " tidak ditemukan.");
            }
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota ORDER BY nama";
        List<Anggota> hasil = new ArrayList<>();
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
    public Anggota cariById(int idAnggota) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota WHERE id_anggota = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    @Override
    public Anggota cariByNoInduk(String noInduk) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota WHERE no_induk = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, noInduk);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    // Satu baris tabel menjadi objek Siswa atau Guru sesuai kolom tipe.
    private static Anggota petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_anggota");
        String noInduk = rs.getString("no_induk");
        String nama = rs.getString("nama");
        StatusAnggota status = dariDb(rs.getString("status"));
        java.time.LocalDate tglDaftar = rs.getDate("tgl_daftar").toLocalDate();

        if ("siswa".equals(rs.getString("tipe"))) {
            return new Siswa(id, noInduk, nama, rs.getString("kelas"), status, tglDaftar);
        }
        return new Guru(id, noInduk, nama, status, tglDaftar);
    }

    private static String keDb(StatusAnggota status) {
        return status.name().toLowerCase(Locale.ROOT);
    }

    private static StatusAnggota dariDb(String nilai) {
        return StatusAnggota.valueOf(nilai.toUpperCase(Locale.ROOT));
    }
}