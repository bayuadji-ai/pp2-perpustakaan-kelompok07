// Dibantu oleh Claude (Anthropic) untuk pengujian awal PengembalianDaoJdbc dan DendaDaoJdbc
package perpustakaan;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import perpustakaan.dao.DendaDaoJdbc;
import perpustakaan.dao.PengembalianDao.InfoPeminjamanAktif;
import perpustakaan.dao.PengembalianDaoJdbc;
import perpustakaan.model.Denda;
import perpustakaan.model.StatusDenda;
import perpustakaan.util.KoneksiDatabase;

public class UjiPengembalianDenda {

    public static void main(String[] args) {
        PengembalianDaoJdbc pengembalianDao = new PengembalianDaoJdbc();
        DendaDaoJdbc dendaDao = new DendaDaoJdbc();

        try (Connection conn = KoneksiDatabase.getConnection()) {
            System.out.println("Koneksi ke database berhasil.");

            List<Denda> daftarBelumLunas = dendaDao.ambilByStatus(StatusDenda.BELUM_LUNAS);
            System.out.println("Jumlah denda belum_lunas saat ini: " + daftarBelumLunas.size());
            for (Denda d : daftarBelumLunas) {
                System.out.println(" - Denda #" + d.getIdDenda()
                        + " | telat=" + d.getHariTelat() + " hari"
                        + " | jumlah=" + d.getJumlah()
                        + " | status=" + d.getStatus());
            }

            List<InfoPeminjamanAktif> belumKembali = pengembalianDao.ambilPeminjamanBelumKembali();
            System.out.println("Jumlah peminjaman belum kembali: " + belumKembali.size());
            for (InfoPeminjamanAktif info : belumKembali) {
                System.out.println(" - Pinjam #" + info.idPeminjaman
                        + " | anggota=" + info.namaAnggota
                        + " | jatuhTempo=" + info.tglJatuhTempo
                        + " | eksemplar=" + info.idEksemplarList.size());
            }
        } catch (SQLException e) {
            System.err.println("Error SQL saat pengujian: " + e.getMessage());
            e.printStackTrace();
        }
    }
}