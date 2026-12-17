package perpustakaan.view;

import perpustakaan.dao.DendaDao;
import perpustakaan.dao.DendaDaoJdbc;
import perpustakaan.dao.PengembalianDao;
import perpustakaan.dao.PengembalianDaoJdbc;
import perpustakaan.model.Denda;
import perpustakaan.model.Pengembalian;
import perpustakaan.service.PengembalianService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class FormPengembalian extends JFrame {

    private final PengembalianService pengembalianService;
    private final PengembalianDao pengembalianDao;
    private final DendaDao dendaDao;
    private final JTextField txtIdPeminjaman = new JTextField(12);
    private final JTextField txtIdPetugas = new JTextField(12);
    private final JTextField txtTglKembali = new JTextField(12);
    private final JTextArea areaHasil = new JTextArea(8, 40);

    public FormPengembalian() {
        this(new PengembalianService(), new PengembalianDaoJdbc(), new DendaDaoJdbc(), 1);
    }

    public FormPengembalian(int idPetugasLogin) {
        this(new PengembalianService(), new PengembalianDaoJdbc(), new DendaDaoJdbc(), idPetugasLogin);
    }

    public FormPengembalian(PengembalianService pengembalianService, int idPetugasLogin) {
        this(pengembalianService, new PengembalianDaoJdbc(), new DendaDaoJdbc(), idPetugasLogin);
    }

    public FormPengembalian(PengembalianService pengembalianService,
                            PengembalianDao pengembalianDao,
                            DendaDao dendaDao,
                            int idPetugasLogin) {
        super("Form Pengembalian Buku");
        this.pengembalianService = pengembalianService;
        this.pengembalianDao = pengembalianDao;
        this.dendaDao = dendaDao;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 340);
        setLocationRelativeTo(null);

        txtIdPetugas.setText(String.valueOf(idPetugasLogin));
        txtTglKembali.setText(LocalDate.now().toString());
        areaHasil.setEditable(false);

        JPanel panelInput = new JPanel(new GridLayout(3, 2, 8, 8));
        panelInput.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        panelInput.add(new JLabel("ID Peminjaman:"));
        panelInput.add(txtIdPeminjaman);
        panelInput.add(new JLabel("ID Petugas (id_pengguna):"));
        panelInput.add(txtIdPetugas);
        panelInput.add(new JLabel("Tanggal Kembali (YYYY-MM-DD):"));
        panelInput.add(txtTglKembali);

        JButton btnProses = new JButton("Proses Pengembalian");
        JButton btnBersihkan = new JButton("Bersihkan");

        btnProses.addActionListener(e -> prosesPengembalian());
        btnBersihkan.addActionListener(e -> {
            txtIdPeminjaman.setText("");
            txtTglKembali.setText(LocalDate.now().toString());
            areaHasil.setText("");
        });

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTombol.add(btnBersihkan);
        panelTombol.add(btnProses);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelInput, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        JScrollPane scrollHasil = new JScrollPane(areaHasil);
        scrollHasil.setBorder(BorderFactory.createTitledBorder("Status & Rincian Transaksi"));

        setLayout(new BorderLayout(8, 8));
        add(panelAtas, BorderLayout.NORTH);
        add(scrollHasil, BorderLayout.CENTER);
    }

    private void prosesPengembalian() {
        try {
            int idPeminjaman = Integer.parseInt(txtIdPeminjaman.getText().trim());
            int idPetugas = Integer.parseInt(txtIdPetugas.getText().trim());
            LocalDate tglKembali = LocalDate.parse(txtTglKembali.getText().trim());

            PengembalianService.HasilPengembalian hasil =
                    pengembalianService.prosesPengembalian(idPeminjaman, idPetugas, tglKembali);

            Denda denda = null;
            Pengembalian pengembalian = pengembalianDao.cariByIdPeminjaman(idPeminjaman);
            if (pengembalian != null) {
                denda = dendaDao.cariByIdPengembalian(pengembalian.getIdPengembalian());
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Pengembalian BERHASIL.\n");
            sb.append("ID Peminjaman : ").append(idPeminjaman).append("\n");
            sb.append("Tgl Kembali   : ").append(tglKembali).append("\n");
            if (hasil != null) {
                sb.append("Ringkasan     : ").append(hasil).append("\n");
            }

            if (denda == null) {
                sb.append("Status Denda  : Tepat waktu / tidak ada denda.");
            } else {
                sb.append("Hari Telat    : ").append(denda.getHariTelat()).append(" hari\n");
                sb.append("Nominal Denda : Rp ").append(denda.getJumlah()).append("\n");
                sb.append("Status Denda  : ").append(denda.getStatus());
            }

            areaHasil.setText(sb.toString());
            JOptionPane.showMessageDialog(this, "Transaksi pengembalian berhasil diproses.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Peminjaman dan ID Petugas harus berupa angka bulat.",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-20).",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException | IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Gagal Memproses", JOptionPane.ERROR_MESSAGE);
        }
    }
}