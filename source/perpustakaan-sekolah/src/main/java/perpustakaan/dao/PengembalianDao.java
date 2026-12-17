package perpustakaan.dao;

import perpustakaan.model.Pengembalian;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface PengembalianDao {
    class InfoPeminjamanAktif {
        public final int idPeminjaman;
        public final int idAnggota;
        public final String namaAnggota;
        public final LocalDate tglPinjam;
        public final LocalDate tglJatuhTempo;
        public final List<Integer> idEksemplarList;

        public InfoPeminjamanAktif(int idPeminjaman, int idAnggota, String namaAnggota,
                                   LocalDate tglPinjam, LocalDate tglJatuhTempo,
                                   List<Integer> idEksemplarList) {
            this.idPeminjaman = idPeminjaman;
            this.idAnggota = idAnggota;
            this.namaAnggota = namaAnggota;
            this.tglPinjam = tglPinjam;
            this.tglJatuhTempo = tglJatuhTempo;
            this.idEksemplarList = idEksemplarList;
        }
    }

    int tambah(Connection koneksi, Pengembalian pengembalian) throws SQLException;
    Pengembalian cariById(int idPengembalian) throws SQLException;
    Pengembalian cariByIdPeminjaman(int idPeminjaman) throws SQLException;
    List<Pengembalian> ambilSemua() throws SQLException;
    List<InfoPeminjamanAktif> ambilPeminjamanBelumKembali() throws SQLException;
    InfoPeminjamanAktif cariPeminjamanAktifById(Connection koneksi, int idPeminjaman) throws SQLException;
}