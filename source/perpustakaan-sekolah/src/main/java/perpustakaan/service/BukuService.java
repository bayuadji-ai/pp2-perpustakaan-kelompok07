package perpustakaan.service;

import java.sql.SQLException;
import java.util.List;
import perpustakaan.dao.BukuDao;
import perpustakaan.dao.BukuDaoJdbc;
import perpustakaan.dao.EksemplarDao;
import perpustakaan.dao.EksemplarDaoJdbc;
import perpustakaan.dao.KategoriDao;
import perpustakaan.dao.KategoriDaoJdbc;
import perpustakaan.model.Buku;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.Kategori;

public class BukuService {

    private final BukuDao bukuDao;
    private final KategoriDao kategoriDao;
    private final EksemplarDao eksemplarDao;

    public BukuService() {
        this(new BukuDaoJdbc(), new KategoriDaoJdbc(), new EksemplarDaoJdbc());
    }

    public BukuService(BukuDao bukuDao, KategoriDao kategoriDao, EksemplarDao eksemplarDao) {
        this.bukuDao = bukuDao;
        this.kategoriDao = kategoriDao;
        this.eksemplarDao = eksemplarDao;
    }

    // Kata kosong berarti semua buku.
    public List<Buku> cari(String kata) throws SQLException {
        return kata == null || kata.isBlank() ? bukuDao.cariSemua() : bukuDao.cari(kata);
    }

    public List<Kategori> daftarKategori() throws SQLException {
        return kategoriDao.cariSemua();
    }

    public void simpan(Buku baru) throws SQLException {
        bukuDao.simpan(baru);
    }

    public void ubah(Buku diubah) throws SQLException {
        bukuDao.ubah(diubah);
    }

    // Mengembalikan {total eksemplar, eksemplar tersedia} untuk satu buku.
    public int[] hitungEksemplar(int idBuku) throws SQLException {
        List<Eksemplar> semua = eksemplarDao.cariByBuku(idBuku);
        int tersedia = (int) semua.stream().filter(Eksemplar::isTersedia).count();
        return new int[] {semua.size(), tersedia};
    }

    public void tambahEksemplar(int idBuku, String kode) throws SQLException {
        Eksemplar baru = new Eksemplar(idBuku, kode);
        if (eksemplarDao.cariByKode(baru.getKodeEksemplar()) != null) {
            throw new IllegalArgumentException("Kode eksemplar " + baru.getKodeEksemplar() + " sudah dipakai.");
        }
        eksemplarDao.simpan(baru);
    }
}