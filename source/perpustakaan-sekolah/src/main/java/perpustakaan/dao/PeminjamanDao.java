package perpustakaan.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import perpustakaan.model.Peminjaman;

public interface PeminjamanDao {

    // Menyimpan header dan detail pada koneksi milik pemanggil. Tidak commit dan tidak menutup koneksi.
    void simpan(Connection koneksi, Peminjaman peminjaman, List<Integer> idEksemplar) throws SQLException;

    // Null kalau tidak ada. Detail ikut dimuat beserta kode eksemplar dan judul buku.
    Peminjaman cariById(int idPeminjaman) throws SQLException;

    // Peminjaman yang belum punya baris pengembalian, urut tanggal pinjam.
    List<Peminjaman> cariBelumKembali() throws SQLException;

    int hitungEksemplarMasihDipinjam(int idAnggota) throws SQLException;

    // Versi di dalam transaksi peminjaman, supaya kuota memakai koneksi yang sama.
    int hitungEksemplarMasihDipinjam(Connection koneksi, int idAnggota) throws SQLException;

    boolean adaDendaBelumLunas(int idAnggota) throws SQLException;

    boolean adaDendaBelumLunas(Connection koneksi, int idAnggota) throws SQLException;

    // Mengunci baris anggota sampai transaksi pemanggil selesai.
    // Mengembalikan status huruf kecil, atau null kalau anggota tidak ada.
    String kunciStatusAnggota(Connection koneksi, int idAnggota) throws SQLException;
}
