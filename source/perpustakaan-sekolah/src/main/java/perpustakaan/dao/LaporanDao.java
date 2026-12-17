package perpustakaan.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface LaporanDao {

    record BarisLaporanPeriode(
            int idPeminjaman,
            String namaAnggota,
            String tipeAnggota,
            LocalDate tglPinjam,
            LocalDate tglJatuhTempo,
            LocalDate tglKembali,
            String statusKembali,
            BigDecimal nominalDenda
    ) {
    }

    record BarisLaporanKeterlambatanKelas(
            String labelKelas,
            int jumlahTransaksiTelat,
            int totalHariTelat,
            BigDecimal totalDenda
    ) {
    }

    List<BarisLaporanPeriode> ambilPeminjamanPerPeriode(LocalDate tglMulai, LocalDate tglSelesai)
            throws SQLException;

    List<BarisLaporanKeterlambatanKelas> ambilKeterlambatanPerKelas(
            LocalDate tanggalAcuan,
            boolean sertakanBelumKembali
    ) throws SQLException;
}