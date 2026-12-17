package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.model.Denda;
import perpustakaan.model.StatusDenda;
import perpustakaan.util.KoneksiDatabase;

public class DendaDaoJdbc implements DendaDao {

    @Override
    public int tambah(Connection koneksi, Denda denda) throws SQLException {
        String sql = "INSERT INTO denda (id_pengembalian, hari_telat, jumlah, status, tgl_bayar, id_pengguna) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, denda.getIdPengembalian());
            ps.setInt(2, denda.getHariTelat());
            ps.setBigDecimal(3, denda.getJumlah());
            ps.setString(4, denda.getStatus().name().toLowerCase());

            if (denda.getTglBayar() != null) {
                ps.setDate(5, Date.valueOf(denda.getTglBayar()));
            } else {
                ps.setNull(5, Types.DATE);
            }

            if (denda.getIdPengguna() != null) {
                ps.setInt(6, denda.getIdPengguna());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            int affected = ps.executeUpdate();
            if (affected != 1) {
                throw new SQLException("Gagal menambah denda, baris terpengaruh: " + affected);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    denda.setIdDenda(id);
                    return id;
                }
                throw new SQLException("Gagal mengambil id_denda.");
            }
        }
    }

    @Override
    public boolean bayarJikaBelumLunas(Connection koneksi, int idDenda, LocalDate tglBayar, int idPetugas)
            throws SQLException {
        String sql = "UPDATE denda SET status = 'lunas', tgl_bayar = ?, id_pengguna = ? "
                   + "WHERE id_denda = ? AND status = 'belum_lunas'";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tglBayar));
            ps.setInt(2, idPetugas);
            ps.setInt(3, idDenda);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public Denda cariById(int idDenda) throws SQLException {
        String sql = "SELECT id_denda, id_pengembalian, hari_telat, jumlah, status, tgl_bayar, id_pengguna "
                   + "FROM denda WHERE id_denda = ?";
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idDenda);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapRow(rs);
            }
        }
    }

    @Override
    public Denda cariByIdPengembalian(int idPengembalian) throws SQLException {
        String sql = "SELECT id_denda, id_pengembalian, hari_telat, jumlah, status, tgl_bayar, id_pengguna "
                   + "FROM denda WHERE id_pengembalian = ?";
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
    public List<Denda> ambilByStatus(StatusDenda status) throws SQLException {
        String sql = "SELECT id_denda, id_pengembalian, hari_telat, jumlah, status, tgl_bayar, id_pengguna "
                   + "FROM denda WHERE status = ? ORDER BY id_denda ASC";
        List<Denda> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, status.name().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<Denda> ambilSemua() throws SQLException {
        String sql = "SELECT id_denda, id_pengembalian, hari_telat, jumlah, status, tgl_bayar, id_pengguna "
                   + "FROM denda ORDER BY id_denda ASC";
        List<Denda> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
        }
        return hasil;
    }

    private Denda mapRow(ResultSet rs) throws SQLException {
        Denda d = new Denda();
        d.setIdDenda(rs.getInt("id_denda"));
        d.setIdPengembalian(rs.getInt("id_pengembalian"));
        d.setHariTelat(rs.getInt("hari_telat"));
        d.setJumlah(rs.getBigDecimal("jumlah"));

        String statusDb = rs.getString("status");
        if (statusDb != null) {
            d.setStatus(StatusDenda.valueOf(statusDb.trim().toUpperCase()));
        }

        Date tglBayar = rs.getDate("tgl_bayar");
        if (tglBayar != null) {
            d.setTglBayar(tglBayar.toLocalDate());
        }

        int idPengguna = rs.getInt("id_pengguna");
        if (!rs.wasNull()) {
            d.setIdPengguna(idPengguna);
        }
        return d;
    }
}