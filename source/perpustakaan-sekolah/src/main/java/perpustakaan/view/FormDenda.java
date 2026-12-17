// Dibantu oleh Claude (Anthropic) untuk menyesuaikan pelunasan denda di FormDenda.
package perpustakaan.view;

import perpustakaan.model.Denda;
import perpustakaan.model.StatusDenda;
import perpustakaan.service.DendaService;
import perpustakaan.util.KoneksiDatabase;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FormDenda extends JFrame {

    private final DendaService dendaService;
    private final DefaultTableModel tableModel;
    private final JTable tabelDenda;
    private final JCheckBox chkHanyaBelumLunas = new JCheckBox("Hanya Belum Lunas", true);
    private final JTextField txtIdPetugas = new JTextField(8);
    private final JTextField txtTglBayar = new JTextField(11);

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
        txtTglBayar.setText(LocalDate.now().toString());

        String[] kolom = {"ID Denda", "ID Pengembalian", "Hari Telat", "Jumlah (Rp)", "Status", "Tgl Bayar", "ID Petugas"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelDenda = new JTable(tableModel);

        JButton btnMuatUlang = new JButton("Muat Ulang");
        JButton btnLunasi = new JButton("Lunasi Denda Terpilih");

        btnMuatUlang.addActionListener(e -> muatDataDenda());
        chkHanyaBelumLunas.addActionListener(e -> muatDataDenda());
        btnLunasi.addActionListener(e -> prosesPelunasan());

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelAtas.add(chkHanyaBelumLunas);
        panelAtas.add(btnMuatUlang);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBawah.add(new JLabel("ID Petugas:"));
        panelBawah.add(txtIdPetugas);
        panelBawah.add(new JLabel("Tgl Bayar:"));
        panelBawah.add(txtTglBayar);
        panelBawah.add(btnLunasi);

        setLayout(new BorderLayout());
        add(panelAtas, BorderLayout.NORTH);
        add(new JScrollPane(tabelDenda), BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        muatDataDenda();
    }

    private void muatDataDenda() {
        try {
            tableModel.setRowCount(0);
            List<Denda> daftar = chkHanyaBelumLunas.isSelected()
                    ? dendaService.ambilDendaBelumLunas()
                    : dendaService.ambilSemuaDenda();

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
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data denda: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesPelunasan() {
        int barisTerpilih = tabelDenda.getSelectedRow();
        if (barisTerpilih < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris denda pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idDenda = (int) tableModel.getValueAt(barisTerpilih, 0);
        String statusStr = String.valueOf(tableModel.getValueAt(barisTerpilih, 4));
        if (StatusDenda.LUNAS.name().equalsIgnoreCase(statusStr)) {
            JOptionPane.showMessageDialog(this, "Denda #" + idDenda + " sudah berstatus LUNAS.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            int idPetugas = Integer.parseInt(txtIdPetugas.getText().trim());
            LocalDate tglBayar = LocalDate.parse(txtTglBayar.getText().trim());

            String sql = "UPDATE denda SET status = ?, tgl_bayar = ?, id_pengguna = ? "
                    + "WHERE id_denda = ? AND status <> ?";
            try (Connection conn = KoneksiDatabase.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, StatusDenda.LUNAS.name());
                ps.setDate(2, Date.valueOf(tglBayar));
                ps.setInt(3, idPetugas);
                ps.setInt(4, idDenda);
                ps.setString(5, StatusDenda.LUNAS.name());

                int terupdate = ps.executeUpdate();
                if (terupdate > 0) {
                    JOptionPane.showMessageDialog(this, "Denda #" + idDenda + " berhasil dilunasi.");
                } else {
                    JOptionPane.showMessageDialog(this, "Pelunasan gagal (mungkin sudah lunas atau data berubah).",
                            "Gagal", JOptionPane.WARNING_MESSAGE);
                }
                muatDataDenda();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Petugas harus berupa angka bulat.",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal bayar harus YYYY-MM-DD.",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error Pelunasan", JOptionPane.ERROR_MESSAGE);
        }
    }
}