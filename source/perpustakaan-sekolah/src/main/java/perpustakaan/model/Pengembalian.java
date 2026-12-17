package perpustakaan.model;

import java.time.LocalDate;

public class Pengembalian {
    private int idPengembalian;
    private int idPeminjaman;
    private int idPengguna;
    private LocalDate tglKembali;

    public Pengembalian() {
    }

    public Pengembalian(int idPengembalian, int idPeminjaman, int idPengguna, LocalDate tglKembali) {
        this.idPengembalian = idPengembalian;
        this.idPeminjaman = idPeminjaman;
        this.idPengguna = idPengguna;
        this.tglKembali = tglKembali;
    }

    public Pengembalian(int idPeminjaman, int idPengguna, LocalDate tglKembali) {
        this(0, idPeminjaman, idPengguna, tglKembali);
    }

    public int getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(int idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(int idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }
}