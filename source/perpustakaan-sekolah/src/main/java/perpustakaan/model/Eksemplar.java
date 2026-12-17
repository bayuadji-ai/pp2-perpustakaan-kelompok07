package perpustakaan.model;

public class Eksemplar {

    private static final int KODE_MAKS = 30; // sesuai kolom kode_eksemplar varchar(30)

    private int id;
    private final int idBuku;
    private final String kodeEksemplar;
    private StatusEksemplar status;
    // Hanya untuk ditampilkan (hasil JOIN dengan tabel buku), tidak disimpan di tabel eksemplar.
    private final String judulBuku;

    public Eksemplar(int id, int idBuku, String kodeEksemplar, StatusEksemplar status, String judulBuku) {
        if (idBuku <= 0) {
            throw new IllegalArgumentException("Buku untuk eksemplar wajib dipilih.");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status eksemplar wajib diisi.");
        }
        if (kodeEksemplar == null || kodeEksemplar.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode eksemplar wajib diisi.");
        }
        String kode = kodeEksemplar.trim();
        if (kode.length() > KODE_MAKS) {
            throw new IllegalArgumentException("Kode eksemplar maksimal " + KODE_MAKS + " karakter.");
        }
        this.id = id;
        this.idBuku = idBuku;
        this.kodeEksemplar = kode;
        this.status = status;
        this.judulBuku = judulBuku;
    }

    // Untuk eksemplar baru yang belum punya id dan belum punya judul.
    public Eksemplar(int idBuku, String kodeEksemplar) {
        this(0, idBuku, kodeEksemplar, StatusEksemplar.TERSEDIA, null);
    }

    public boolean isTersedia() {
        return status == StatusEksemplar.TERSEDIA;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdBuku() {
        return idBuku;
    }

    public String getKodeEksemplar() {
        return kodeEksemplar;
    }

    public StatusEksemplar getStatus() {
        return status;
    }

    public void setStatus(StatusEksemplar status) {
        if (status == null) {
            throw new IllegalArgumentException("Status eksemplar wajib diisi.");
        }
        this.status = status;
    }

    public String getJudulBuku() {
        return judulBuku;
    }

    @Override
    public String toString() {
        return judulBuku == null ? kodeEksemplar : kodeEksemplar + " - " + judulBuku;
    }
}
