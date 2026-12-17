package perpustakaan.dao;

import perpustakaan.util.KoneksiDatabase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LaporanDaoJdbc implements LaporanDao {

    @Override
    public List<BarisLaporanPeriode> ambilPeminjamanPerPeriode(LocalDate tglMulai, LocalDate tglSelesai)
            throws SQLException {
        if (tglMulai == null || tglSelesai == null) {
            throw new IllegalArgumentException("Tanggal mulai dan tanggal selesai wajib diisi.");
        }
        if (tglSelesai.isBefore(tglMulai)) {
            throw new IllegalArgumentException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai.");
        }

        String sql = "SELECT p.id_peminjaman, a.nama, a.tipe, p.tgl_pinjam, p.tgl_jatuh_tempo, " +
                     "pg.tgl_kembali, d.jumlah AS nominal_denda " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON a.id_anggota = p.id_anggota " +
                     "LEFT JOIN pengembalian pg ON pg.id_peminjaman = p.id_peminjaman " +
                     "LEFT JOIN denda d ON d.id_pengembalian = pg.id_pengembalian " +
                     "WHERE p.tgl_pinjam BETWEEN ? AND ? " +
                     "ORDER BY p.tgl_pinjam ASC, p.id_peminjaman ASC";

        List<BarisLaporanPeriode> hasil = new ArrayList<>();
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tglMulai));
            ps.setDate(2, Date.valueOf(tglSelesai));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sqlKembali = rs.getDate("tgl_kembali");
                    LocalDate tglKembali = sqlKembali != null ? sqlKembali.toLocalDate() : null;
                    String statusKembali = tglKembali != null ? "Sudah Kembali" : "Masih Dipinjam";

                    BigDecimal denda = rs.getBigDecimal("nominal_denda");
                    if (denda == null) {
                        denda = BigDecimal.ZERO;
                    }

                    hasil.add(new BarisLaporanPeriode(
                            rs.getInt("id_peminjaman"),
                            rs.getString("nama"),
                            rs.getString("tipe"),
                            rs.getDate("tgl_pinjam").toLocalDate(),
                            rs.getDate("tgl_jatuh_tempo").toLocalDate(),
                            tglKembali,
                            statusKembali,
                            denda
                    ));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<BarisLaporanKeterlambatanKelas> ambilKeterlambatanPerKelas(
            LocalDate tanggalAcuan,
            boolean sertakanBelumKembali
    ) throws SQLException {
        LocalDate acuan = tanggalAcuan != null ? tanggalAcuan : LocalDate.now();

        String sql = "SELECT a.id_anggota, a.tipe, a.kelas, p.tgl_jatuh_tempo, pg.tgl_kembali, d.jumlah " +
                     "FROM peminjaman p " +
                     "JOIN anggota a ON a.id_anggota = p.id_anggota " +
                     "LEFT JOIN pengembalian pg ON pg.id_peminjaman = p.id_peminjaman " +
                     "LEFT JOIN denda d ON d.id_pengembalian = pg.id_pengembalian";

        Map<String, AkumulasiKelas> rekap = new LinkedHashMap<>();

        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LocalDate jatuhTempo = rs.getDate("tgl_jatuh_tempo").toLocalDate();
                Date sqlKembali = rs.getDate("tgl_kembali");
                LocalDate tglKembali = sqlKembali != null ? sqlKembali.toLocalDate() : null;

                long hariTelatLong = 0;
                boolean terhitungTelat = false;

                if (tglKembali != null) {
                    if (tglKembali.isAfter(jatuhTempo)) {
                        hariTelatLong = ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
                        terhitungTelat = true;
                    }
                } else if (sertakanBelumKembali && acuan.isAfter(jatuhTempo)) {
                    hariTelatLong = ChronoUnit.DAYS.between(jatuhTempo, acuan);
                    terhitungTelat = true;
                }

                if (!terhitungTelat) {
                    continue;
                }

                int hariTelat = (int) hariTelatLong;
                String tipe = rs.getString("tipe");
                String kelas = rs.getString("kelas");
                String labelKelas = formatLabelKelas(tipe, kelas);

                BigDecimal nominal = rs.getBigDecimal("jumlah");
                if (nominal == null) {
                    long tarifPerHari = "guru".equalsIgnoreCase(tipe) ? 1000L : 500L;
                    nominal = BigDecimal.valueOf(tarifPerHari * hariTelat);
                }

                AkumulasiKelas item = rekap.computeIfAbsent(labelKelas, AkumulasiKelas::new);
                item.jumlahTransaksi++;
                item.totalHariTelat += hariTelat;
                item.totalDenda = item.totalDenda.add(nominal);
            }
        }

        List<BarisLaporanKeterlambatanKelas> hasil = new ArrayList<>();
        for (AkumulasiKelas item : rekap.values()) {
            hasil.add(new BarisLaporanKeterlambatanKelas(
                    item.labelKelas,
                    item.jumlahTransaksi,
                    item.totalHariTelat,
                    item.totalDenda
            ));
        }
        return hasil;
    }

    private String formatLabelKelas(String tipe, String kelas) {
        if ("guru".equalsIgnoreCase(tipe)) {
            return (kelas == null || kelas.isBlank()) ? "Guru (Tanpa Kelas)" : kelas;
        }
        return (kelas == null || kelas.isBlank()) ? "Kelas Tidak Diketahui" : kelas;
    }

    private static final class AkumulasiKelas {
        final String labelKelas;
        int jumlahTransaksi;
        int totalHariTelat;
        BigDecimal totalDenda = BigDecimal.ZERO;

        AkumulasiKelas(String labelKelas) {
            this.labelKelas = labelKelas;
        }
    }
}