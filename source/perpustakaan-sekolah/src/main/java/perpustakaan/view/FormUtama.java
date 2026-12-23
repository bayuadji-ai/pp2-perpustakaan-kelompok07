package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import perpustakaan.model.Pengguna;
import perpustakaan.util.Tampilan;

public class FormUtama extends JFrame {

    private final Pengguna pengguna;
    private final JPanel panelKonten = new JPanel(new BorderLayout());

    public FormUtama(Pengguna pengguna) {
        super(Tampilan.NAMA_APLIKASI + " - Sistem Informasi Perpustakaan Sekolah");
        this.pengguna = pengguna;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel header = buatHeader();
        JPanel sidebar = buatSidebar();

        tampilkanBeranda();

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(sidebar, BorderLayout.WEST);
        root.add(panelKonten, BorderLayout.CENTER);

        setContentPane(root);
        setSize(980, 600);
        setMinimumSize(new Dimension(820, 500));
        setLocationRelativeTo(null);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 62, 108));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel judul = new JLabel(Tampilan.NAMA_APLIKASI);
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));

        String nama = (pengguna != null && pengguna.getNama() != null) ? pengguna.getNama() : "Pengguna";
        String role = (pengguna != null && pengguna.getRole() != null) ? pengguna.getRole().name() : "USER";
        JLabel infoUser = new JLabel("Masuk sebagai " + nama + " (" + role + ")");
        infoUser.setForeground(new Color(220, 232, 245));

        header.add(judul, BorderLayout.WEST);
        header.add(infoUser, BorderLayout.EAST);
        return header;
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Color.LIGHT_GRAY),
                new EmptyBorder(12, 12, 12, 12)));

        JButton btnAnggota = buatTombolMenu("Anggota");
        JButton btnBuku = buatTombolMenu("Buku");
        JButton btnPeminjaman = buatTombolMenu("Peminjaman");
        JButton btnKategori = buatTombolMenu("Kategori");
        JButton btnPengembalian = buatTombolMenu("Pengembalian");
        JButton btnDenda = buatTombolMenu("Denda");
        JButton btnLaporan = buatTombolMenu("Laporan");
        JButton btnLogout = buatTombolMenu("Logout");

        btnAnggota.addActionListener(e -> tampilkanPlaceholder("Anggota"));
        btnBuku.addActionListener(e -> tampilkanPlaceholder("Buku"));
        btnPeminjaman.addActionListener(e -> tampilkanPlaceholder("Peminjaman"));
        btnKategori.addActionListener(e -> tampilkanPlaceholder("Kategori"));
        btnPengembalian.addActionListener(e -> tampilkanPlaceholder("Pengembalian"));
        btnDenda.addActionListener(e -> tampilkanPlaceholder("Denda"));
        btnLaporan.addActionListener(e -> bukaFormLaporan());
        btnLogout.addActionListener(e -> logout());

        JButton[] menuUtama = {
            btnAnggota, btnBuku, btnPeminjaman,
            btnKategori, btnPengembalian, btnDenda, btnLaporan
        };
        for (JButton btn : menuUtama) {
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(8));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);
        return sidebar;
    }

    private JButton buatTombolMenu(String teks) {
        JButton btn = new JButton(teks);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void tampilkanBeranda() {
        String nama = (pengguna != null && pengguna.getNama() != null) ? pengguna.getNama() : "Pengguna";
        JLabel sapaan = new JLabel("Selamat datang, " + nama + "!", SwingConstants.CENTER);
        sapaan.setFont(sapaan.getFont().deriveFont(Font.BOLD, 22f));

        JLabel sub = new JLabel("Pilih menu di sebelah kiri untuk mulai bekerja.", SwingConstants.CENTER);
        sub.setForeground(Color.DARK_GRAY);

        JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 6));
        tengah.add(sapaan);
        tengah.add(sub);

        setKonten(tengah);
    }

    private void tampilkanPlaceholder(String namaMenu) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        panel.add(new JLabel("Modul " + namaMenu + " aktif. Gunakan form/panel yang sudah terpasang di proyek."));
        setKonten(panel);
    }

    private void bukaFormLaporan() {
        int idPetugas = 0;
        if (pengguna != null) {
            try {
                var method = pengguna.getClass().getMethod("getIdPengguna");
                Object val = method.invoke(pengguna);
                if (val instanceof Number num) {
                    idPetugas = num.intValue();
                }
            } catch (ReflectiveOperationException ignored) {
                idPetugas = 0;
            }
        }
        FormLaporan formLaporan = new FormLaporan(idPetugas);
        formLaporan.setVisible(true);
    }

    private void logout() {
        dispose();
    }

    private void setKonten(JPanel panelBaru) {
        panelKonten.removeAll();
        panelKonten.add(panelBaru, BorderLayout.CENTER);
        panelKonten.revalidate();
        panelKonten.repaint();
    }
}