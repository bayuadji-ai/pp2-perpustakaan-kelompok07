package perpustakaan.model;

import java.time.LocalDate;

public class Buku {

    private int id;
    private final String judul;
    private final String pengarang;
    private final String penerbit;
    private final Integer tahunTerbit;
    private final int idKategori;
    private final String namaKategori;

    public Buku(int id, String judul, String pengarang, String penerbit,
                Integer tahunTerbit, int idKategori, String namaKategori) {
        if (judul == null || judul.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul wajib diisi.");
        }
        if (judul.trim().length() > 150) {
            throw new IllegalArgumentException("Judul maksimal 150 karakter.");
        }
        if (idKategori <= 0) {
            throw new IllegalArgumentException("Kategori wajib dipilih.");
        }
        if (tahunTerbit != null && (tahunTerbit < 1000 || tahunTerbit > LocalDate.now().getYear())) {
            throw new IllegalArgumentException("Tahun terbit tidak masuk akal: " + tahunTerbit);
        }
        this.id = id;
        this.judul = judul.trim();
        this.pengarang = batasi(pengarang, "Pengarang");
        this.penerbit = batasi(penerbit, "Penerbit");
        this.tahunTerbit = tahunTerbit;
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
    }

    private static String batasi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            return null;
        }
        if (nilai.trim().length() > 100) {
            throw new IllegalArgumentException(namaField + " maksimal 100 karakter.");
        }
        return nilai.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public String getPengarang() {
        return pengarang;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public Integer getTahunTerbit() {
        return tahunTerbit;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }
}