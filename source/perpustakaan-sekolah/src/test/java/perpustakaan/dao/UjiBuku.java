package perpustakaan.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import perpustakaan.model.Buku;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.service.BukuService;

// Dibantu oleh Claude (Anthropic) untuk uji model Buku, pola LIKE, dan kode eksemplar ganda tanpa database.
// Jalankan dengan: java -ea
public class UjiBuku {

    public static void main(String[] args) throws Exception {
        assert "%50\\%\\_a\\\\%".equals(BukuDaoJdbc.polaLike(" 50%_a\\ ")) : "tanda LIKE harus di-escape";

        assert new Buku(0, " Java ", " ", null, null, 1, null).getPengarang() == null : "pengarang kosong jadi null";
        for (Object[] salah : new Object[][] {
                {"", 1, 2020}, {"Java", 0, 2020}, {"Java", 1, 999}, {"Java", 1, 9999}}) {
            try {
                new Buku(0, (String) salah[0], null, null, (Integer) salah[2], (Integer) salah[1], null);
                assert false : "data tidak valid harus ditolak: " + salah[0] + "/" + salah[1] + "/" + salah[2];
            } catch (IllegalArgumentException e) {
                // ditolak sesuai harapan
            }
        }

        int[] tersimpan = {0};
        EksemplarDao tiruan = new EksemplarDao() {
            public void simpan(Eksemplar e) { tersimpan[0]++; }
            public Eksemplar cariById(int id) { return null; }
            public Eksemplar cariByKode(String k) {
                return "BK001-01".equals(k) ? new Eksemplar(1, "BK001-01") : null;
            }
            public List<Eksemplar> cariByBuku(int idBuku) {
                return List.of(new Eksemplar(1, 1, "A", StatusEksemplar.TERSEDIA, null),
                        new Eksemplar(2, 1, "B", StatusEksemplar.DIPINJAM, null));
            }
            public List<Eksemplar> cariTersedia() { return List.of(); }
            public List<Eksemplar> cariTersediaByBuku(int id) { return List.of(); }
            public void ubahStatus(int id, StatusEksemplar s) { }
            public void ubahStatusJikaSaatIni(Connection k, int id, StatusEksemplar a, StatusEksemplar b)
                    throws SQLException { }
        };
        BukuService service = new BukuService(null, null, tiruan);

        int[] jumlah = service.hitungEksemplar(1);
        assert jumlah[0] == 2 && jumlah[1] == 1 : "total 2, tersedia 1";

        service.tambahEksemplar(1, " BK001-02 ");
        assert tersimpan[0] == 1 : "kode baru harus tersimpan";
        try {
            service.tambahEksemplar(1, "BK001-01");
            assert false : "kode ganda harus ditolak";
        } catch (IllegalArgumentException e) {
            assert tersimpan[0] == 1 : "kode ganda tidak boleh tersimpan";
        }
        System.out.println("UjiBuku: semua lolos");
    }
}