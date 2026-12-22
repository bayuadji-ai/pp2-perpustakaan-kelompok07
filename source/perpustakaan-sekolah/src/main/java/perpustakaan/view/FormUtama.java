package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import perpustakaan.model.Pengguna;

public class FormUtama extends JFrame {

    public FormUtama(Pengguna pengguna) {
        super("Perpustakaan Sekolah - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("Perpustakaan Sekolah");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        judul.setForeground(Color.WHITE);
        JLabel info = new JLabel("Masuk sebagai " + pengguna.getNama() + " (" + pengguna.getRole() + ")");
        info.setForeground(Color.WHITE);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(33, 64, 107));
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));
        bar.add(judul, BorderLayout.WEST);
        bar.add(info, BorderLayout.EAST);

        JPanel menu = new JPanel(new GridLayout(0, 3, 16, 16));
        menu.add(tombol("Anggota", () -> new FormAnggota().setVisible(true)));
        menu.add(tombol("Buku", () -> new FormBuku().setVisible(true)));
        menu.add(tombol("Peminjaman", () -> new FormPeminjaman(pengguna.getId()).setVisible(true)));
        menu.add(tombol("Kategori", () -> new FormKategori(pengguna.getId()).setVisible(true)));
        menu.add(tombol("Pengembalian", () -> new FormPengembalian(pengguna.getId()).setVisible(true)));
        menu.add(tombol("Denda", () -> new FormDenda(pengguna.getId()).setVisible(true)));

        // GridBagLayout tanpa fill menaruh menu di tengah dengan ukuran aslinya, berapa pun lebar jendela.
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.add(menu);

        add(bar, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        setSize(820, 480);
        setMinimumSize(new Dimension(720, 420));
        setLocationRelativeTo(null);
    }

    private static JButton tombol(String teks, Runnable aksi) {
        JButton tombol = new JButton(teks);
        tombol.setFont(tombol.getFont().deriveFont(Font.BOLD, 15f));
        tombol.setPreferredSize(new Dimension(200, 100));
        tombol.addActionListener(e -> aksi.run());
        return tombol;
    }
}