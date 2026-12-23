package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import perpustakaan.model.Pengguna;
import perpustakaan.util.Tampilan;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.Point;
import java.awt.Window;

public class FormUtama extends JFrame {

    private final JPanel konten = new JPanel(new BorderLayout());
    private final JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 8));
    private final ButtonGroup grup = new ButtonGroup();
    private JFrame formAktif;

    public FormUtama(Pengguna pengguna) {
        super(Tampilan.NAMA_APLIKASI + " - Sistem Informasi Perpustakaan Sekolah");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel(Tampilan.NAMA_APLIKASI);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        judul.setForeground(Color.WHITE);
        JLabel info = new JLabel("Masuk sebagai " + pengguna.getNama() + " (" + pengguna.getRole() + ")");
        info.setForeground(Color.WHITE);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(33, 64, 107));
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));
        bar.add(judul, BorderLayout.WEST);
        bar.add(info, BorderLayout.EAST);

        menu("Anggota", () -> new FormAnggota());
        menu("Buku", () -> new FormBuku());
        menu("Peminjaman", () -> new FormPeminjaman(pengguna.getId()));
        menu("Kategori", () -> new FormKategori(pengguna.getId()));
        menu("Pengembalian", () -> new FormPengembalian(pengguna.getId()));
        menu("Denda", () -> new FormDenda(pengguna.getId()));

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY), new EmptyBorder(16, 12, 16, 12)));
        kiri.add(sidebar, BorderLayout.NORTH);
        JButton btnKeluar = new JButton("Logout");
        btnKeluar.addActionListener(e -> keluar());
        kiri.add(btnKeluar, BorderLayout.SOUTH);
        kiri.setPreferredSize(new Dimension(200, 0));

        JLabel sambutan = new JLabel("Selamat datang, " + pengguna.getNama() + "!", SwingConstants.CENTER);
        sambutan.setFont(sambutan.getFont().deriveFont(Font.BOLD, 26f));
        JLabel petunjuk = new JLabel("Pilih menu di sebelah kiri untuk mulai bekerja.", SwingConstants.CENTER);
        JPanel salam = new JPanel(new GridLayout(0, 1, 0, 8));
        salam.add(sambutan);
        salam.add(petunjuk);
        JPanel tengahSalam = new JPanel(new GridBagLayout());
        tengahSalam.add(salam);
        konten.add(tengahSalam, BorderLayout.CENTER);

        add(bar, BorderLayout.NORTH);
        add(kiri, BorderLayout.WEST);
        add(konten, BorderLayout.CENTER);
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);
    }

    private void jadikanPemilikDialog(JFrame form) {
        form.setUndecorated(true);
        form.setType(Window.Type.UTILITY);
        form.setFocusableWindowState(false);
        form.setSize(1, 1);
        Point p = konten.getLocationOnScreen();
        form.setLocation(p.x + konten.getWidth() / 2, p.y + konten.getHeight() / 2);
        form.setVisible(true);
    }

        private void keluar() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Keluar dari akun ini?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        if (formAktif != null) {
            formAktif.dispose();
        }
        new FormLogin().setVisible(true);
        dispose();
    }

    private void menu(String teks, Supplier<JFrame> pembuat) {
        JToggleButton tombol = new JToggleButton(teks);
        tombol.setFont(tombol.getFont().deriveFont(Font.BOLD, 14f));
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.setPreferredSize(new Dimension(0, 44));
        tombol.addActionListener(e -> {
            if (formAktif != null) {
                formAktif.dispose();
            }
            formAktif = pembuat.get();
            jadikanPemilikDialog(formAktif);
            Container isi = formAktif.getContentPane();
            formAktif.setContentPane(new JPanel());
            konten.removeAll();
            konten.add(isi, BorderLayout.CENTER);
            konten.revalidate();
            konten.repaint();
        });
        grup.add(tombol);
        sidebar.add(tombol);
    }
}