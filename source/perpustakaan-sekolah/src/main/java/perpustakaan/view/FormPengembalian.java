package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import perpustakaan.dao.DendaDao;
import perpustakaan.dao.DendaDaoJdbc;
import perpustakaan.dao.PengembalianDao;
import perpustakaan.dao.PengembalianDaoJdbc;
import perpustakaan.model.Denda;
import perpustakaan.model.Pengembalian;
import perpustakaan.service.PengembalianService;
import perpustakaan.util.Tampilan;

public class FormPengembalian extends JFrame {

    private final PengembalianService pengembalianService;
    private final PengembalianDao pengembalianDao;
    private final DendaDao dendaDao;
    private final JTextField txtIdPeminjaman = new JTextField(12);
    private final JTextField txtIdPetugas = new JTextField(12);
    private final JTextField txtTglKembali = new JTextField(12);
    private final JTextArea areaHasil = new JTextArea(8, 40);
    private final JPanel panelKonten;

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
        txtIdPetugas.setEditable(false);
        Tampilan.rapikanHasil(areaHasil);

        this.panelKonten = bangunPanel();
        setContentPane(this.panelKonten);
    }

    public JPanel buatPanel() {
        return panelKonten;
    }

    private JPanel bangunPanel() {
        JPanel panelInput = Tampilan.formIsian("Data pengembalian",
                new String[] {"ID Peminjaman", "ID Petugas", "Tanggal kembali (YYYY-MM-DD)"},
                new JComponent[] {txtIdPeminjaman, txtIdPetugas, txtTglKembali});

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

        JPanel konten = new JPanel(new BorderLayout(8, 8));
        konten.add(panelAtas, BorderLayout.NORTH);
        konten.add(scrollHasil, BorderLayout.CENTER);
        return konten;
    }

    private Component dialogParent() {
        return isShowing() ? this : null;
    }

    private void prosesPengembalian() {
        try {
            int idPeminjaman = Integer.parseInt(txtIdPeminjaman.getText().trim());
            int idPetugas = Integer.parseInt(txtIdPetugas.getText().trim());
            LocalDate tglKembali = LocalDate.parse(txtTglKembali.getText().trim());

            pengembalianService.prosesPengembalian(idPeminjaman, idPetugas, tglKembali);

            Denda denda = null;
            Pengembalian pengembalian = pengembalianDao.cariByIdPeminjaman(idPeminjaman);
            if (pengembalian != null) {
                denda = dendaDao.cariByIdPengembalian(pengembalian.getIdPengembalian());
            }

            StringBuilder sb = new StringBuilder();
            sb.append("PENGEMBALIAN BERHASIL\n");
            sb.append("---------------------\n");
            sb.append("ID peminjaman : ").append(idPeminjaman).append("\n");
            sb.append("Tgl kembali   : ").append(tglKembali).append("\n");

            if (denda == null) {
                sb.append("Denda         : tidak ada (tepat waktu)");
            } else {
                sb.append("Hari telat    : ").append(denda.getHariTelat()).append(" hari\n");
                sb.append("Nominal denda : ").append(Tampilan.rupiah(denda.getJumlah())).append("\n");
                sb.append("Status denda  : ").append(denda.getStatus());
            }

            areaHasil.setText(sb.toString());
            JOptionPane.showMessageDialog(dialogParent(), "Transaksi pengembalian berhasil diproses.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(dialogParent(), "ID Peminjaman dan ID Petugas harus berupa angka bulat.",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(dialogParent(), "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-20).",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException | IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(dialogParent(), ex.getMessage(),
                    "Gagal Memproses", JOptionPane.ERROR_MESSAGE);
        }
    }
}