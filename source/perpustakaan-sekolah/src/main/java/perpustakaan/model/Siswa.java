package perpustakaan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Siswa extends Anggota {

    private static final int BATAS_PINJAM = 2;
    private static final BigDecimal TARIF_DENDA_PER_HARI = new BigDecimal("1000");

    private String kelas;

    public Siswa(int id, String noInduk, String nama, String kelas,
                 StatusAnggota status, LocalDate tglDaftar) {
        super(id, noInduk, nama, status, tglDaftar);
        this.kelas = wajibIsi(kelas, "Kelas");
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = wajibIsi(kelas, "Kelas");
    }

    @Override
    public int getBatasPinjam() {
        return BATAS_PINJAM;
    }

    @Override
    public BigDecimal hitungDenda(int hariTelat) {
        return kalikanTarif(TARIF_DENDA_PER_HARI, hariTelat);
    }
}