package perpustakaan;

import perpustakaan.model.Pengguna;
import perpustakaan.model.Role;
import perpustakaan.service.AuthService;

// Dibantu oleh Claude (Anthropic) untuk uji login tanpa database. Jalankan dengan: java -ea
public class UjiAuthService {

    public static void main(String[] args) throws Exception {
        String hash = AuthService.hash("rahasia");
        assert hash.length() == 64 : "SHA-256 hex harus 64 karakter";
        assert AuthService.hash("admin123")
                .equals("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9");

        AuthService auth = new AuthService(
                nama -> "budi".equals(nama) ? new Pengguna(7, "budi", hash, "Budi", Role.PETUGAS) : null);

        assert auth.login("budi", "rahasia").getId() == 7 : "login benar harus lolos";
        assert auth.login("budi", "salah") == null : "password salah harus ditolak";
        assert auth.login("tidakada", "rahasia") == null : "username asing harus ditolak";
        assert auth.login("", "rahasia") == null : "username kosong harus ditolak";
        assert auth.login("budi", "") == null : "password kosong harus ditolak";
        System.out.println("UjiAuthService: semua lolos");
    }
}