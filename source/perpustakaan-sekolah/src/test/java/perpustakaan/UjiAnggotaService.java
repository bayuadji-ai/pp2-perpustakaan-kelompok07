package perpustakaan;

import java.time.LocalDate;
import java.util.List;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.model.Anggota;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;
import perpustakaan.service.AnggotaService;

public class UjiAnggotaService {

    public static void main(String[] args) throws Exception {
        Siswa ada = new Siswa(1, "111", "Ada", "X IPA 1", StatusAnggota.AKTIF, LocalDate.now());
        int[] tersimpan = {0};
        AnggotaDao tiruan = new AnggotaDao() {
            public void simpan(Anggota a) { tersimpan[0]++; }
            public void ubah(Anggota a) { }
            public void ubahStatus(int id, StatusAnggota s) { }
            public List<Anggota> cariSemua() { return List.of(ada); }
            public Anggota cariById(int id) { return null; }
            public Anggota cariByNoInduk(String no) { return "111".equals(no) ? ada : null; }
        };
        AnggotaService service = new AnggotaService(tiruan);

        service.daftarkan(new Siswa(0, "222", "Baru", "X IPA 2", StatusAnggota.AKTIF, LocalDate.now()));
        assert tersimpan[0] == 1 : "nomor induk baru harus tersimpan";

        try {
            service.daftarkan(new Siswa(0, "111", "Kembar", "X IPA 2", StatusAnggota.AKTIF, LocalDate.now()));
            assert false : "nomor induk ganda harus ditolak";
        } catch (IllegalArgumentException e) {
            assert tersimpan[0] == 1 : "yang ditolak tidak boleh tersimpan";
        }
        System.out.println("UjiAnggotaService: semua lolos");
    }
}