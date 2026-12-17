package perpustakaan.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.StatusEksemplar;

public interface EksemplarDao {

    // Menyimpan eksemplar baru (status awal sesuai objek) dan mengisi id hasil generate.
    void simpan(Eksemplar eksemplar) throws SQLException;

    // Mencari berdasarkan id; null kalau tidak ada.
    Eksemplar cariById(int idEksemplar) throws SQLException;

    // Mencari berdasarkan kode eksemplar (mis. BK001-01); null kalau tidak ada.
    Eksemplar cariByKode(String kodeEksemplar) throws SQLException;

    // Semua eksemplar milik satu buku, urut kode.
    List<Eksemplar> cariByBuku(int idBuku) throws SQLException;

    // Semua eksemplar yang berstatus tersedia (untuk pilihan di form peminjaman), urut judul lalu kode.
    List<Eksemplar> cariTersedia() throws SQLException;

    // Eksemplar tersedia milik satu buku.
    List<Eksemplar> cariTersediaByBuku(int idBuku) throws SQLException;

    // Mengubah status secara langsung (koneksi sendiri, langsung commit). Untuk pemakaian di luar transaksi.
    void ubahStatus(int idEksemplar, StatusEksemplar statusBaru) throws SQLException;

    // Untuk dipakai DI DALAM transaksi milik pemanggil (peminjaman dan pengembalian).
    // Status hanya diubah kalau saat ini memang statusSaatIni; kalau tidak, dilempar SQLException
    // sehingga pemanggil bisa rollback. Tidak melakukan commit dan tidak menutup koneksi.
    void ubahStatusJikaSaatIni(Connection koneksi, int idEksemplar,
                               StatusEksemplar statusSaatIni, StatusEksemplar statusBaru) throws SQLException;
}
