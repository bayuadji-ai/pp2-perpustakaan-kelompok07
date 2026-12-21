package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;
import perpustakaan.model.Buku;

public interface BukuDao {

    // Menyimpan buku baru dan mengisi id hasil generate ke objek.
    void simpan(Buku buku) throws SQLException;

    // Mengubah data buku yang sudah ada.
    void ubah(Buku buku) throws SQLException;

    // Semua buku, urut judul.
    List<Buku> cariSemua() throws SQLException;

    // Buku yang judul atau pengarangnya mengandung kata tersebut, urut judul.
    List<Buku> cari(String kata) throws SQLException;
}