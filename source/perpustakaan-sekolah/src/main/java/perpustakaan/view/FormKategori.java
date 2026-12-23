package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import perpustakaan.dao.KategoriDao;
import perpustakaan.dao.KategoriDaoJdbc;
import perpustakaan.model.Kategori;

public class FormKategori extends JFrame {

    private final KategoriDao kategoriDao;
    private final List<Kategori> data = new ArrayList<>();
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[] {"ID", "Nama Kategori"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JTextField txtNama = new JTextField(24);
    private final JButton btnSimpan = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnMuatUlang = new JButton("Muat ulang");
    private final JButton btnKosongkan = new JButton("Kosongkan");
    private final JPanel panelKonten;

    public FormKategori(int idPetugasLogin) {
        this(new KategoriDaoJdbc(), idPetugasLogin);
    }

    public FormKategori(KategoriDao kategoriDao, int idPetugasLogin) {
        super("Manajemen Kategori");
        if (idPetugasLogin <= 0) {
            throw new IllegalArgumentException("ID petugas login tidak valid.");
        }
        this.kategoriDao = kategoriDao;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(null);

        tabel.setAutoCreateRowSorter(true);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Kategori kategori = kategoriTerpilih();
                if (kategori != null) {
                    txtNama.setText(kategori.getNama());
                }
            }
        });

        this.panelKonten = bangunPanel();
        setContentPane(this.panelKonten);
        muatData();
    }

    public JPanel buatPanel() {
        return panelKonten;
    }

    private JPanel bangunPanel() {
        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Nama kategori:"), BorderLayout.WEST);
        form.add(txtNama, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnMuatUlang.addActionListener(e -> muatData());
        btnKosongkan.addActionListener(e -> kosongkan());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnMuatUlang);
        tombol.add(btnKosongkan);
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        JPanel konten = new JPanel(new BorderLayout());
        konten.add(new JScrollPane(tabel), BorderLayout.CENTER);
        konten.add(bawah, BorderLayout.SOUTH);
        return konten;
    }

    private Component dialogParent() {
        return isShowing() ? this : null;
    }

    private void muatData() {
        kerjakan(kategoriDao::cariSemua, hasil -> {
            data.clear();
            data.addAll(hasil);
            modelTabel.setRowCount(0);
            for (Kategori kategori : hasil) {
                modelTabel.addRow(new Object[] {kategori.getId(), kategori.getNama()});
            }
        });
    }

    private void simpan() {
        Kategori baru;
        try {
            baru = new Kategori(0, txtNama.getText());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(dialogParent(), e.getMessage(),
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kerjakan(() -> {
            kategoriDao.simpan(baru);
            return null;
        }, hasil -> {
            JOptionPane.showMessageDialog(dialogParent(), "Kategori berhasil ditambahkan.");
            kosongkan();
            muatData();
        });
    }

    private void ubah() {
        Kategori terpilih = kategoriTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(dialogParent(), "Pilih kategori di tabel dulu.",
                    "Belum dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Kategori perubahan;
        try {
            perubahan = new Kategori(terpilih.getId(), txtNama.getText());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(dialogParent(), e.getMessage(),
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kerjakan(() -> {
            kategoriDao.ubah(perubahan);
            return null;
        }, hasil -> {
            JOptionPane.showMessageDialog(dialogParent(), "Kategori berhasil diubah.");
            kosongkan();
            muatData();
        });
    }

    private void hapus() {
        Kategori terpilih = kategoriTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(dialogParent(), "Pilih kategori di tabel dulu.",
                    "Belum dipilih", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(dialogParent(),
                "Hapus kategori \"" + terpilih.getNama() + "\"?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        kerjakan(() -> {
            kategoriDao.hapus(terpilih.getId());
            return null;
        }, hasil -> {
            JOptionPane.showMessageDialog(dialogParent(), "Kategori berhasil dihapus.");
            kosongkan();
            muatData();
        });
    }

    private Kategori kategoriTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : data.get(tabel.convertRowIndexToModel(baris));
    }

    private void kosongkan() {
        tabel.clearSelection();
        txtNama.setText("");
    }

    private <T> void kerjakan(Callable<T> kerja, Consumer<T> selesai) {
        setOperasiAktif(true);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.call();
            }

            @Override
            protected void done() {
                try {
                    T hasil = get();
                    setOperasiAktif(false);
                    selesai.accept(hasil);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    setOperasiAktif(false);
                    JOptionPane.showMessageDialog(dialogParent(), e.getMessage(),
                            "Operasi terhenti", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException e) {
                    setOperasiAktif(false);
                    Throwable sebab = e.getCause();
                    String pesan = sebab instanceof SQLException
                            ? "Gagal mengakses database: " + sebab.getMessage() : sebab.getMessage();
                    JOptionPane.showMessageDialog(dialogParent(), pesan,
                            "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void setOperasiAktif(boolean aktif) {
        tabel.setEnabled(!aktif);
        txtNama.setEnabled(!aktif);
        btnSimpan.setEnabled(!aktif);
        btnUbah.setEnabled(!aktif);
        btnHapus.setEnabled(!aktif);
        btnMuatUlang.setEnabled(!aktif);
        btnKosongkan.setEnabled(!aktif);
    }
}