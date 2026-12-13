package perpustakaan;

import java.sql.Connection;
import java.sql.SQLException;
import perpustakaan.util.KoneksiDatabase;

// Dibantu oleh Claude (Anthropic) untuk uji koneksi awal
public class App {
    public static void main(String[] args) {
        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            System.out.println("Koneksi berhasil ke database: " + koneksi.getCatalog());
        } catch (IllegalStateException e) {
            System.out.println("Konfigurasi bermasalah: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Gagal terhubung ke database: " + e.getMessage());
        }
    }
}