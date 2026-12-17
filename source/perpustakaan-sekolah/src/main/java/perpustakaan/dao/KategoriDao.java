package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;
import perpustakaan.model.Kategori;

public interface KategoriDao {

    // Menyimpan kategori baru dan mengisi id hasil generate ke objek. Nama kembar ditolak.
    void simpan(Kategori kategori) throws SQLException;

    // Mengubah nama kategori yang sudah ada.
    void ubah(Kategori kategori) throws SQLException;

    // Menghapus kategori. Ditolak kalau masih dipakai buku.
    void hapus(int idKategori) throws SQLException;

    // Mengembalikan semua kategori, urut nama.
    List<Kategori> cariSemua() throws SQLException;

    // Mencari berdasarkan id; null kalau tidak ada.
    Kategori cariById(int idKategori) throws SQLException;
}
