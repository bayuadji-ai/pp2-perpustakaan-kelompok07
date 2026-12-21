package perpustakaan.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.AnggotaDaoJdbc;
import perpustakaan.dao.EksemplarDao;
import perpustakaan.dao.EksemplarDaoJdbc;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.dao.PeminjamanDaoJdbc;
import perpustakaan.model.Anggota;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.StatusAnggota;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.util.KoneksiDatabase;

// Dibantu oleh AI (Grok di Cursor) untuk aturan pinjam: anggota aktif, kuota, denda, dan transaksi eksemplar.
public class PeminjamanService {

    public static class InfoKelayakan {
        public final Anggota anggota;
        public final int sedangDipinjam;
        public final boolean adaDendaBelumLunas;

        public InfoKelayakan(Anggota anggota, int sedangDipinjam, boolean adaDendaBelumLunas) {
            this.anggota = anggota;
            this.sedangDipinjam = sedangDipinjam;
            this.adaDendaBelumLunas = adaDendaBelumLunas;
        }

        public int getSisaKuota() {
            return Math.max(0, anggota.getBatasPinjam() - sedangDipinjam);
        }

        public boolean bolehMeminjam() {
            return anggota.isAktif() && !adaDendaBelumLunas && getSisaKuota() > 0;
        }
    }

    private final PeminjamanDao peminjamanDao;
    private final AnggotaDao anggotaDao;
    private final EksemplarDao eksemplarDao;

    public PeminjamanService() {
        this(new PeminjamanDaoJdbc(), new AnggotaDaoJdbc(), new EksemplarDaoJdbc());
    }

    public PeminjamanService(PeminjamanDao peminjamanDao, AnggotaDao anggotaDao, EksemplarDao eksemplarDao) {
        this.peminjamanDao = peminjamanDao;
        this.anggotaDao = anggotaDao;
        this.eksemplarDao = eksemplarDao;
    }

    public InfoKelayakan periksa(int idAnggota) throws SQLException {
        Anggota anggota = wajibAnggota(idAnggota);
        int sedangDipinjam = peminjamanDao.hitungEksemplarMasihDipinjam(idAnggota);
        boolean adaDenda = peminjamanDao.adaDendaBelumLunas(idAnggota);
        return new InfoKelayakan(anggota, sedangDipinjam, adaDenda);
    }

    public List<Eksemplar> eksemplarTersedia() throws SQLException {
        return eksemplarDao.cariTersedia();
    }

    public List<Peminjaman> peminjamanBelumKembali() throws SQLException {
        return peminjamanDao.cariBelumKembali();
    }

    public Peminjaman pinjam(int idAnggota, int idPetugas, LocalDate tglPinjam, List<Integer> idEksemplar)
            throws SQLException {
        if (idPetugas <= 0) {
            throw new IllegalArgumentException("Petugas wajib diisi.");
        }
        if (tglPinjam == null) {
            throw new IllegalArgumentException("Tanggal pinjam wajib diisi.");
        }
        List<Integer> daftar = salinIdEksemplar(idEksemplar);
        Anggota anggota = wajibAnggota(idAnggota);
        LocalDate jatuhTempo = tglPinjam.plusDays(anggota.getLamaPinjamHari());

        int idBaru;
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            koneksi.setAutoCommit(false);
            try {
                String statusDb = peminjamanDao.kunciStatusAnggota(koneksi, idAnggota);
                if (statusDb == null) {
                    throw new IllegalArgumentException("Anggota dengan id " + idAnggota + " tidak ditemukan.");
                }
                StatusAnggota status = StatusAnggota.valueOf(statusDb.toUpperCase(Locale.ROOT));
                if (status != StatusAnggota.AKTIF) {
                    throw new IllegalStateException("Anggota berstatus " + status + " tidak boleh meminjam.");
                }
                if (peminjamanDao.adaDendaBelumLunas(koneksi, idAnggota)) {
                    throw new IllegalStateException("Anggota masih punya denda belum lunas.");
                }
                int sedangDipinjam = peminjamanDao.hitungEksemplarMasihDipinjam(koneksi, idAnggota);
                if (sedangDipinjam + daftar.size() > anggota.getBatasPinjam()) {
                    int sisa = Math.max(0, anggota.getBatasPinjam() - sedangDipinjam);
                    throw new IllegalStateException("Kuota pinjam tidak cukup. Sisa kuota " + sisa
                            + " buku, yang diminta " + daftar.size() + ".");
                }
                // Status eksemplar diubah dulu. Kalau insert gagal, rollback mengembalikan status semula.
                for (int idEks : daftar) {
                    eksemplarDao.ubahStatusJikaSaatIni(
                            koneksi, idEks, StatusEksemplar.TERSEDIA, StatusEksemplar.DIPINJAM);
                }
                Peminjaman peminjaman = new Peminjaman(0, idAnggota, idPetugas, tglPinjam, jatuhTempo);
                peminjaman.setNamaAnggota(anggota.getNama());
                peminjamanDao.simpan(koneksi, peminjaman, daftar);
                koneksi.commit();
                idBaru = peminjaman.getId();
            } catch (RuntimeException | SQLException e) {
                koneksi.rollback();
                throw e;
            } finally {
                koneksi.setAutoCommit(true);
            }
        }
        Peminjaman tersimpan = peminjamanDao.cariById(idBaru);
        if (tersimpan == null) {
            throw new SQLException("Peminjaman #" + idBaru + " tersimpan tetapi tidak bisa dibaca kembali.");
        }
        return tersimpan;
    }

    private Anggota wajibAnggota(int idAnggota) throws SQLException {
        if (idAnggota <= 0) {
            throw new IllegalArgumentException("Anggota wajib dipilih.");
        }
        Anggota anggota = anggotaDao.cariById(idAnggota);
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota dengan id " + idAnggota + " tidak ditemukan.");
        }
        return anggota;
    }

    private static List<Integer> salinIdEksemplar(List<Integer> idEksemplar) {
        if (idEksemplar == null || idEksemplar.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal satu eksemplar.");
        }
        Set<Integer> unik = new LinkedHashSet<>();
        for (Integer id : idEksemplar) {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Id eksemplar tidak valid.");
            }
            if (!unik.add(id)) {
                throw new IllegalArgumentException("Eksemplar tidak boleh dipilih dua kali dalam satu peminjaman.");
            }
        }
        return new ArrayList<>(unik);
    }
}
