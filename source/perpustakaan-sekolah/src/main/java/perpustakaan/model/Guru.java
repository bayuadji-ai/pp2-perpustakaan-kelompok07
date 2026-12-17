package perpustakaan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Guru extends Anggota {

    private static final int BATAS_PINJAM = 3;
    private static final BigDecimal TARIF_DENDA_PER_HARI = new BigDecimal("1000");

    public Guru(int id, String noInduk, String nama,
                StatusAnggota status, LocalDate tglDaftar) {
        super(id, noInduk, nama, status, tglDaftar);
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