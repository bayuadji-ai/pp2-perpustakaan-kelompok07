package perpustakaan.model;

// Dibantu oleh AI (Grok di Cursor) untuk model baris detail_peminjaman.
public class DetailPeminjaman {

    private final int id;
    private final int idPeminjaman;
    private final int idEksemplar;
    // Diisi dari JOIN saat dibaca. Kosong pada objek yang baru disimpan.
    private final String kodeEksemplar;
    private final String judulBuku;

    public DetailPeminjaman(int id, int idPeminjaman, int idEksemplar, String kodeEksemplar, String judulBuku) {
        if (idPeminjaman <= 0) {
            throw new IllegalArgumentException("Peminjaman untuk detail wajib sudah tersimpan.");
        }
        if (idEksemplar <= 0) {
            throw new IllegalArgumentException("Eksemplar pada detail peminjaman wajib dipilih.");
        }
        this.id = id;
        this.idPeminjaman = idPeminjaman;
        this.idEksemplar = idEksemplar;
        this.kodeEksemplar = kodeEksemplar;
        this.judulBuku = judulBuku;
    }

    public int getId() {
        return id;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public int getIdEksemplar() {
        return idEksemplar;
    }

    public String getKodeEksemplar() {
        return kodeEksemplar;
    }

    public String getJudulBuku() {
        return judulBuku;
    }

    @Override
    public String toString() {
        if (kodeEksemplar == null) {
            return "Eksemplar #" + idEksemplar;
        }
        if (judulBuku == null || judulBuku.isBlank()) {
            return kodeEksemplar;
        }
        return kodeEksemplar + " - " + judulBuku;
    }
}
