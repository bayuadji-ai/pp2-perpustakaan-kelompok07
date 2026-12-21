package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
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
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.AnggotaDaoJdbc;
import perpustakaan.model.Anggota;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Siswa;
import perpustakaan.service.PeminjamanService;

// Dibantu oleh AI (Grok di Cursor) untuk form sirkulasi keluar. Form hanya memanggil service.
public class FormPeminjaman extends JFrame {

    private final PeminjamanService peminjamanService;
    private final AnggotaDao anggotaDao;
    private final JTextField txtCariNoInduk = new JTextField(16);
    private final JTextField txtIdPetugas = new JTextField(8);
    private final JTextField txtTglPinjam = new JTextField(12);
    private final JLabel lblInfo = new JLabel("Pilih anggota lewat nomor induk.");
    private final DefaultListModel<Eksemplar> modelEksemplar = new DefaultListModel<>();
    private final JList<Eksemplar> listEksemplar = new JList<>(modelEksemplar);
    private final JTextArea areaHasil = new JTextArea(10, 40);

    private Anggota anggotaTerpilih;

    public FormPeminjaman(int idPetugasLogin) {
        this(new PeminjamanService(), new AnggotaDaoJdbc(), idPetugasLogin);
    }

    public FormPeminjaman(PeminjamanService peminjamanService, AnggotaDao anggotaDao, int idPetugasLogin) {
        super("Form Peminjaman Buku");
        this.peminjamanService = peminjamanService;
        this.anggotaDao = anggotaDao;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 520);
        setLocationRelativeTo(null);

        txtIdPetugas.setText(String.valueOf(idPetugasLogin));
        txtTglPinjam.setText(LocalDate.now().toString());
        listEksemplar.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        areaHasil.setEditable(false);

        JPanel panelAnggota = new JPanel(new GridLayout(4, 2, 8, 8));
        panelAnggota.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        panelAnggota.add(new JLabel("No. induk anggota:"));
        panelAnggota.add(txtCariNoInduk);
        panelAnggota.add(new JLabel("ID petugas:"));
        panelAnggota.add(txtIdPetugas);
        panelAnggota.add(new JLabel("Tanggal pinjam (YYYY-MM-DD):"));
        panelAnggota.add(txtTglPinjam);
        panelAnggota.add(new JLabel("Kelayakan:"));
        panelAnggota.add(lblInfo);

        JButton btnCari = new JButton("Cari anggota");
        JButton btnPinjam = new JButton("Pinjam");
        JButton btnMuatUlang = new JButton("Muat ulang");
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

        setLayout(new BorderLayout());
        add(panelAtas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        muatUlang();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormPeminjaman(2).setVisible(true));
    }

    private void muatUlang() {
        try {
            modelEksemplar.clear();
            for (Eksemplar eksemplar : peminjamanService.eksemplarTersedia()) {
                modelEksemplar.addElement(eksemplar);
            }
            tampilkanPeminjamanAktif();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal memuat data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cariAnggota() {
        try {
            String noInduk = txtCariNoInduk.getText().trim();
            if (noInduk.isEmpty()) {
                throw new IllegalArgumentException("Nomor induk wajib diisi.");
            }
            Anggota anggota = anggotaDao.cariByNoInduk(noInduk);
            if (anggota == null) {
                anggotaTerpilih = null;
                lblInfo.setText("Anggota tidak ditemukan.");
                return;
            }
            anggotaTerpilih = anggota;
            PeminjamanService.InfoKelayakan info = peminjamanService.periksa(anggota.getId());
            String tipe = anggota instanceof Siswa ? "siswa kelas " + ((Siswa) anggota).getKelas() : "guru";
            lblInfo.setText("<html>" + anggota.getNama() + " (" + tipe + "), status " + anggota.getStatus()
                    + "<br>Batas " + anggota.getBatasPinjam()
                    + ", sedang dipinjam " + info.sedangDipinjam
                    + ", sisa kuota " + info.getSisaKuota()
                    + (info.adaDendaBelumLunas ? "<br>Masih ada denda belum lunas" : "<br>Tidak ada denda belum lunas")
                    + "</html>");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal mencari anggota", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesPinjam() {
        try {
            if (anggotaTerpilih == null) {
                throw new IllegalArgumentException("Cari anggota terlebih dahulu.");
            }
            int idPetugas = Integer.parseInt(txtIdPetugas.getText().trim());
            LocalDate tglPinjam = LocalDate.parse(txtTglPinjam.getText().trim());
            List<Integer> idEksemplar = new ArrayList<>();
            for (Eksemplar eksemplar : listEksemplar.getSelectedValuesList()) {
                idEksemplar.add(eksemplar.getId());
            }
            Peminjaman hasil = peminjamanService.pinjam(anggotaTerpilih.getId(), idPetugas, tglPinjam, idEksemplar);
            areaHasil.setText(rincianBerhasil(hasil));
            JOptionPane.showMessageDialog(this, "Peminjaman berhasil dicatat.");
            cariAnggota();
            muatUlang();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID petugas harus berupa angka bulat.",
                    "Validasi input", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.",
                    "Validasi tanggal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal meminjam", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanPeminjamanAktif() throws SQLException {
        StringBuilder teks = new StringBuilder("Peminjaman yang belum kembali:\n");
        List<Peminjaman> aktif = peminjamanService.peminjamanBelumKembali();
        if (aktif.isEmpty()) {
            teks.append("(tidak ada)");
        }
        for (Peminjaman peminjaman : aktif) {
            teks.append("#").append(peminjaman.getId())
                    .append(" ").append(peminjaman.getNamaAnggota())
                    .append(" jatuh tempo ").append(peminjaman.getTglJatuhTempo())
                    .append(" (").append(peminjaman.getDetail().size()).append(" buku)\n");
        }
        areaHasil.setText(teks.toString());
    }

    private static String rincianBerhasil(Peminjaman hasil) {
        StringBuilder teks = new StringBuilder();
        teks.append("Peminjaman #").append(hasil.getId()).append(" berhasil.\n");
        teks.append("Anggota      : ").append(hasil.getNamaAnggota()).append("\n");
        teks.append("Tgl pinjam   : ").append(hasil.getTglPinjam()).append("\n");
        teks.append("Jatuh tempo  : ").append(hasil.getTglJatuhTempo()).append("\n");
        teks.append("Eksemplar:\n");
        for (DetailPeminjaman baris : hasil.getDetail()) {
            teks.append("- ").append(baris).append("\n");
        }
        return teks.toString();
    }
}
