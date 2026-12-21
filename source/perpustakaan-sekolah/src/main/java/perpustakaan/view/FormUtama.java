package perpustakaan.view;

import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import perpustakaan.model.Pengguna;

public class FormUtama extends JFrame {

    public FormUtama(Pengguna pengguna) {
        super("Perpustakaan Sekolah - " + pengguna.getNama() + " (" + pengguna.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel isi = new JPanel(new GridLayout(0, 1, 8, 8));
        isi.setBorder(new EmptyBorder(16, 16, 16, 16));
        isi.add(new JLabel("Menu", SwingConstants.CENTER));
        isi.add(tombol("Anggota", () -> new FormAnggota().setVisible(true)));
        isi.add(tombol("Buku", () -> new FormBuku().setVisible(true)));
        isi.add(tombol("Peminjaman", () -> new FormPeminjaman(pengguna.getId()).setVisible(true)));
        isi.add(tombol("Kategori", () -> new FormKategori(pengguna.getId()).setVisible(true)));
        isi.add(tombol("Pengembalian", () -> new FormPengembalian(pengguna.getId()).setVisible(true)));
        isi.add(tombol("Denda", () -> new FormDenda(pengguna.getId()).setVisible(true)));
        setContentPane(isi);

        setSize(320, 260);
        setLocationRelativeTo(null);
    }

    private static JButton tombol(String teks, Runnable aksi) {
        JButton tombol = new JButton(teks);
        tombol.addActionListener(e -> aksi.run());
        return tombol;
    }
}