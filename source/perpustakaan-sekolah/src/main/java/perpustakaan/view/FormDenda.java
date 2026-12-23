package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import perpustakaan.model.Denda;
import perpustakaan.model.StatusDenda;
import perpustakaan.service.DendaService;

public class FormDenda extends JFrame {

    private final DendaService dendaService;
    private final DefaultTableModel tableModel;
    private final JTable tabelDenda;
    private final JCheckBox chkHanyaBelumLunas = new JCheckBox("Hanya Belum Lunas", true);
    private final JTextField txtIdPetugas = new JTextField(8);
    private final JTextField txtTglBayar = new JTextField(11);
    private final JButton btnMuatUlang = new JButton("Muat Ulang");
    private final JButton btnLunasi = new JButton("Lunasi Denda Terpilih");
    private final JPanel panelKonten;

    public FormDenda() {
        this(new DendaService(), 1);
    }

    public FormDenda(int idPetugasLogin) {
        this(new DendaService(), idPetugasLogin);
    }

    public FormDenda(DendaService dendaService, int idPetugasLogin) {
        super("Form Pembayaran Denda");
        this.dendaService = dendaService;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 420);
        setLocationRelativeTo(null);

        txtIdPetugas.setText(String.valueOf(idPetugasLogin));
        txtIdPetugas.setEditable(false);
        txtTglBayar.setText(LocalDate.now().toString());

        String[] kolom = {"ID Denda", "ID Pengembalian", "Hari Telat", "Jumlah (Rp)", "Status", "Tgl Bayar", "ID Petugas"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelDenda = new JTable(tableModel);

        btnMuatUlang.addActionListener(e -> muatDataDenda());
        chkHanyaBelumLunas.addActionListener(e -> muatDataDenda());
        btnLunasi.addActionListener(e -> prosesPelunasan());

        this.panelKonten = bangunPanel();
        setContentPane(this.panelKonten);
        muatDataDenda();
    }

    public JPanel buatPanel() {
        return panelKonten;
    }

    private JPanel bangunPanel() {
        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelAtas.add(chkHanyaBelumLunas);
        panelAtas.add(btnMuatUlang);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBawah.add(new JLabel("ID Petugas:"));
        panelBawah.add(txtIdPetugas);
        panelBawah.add(new JLabel("Tgl Bayar:"));
        panelBawah.add(txtTglBayar);
        panelBawah.add(btnLunasi);

        JPanel konten = new JPanel(new BorderLayout());
        konten.add(panelAtas, BorderLayout.NORTH);
        konten.add(new JScrollPane(tabelDenda), BorderLayout.CENTER);
        konten.add(panelBawah, BorderLayout.SOUTH);
        return konten;
    }

    private Component dialogParent() {
        return isShowing() ? this : null;
    }

    private void setKontrolAktif(boolean aktif) {
        btnMuatUlang.setEnabled(aktif);
        btnLunasi.setEnabled(aktif);
        chkHanyaBelumLunas.setEnabled(aktif);
    }

    private void muatDataDenda() {
        boolean hanyaBelumLunas = chkHanyaBelumLunas.isSelected();
        setKontrolAktif(false);

        new SwingWorker<List<Denda>, Void>() {
            @Override
            protected List<Denda> doInBackground() throws SQLException {
                return hanyaBelumLunas
                        ? dendaService.ambilDendaBelumLunas()
                        : dendaService.ambilSemuaDenda();
            }

            @Override
            protected void done() {
                setKontrolAktif(true);
                try {
                    List<Denda> daftar = get();
                    tableModel.setRowCount(0);
                    for (Denda d : daftar) {
                        tableModel.addRow(new Object[]{
                                d.getIdDenda(),
                                d.getIdPengembalian(),
                                d.getHariTelat(),
                                d.getJumlah(),
                                d.getStatus().name(),
                                d.getTglBayar() != null ? d.getTglBayar().toString() : "-",
                                d.getIdPengguna() != null ? d.getIdPengguna() : "-"
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(dialogParent(),
                            "Gagal memuat data denda: " + cause.getMessage(),
                            "Error Database", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void prosesPelunasan() {
        int barisTerpilih = tabelDenda.getSelectedRow();
        if (barisTerpilih < 0) {
            JOptionPane.showMessageDialog(dialogParent(), "Pilih baris denda pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idDenda = (int) tableModel.getValueAt(barisTerpilih, 0);
        String statusStr = String.valueOf(tableModel.getValueAt(barisTerpilih, 4));
        if (StatusDenda.LUNAS.name().equalsIgnoreCase(statusStr)) {
            JOptionPane.showMessageDialog(dialogParent(), "Denda #" + idDenda + " sudah berstatus LUNAS.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        final int idPetugas;
        final LocalDate tglBayar;
        try {
            idPetugas = Integer.parseInt(txtIdPetugas.getText().trim());
            tglBayar = LocalDate.parse(txtTglBayar.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(dialogParent(), "ID Petugas harus berupa angka bulat.",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(dialogParent(), "Format tanggal bayar harus YYYY-MM-DD.",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setKontrolAktif(false);
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws SQLException {
                return dendaService.bayarDenda(idDenda, tglBayar, idPetugas);
            }

            @Override
            protected void done() {
                setKontrolAktif(true);
                try {
                    boolean berhasil = get();
                    if (berhasil) {
                        JOptionPane.showMessageDialog(dialogParent(),
                                "Denda #" + idDenda + " berhasil dilunasi.");
                    } else {
                        JOptionPane.showMessageDialog(dialogParent(),
                                "Pelunasan gagal (mungkin sudah lunas atau data berubah).",
                                "Gagal", JOptionPane.WARNING_MESSAGE);
                    }
                    muatDataDenda();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(dialogParent(), cause.getMessage(),
                            "Error Pelunasan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}