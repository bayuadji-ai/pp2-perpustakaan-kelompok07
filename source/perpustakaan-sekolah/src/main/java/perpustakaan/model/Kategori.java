package perpustakaan.model;

public class Kategori {

    private static final int NAMA_MAKS = 50; // sesuai kolom nama_kategori varchar(50)

    private int id;
    private String nama;

    public Kategori(int id, String nama) {
        this.id = id;
        this.nama = validasiNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = validasiNama(nama);
    }

    // Dipakai JComboBox pada form agar yang tampil adalah nama kategorinya.
    @Override
    public String toString() {
        return nama;
    }

    private static String validasiNama(String nilai) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi.");
        }
        String bersih = nilai.trim();
        if (bersih.length() > NAMA_MAKS) {
            throw new IllegalArgumentException("Nama kategori maksimal " + NAMA_MAKS + " karakter.");
        }
        return bersih;
    }
}
