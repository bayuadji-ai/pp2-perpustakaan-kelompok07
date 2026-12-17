package perpustakaan.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import perpustakaan.dao.DendaDao;
import perpustakaan.dao.DendaDaoJdbc;
import perpustakaan.model.Denda;
import perpustakaan.model.StatusDenda;
import perpustakaan.util.KoneksiDatabase;

public class DendaService {

    public static final BigDecimal TARIF_DENDA_PER_HARI = BigDecimal.valueOf(1000);

    private final DendaDao dendaDao;

    public DendaService() {
        this(new DendaDaoJdbc());
    }

    public DendaService(DendaDao dendaDao) {
        this.dendaDao = dendaDao;
    }

    public int hitungHariTelat(LocalDate tglJatuhTempo, LocalDate tglKembali) {
        if (tglJatuhTempo == null || tglKembali == null) {
            return 0;
        }
        long selisihHari = ChronoUnit.DAYS.between(tglJatuhTempo, tglKembali);
        return selisihHari > 0 ? (int) selisihHari : 0;
    }

    public BigDecimal hitungJumlahDenda(int hariTelat) {
        if (hariTelat <= 0) {
            return BigDecimal.ZERO;
        }
        return TARIF_DENDA_PER_HARI.multiply(BigDecimal.valueOf(hariTelat));
    }

    public Denda buatDendaJikaTerlambat(int idPengembalian, LocalDate tglJatuhTempo, LocalDate tglKembali) {
        int hariTelat = hitungHariTelat(tglJatuhTempo, tglKembali);
        if (hariTelat <= 0) {
            return null;
        }
        Denda denda = new Denda();
        denda.setIdPengembalian(idPengembalian);
        denda.setHariTelat(hariTelat);
        denda.setJumlah(hitungJumlahDenda(hariTelat));
        denda.setStatus(StatusDenda.BELUM_LUNAS);
        return denda;
    }

    public int catatDenda(Connection koneksi, Denda denda) throws SQLException {
        if (denda == null) {
            return 0;
        }
        return dendaDao.tambah(koneksi, denda);
    }

    public boolean bayarDenda(int idDenda, LocalDate tglBayar, int jumlahBayar) throws SQLException {
        LocalDate tanggalEfektif = tglBayar != null ? tglBayar : LocalDate.now();
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            koneksi.setAutoCommit(false);
            try {
                boolean berhasil = dendaDao.bayarJikaBelumLunas(koneksi, idDenda, tanggalEfektif, jumlahBayar);
                koneksi.commit();
                return berhasil;
            } catch (SQLException e) {
                koneksi.rollback();
                throw e;
            } finally {
                koneksi.setAutoCommit(true);
            }
        }
    }

    public List<Denda> ambilDendaBelumLunas() throws SQLException {
        return dendaDao.ambilByStatus(StatusDenda.BELUM_LUNAS);
    }

    public List<Denda> ambilSemuaDenda() throws SQLException {
        return dendaDao.ambilSemua();
    }
}