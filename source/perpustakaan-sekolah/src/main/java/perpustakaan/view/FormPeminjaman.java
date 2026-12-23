package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.AnggotaDaoJdbc;
import perpustakaan.model.Anggota;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Siswa;
import perpustakaan.service.PeminjamanService;
import perpustakaan.util.Tampilan;

public class FormPeminjaman extends JFrame {

    private final PeminjamanService peminjamanService;
    private final AnggotaDao anggotaDao;
    private final JTextField txtCariNoInduk = new JTextField(16);
    private final JTextField txtTglPinjam = new JTextField(12);
    private final JLabel lblInfo = new JLabel("Pilih anggota lewat nomor induk.");
    private final JButton btnCari = new JButton("Cari anggota");
    private final JButton btnPinjam = new JButton("Pinjam");
    private final JButton btnMuatUlang = new JButton("Muat ulang");
    private final DefaultListModel<Eksemplar> modelEksemplar = new DefaultListModel<>();
    private final JList<Eksemplar> listEksemplar = new JList<>(modelEksemplar);
    private final JTextArea areaHasil = new JTextArea(10, 40);
    private final JPanel panelKonten;

    private final int idPetugas;
    private Anggota anggotaTerpilih;

    public FormPeminjaman(int idPetugasLogin) {
        this(new PeminjamanService(), new AnggotaDaoJdbc(), idPetugasLogin);
    }

    public FormPeminjaman(PeminjamanService peminjamanService, AnggotaDao anggotaDao, int idPetugasLogin) {
        super("Form Peminjaman Buku");
        this.peminjamanService = peminjamanService;
        this.anggotaDao = anggotaDao;
        if (idPetugasLogin <= 0) {
            throw new IllegalArgumentException("ID petugas login tidak valid.");
        }
        this.idPetugas = idPetugasLogin;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);

        txtTglPinjam.setText(LocalDate.now().toString());
        listEksemplar.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        Tampilan.rapikanHasil(areaHasil);

        this.panelKonten = bangunPanel();
        setContentPane(this.panelKonten);
        muatUlang();
    }

    public JPanel buatPanel() {
        return panelKonten;
    }

    private JPanel bangunPanel() {
        JPanel panelAnggota = Tampilan.formIsian("Data peminjaman",
                new String[] {"No. induk anggota", "Tanggal pinjam (YYYY-MM-DD)", "Kelayakan"},
                new JComponent[] {txtCariNoInduk, txtTglPinjam, lblInfo});

        btnCari.addActionListener(e -> cariAnggota());
        btnPinjam.addActionListener(e -> prosesPinjam());
        btnMuatUlang.addActionListener(e -> muatUlang());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnMuatUlang);
        panelTombol.add(btnCari);
        panelTombol.add(btnPinjam);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelAnggota, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        JScrollPane scrollEksemplar = new JScrollPane(listEksemplar);
        scrollEksemplar.setBorder(BorderFactory.createTitledBorder("Eksemplar tersedia (boleh pilih lebih dari satu)"));

        JScrollPane scrollHasil = new JScrollPane(areaHasil);
        scrollHasil.setBorder(BorderFactory.createTitledBorder("Hasil"));

        JPanel tengah = new JPanel(new GridLayout(1, 2, 8, 8));
        tengah.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        tengah.add(scrollEksemplar);
        tengah.add(scrollHasil);

        JPanel konten = new JPanel(new BorderLayout());
        konten.add(panelAtas, BorderLayout.NORTH);
        konten.add(tengah, BorderLayout.CENTER);
        return konten;
    }

    private Component dialogParent() {
        return isShowing() ? this : null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormPeminjaman(2).setVisible(true));
    }

    private void muatUlang() {
        setOperasiAktif(true);
        new SwingWorker<DataTampilan, Void>() {
            @Override
            protected DataTampilan doInBackground() throws SQLException {
                return ambilDataTampilan();
            }

            @Override
            protected void done() {
                try {
                    terapkanDataTampilan(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilkanGagal("Gagal memuat data", e);
                } catch (ExecutionException e) {
                    tampilkanGagal("Gagal memuat data", e.getCause());
                } finally {
                    setOperasiAktif(false);
                }
            }
        }.execute();
    }

    private void cariAnggota() {
        String noInduk = txtCariNoInduk.getText().trim();
        if (noInduk.isEmpty()) {
            JOptionPane.showMessageDialog(dialogParent(), "Nomor induk wajib diisi.",
                    "Validasi input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        anggotaTerpilih = null;
        lblInfo.setText("Mencari anggota...");
        setOperasiAktif(true);
        new SwingWorker<HasilPencarianAnggota, Void>() {
            @Override
            protected HasilPencarianAnggota doInBackground() throws SQLException {
                Anggota anggota = anggotaDao.cariByNoInduk(noInduk);
                return anggota == null ? null
                        : new HasilPencarianAnggota(anggota, peminjamanService.periksa(anggota.getId()));
            }

            @Override
            protected void done() {
                try {
                    HasilPencarianAnggota hasil = get();
                    if (hasil == null) {
                        anggotaTerpilih = null;
                        lblInfo.setText("Anggota tidak ditemukan.");
                    } else {
                        anggotaTerpilih = hasil.anggota;
                        tampilkanInfoAnggota(hasil.info);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilkanGagal("Gagal mencari anggota", e);
                } catch (ExecutionException e) {
                    tampilkanGagal("Gagal mencari anggota", e.getCause());
                } finally {
                    setOperasiAktif(false);
                }
            }
        }.execute();
    }

    private void prosesPinjam() {
        final int idAnggota;
        final int idPetugasPinjam = idPetugas;
        final LocalDate tglPinjam;
        final List<Integer> idEksemplar = new ArrayList<>();
        try {
            if (anggotaTerpilih == null) {
                throw new IllegalArgumentException("Cari anggota terlebih dahulu.");
            }
            idAnggota = anggotaTerpilih.getId();
            tglPinjam = LocalDate.parse(txtTglPinjam.getText().trim());
            for (Eksemplar eksemplar : listEksemplar.getSelectedValuesList()) {
                idEksemplar.add(eksemplar.getId());
            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(dialogParent(), "Format tanggal harus YYYY-MM-DD.",
                    "Validasi tanggal", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(dialogParent(), e.getMessage(), "Gagal meminjam", JOptionPane.ERROR_MESSAGE);
            return;
        }
        setOperasiAktif(true);
        new SwingWorker<HasilPeminjaman, Void>() {
            @Override
            protected HasilPeminjaman doInBackground() throws SQLException {
                Peminjaman hasil = peminjamanService.pinjam(idAnggota, idPetugasPinjam, tglPinjam, idEksemplar);
                PeminjamanService.InfoKelayakan info = null;
                DataTampilan dataTampilan = null;
                SQLException gagalMuatUlang = null;
                try {
                    info = peminjamanService.periksa(idAnggota);
                    dataTampilan = ambilDataTampilan();
                } catch (SQLException e) {
                    gagalMuatUlang = e;
                }
                return new HasilPeminjaman(hasil, info, dataTampilan, gagalMuatUlang);
            }

            @Override
            protected void done() {
                try {
                    HasilPeminjaman hasil = get();
                    if (hasil.info != null) {
                        anggotaTerpilih = hasil.info.anggota;
                        tampilkanInfoAnggota(hasil.info);
                    }
                    if (hasil.dataTampilan != null) {
                        terapkanDataTampilan(hasil.dataTampilan);
                        areaHasil.setText(rincianBerhasil(hasil.peminjaman) + "\n\n"
                                + ringkasanPeminjamanAktif(hasil.dataTampilan.peminjamanAktif));
                    } else {
                        areaHasil.setText(rincianBerhasil(hasil.peminjaman));
                    }
                    JOptionPane.showMessageDialog(dialogParent(), "Peminjaman berhasil dicatat.");
                    if (hasil.gagalMuatUlang != null) {
                        tampilkanGagal("Peminjaman berhasil, tetapi tampilan gagal diperbarui",
                                hasil.gagalMuatUlang);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilkanGagal("Gagal meminjam", e);
                } catch (ExecutionException e) {
                    tampilkanGagal("Gagal meminjam", e.getCause());
                } finally {
                    setOperasiAktif(false);
                }
            }
        }.execute();
    }

    private DataTampilan ambilDataTampilan() throws SQLException {
        return new DataTampilan(
                peminjamanService.eksemplarTersedia(),
                peminjamanService.peminjamanBelumKembali());
    }

    private void terapkanDataTampilan(DataTampilan data) {
        modelEksemplar.clear();
        for (Eksemplar eksemplar : data.eksemplarTersedia) {
            modelEksemplar.addElement(eksemplar);
        }
        tampilkanPeminjamanAktif(data.peminjamanAktif);
    }

    private void tampilkanPeminjamanAktif(List<Peminjaman> aktif) {
        areaHasil.setText(ringkasanPeminjamanAktif(aktif));
    }

    private static String ringkasanPeminjamanAktif(List<Peminjaman> aktif) {
        StringBuilder teks = new StringBuilder("PEMINJAMAN BELUM KEMBALI (" + aktif.size() + ")\n");
        teks.append("#ID  Nama       Jatuh tempo\n");
        teks.append("---------------------------\n");
        if (aktif.isEmpty()) {
            teks.append("(tidak ada)\n");
        }
        for (Peminjaman peminjaman : aktif) {
            teks.append(String.format("#%-3d %-10.10s %s %d buku\n", peminjaman.getId(),
                    peminjaman.getNamaAnggota(), peminjaman.getTglJatuhTempo(), peminjaman.getDetail().size()));
        }
        return teks.toString();
    }

    private void tampilkanInfoAnggota(PeminjamanService.InfoKelayakan info) {
        Anggota anggota = info.anggota;
        String tipe = anggota instanceof Siswa ? "siswa kelas " + ((Siswa) anggota).getKelas() : "guru";
        lblInfo.setText("<html>" + anggota.getNama() + " (" + tipe + "), status " + anggota.getStatus()
                + "<br>Batas " + anggota.getBatasPinjam()
                + ", sedang dipinjam " + info.sedangDipinjam
                + ", sisa kuota " + info.getSisaKuota()
                + (info.adaDendaBelumLunas ? "<br>Masih ada denda belum lunas" : "<br>Tidak ada denda belum lunas")
                + "</html>");
    }

    private void setOperasiAktif(boolean aktif) {
        btnCari.setEnabled(!aktif);
        btnPinjam.setEnabled(!aktif);
        btnMuatUlang.setEnabled(!aktif);
        txtCariNoInduk.setEnabled(!aktif);
        txtTglPinjam.setEnabled(!aktif);
        listEksemplar.setEnabled(!aktif);
    }

    private void tampilkanGagal(String judul, Throwable penyebab) {
        String pesan = penyebab.getMessage();
        JOptionPane.showMessageDialog(dialogParent(),
                pesan == null || pesan.trim().isEmpty() ? penyebab.toString() : pesan,
                judul, JOptionPane.ERROR_MESSAGE);
    }

    private static String rincianBerhasil(Peminjaman hasil) {
        StringBuilder teks = new StringBuilder();
        teks.append("PEMINJAMAN #").append(hasil.getId()).append(" BERHASIL\n");
        teks.append("---------------------------\n");
        teks.append("Anggota     : ").append(hasil.getNamaAnggota()).append("\n");
        teks.append("Tgl pinjam  : ").append(hasil.getTglPinjam()).append("\n");
        teks.append("Jatuh tempo : ").append(hasil.getTglJatuhTempo()).append("\n");
        teks.append("Eksemplar   :\n");
        for (DetailPeminjaman baris : hasil.getDetail()) {
            teks.append("  - ").append(baris).append("\n");
        }
        return teks.toString();
    }

    private static final class DataTampilan {
        private final List<Eksemplar> eksemplarTersedia;
        private final List<Peminjaman> peminjamanAktif;

        private DataTampilan(List<Eksemplar> eksemplarTersedia, List<Peminjaman> peminjamanAktif) {
            this.eksemplarTersedia = eksemplarTersedia;
            this.peminjamanAktif = peminjamanAktif;
        }
    }

    private static final class HasilPencarianAnggota {
        private final Anggota anggota;
        private final PeminjamanService.InfoKelayakan info;

        private HasilPencarianAnggota(Anggota anggota, PeminjamanService.InfoKelayakan info) {
            this.anggota = anggota;
            this.info = info;
        }
    }

    private static final class HasilPeminjaman {
        private final Peminjaman peminjaman;
        private final PeminjamanService.InfoKelayakan info;
        private final DataTampilan dataTampilan;
        private final SQLException gagalMuatUlang;

        private HasilPeminjaman(Peminjaman peminjaman,
                                PeminjamanService.InfoKelayakan info,
                                DataTampilan dataTampilan,
                                SQLException gagalMuatUlang) {
            this.peminjaman = peminjaman;
            this.info = info;
            this.dataTampilan = dataTampilan;
            this.gagalMuatUlang = gagalMuatUlang;
        }
    }
}