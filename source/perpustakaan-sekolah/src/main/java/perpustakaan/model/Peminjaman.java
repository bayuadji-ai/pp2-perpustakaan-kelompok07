package perpustakaan.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Dibantu oleh AI (Grok di Cursor) untuk model header peminjaman dan daftar detailnya.
public class Peminjaman {

    private int id;
    private final int idAnggota;
    private final int idPengguna;
    private final LocalDate tglPinjam;
    private final LocalDate tglJatuhTempo;
    private String namaAnggota;
    private final List<DetailPeminjaman> detail = new ArrayList<>();

    public Peminjaman(int id, int idAnggota, int idPengguna, LocalDate tglPinjam, LocalDate tglJatuhTempo) {
        if (idAnggota <= 0) {
            throw new IllegalArgumentException("Anggota peminjaman wajib dipilih.");
        }
        if (idPengguna <= 0) {
            throw new IllegalArgumentException("Petugas peminjaman wajib diisi.");
        }
        if (tglPinjam == null) {
            throw new IllegalArgumentException("Tanggal pinjam wajib diisi.");
        }
        if (tglJatuhTempo == null) {
            throw new IllegalArgumentException("Tanggal jatuh tempo wajib diisi.");
        }
        if (tglJatuhTempo.isBefore(tglPinjam)) {
            throw new IllegalArgumentException("Tanggal jatuh tempo tidak boleh sebelum tanggal pinjam.");
        }
        this.id = id;
        this.idAnggota = idAnggota;
        this.idPengguna = idPengguna;
        this.tglPinjam = tglPinjam;
        this.tglJatuhTempo = tglJatuhTempo;
    }

    public void tambahDetail(DetailPeminjaman baris) {
        if (baris == null) {
            throw new IllegalArgumentException("Detail peminjaman wajib diisi.");
        }
        detail.add(baris);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdAnggota() {
        return idAnggota;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public LocalDate getTglPinjam() {
        return tglPinjam;
    }

    public LocalDate getTglJatuhTempo() {
        return tglJatuhTempo;
    }

    public String getNamaAnggota() {
        return namaAnggota;
    }

    public void setNamaAnggota(String namaAnggota) {
        this.namaAnggota = namaAnggota;
    }

    public List<DetailPeminjaman> getDetail() {
        return Collections.unmodifiableList(detail);
    }
}
