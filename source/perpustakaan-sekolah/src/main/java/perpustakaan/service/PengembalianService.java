package perpustakaan.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import perpustakaan.dao.PengembalianDao;
import perpustakaan.dao.PengembalianDao.InfoPeminjamanAktif;
import perpustakaan.dao.PengembalianDaoJdbc;
import perpustakaan.model.Denda;
import perpustakaan.model.Pengembalian;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.util.KoneksiDatabase;

public class PengembalianService {

    public static class HasilPengembalian {
        public final int idPengembalian;
        public final Denda denda;

        public HasilPengembalian(int idPengembalian, Denda denda) {
            this.idPengembalian = idPengembalian;
            this.denda = denda;
        }
    }

    private final PengembalianDao pengembalianDao;
    private final DendaService dendaService;

    public PengembalianService() {
        this(new PengembalianDaoJdbc(), new DendaService());
    }

    public PengembalianService(PengembalianDao pengembalianDao, DendaService dendaService) {
        this.pengembalianDao = pengembalianDao;
        this.dendaService = dendaService;
    }

    public List<InfoPeminjamanAktif> ambilPeminjamanAktif() throws SQLException {
        return pengembalianDao.ambilPeminjamanBelumKembali();
    }

    public HasilPengembalian prosesPengembalian(int idPeminjaman, int idPengguna, LocalDate tglKembali)
            throws SQLException {
        if (idPeminjaman <= 0) {
            throw new IllegalArgumentException("ID peminjaman tidak valid.");
        }
        if (idPengguna <= 0) {
            throw new IllegalArgumentException("ID pengguna/petugas tidak valid.");
        }
        LocalDate tanggalKembali = tglKembali != null ? tglKembali : LocalDate.now();

        try (Connection koneksi = KoneksiDatabase.getConnection()) {
            koneksi.setAutoCommit(false);
            try {
                InfoPeminjamanAktif info = pengembalianDao.cariPeminjamanAktifById(koneksi, idPeminjaman);
                if (info == null) {
                    throw new IllegalStateException(
                            "Peminjaman #" + idPeminjaman + " tidak ditemukan atau sudah dikembalikan.");
                }

                Pengembalian pengembalian = new Pengembalian();
                pengembalian.setIdPeminjaman(idPeminjaman);
                pengembalian.setIdPengguna(idPengguna);
                pengembalian.setTglKembali(tanggalKembali);

                int idPengembalian = pengembalianDao.tambah(koneksi, pengembalian);

                if (info.idEksemplarList != null && !info.idEksemplarList.isEmpty()) {
                    kembalikanStatusEksemplar(koneksi, info.idEksemplarList);
                }

                Denda denda = dendaService.buatDendaJikaTerlambat(
                        idPengembalian, info.tglJatuhTempo, tanggalKembali);
                if (denda != null) {
                    dendaService.catatDenda(koneksi, denda);
                }

                koneksi.commit();
                return new HasilPengembalian(idPengembalian, denda);
            } catch (SQLException | RuntimeException e) {
                koneksi.rollback();
                throw e;
            } finally {
                koneksi.setAutoCommit(true);
            }
        }
    }

    private void kembalikanStatusEksemplar(Connection koneksi, List<Integer> idEksemplarList) throws SQLException {
        String sql = "UPDATE eksemplar SET status = ? WHERE id_eksemplar = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (Integer idEksemplar : idEksemplarList) {
                ps.setString(1, StatusEksemplar.TERSEDIA.name());
                ps.setInt(2, idEksemplar);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}