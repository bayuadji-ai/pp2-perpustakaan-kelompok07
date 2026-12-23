package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import perpustakaan.util.KoneksiDatabase;
import perpustakaan.util.Tampilan;

public class FormLaporan extends JFrame {

    private final int idPetugas;

    private final JComboBox<String> cmbJenisLaporan = new JComboBox<>(new String[] {
        "Rekap Denda",
        "Rekap Pengembalian"
    });
    private final JButton btnMuat = new JButton("Muat Laporan");
    private final JButton btnCetak = new JButton("Cetak");
    private final JLabel lblStatus = new JLabel("Siap.");
    private final DefaultTableModel modelTabel = new DefaultTableModel();
    private final JTable tabelLaporan = new JTable(modelTabel);
    private final JPanel panelKonten;

    public FormLaporan(int idPetugas) {
        super(Tampilan.NAMA_APLIKASI + " - Laporan");
        this.idPetugas = idPetugas;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        btnMuat.addActionListener(e -> muatLaporan());
        btnCetak.addActionListener(e -> cetakTabel());

        this.panelKonten = bangunPanel();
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
        panelAtas.add(btnCetak);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBawah.setBorder(new EmptyBorder(4, 8, 4, 8));
        panelBawah.add(lblStatus);

        JPanel konten = new JPanel(new BorderLayout(0, 8));
        konten.setBorder(new EmptyBorder(12, 12, 12, 12));
        konten.add(panelAtas, BorderLayout.NORTH);
        konten.add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);
        konten.add(panelBawah, BorderLayout.SOUTH);
        return konten;
    }

    private void muatLaporan() {
        final String jenis = (String) cmbJenisLaporan.getSelectedItem();
        btnMuat.setEnabled(false);
        lblStatus.setText("Memuat data (Petugas #" + idPetugas + ")...");

        new SwingWorker<HasilLaporan, Void>() {
            @Override
            protected HasilLaporan doInBackground() throws SQLException {
                if ("Rekap Pengembalian".equals(jenis)) {
                    String[] kolom = {"ID Kembali", "ID Pinjam", "Petugas", "Tgl Kembali"};
                    String sql = "SELECT id_pengembalian, id_peminjaman, id_pengguna, tgl_kembali "
                               + "FROM pengembalian ORDER BY id_pengembalian DESC";
                    return new HasilLaporan(kolom, ambilBaris(sql, 4));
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
                    return new HasilLaporan(kolom, ambilBaris(sql, 7));
                }
            }

            @Override
            protected void done() {
                btnMuat.setEnabled(true);
                try {
                    HasilLaporan hasil = get();
                    modelTabel.setDataVector(
                        hasil.rows.toArray(new Object[0][]),
                        hasil.kolom
                    );
                    lblStatus.setText("Menampilkan " + hasil.rows.size() + " baris.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    cause.printStackTrace();
                    lblStatus.setText("Gagal memuat laporan.");
                    JOptionPane.showMessageDialog(
                        FormLaporan.this,
                        "Gagal memuat laporan: " + cause.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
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

    private void cetakTabel() {
        try {
            boolean selesai = tabelLaporan.print();
            lblStatus.setText(selesai ? "Cetak selesai." : "Cetak dibatalkan.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                "Gagal mencetak: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static final class HasilLaporan {
        final String[] kolom;
        final List<Object[]> rows;

        HasilLaporan(String[] kolom, List<Object[]> rows) {
            this.kolom = kolom;
            this.rows = rows;
        }
    }
}