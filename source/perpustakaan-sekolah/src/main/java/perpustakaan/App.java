package perpustakaan;

import perpustakaan.model.Anggota;
import perpustakaan.model.Guru;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;
import java.sql.Connection;
import java.sql.SQLException;
import perpustakaan.util.KoneksiDatabase;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.AnggotaDaoJdbc;

public class App {
    public static void main(String[] args) {
        
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            System.out.println("Koneksi berhasil ke database: " + koneksi.getCatalog());
        } catch (IllegalStateException e) {
            System.out.println("Konfigurasi bermasalah: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Gagal terhubung ke database: " + e.getMessage());
        }

        Anggota[] daftar = {
            new Siswa(0, "243040001", "Rina", "XI IPA 1", StatusAnggota.AKTIF, java.time.LocalDate.now()),
            new Guru(0, "198001012005011001", "Pak Budi", StatusAnggota.AKTIF, java.time.LocalDate.now())
        };
        for (Anggota a : daftar) {
            System.out.println(a.getNama() + " | batas pinjam: " + a.getBatasPinjam()
            + " | denda telat 3 hari: " + a.hitungDenda(3));
        }

        AnggotaDao dao = new AnggotaDaoJdbc();
        try {
            for (Anggota a : dao.cariSemua()) {
                System.out.println(a.getNoInduk() + " | " + a.getNama() + " | "
                + a.getStatus() + " | batas " + a.getBatasPinjam());
                }
        } catch (SQLException e) {
                System.out.println("Gagal membaca anggota: " + e.getMessage());
        }

    }
}