package perpustakaan.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Denda {
    private int idDenda;
    private int idPengembalian;
    private int hariTelat;
    private BigDecimal jumlah;
    private StatusDenda status;
    private LocalDate tglBayar;
    private Integer idPengguna;

    public Denda() {
    }

    public Denda(int idDenda, int idPengembalian, int hariTelat, BigDecimal jumlah,
                 StatusDenda status, LocalDate tglBayar, Integer idPengguna) {
        this.idDenda = idDenda;
        this.idPengembalian = idPengembalian;
        this.hariTelat = hariTelat;
        this.jumlah = jumlah;
        this.status = status;
        this.tglBayar = tglBayar;
        this.idPengguna = idPengguna;
    }

    public Denda(int idPengembalian, int hariTelat, BigDecimal jumlah, StatusDenda status) {
        this(0, idPengembalian, hariTelat, jumlah, status, null, null);
    }

    public int getIdDenda() {
        return idDenda;
    }

    public void setIdDenda(int idDenda) {
        this.idDenda = idDenda;
    }

    public int getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(int idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public int getHariTelat() {
        return hariTelat;
    }

    public void setHariTelat(int hariTelat) {
        this.hariTelat = hariTelat;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public void setJumlah(BigDecimal jumlah) {
        this.jumlah = jumlah;
    }

    public StatusDenda getStatus() {
        return status;
    }

    public void setStatus(StatusDenda status) {
        this.status = status;
    }

    public LocalDate getTglBayar() {
        return tglBayar;
    }

    public void setTglBayar(LocalDate tglBayar) {
        this.tglBayar = tglBayar;
    }

    public Integer getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(Integer idPengguna) {
        this.idPengguna = idPengguna;
    }
}