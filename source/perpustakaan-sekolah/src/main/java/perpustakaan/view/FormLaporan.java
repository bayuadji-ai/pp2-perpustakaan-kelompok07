package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import perpustakaan.dao.LaporanDao;
import perpustakaan.dao.LaporanDaoJdbc;
import perpustakaan.util.KoneksiDatabase;
import perpustakaan.util.Tampilan;

public class FormLaporan extends JFrame {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("d MMMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    private final int idPetugas;

    private final JComboBox<String> cmbJenisLaporan = new JComboBox<>(new String[] {
        "Peminjaman per Periode",
        "Keterlambatan per Kelas",
        "Rekap Denda",
        "Rekap Pengembalian"
    });
    private static final String PERIODE = "Peminjaman per Periode";
    private static final String PER_KELAS = "Keterlambatan per Kelas";

    private final LaporanDao laporanDao = new LaporanDaoJdbc();
    private final JTextField txtMulai = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField txtSelesai = new JTextField(LocalDate.now().toString(), 9);
    private final JTextField txtAcuan = new JTextField(LocalDate.now().toString(), 9);
    private final JCheckBox chkBelumKembali = new JCheckBox("Sertakan yang belum kembali", true);
    private final JButton btnMuat = new JButton("Muat Laporan");
    private final JButton btnPratinjau = new JButton("Pratinjau & Cetak...");
    private final JLabel lblStatus = new JLabel("Siap.");
    private final DefaultTableModel modelTabel = new DefaultTableModel();
    private final JTable tabelLaporan = new JTable(modelTabel);
    private final JPanel panelKonten;

    private HasilLaporan snapshotTerakhir;
    private LocalDateTime waktuMuatTerakhir;

    public FormLaporan(int idPetugas) {
        super(Tampilan.NAMA_APLIKASI + " - Laporan");
        this.idPetugas = idPetugas;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        tabelLaporan.setAutoCreateRowSorter(false);
        tabelLaporan.getTableHeader().setReorderingAllowed(false);

        cmbJenisLaporan.addActionListener(e -> aturParameter());
        btnMuat.addActionListener(e -> muatLaporan());
        btnPratinjau.addActionListener(e -> bukaPratinjauDanCetak());
        btnPratinjau.setEnabled(false);

        this.panelKonten = bangunPanel();
        aturParameter();
        setContentPane(this.panelKonten);
        setSize(820, 500);
        setLocationRelativeTo(null);

        muatLaporan();
    }

    public JPanel buatPanel() {
        return panelKonten;
    }

    private JPanel bangunPanel() {
        JLabel judul = new JLabel("Laporan Perpustakaan");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelAtas.add(judul);
        panelAtas.add(new JLabel("Jenis:"));
        panelAtas.add(cmbJenisLaporan);
        panelAtas.add(btnMuat);
        panelAtas.add(btnPratinjau);

        JPanel panelParameter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelParameter.add(new JLabel("Tanggal mulai (YYYY-MM-DD):"));
        panelParameter.add(txtMulai);
        panelParameter.add(new JLabel("Tanggal selesai:"));
        panelParameter.add(txtSelesai);
        panelParameter.add(new JLabel("Tanggal acuan:"));
        panelParameter.add(txtAcuan);
        panelParameter.add(chkBelumKembali);

        JPanel atas = new JPanel();
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.add(panelAtas);
        atas.add(panelParameter);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBawah.setBorder(new EmptyBorder(4, 8, 4, 8));
        panelBawah.add(lblStatus);

        JPanel konten = new JPanel(new BorderLayout(0, 8));
        konten.setBorder(new EmptyBorder(12, 12, 12, 12));
        konten.add(atas, BorderLayout.NORTH);
        konten.add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);
        konten.add(panelBawah, BorderLayout.SOUTH);
        return konten;
    }

    // Hanya isian yang dipakai jenis laporan terpilih yang aktif.
    private void aturParameter() {
        Object jenis = cmbJenisLaporan.getSelectedItem();
        boolean periode = PERIODE.equals(jenis);
        boolean perKelas = PER_KELAS.equals(jenis);
        txtMulai.setEnabled(periode);
        txtSelesai.setEnabled(periode);
        txtAcuan.setEnabled(perKelas);
        chkBelumKembali.setEnabled(perKelas);
    }

    private Component dialogParent() {
        Component owner = SwingUtilities.getWindowAncestor(panelKonten);
        if (owner != null && owner.isShowing()) {
            return owner;
        }
        return isShowing() ? this : null;
    }

    private void muatLaporan() {
        final String jenis = (String) cmbJenisLaporan.getSelectedItem();
        final LocalDate mulai;
        final LocalDate selesai;
        final LocalDate acuan;
        try {
            mulai = PERIODE.equals(jenis) ? LocalDate.parse(txtMulai.getText().trim()) : null;
            selesai = PERIODE.equals(jenis) ? LocalDate.parse(txtSelesai.getText().trim()) : null;
            acuan = PER_KELAS.equals(jenis) ? LocalDate.parse(txtAcuan.getText().trim()) : null;
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(dialogParent(), "Format tanggal harus YYYY-MM-DD, misalnya 2026-12-24.",
                    "Tanggal tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final boolean sertakanBelumKembali = chkBelumKembali.isSelected();
        btnMuat.setEnabled(false);
        btnPratinjau.setEnabled(false);
        lblStatus.setText("Memuat data (Petugas #" + idPetugas + ")...");

        new SwingWorker<HasilLaporan, Void>() {
            @Override
            protected HasilLaporan doInBackground() throws SQLException {
                // shortcut: SQL Rekap Denda/Pengembalian masih di form, pindahkan ke LaporanDao kalau ada waktu.
                if (PERIODE.equals(jenis)) {
                    String[] kolom = {"ID Pinjam", "Anggota", "Tipe", "Tgl Pinjam", "Jatuh Tempo",
                        "Tgl Kembali", "Status", "Denda (Rp)"};
                    List<Object[]> baris = new ArrayList<>();
                    for (LaporanDao.BarisLaporanPeriode b : laporanDao.ambilPeminjamanPerPeriode(mulai, selesai)) {
                        baris.add(new Object[] {b.idPeminjaman(), b.namaAnggota(), b.tipeAnggota(), b.tglPinjam(),
                            b.tglJatuhTempo(), b.tglKembali(), b.statusKembali(), Tampilan.rupiah(b.nominalDenda())});
                    }
                    return new HasilLaporan(jenis + " (" + mulai + " s.d. " + selesai + ")", kolom, baris);
                } else if (PER_KELAS.equals(jenis)) {
                    String[] kolom = {"Kelas", "Transaksi Telat", "Total Hari Telat", "Total Denda (Rp)"};
                    List<Object[]> baris = new ArrayList<>();
                    for (LaporanDao.BarisLaporanKeterlambatanKelas b
                            : laporanDao.ambilKeterlambatanPerKelas(acuan, sertakanBelumKembali)) {
                        baris.add(new Object[] {b.labelKelas(), b.jumlahTransaksiTelat(), b.totalHariTelat(),
                            Tampilan.rupiah(b.totalDenda())});
                    }
                    return new HasilLaporan(jenis + " (acuan " + acuan + ")", kolom, baris);
                } else if ("Rekap Pengembalian".equals(jenis)) {
                    String[] kolom = {"ID Kembali", "ID Pinjam", "Petugas", "Tgl Kembali"};
                    String sql = "SELECT id_pengembalian, id_peminjaman, id_pengguna, tgl_kembali "
                               + "FROM pengembalian ORDER BY id_pengembalian DESC";
                    return new HasilLaporan(jenis, kolom, ambilBaris(sql, 4));
                } else {
                    String[] kolom = {
                        "ID Denda",
                        "ID Kembali",
                        "ID Pinjam",
                        "Hari Telat",
                        "Jumlah (Rp)",
                        "Status",
                        "Tgl Bayar"
                    };
                    String sql = "SELECT d.id_denda, d.id_pengembalian, pg.id_peminjaman, "
                               + "d.hari_telat, d.jumlah, d.status, d.tgl_bayar "
                               + "FROM denda d "
                               + "JOIN pengembalian pg ON pg.id_pengembalian = d.id_pengembalian "
                               + "ORDER BY d.id_denda DESC";
                    return new HasilLaporan(jenis, kolom, ambilBaris(sql, 7));
                }
            }

            @Override
            protected void done() {
                btnMuat.setEnabled(true);
                try {
                    HasilLaporan hasil = get();
                    snapshotTerakhir = hasil;
                    waktuMuatTerakhir = LocalDateTime.now();
                    modelTabel.setDataVector(hasil.rows.toArray(new Object[0][]), hasil.kolom);
                    btnPratinjau.setEnabled(!hasil.rows.isEmpty());
                    lblStatus.setText(hasil.rows.isEmpty()
                            ? "Tidak ada data laporan."
                            : "Menampilkan " + hasil.rows.size() + " baris.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    cause.printStackTrace();
                    btnPratinjau.setEnabled(snapshotTerakhir != null && !snapshotTerakhir.rows.isEmpty());
                    lblStatus.setText("Gagal memuat laporan.");
                    JOptionPane.showMessageDialog(
                        dialogParent(),
                        "Gagal memuat laporan: " + cause.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }

    private void bukaPratinjauDanCetak() {
        if (snapshotTerakhir == null || snapshotTerakhir.rows.isEmpty()) {
            JOptionPane.showMessageDialog(dialogParent(), "Tidak ada data laporan untuk dipratinjau.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        LaporanCetakPrintable printable = new LaporanCetakPrintable(
                Tampilan.NAMA_APLIKASI + " - " + snapshotTerakhir.jenis,
                "Petugas #" + idPetugas + "  |  Tanggal: " + waktuMuatTerakhir.format(FORMAT_TANGGAL),
                snapshotTerakhir.kolom,
                snapshotTerakhir.rows
        );
        PageFormat formatA4 = buatFormatA4();

        JDialog dialog = new JDialog(
                (JFrame) SwingUtilities.getWindowAncestor(panelKonten),
                "Pratinjau Laporan - " + snapshotTerakhir.jenis,
                true
        );
        Dimension layar = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        // Tinggi dibatasi layar supaya tombol di bawah tidak keluar layar.
        dialog.setSize(Math.min(780, layar.width - 40), Math.min(880, layar.height - 140));
        dialog.setLocationRelativeTo(dialogParent());
        dialog.setLayout(new BorderLayout(8, 8));

        final int[] halamanAktif = {0};
        final int totalHalaman = Math.max(1, printable.hitungTotalHalaman(formatA4));

        JLabel lblGambar = new JLabel("", SwingConstants.CENTER);
        lblGambar.setOpaque(true);
        lblGambar.setBackground(Color.DARK_GRAY);
        lblGambar.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblHalaman = new JLabel();
        JButton btnPrev = new JButton("< Sebelumnya");
        JButton btnNext = new JButton("Berikutnya >");
        JButton btnCetak = new JButton("Cetak PDF / Printer");
        JButton btnBatal = new JButton("Tutup");

        Runnable render = () -> {
            try {
                BufferedImage img = renderHalaman(printable, formatA4, halamanAktif[0], 1.2);
                lblGambar.setIcon(new ImageIcon(img));
                lblGambar.setText(null);
            } catch (PrinterException ex) {
                lblGambar.setIcon(null);
                lblGambar.setText("Gagal render pratinjau: " + ex.getMessage());
            }
            lblHalaman.setText("Halaman " + (halamanAktif[0] + 1) + " dari " + totalHalaman);
            btnPrev.setEnabled(halamanAktif[0] > 0);
            btnNext.setEnabled(halamanAktif[0] < totalHalaman - 1);
        };

        btnPrev.addActionListener(e -> {
            if (halamanAktif[0] > 0) {
                halamanAktif[0]--;
                render.run();
            }
        });
        btnNext.addActionListener(e -> {
            if (halamanAktif[0] < totalHalaman - 1) {
                halamanAktif[0]++;
                render.run();
            }
        });
        btnCetak.addActionListener(e -> {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName(snapshotTerakhir.jenis);
            PageFormat validFormat = job.validatePage(formatA4);
            job.setPrintable(printable, validFormat);
            if (!job.printDialog()) {
                lblStatus.setText("Pencetakan dibatalkan.");
                return;
            }
            try {
                job.print();
                lblStatus.setText("Laporan dikirim ke printer / PDF.");
                dialog.dispose();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dialog, "Gagal mencetak: " + ex.getMessage(),
                        "Error Cetak", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnBatal.addActionListener(e -> dialog.dispose());

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        nav.add(btnPrev);
        nav.add(lblHalaman);
        nav.add(btnNext);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        aksi.add(btnCetak);
        aksi.add(btnBatal);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(nav, BorderLayout.CENTER);
        bawah.add(aksi, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(lblGambar);
        

        render.run();
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(bawah, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private static PageFormat buatFormatA4() {
        double lebar = 595.0;
        double tinggi = 842.0;
        double margin = 36.0;
        Paper paper = new Paper();
        paper.setSize(lebar, tinggi);
        paper.setImageableArea(margin, margin, lebar - 2 * margin, tinggi - 2 * margin);
        PageFormat pf = new PageFormat();
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);
        return pf;
    }

    // Digambar 3x lebih besar lalu diperkecil halus, supaya teks tidak bergerigi di skala pecahan.
    private static BufferedImage renderHalaman(Printable printable, PageFormat pf, int pageIndex, double scale)
            throws PrinterException {
        double besar = scale * 3;
        int bw = (int) Math.round(pf.getWidth() * besar);
        int bh = (int) Math.round(pf.getHeight() * besar);
        BufferedImage img = new BufferedImage(bw, bh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, bw, bh);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.scale(besar, besar);
            printable.print(g, pf, pageIndex);
        } finally {
            g.dispose();
        }
        int w = (int) Math.round(pf.getWidth() * scale);
        int h = (int) Math.round(pf.getHeight() * scale);
        BufferedImage kecil = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = kecil.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(img, 0, 0, w, h, null);
        } finally {
            g2.dispose();
        }
        return kecil;
    }

    private List<Object[]> ambilBaris(String sql, int jumlahKolom) throws SQLException {
        List<Object[]> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDatabase.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object[] row = new Object[jumlahKolom];
                for (int i = 0; i < jumlahKolom; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                hasil.add(row);
            }
        }
        return hasil;
    }

    private static final class HasilLaporan {
        final String jenis;
        final String[] kolom;
        final List<Object[]> rows;

        HasilLaporan(String jenis, String[] kolom, List<Object[]> rows) {
            this.jenis = jenis;
            this.kolom = kolom;
            this.rows = rows;
        }
    }

    private static final class LaporanCetakPrintable implements Printable {
        private final String headline;
        private final String subInfo;
        private final String[] kolom;
        private final List<Object[]> rows;
        private int barisPerHalamanCache = 26;

        LaporanCetakPrintable(String headline, String subInfo, String[] kolom, List<Object[]> rows) {
            this.headline = headline;
            this.subInfo = subInfo;
            this.kolom = kolom;
            this.rows = rows;
        }

        private double[] hitungLebarKolom(Graphics2D g, Font fontHead, Font fontIsi, double lebarTotal) {
            double[] w = new double[kolom.length];
            java.awt.FontMetrics fmHead = g.getFontMetrics(fontHead);
            java.awt.FontMetrics fmIsi = g.getFontMetrics(fontIsi);
            double jumlah = 0;
            for (int c = 0; c < kolom.length; c++) {
                double maks = fmHead.stringWidth(kolom[c]);
                for (Object[] row : rows) {
                    String val = row[c] == null ? "-" : String.valueOf(row[c]);
                    maks = Math.max(maks, fmIsi.stringWidth(val.length() > 40 ? val.substring(0, 40) : val));
                }
                w[c] = maks + 12;
                jumlah += w[c];
            }
            double skala = lebarTotal / jumlah;
            for (int c = 0; c < w.length; c++) {
                w[c] *= skala;
            }
            return w;
        }

        private static String potong(Graphics2D g, String teks, double lebarMaks) {
            java.awt.FontMetrics fm = g.getFontMetrics();
            if (fm.stringWidth(teks) <= lebarMaks) {
                return teks;
            }
            String t = teks;
            while (t.length() > 1 && fm.stringWidth(t + "...") > lebarMaks) {
                t = t.substring(0, t.length() - 1);
            }
            return t + "...";
        }

        int hitungTotalHalaman(PageFormat pf) {
            double tinggiTersedia = pf.getImageableHeight() - 105;
            barisPerHalamanCache = Math.max(1, (int) (tinggiTersedia / 20));
            return Math.max(1, (int) Math.ceil((double) rows.size() / barisPerHalamanCache));
        }

        @Override
        public int print(Graphics graphics, PageFormat pf, int pageIndex) {
            int totalHalaman = hitungTotalHalaman(pf);
            if (pageIndex < 0 || pageIndex >= totalHalaman) {
                return NO_SUCH_PAGE;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.translate(pf.getImageableX(), pf.getImageableY());
                double lebar = pf.getImageableWidth();
                double y = 0;

                g.setColor(Color.BLACK);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
                g.drawString(headline, 0, (float) (y + 14));
                y += 20;

                g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
                g.drawString(subInfo + "  |  Total baris: " + rows.size(), 0, (float) (y + 10));
                y += 20;

                g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
                Font fontHead = new Font(Font.SANS_SERIF, Font.BOLD, 9);
                Font fontIsi = new Font(Font.SANS_SERIF, Font.PLAIN, 9).deriveFont(8.5f);

                double[] lebarKolom = hitungLebarKolom(g, fontHead, fontIsi, lebar);
                double[] kiri = new double[kolom.length + 1];
                for (int c = 0; c < kolom.length; c++) {
                    kiri[c + 1] = kiri[c] + lebarKolom[c];
                }

                int start = pageIndex * barisPerHalamanCache;
                int end = Math.min(rows.size(), start + barisPerHalamanCache);
                double yAtas = y;
                double yBawah = yAtas + 20 * (end - start + 1);

                g.setColor(new Color(230, 235, 242));
                g.fill(new Rectangle2D.Double(0, yAtas, lebar, 20));
                g.setColor(Color.BLACK);
                g.setFont(fontHead);
                for (int c = 0; c < kolom.length; c++) {
                    g.drawString(potong(g, kolom[c], lebarKolom[c] - 8), (float) (kiri[c] + 4), (float) (y + 13));
                }
                y += 20;

                g.setFont(fontIsi);
                for (int r = start; r < end; r++) {
                    Object[] row = rows.get(r);
                    for (int c = 0; c < kolom.length; c++) {
                        String val = row[c] == null ? "-" : String.valueOf(row[c]);
                        g.drawString(potong(g, val, lebarKolom[c] - 8), (float) (kiri[c] + 4), (float) (y + 13));
                    }
                    y += 20;
                }

                // Garis digambar sekali per posisi supaya tebalnya seragam.
                g.setColor(Color.BLACK);
                g.setStroke(new BasicStroke(0.8f));
                for (int k = 0; k <= end - start + 1; k++) {
                    g.draw(new Line2D.Double(0, yAtas + 20 * k, lebar, yAtas + 20 * k));
                }
                for (int c = 0; c <= kolom.length; c++) {
                    g.draw(new Line2D.Double(kiri[c], yAtas, kiri[c], yBawah));
                }

                String footer = "Halaman " + (pageIndex + 1) + " dari " + totalHalaman;
                Font fontFooter = new Font(Font.SANS_SERIF, Font.PLAIN, 9).deriveFont(8.5f);
                g.setFont(fontFooter);
                g.drawString(footer, 0, (float) (pf.getImageableHeight() - 4));
            } finally {
                g.dispose();
            }
            return PAGE_EXISTS;
        }
    }
}