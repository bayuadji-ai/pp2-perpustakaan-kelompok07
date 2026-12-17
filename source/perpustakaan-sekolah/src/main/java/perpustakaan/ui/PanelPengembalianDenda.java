package perpustakaan.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import perpustakaan.dao.PengembalianDao.InfoPeminjamanAktif;
import perpustakaan.model.Denda;
import perpustakaan.service.DendaService;
import perpustakaan.service.PengembalianService;
import perpustakaan.service.PengembalianService.HasilPengembalian;

public class PanelPengembalianDenda extends JPanel {

    private final PengembalianService pengembalianService;
    private final DendaService dendaService;
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private final JTextField txtIdPeminjaman = new JTextField(10);
    private final JTextField txtIdPetugas = new JTextField("1", 10);
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().toString(), 12);

    private final DefaultTableModel modelAktif = new DefaultTableModel(
            new Object[]{"ID Pinjam", "Anggota", "Jatuh Tempo", "Jml Eksemplar"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelAktif = new JTable(modelAktif);

    private final JTextField txtIdDenda = new JTextField(10);
    private final JTextField txtJumlahBayar = new JTextField(12);
    private final JTextField txtTglBayar = new JTextField(LocalDate.now().toString(), 12);

    private final DefaultTableModel modelDenda = new DefaultTableModel(
            new Object[]{"ID Denda", "ID Kembali", "Hari Telat", "Jumlah", "Status", "Tgl Bayar"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelDenda = new JTable(modelDenda);

    public PanelPengembalianDenda() {
        this(new PengembalianService(), new DendaService());
    }

    public PanelPengembalianDenda(PengembalianService pengembalianService, DendaService dendaService) {
        this.pengembalianService = pengembalianService;
        this.dendaService = dendaService;
        initComponents();
        muatSemuaData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Pengembalian Buku", buatPanelPengembalian());
        tabbedPane.addTab("Daftar & Bayar Denda", buatPanelDenda());
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buatPanelPengembalian() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("ID Peminjaman:"), gbc);
        gbc.gridx = 1;
        form.add(txtIdPeminjaman, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("ID Petugas:"), gbc);
        gbc.gridx = 3;
        form.add(txtIdPetugas, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Tgl Kembali (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        form.add(txtTglKembali, gbc);

        JButton btnProses = new JButton("Proses Pengembalian");
        JButton btnRefresh = new JButton("Refresh Data");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnProses);
        aksi.add(btnRefresh);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 2;
        form.add(aksi, gbc);

        tabelAktif.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelAktif.getSelectedRow();
                if (baris >= 0) {
                    txtIdPeminjaman.setText(String.valueOf(modelAktif.getValueAt(baris, 0)));
                }
            }
        });

        btnProses.addActionListener(e -> prosesPengembalian());
        btnRefresh.addActionListener(e -> muatSemuaData());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelAktif), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelDenda() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("ID Denda:"), gbc);
        gbc.gridx = 1;
        form.add(txtIdDenda, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Jumlah Bayar:"), gbc);
        gbc.gridx = 3;
        form.add(txtJumlahBayar, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Tgl Bayar (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        form.add(txtTglBayar, gbc);

        JButton btnBayar = new JButton("Bayar Denda");
        JButton btnMuatUlang = new JButton("Refresh Denda");
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(btnBayar);
        aksi.add(btnMuatUlang);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 2;
        form.add(aksi, gbc);

        tabelDenda.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelDenda.getSelectedRow();
                if (baris >= 0) {
                    txtIdDenda.setText(String.valueOf(modelDenda.getValueAt(baris, 0)));
                }
            }
        });

        btnBayar.addActionListener(e -> prosesBayarDenda());
        btnMuatUlang.addActionListener(e -> muatSemuaData());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelDenda), BorderLayout.CENTER);
        return panel;
    }

    private void prosesPengembalian() {
        try {
            int idPeminjaman = Integer.parseInt(txtIdPeminjaman.getText().trim());
            int idPetugas = Integer.parseInt(txtIdPetugas.getText().trim());
            LocalDate tglKembali = LocalDate.parse(txtTglKembali.getText().trim());

            HasilPengembalian hasil = pengembalianService.prosesPengembalian(idPeminjaman, idPetugas, tglKembali);
            String pesan = "Pengembalian berhasil (ID: " + hasil.idPengembalian + ").";
            if (hasil.denda != null) {
                pesan += "\nTerlambat " + hasil.denda.getHariTelat() + " hari."
                        + "\nDenda: " + rupiahFormat.format(hasil.denda.getJumlah())
                        + " (" + hasil.denda.getStatus() + ")";
            } else {
                pesan += "\nTidak ada denda keterlambatan.";
            }
            JOptionPane.showMessageDialog(this, pesan, "Sukses", JOptionPane.INFORMATION_MESSAGE);
            txtIdPeminjaman.setText("");
            muatSemuaData();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Peminjaman dan ID Petugas harus berupa angka.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses pengembalian: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesBayarDenda() {
        try {
            int idDenda = Integer.parseInt(txtIdDenda.getText().trim());
            int jumlahBayar = Integer.parseInt(txtJumlahBayar.getText().trim());
            LocalDate tglBayar = LocalDate.parse(txtTglBayar.getText().trim());

            boolean sukses = dendaService.bayarDenda(idDenda, tglBayar, jumlahBayar);
            if (sukses) {
                JOptionPane.showMessageDialog(this, "Pembayaran denda berhasil dicatat.",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                txtIdDenda.setText("");
                txtJumlahBayar.setText("");
                muatSemuaData();
            } else {
                JOptionPane.showMessageDialog(this, "Denda tidak ditemukan atau sudah lunas.",
                        "Info", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Denda dan Jumlah Bayar harus berupa angka.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membayar denda: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void muatSemuaData() {
        try {
            modelAktif.setRowCount(0);
            List<InfoPeminjamanAktif> daftarAktif = pengembalianService.ambilPeminjamanAktif();
            for (InfoPeminjamanAktif info : daftarAktif) {
                int jmlEksemplar = info.idEksemplarList != null ? info.idEksemplarList.size() : 0;
                modelAktif.addRow(new Object[]{
                    info.idPeminjaman,
                    info.namaAnggota,
                    info.tglJatuhTempo,
                    jmlEksemplar
                });
            }
        } catch (Exception ex) {
            modelAktif.setRowCount(0);
        }

        try {
            modelDenda.setRowCount(0);
            List<Denda> daftarDenda = dendaService.ambilSemuaDenda();
            for (Denda d : daftarDenda) {
                BigDecimal jml = d.getJumlah() != null ? d.getJumlah() : BigDecimal.ZERO;
                modelDenda.addRow(new Object[]{
                    d.getIdDenda(),
                    d.getIdPengembalian(),
                    d.getHariTelat(),
                    rupiahFormat.format(jml),
                    d.getStatus(),
                    d.getTglBayar()
                });
            }
        } catch (Exception ex) {
            modelDenda.setRowCount(0);
        }
    }
}