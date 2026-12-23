package perpustakaan.view;

import perpustakaan.dao.LaporanDao;
import perpustakaan.dao.LaporanDao.BarisLaporanKeterlambatanKelas;
import perpustakaan.dao.LaporanDao.BarisLaporanPeriode;
import perpustakaan.dao.LaporanDaoJdbc;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FormLaporan extends JFrame {

    private static final String JENIS_PERIODE = "Peminjaman per Periode";
    private static final String JENIS_KELAS = "Keterlambatan per Kelas";

    private final LaporanDao laporanDao;
    private final int idPetugas;
    private final JComboBox<String> cmbJenisLaporan = new JComboBox<>(
            new String[]{JENIS_PERIODE, JENIS_KELAS}
    );
    private final JTextField txtTglMulai = new JTextField(10);
    private final JTextField txtTglSelesai = new JTextField(10);
    private final JTextField txtTanggalAcuan = new JTextField(10);
    private final JCheckBox chkSertakanBelumKembali = new JCheckBox("Sertakan Belum Kembali");
    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JTable tabelLaporan = new JTable(tableModel);
    private final JLabel lblRingkasan = new JLabel("Total: -");
    private final JButton btnTampilkan = new JButton("Tampilkan");
    private final JButton btnPratinjau = new JButton("Pratinjau");
    private final JButton btnCetak = new JButton("Cetak");

    private String judulLaporanAktif = "";
    private String parameterAktif = "";
    private String ringkasanAktif = "";

    public FormLaporan() {
        this(1, new LaporanDaoJdbc());
    }

    public FormLaporan(int idPetugas) {
        this(idPetugas, new LaporanDaoJdbc());
    }

    public FormLaporan(int idPetugas, LaporanDao laporanDao) {
        super("Form Laporan Perpustakaan");
        this.idPetugas = idPetugas;
        this.laporanDao = laporanDao;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);

        LocalDate hariIni = LocalDate.now();
        txtTglMulai.setText(hariIni.withDayOfMonth(1).toString());
        txtTglSelesai.setText(hariIni.toString());
        txtTanggalAcuan.setText(hariIni.toString());

        cmbJenisLaporan.addActionListener(e -> perbaruiVisibilitasFilter());
        btnTampilkan.addActionListener(e -> muatLaporan());
        btnPratinjau.addActionListener(e -> tampilkanPratinjau());
        btnCetak.addActionListener(e -> cetakLaporan());

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelFilter.add(new JLabel("Jenis:"));
        panelFilter.add(cmbJenisLaporan);
        panelFilter.add(new JLabel("Dari:"));
        panelFilter.add(txtTglMulai);
        panelFilter.add(new JLabel("Sampai:"));
        panelFilter.add(txtTglSelesai);
        panelFilter.add(new JLabel("Acuan:"));
        panelFilter.add(txtTanggalAcuan);
        panelFilter.add(chkSertakanBelumKembali);
        panelFilter.add(btnTampilkan);

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.add(lblRingkasan, BorderLayout.WEST);

        JPanel panelAksiCetak = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        panelAksiCetak.add(btnPratinjau);
        panelAksiCetak.add(btnCetak);
        panelBawah.add(panelAksiCetak, BorderLayout.EAST);

        setLayout(new BorderLayout(6, 6));
        add(panelFilter, BorderLayout.NORTH);
        add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        perbaruiVisibilitasFilter();
        muatLaporan();
    }

    private void setKontrolAktif(boolean aktif) {
        cmbJenisLaporan.setEnabled(aktif);
        txtTglMulai.setEnabled(aktif && JENIS_PERIODE.equals(cmbJenisLaporan.getSelectedItem()));
        txtTglSelesai.setEnabled(aktif && JENIS_PERIODE.equals(cmbJenisLaporan.getSelectedItem()));
        txtTanggalAcuan.setEnabled(aktif && !JENIS_PERIODE.equals(cmbJenisLaporan.getSelectedItem()));
        chkSertakanBelumKembali.setEnabled(aktif && !JENIS_PERIODE.equals(cmbJenisLaporan.getSelectedItem()));
        btnTampilkan.setEnabled(aktif);
        btnPratinjau.setEnabled(aktif);
        btnCetak.setEnabled(aktif);
    }

    private void perbaruiVisibilitasFilter() {
        boolean isPeriode = JENIS_PERIODE.equals(cmbJenisLaporan.getSelectedItem());
        txtTglMulai.setEnabled(isPeriode);
        txtTglSelesai.setEnabled(isPeriode);
        txtTanggalAcuan.setEnabled(!isPeriode);
        chkSertakanBelumKembali.setEnabled(!isPeriode);
    }

    private void muatLaporan() {
        boolean isPeriode = JENIS_PERIODE.equals(cmbJenisLaporan.getSelectedItem());

        try {
            if (isPeriode) {
                LocalDate mulai = LocalDate.parse(txtTglMulai.getText().trim());
                LocalDate selesai = LocalDate.parse(txtTglSelesai.getText().trim());
                setKontrolAktif(false);

                new SwingWorker<List<BarisLaporanPeriode>, Void>() {
                    @Override
                    protected List<BarisLaporanPeriode> doInBackground() throws SQLException {
                        return laporanDao.ambilPeminjamanPerPeriode(mulai, selesai);
                    }

                    @Override
                    protected void done() {
                        setKontrolAktif(true);
                        try {
                            List<BarisLaporanPeriode> data = get();
                            tableModel.setDataVector(
                                    new Object[0][0],
                                    new Object[]{"ID Pinjam", "Anggota", "Tipe", "Tgl Pinjam", "Jatuh Tempo", "Tgl Kembali", "Status", "Denda (Rp)"}
                            );

                            BigDecimal totalDenda = BigDecimal.ZERO;
                            for (BarisLaporanPeriode baris : data) {
                                tableModel.addRow(new Object[]{
                                        baris.idPeminjaman(),
                                        baris.namaAnggota(),
                                        baris.tipeAnggota(),
                                        baris.tglPinjam(),
                                        baris.tglJatuhTempo(),
                                        baris.tglKembali() != null ? baris.tglKembali() : "-",
                                        baris.statusKembali(),
                                        baris.nominalDenda()
                                });
                                totalDenda = totalDenda.add(baris.nominalDenda());
                            }

                            judulLaporanAktif = "LAPORAN PEMINJAMAN PER PERIODE";
                            parameterAktif = "Petugas ID: " + idPetugas + " | Periode: " + mulai + " s/d " + selesai;
                            ringkasanAktif = "Jumlah Transaksi: " + data.size() + " | Total Denda: Rp " + totalDenda;
                            lblRingkasan.setText("  " + ringkasanAktif);
                        } catch (Exception ex) {
                            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                            JOptionPane.showMessageDialog(FormLaporan.this, "Gagal memuat laporan: " + cause.getMessage(),
                                    "Error Laporan", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            } else {
                LocalDate acuan = LocalDate.parse(txtTanggalAcuan.getText().trim());
                boolean sertakan = chkSertakanBelumKembali.isSelected();
                setKontrolAktif(false);

                new SwingWorker<List<BarisLaporanKeterlambatanKelas>, Void>() {
                    @Override
                    protected List<BarisLaporanKeterlambatanKelas> doInBackground() throws SQLException {
                        return laporanDao.ambilKeterlambatanPerKelas(acuan, sertakan);
                    }

                    @Override
                    protected void done() {
                        setKontrolAktif(true);
                        try {
                            List<BarisLaporanKeterlambatanKelas> data = get();
                            tableModel.setDataVector(
                                    new Object[0][0],
                                    new Object[]{"Kelas / Kelompok", "Jumlah Transaksi Telat", "Total Hari Telat", "Total Denda (Rp)"}
                            );

                            int totalTransaksi = 0;
                            BigDecimal totalDenda = BigDecimal.ZERO;
                            for (BarisLaporanKeterlambatanKelas baris : data) {
                                tableModel.addRow(new Object[]{
                                        baris.labelKelas(),
                                        baris.jumlahTransaksiTelat(),
                                        baris.totalHariTelat(),
                                        baris.totalDenda()
                                });
                                totalTransaksi += baris.jumlahTransaksiTelat();
                                totalDenda = totalDenda.add(baris.totalDenda());
                            }

                            judulLaporanAktif = "LAPORAN KETERLAMBATAN PER KELAS";
                            parameterAktif = "Petugas ID: " + idPetugas + " | Tanggal Acuan: " + acuan
                                    + " | Termasuk Belum Kembali: " + (sertakan ? "Ya" : "Tidak");
                            ringkasanAktif = "Total Transaksi Terlambat: " + totalTransaksi + " | Total Denda: Rp " + totalDenda;
                            lblRingkasan.setText("  " + ringkasanAktif);
                        } catch (Exception ex) {
                            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                            JOptionPane.showMessageDialog(FormLaporan.this, "Gagal memuat laporan: " + cause.getMessage(),
                                    "Error Laporan", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }.execute();
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String bangunTeksLaporan() {
        StringBuilder sb = new StringBuilder();
        sb.append(judulLaporanAktif).append("\n");
        sb.append(parameterAktif).append("\n");
        sb.append("--------------------------------------------------------------------\n");

        int jumlahKolom = tableModel.getColumnCount();
        for (int c = 0; c < jumlahKolom; c++) {
            sb.append(tableModel.getColumnName(c));
            if (c < jumlahKolom - 1) {
                sb.append(" | ");
            }
        }
        sb.append("\n--------------------------------------------------------------------\n");

        for (int r = 0; r < tableModel.getRowCount(); r++) {
            for (int c = 0; c < jumlahKolom; c++) {
                sb.append(tableModel.getValueAt(r, c));
                if (c < jumlahKolom - 1) {
                    sb.append(" | ");
                }
            }
            sb.append("\n");
        }

        sb.append("--------------------------------------------------------------------\n");
        sb.append(ringkasanAktif).append("\n");
        return sb.toString();
    }

    private void tampilkanPratinjau() {
        JDialog dialog = new JDialog(this, "Pratinjau Cetak", true);
        dialog.setSize(720, 480);
        dialog.setLocationRelativeTo(this);

        JTextArea areaPratinjau = new JTextArea(bangunTeksLaporan());
        areaPratinjau.setEditable(false);
        areaPratinjau.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JButton btnCetakDariPratinjau = new JButton("Cetak");
        btnCetakDariPratinjau.addActionListener(e -> cetakLaporan());

        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dialog.dispose());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnCetakDariPratinjau);
        panelTombol.add(btnTutup);

        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(areaPratinjau), BorderLayout.CENTER);
        dialog.add(panelTombol, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void cetakLaporan() {
        String isiCetak = bangunTeksLaporan();
        String[] barisCetak = isiCetak.split("\\R");

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(judulLaporanAktif.isBlank() ? "Laporan Perpustakaan" : judulLaporanAktif);

        Printable printable = new Printable() {
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
                Graphics2D g2d = (Graphics2D) graphics;
                g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                g2d.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));

                int tinggiBaris = g2d.getFontMetrics().getHeight();
                int barisPerHalaman = Math.max(1, (int) (pageFormat.getImageableHeight() / tinggiBaris));
                int totalHalaman = (int) Math.ceil((double) barisCetak.length / barisPerHalaman);

                if (pageIndex < 0 || pageIndex >= totalHalaman) {
                    return NO_SUCH_PAGE;
                }

                int mulaiBaris = pageIndex * barisPerHalaman;
                int akhirBaris = Math.min(barisCetak.length, mulaiBaris + barisPerHalaman);
                int y = tinggiBaris;

                for (int i = mulaiBaris; i < akhirBaris; i++) {
                    g2d.drawString(barisCetak[i], 0, y);
                    y += tinggiBaris;
                }

                return PAGE_EXISTS;
            }
        };

        job.setPrintable(printable);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage(),
                        "Error Cetak", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}