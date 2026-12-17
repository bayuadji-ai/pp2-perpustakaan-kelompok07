package perpustakaan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Anggota {

    public static final int LAMA_PINJAM_HARI = 7;

    private int id;
    private String noInduk;
    private String nama;
    private StatusAnggota status;
    private LocalDate tglDaftar;

    protected Anggota(int id, String noInduk, String nama, StatusAnggota status, LocalDate tglDaftar) {
        if (status == null) {
            throw new IllegalArgumentException("Status anggota wajib diisi.");
        }
        if (tglDaftar == null) {
            throw new IllegalArgumentException("Tanggal daftar wajib diisi.");
        }
        this.id = id;
        this.noInduk = wajibIsi(noInduk, "Nomor induk");
        this.nama = wajibIsi(nama, "Nama");
        this.status = status;
        this.tglDaftar = tglDaftar;
    }

    public abstract int getBatasPinjam();

    public abstract BigDecimal hitungDenda(int hariTelat);

    public int getLamaPinjamHari() {
        return LAMA_PINJAM_HARI;
    }

    public boolean isAktif() {
        return status == StatusAnggota.AKTIF;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoInduk() {
        return noInduk;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = wajibIsi(nama, "Nama");
    }

    public StatusAnggota getStatus() {
        return status;
    }

    public void setStatus(StatusAnggota status) {
        if (status == null) {
            throw new IllegalArgumentException("Status anggota wajib diisi.");
        }
        this.status = status;
    }

    public LocalDate getTglDaftar() {
        return tglDaftar;
    }

    protected static String wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
        return nilai.trim();
    }

    protected static BigDecimal kalikanTarif(BigDecimal tarifPerHari, int hariTelat) {
        if (hariTelat <= 0) {
            return BigDecimal.ZERO;
        }
        return tarifPerHari.multiply(BigDecimal.valueOf(hariTelat));
    }
}