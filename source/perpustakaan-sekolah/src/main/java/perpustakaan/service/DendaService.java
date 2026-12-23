package perpustakaan.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.AnggotaDaoJdbc;
import perpustakaan.dao.DendaDao;
import perpustakaan.dao.DendaDaoJdbc;
import perpustakaan.model.Anggota;
import perpustakaan.model.Denda;
import perpustakaan.model.StatusDenda;
import perpustakaan.util.KoneksiDatabase;

public class DendaService {

    private final DendaDao dendaDao;
    private final AnggotaDao anggotaDao;

    public DendaService() {
        this(new DendaDaoJdbc(), new AnggotaDaoJdbc());
    }

    public DendaService(DendaDao dendaDao) {
        this(dendaDao, new AnggotaDaoJdbc());
    }

    public DendaService(DendaDao dendaDao, AnggotaDao anggotaDao) {
        this.dendaDao = dendaDao;
        this.anggotaDao = anggotaDao;
    }

    public int hitungHariTelat(LocalDate tglJatuhTempo, LocalDate tglKembali) {
        if (tglJatuhTempo == null || tglKembali == null) {
            return 0;
        }
        long selisihHari = ChronoUnit.DAYS.between(tglJatuhTempo, tglKembali);
        return selisihHari > 0 ? (int) selisihHari : 0;
    }

    public BigDecimal hitungJumlahDenda(int idAnggota, int hariTelat) throws SQLException {
        if (hariTelat <= 0) {
            return BigDecimal.ZERO;
        }
        Anggota anggota = anggotaDao.cariById(idAnggota);
        if (anggota == null) {
            throw new IllegalStateException("Anggota #" + idAnggota + " tidak ditemukan.");
        }
        return anggota.hitungDenda(hariTelat);
    }

    public Denda buatDendaJikaTerlambat(int idAnggota, int idPengembalian,
                                         LocalDate tglJatuhTempo, LocalDate tglKembali) throws SQLException {
        int hariTelat = hitungHariTelat(tglJatuhTempo, tglKembali);
        if (hariTelat <= 0) {
            return null;
        }
        Denda denda = new Denda();
        denda.setIdPengembalian(idPengembalian);
        denda.setHariTelat(hariTelat);
        denda.setJumlah(hitungJumlahDenda(idAnggota, hariTelat));
        denda.setStatus(StatusDenda.BELUM_LUNAS);
        return denda;
    }

    public int catatDenda(Connection koneksi, Denda denda) throws SQLException {
        if (denda == null) {
            return 0;
        }
        return dendaDao.tambah(koneksi, denda);
    }

    public boolean bayarDenda(int idDenda, LocalDate tglBayar, int idPetugas) throws SQLException {
        if (idPetugas <= 0) {
            throw new IllegalArgumentException("ID petugas tidak valid.");
        }
        LocalDate tanggalEfektif = tglBayar != null ? tglBayar : LocalDate.now();
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            koneksi.setAutoCommit(false);
            try {
                boolean berhasil = dendaDao.bayarJikaBelumLunas(koneksi, idDenda, tanggalEfektif, idPetugas);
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