package perpustakaan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.AnggotaDaoJdbc;
import perpustakaan.dao.EksemplarDao;
import perpustakaan.dao.EksemplarDaoJdbc;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.dao.PeminjamanDaoJdbc;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.StatusAnggota;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.service.PeminjamanService;
import perpustakaan.util.KoneksiDatabase;

// Dijalankan setelah schema.sql dan data_uji.sql diimpor. Data yang dibuat dihapus lagi di akhir.
public class UjiPeminjaman {

    private static int lulus = 0;
    private static int gagal = 0;

    private static void cek(String nama, boolean ok, String keterangan) {
        if (ok) {
            lulus++;
        } else {
            gagal++;
        }
        System.out.println((ok ? "[LULUS] " : "[GAGAL] ") + nama + (keterangan.isEmpty() ? "" : "  -> " + keterangan));
    }

    private static int jumlahPeminjaman() throws Exception {
        try (Connection koneksi = KoneksiDatabase.getConnection();
             PreparedStatement ps = koneksi.prepareStatement("SELECT COUNT(*) FROM peminjaman");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void bersihkan() throws Exception {
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "DELETE FROM detail_peminjaman WHERE id_peminjaman > 3")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "DELETE FROM peminjaman WHERE id_peminjaman > 3")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "UPDATE eksemplar SET status = 'tersedia' WHERE id_eksemplar IN (1, 3, 6, 7)")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = koneksi.prepareStatement(
                    "UPDATE anggota SET status = 'diblokir' WHERE id_anggota = 1")) {
                ps.executeUpdate();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        PeminjamanService service = new PeminjamanService();
        PeminjamanDao peminjamanDao = new PeminjamanDaoJdbc();
        AnggotaDao anggotaDao = new AnggotaDaoJdbc();
        EksemplarDao eksemplarDao = new EksemplarDaoJdbc();
        LocalDate tgl = LocalDate.of(2026, 12, 21);

        try {
            cek("model menolak tanggal jatuh tempo sebelum tanggal pinjam", ditolakModel(), "");

            PeminjamanService.InfoKelayakan sari = service.periksa(4);
            cek("Sari aktif, batas siswa 2, belum meminjam, sisa 2",
                    sari.bolehMeminjam() && sari.anggota.getBatasPinjam() == 2 && sari.getSisaKuota() == 2, "");
            PeminjamanService.InfoKelayakan dimas = service.periksa(2);
            cek("Dimas sedang meminjam 1 buku, sisa kuota 1",
                    dimas.sedangDipinjam == 1 && dimas.getSisaKuota() == 1 && dimas.anggota.getBatasPinjam() == 2, "");
            PeminjamanService.InfoKelayakan budi = service.periksa(3);
            cek("Budi guru batas 3, sedang meminjam 2, sisa 1",
                    budi.anggota.getBatasPinjam() == 3 && budi.sedangDipinjam == 2 && budi.getSisaKuota() == 1, "");
            PeminjamanService.InfoKelayakan rina = service.periksa(1);
            cek("Rina tidak aktif dan masih punya denda belum lunas",
                    !rina.anggota.isAktif() && rina.adaDendaBelumLunas && !rina.bolehMeminjam(), "");

            List<Peminjaman> aktif = service.peminjamanBelumKembali();
            cek("yang belum kembali hanya peminjaman 2 dan 3",
                    aktif.size() == 2 && aktif.get(0).getId() == 2 && aktif.get(1).getId() == 3
                            && aktif.get(0).getDetail().size() == 2, "jumlah=" + aktif.size());

            tolak("Rina diblokir", () -> service.pinjam(1, 2, tgl, List.of(7)), "DIBLOKIR");
            tolak("Tono nonaktif", () -> service.pinjam(5, 2, tgl, List.of(7)), "NONAKTIF");
            tolak("Dimas meminta 2 buku padahal sisa 1",
                    () -> service.pinjam(2, 2, tgl, List.of(1, 6)), "Kuota");
            tolak("Budi meminta 2 buku padahal sisa 1",
                    () -> service.pinjam(3, 2, tgl, List.of(3, 6)), "Kuota");
            tolak("eksemplar yang sedang dipinjam ditolak",
                    () -> service.pinjam(4, 2, tgl, List.of(2)), "tidak berstatus");
            tolak("eksemplar kembar dalam satu pinjam ditolak",
                    () -> service.pinjam(4, 2, tgl, List.of(1, 1)), "dua kali");
            tolak("tanpa eksemplar ditolak", () -> service.pinjam(4, 2, tgl, List.of()), "minimal satu");
            tolak("anggota tidak ada ditolak", () -> service.pinjam(999999, 2, tgl, List.of(1)), "tidak ditemukan");

            int jumlahAwal = jumlahPeminjaman();
            tolak("salah satu eksemplar tidak ada, transaksi dibatalkan",
                    () -> service.pinjam(4, 2, tgl, List.of(1, 999999)), "tidak ditemukan");
            cek("rollback: jumlah peminjaman tidak bertambah", jumlahPeminjaman() == jumlahAwal, "");
            cek("rollback: eksemplar 1 tetap tersedia",
                    eksemplarDao.cariById(1).getStatus() == StatusEksemplar.TERSEDIA, "");

            tolak("petugas tidak ada, transaksi dibatalkan",
                    () -> service.pinjam(4, 999999, tgl, List.of(6)), "tidak ditemukan");
            cek("rollback petugas: eksemplar 6 tetap tersedia",
                    eksemplarDao.cariById(6).getStatus() == StatusEksemplar.TERSEDIA, "");

            anggotaDao.ubahStatus(1, StatusAnggota.AKTIF);
            try {
                tolak("anggota aktif yang masih punya denda ditolak",
                        () -> service.pinjam(1, 2, tgl, List.of(7)), "denda belum lunas");
            } finally {
                anggotaDao.ubahStatus(1, StatusAnggota.DIBLOKIR);
            }
            cek("status Rina dikembalikan menjadi diblokir",
                    anggotaDao.cariById(1).getStatus() == StatusAnggota.DIBLOKIR, "");
            cek("eksemplar 7 tidak berubah saat denda menolak pinjam",
                    eksemplarDao.cariById(7).getStatus() == StatusEksemplar.TERSEDIA, "");

            Peminjaman hasil = service.pinjam(4, 2, tgl, List.of(1, 6));
            cek("pinjam Sari dua buku mengisi id dan jatuh tempo dari lama pinjam anggota",
                    hasil.getId() > 3
                            && hasil.getTglJatuhTempo().equals(tgl.plusDays(sari.anggota.getLamaPinjamHari()))
                            && hasil.getDetail().size() == 2
                            && "BK001-01".equals(hasil.getDetail().get(0).getKodeEksemplar()),
                    "id=" + hasil.getId() + " tempo=" + hasil.getTglJatuhTempo());
            cek("kedua eksemplar Sari menjadi dipinjam",
                    eksemplarDao.cariById(1).getStatus() == StatusEksemplar.DIPINJAM
                            && eksemplarDao.cariById(6).getStatus() == StatusEksemplar.DIPINJAM, "");
            cek("kuota Sari habis setelah dua buku", service.periksa(4).getSisaKuota() == 0, "");
            tolak("Sari tidak bisa menambah pinjaman saat kuota habis",
                    () -> service.pinjam(4, 2, tgl, List.of(3)), "Kuota");

            Peminjaman pinjamBudi = service.pinjam(3, 2, tgl, List.of(7));
            cek("Budi masih bisa meminjam satu buku sesuai sisa kuota",
                    pinjamBudi.getDetail().size() == 1 && pinjamBudi.getTglJatuhTempo().equals(tgl.plusDays(7)),
                    "tempo=" + pinjamBudi.getTglJatuhTempo());
            cek("peminjaman tersimpan bisa dibaca lagi",
                    peminjamanDao.cariById(hasil.getId()) != null
                            && peminjamanDao.cariById(999999) == null, "");
        } finally {
            bersihkan();
        }

        cek("data uji eksemplar kembali seperti semula",
                eksemplarDao.cariById(1).isTersedia()
                        && eksemplarDao.cariById(2).getStatus() == StatusEksemplar.DIPINJAM
                        && eksemplarDao.cariById(4).getStatus() == StatusEksemplar.DIPINJAM
                        && eksemplarDao.cariById(7).isTersedia(), "");
        cek("tidak ada peminjaman sisa di luar data uji", jumlahPeminjaman() == 3, "jumlah=" + jumlahPeminjaman());

        System.out.println("\nRingkasan: " + lulus + " lulus, " + gagal + " gagal.");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static boolean ditolakModel() {
        try {
            new Peminjaman(0, 1, 1, LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 20));
            return false;
        } catch (IllegalArgumentException e) {
            return e.getMessage().contains("jatuh tempo");
        }
    }

    private interface Aksi {
        void jalankan() throws Exception;
    }

    private static void tolak(String nama, Aksi aksi, String cuplikanPesan) {
        try {
            aksi.jalankan();
            cek(nama, false, "tidak ada exception");
        } catch (IllegalArgumentException | IllegalStateException | java.sql.SQLException e) {
            cek(nama, e.getMessage() != null && e.getMessage().contains(cuplikanPesan), e.getMessage());
        } catch (Exception e) {
            cek(nama, false, e.toString());
        }
    }
}
