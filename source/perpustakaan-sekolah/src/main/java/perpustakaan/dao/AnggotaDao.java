package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;
import perpustakaan.model.Anggota;
import perpustakaan.model.StatusAnggota;

public interface AnggotaDao {

    // Menyimpan anggota baru dan mengisi id hasil generate ke objek.
    void simpan(Anggota anggota) throws SQLException;

    // Mengubah data anggota yang sudah ada (nama, kelas, status).
    void ubah(Anggota anggota) throws SQLException;

    // Mengubah status saja: dipakai saat diblokir karena denda atau diaktifkan lagi.
    void ubahStatus(int idAnggota, StatusAnggota statusBaru) throws SQLException;

    // Mengembalikan semua anggota, urut nama.
    List<Anggota> cariSemua() throws SQLException;

    // Mencari berdasarkan id; null kalau tidak ada. Dipakai service untuk memanggil hitungDenda.
    Anggota cariById(int idAnggota) throws SQLException;

    // Mencari berdasarkan nomor induk (NIS/NIP); null kalau tidak ada.
    Anggota cariByNoInduk(String noInduk) throws SQLException;
}