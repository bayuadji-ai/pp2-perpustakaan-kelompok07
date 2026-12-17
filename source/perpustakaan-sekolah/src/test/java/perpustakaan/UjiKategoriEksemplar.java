package perpustakaan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.dao.EksemplarDao;
import perpustakaan.dao.EksemplarDaoJdbc;
import perpustakaan.dao.KategoriDao;
import perpustakaan.dao.KategoriDaoJdbc;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.Kategori;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.util.KoneksiDatabase;

// Dijalankan setelah schema.sql dan datauji.sql diimpor. Semua data yang dibuat dihapus lagi di akhir.
public class UjiKategoriEksemplar {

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

    private static void hapusLangsung(String sql, Object nilai) throws SQLException {
        try (Connection k = KoneksiDatabase.getConnection(); PreparedStatement ps = k.prepareStatement(sql)) {
            ps.setObject(1, nilai);
            ps.executeUpdate();
        }
    }

    public static void main(String[] args) throws Exception {
        KategoriDao kategoriDao = new KategoriDaoJdbc();
        EksemplarDao eksemplarDao = new EksemplarDaoJdbc();
        String unik = String.valueOf(System.currentTimeMillis() % 100000);
        List<Integer> idKategoriUji = new ArrayList<>();
        List<String> kodeEksemplarUji = new ArrayList<>();

        try {
            System.out.println("=== KategoriDao ===");
            cek("cariSemua memuat 4 kategori data uji", kategoriDao.cariSemua().size() >= 4,
                    "jumlah=" + kategoriDao.cariSemua().size());
            Kategori baru = new Kategori(0, "Uji " + unik);
            kategoriDao.simpan(baru);
            idKategoriUji.add(baru.getId());
            cek("simpan mengisi id hasil generate", baru.getId() > 0, "id=" + baru.getId());
            Kategori dibaca = kategoriDao.cariById(baru.getId());
            cek("cariById mengembalikan data yang sama", dibaca != null && dibaca.getNama().equals("Uji " + unik), "");
            cek("cariById id tidak ada mengembalikan null", kategoriDao.cariById(999999) == null, "");
            try {
                kategoriDao.simpan(new Kategori(0, "Uji " + unik));
                cek("simpan nama kembar ditolak", false, "tidak ada exception");
            } catch (SQLException e) {
                cek("simpan nama kembar ditolak", e.getMessage().contains("sudah ada"), e.getMessage());
            }
            baru.setNama("Uji ubah " + unik);
            kategoriDao.ubah(baru);
            cek("ubah nama tersimpan", kategoriDao.cariById(baru.getId()).getNama().equals("Uji ubah " + unik), "");
            try {
                kategoriDao.ubah(new Kategori(999999, "Tidak ada"));
                cek("ubah id tidak ada ditolak", false, "tidak ada exception");
            } catch (SQLException e) {
                cek("ubah id tidak ada ditolak", e.getMessage().contains("tidak ditemukan"), e.getMessage());
            }
            try {
                kategoriDao.hapus(1); // 'Fiksi' dipakai buku data uji
                cek("hapus kategori yang dipakai buku ditolak", false, "tidak ada exception");
            } catch (SQLException e) {
                cek("hapus kategori yang dipakai buku ditolak", e.getMessage().contains("masih dipakai"), e.getMessage());
            }
            cek("kategori yang gagal dihapus masih ada", kategoriDao.cariById(1) != null, "");
            kategoriDao.hapus(baru.getId());
            idKategoriUji.remove(Integer.valueOf(baru.getId()));
            cek("hapus kategori tidak terpakai berhasil", kategoriDao.cariById(baru.getId()) == null, "");
            try {
                kategoriDao.hapus(baru.getId());
                cek("hapus kedua kali ditolak", false, "tidak ada exception");
            } catch (SQLException e) {
                cek("hapus kedua kali ditolak", e.getMessage().contains("tidak ditemukan"), e.getMessage());
            }
            try {
                new Kategori(0, "   ");
                cek("model: nama kosong ditolak", false, "");
            } catch (IllegalArgumentException e) {
                cek("model: nama kosong ditolak", true, e.getMessage());
            }

            System.out.println("\n=== EksemplarDao ===");
            List<Eksemplar> tersedia = eksemplarDao.cariTersedia();
            List<Integer> idTersedia = new ArrayList<>();
            for (Eksemplar e : tersedia) {
                idTersedia.add(e.getId());
            }
            cek("cariTersedia pada data uji = eksemplar 1, 3, 6, 7", idTersedia.equals(List.of(1, 3, 6, 7)), "ditemukan=" + idTersedia);
            List<Eksemplar> buku1 = eksemplarDao.cariByBuku(1);
            cek("cariByBuku(1) berisi 2 eksemplar urut kode",
                    buku1.size() == 2 && buku1.get(0).getKodeEksemplar().equals("BK001-01"), "jumlah=" + buku1.size());
            cek("cariTersediaByBuku(1) hanya BK001-01",
                    eksemplarDao.cariTersediaByBuku(1).size() == 1
                    && eksemplarDao.cariTersediaByBuku(1).get(0).getKodeEksemplar().equals("BK001-01"), "");
            Eksemplar bk = eksemplarDao.cariByKode("BK001-02");
            cek("cariByKode: status DIPINJAM dan judul ikut terbaca",
                    bk != null && bk.getStatus() == StatusEksemplar.DIPINJAM && "Belajar Java Dasar".equals(bk.getJudulBuku()),
                    bk == null ? "null" : bk.toString());
            cek("cariByKode tidak ada mengembalikan null", eksemplarDao.cariByKode("TIDAK-ADA") == null, "");

            Eksemplar baruEks = new Eksemplar(4, "UJI-" + unik);
            eksemplarDao.simpan(baruEks);
            kodeEksemplarUji.add(baruEks.getKodeEksemplar());
            cek("simpan eksemplar mengisi id, status awal TERSEDIA",
                    baruEks.getId() > 0 && eksemplarDao.cariById(baruEks.getId()).isTersedia(), "id=" + baruEks.getId());
            try {
                eksemplarDao.simpan(new Eksemplar(4, "UJI-" + unik));
                cek("simpan kode eksemplar kembar ditolak", false, "tidak ada exception");
            } catch (SQLException e) {
                cek("simpan kode eksemplar kembar ditolak", e.getMessage().contains("sudah dipakai"), e.getMessage());
            }
            try {
                eksemplarDao.simpan(new Eksemplar(999, "UJI-B-" + unik));
                cek("simpan dengan buku yang tidak ada ditolak", false, "tidak ada exception");
            } catch (SQLException e) {
                cek("simpan dengan buku yang tidak ada ditolak", e.getMessage().contains("tidak ditemukan"), e.getMessage());
            }

            eksemplarDao.ubahStatus(baruEks.getId(), StatusEksemplar.DIPINJAM);
            cek("ubahStatus langsung tersimpan", eksemplarDao.cariById(baruEks.getId()).getStatus() == StatusEksemplar.DIPINJAM, "");
            try {
                eksemplarDao.ubahStatus(999999, StatusEksemplar.TERSEDIA);
                cek("ubahStatus id tidak ada ditolak", false, "tidak ada exception");
            } catch (SQLException e) {
                cek("ubahStatus id tidak ada ditolak", e.getMessage().contains("tidak ditemukan"), e.getMessage());
            }

            System.out.println("\n=== EksemplarDao dalam transaksi ===");
            // 1) commit: DIPINJAM -> TERSEDIA di dalam transaksi lalu commit
            try (Connection k = KoneksiDatabase.getConnection()) {
                k.setAutoCommit(false);
                eksemplarDao.ubahStatusJikaSaatIni(k, baruEks.getId(), StatusEksemplar.DIPINJAM, StatusEksemplar.TERSEDIA);
                k.commit();
            }
            cek("ubahStatusJikaSaatIni + commit: status berubah", eksemplarDao.cariById(baruEks.getId()).isTersedia(), "");
            // 2) rollback: perubahan dibatalkan
            try (Connection k = KoneksiDatabase.getConnection()) {
                k.setAutoCommit(false);
                eksemplarDao.ubahStatusJikaSaatIni(k, baruEks.getId(), StatusEksemplar.TERSEDIA, StatusEksemplar.DIPINJAM);
                k.rollback();
            }
            cek("ubahStatusJikaSaatIni + rollback: status tidak berubah", eksemplarDao.cariById(baruEks.getId()).isTersedia(), "");
            // 3) status saat ini tidak cocok: ditolak (mencegah eksemplar yang sama dipinjam dua kali)
            try (Connection k = KoneksiDatabase.getConnection()) {
                k.setAutoCommit(false);
                try {
                    eksemplarDao.ubahStatusJikaSaatIni(k, 2, StatusEksemplar.TERSEDIA, StatusEksemplar.DIPINJAM); // id 2 sudah DIPINJAM
                    cek("eksemplar yang sudah dipinjam tidak bisa dipinjam lagi", false, "tidak ada exception");
                } catch (SQLException e) {
                    cek("eksemplar yang sudah dipinjam tidak bisa dipinjam lagi", e.getMessage().contains("tidak berstatus"), e.getMessage());
                } finally {
                    k.rollback();
                }
            }
            cek("data uji awal tidak berubah (eksemplar 2 tetap DIPINJAM)",
                    eksemplarDao.cariById(2).getStatus() == StatusEksemplar.DIPINJAM, "");
            try {
                new Eksemplar(0, 4, "", StatusEksemplar.TERSEDIA, null);
                cek("model: kode eksemplar kosong ditolak", false, "");
            } catch (IllegalArgumentException e) {
                cek("model: kode eksemplar kosong ditolak", true, e.getMessage());
            }
        } finally {
            // bersihkan semua data uji agar data uji awal tetap utuh
            for (String kode : kodeEksemplarUji) {
                hapusLangsung("DELETE FROM eksemplar WHERE kode_eksemplar = ?", kode);
            }
            for (int id : idKategoriUji) {
                hapusLangsung("DELETE FROM kategori WHERE id_kategori = ?", id);
            }
        }
        System.out.println("\nRingkasan: " + lulus + " lulus, " + gagal + " gagal.");
        if (gagal > 0) {
            System.exit(1);
        }
    }
}
