package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import perpustakaan.model.Buku;
import perpustakaan.model.Kategori;
import perpustakaan.service.BukuService;

public class FormBuku extends JFrame {

    private final BukuService service = new BukuService();
    private final List<Buku> data = new ArrayList<>();
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[] {"ID", "Judul", "Pengarang", "Penerbit", "Tahun", "Kategori"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JTextField txtCari = new JTextField(24);
    private final JTextField txtJudul = new JTextField();
    private final JTextField txtPengarang = new JTextField();
    private final JTextField txtPenerbit = new JTextField();
    private final JTextField txtTahun = new JTextField();
    private final JComboBox<Kategori> cmbKategori = new JComboBox<>();
    private final JLabel lblEksemplar = new JLabel("Eksemplar: pilih buku di tabel");

    public FormBuku() {
        super("Manajemen Buku");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        tabel.setAutoCreateRowSorter(true);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });

        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan semua");
        btnCari.addActionListener(e -> muatBuku());
        txtCari.addActionListener(e -> muatBuku());
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            muatBuku();
        });
        JPanel atas = new JPanel();
        atas.add(new JLabel("Judul / pengarang:"));
        atas.add(txtCari);
        atas.add(btnCari);
        atas.add(btnSemua);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("Judul"));
        form.add(txtJudul);
        form.add(new JLabel("Pengarang"));
        form.add(txtPengarang);
        form.add(new JLabel("Penerbit"));
        form.add(txtPenerbit);
        form.add(new JLabel("Tahun terbit"));
        form.add(txtTahun);
        form.add(new JLabel("Kategori"));
        form.add(cmbKategori);
        form.add(lblEksemplar);

        JButton btnSimpan = new JButton("Simpan baru");
        JButton btnUbah = new JButton("Ubah terpilih");
        JButton btnKosongkan = new JButton("Kosongkan form");
        JButton btnEksemplar = new JButton("Tambah eksemplar");
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnKosongkan.addActionListener(e -> kosongkan());
        btnEksemplar.addActionListener(e -> tambahEksemplar());
        JPanel tombol = new JPanel();
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnKosongkan);
        tombol.add(btnEksemplar);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        setSize(860, 600);
        setLocationRelativeTo(null);

        kerjakan(service::daftarKategori, daftar -> {
            for (Kategori k : daftar) {
                cmbKategori.addItem(k);
            }
        });
        muatBuku();
    }

    private void muatBuku() {
        String kata = txtCari.getText();
        kerjakan(() -> service.cari(kata), hasil -> {
            data.clear();
            data.addAll(hasil);
            modelTabel.setRowCount(0);
            for (Buku b : hasil) {
                modelTabel.addRow(new Object[] {b.getId(), b.getJudul(), b.getPengarang(),
                    b.getPenerbit(), b.getTahunTerbit(), b.getNamaKategori()});
            }
        });
    }

    private void simpan() {
        Buku baru;
        try {
            baru = bangun(0);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kerjakan(() -> {
            service.simpan(baru);
            return null;
        }, hasil -> {
            kosongkan();
            muatBuku();
        });
    }

    private void ubah() {
        Buku lama = bukuTerpilih();
        if (lama == null) {
            JOptionPane.showMessageDialog(this, "Pilih buku di tabel dulu.", "Belum dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Buku diubah;
        try {
            diubah = bangun(lama.getId());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kerjakan(() -> {
            service.ubah(diubah);
            return null;
        }, hasil -> {
            kosongkan();
            muatBuku();
        });
    }

    private void tambahEksemplar() {
        Buku buku = bukuTerpilih();
        if (buku == null) {
            JOptionPane.showMessageDialog(this, "Pilih buku di tabel dulu.", "Belum dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String kode = JOptionPane.showInputDialog(this, "Kode eksemplar baru untuk \"" + buku.getJudul()
                + "\" (contoh: BK005-01):");
        if (kode == null) {
            return;
        }
        kerjakan(() -> {
            service.tambahEksemplar(buku.getId(), kode);
            return null;
        }, hasil -> perbaruiLabelEksemplar(buku));
    }

    private Buku bangun(int id) {
        Integer tahun = null;
        if (!txtTahun.getText().isBlank()) {
            try {
                tahun = Integer.valueOf(txtTahun.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Tahun terbit harus berupa angka.");
            }
        }
        Kategori kategori = (Kategori) cmbKategori.getSelectedItem();
        return new Buku(id, txtJudul.getText(), txtPengarang.getText(), txtPenerbit.getText(), tahun,
                kategori == null ? 0 : kategori.getId(), kategori == null ? null : kategori.getNama());
    }

    private Buku bukuTerpilih() {
        int baris = tabel.getSelectedRow();
        // Tabel bisa diurutkan, jadi indeks tampilan harus dikonversi ke indeks model.
        return baris < 0 ? null : data.get(tabel.convertRowIndexToModel(baris));
    }

    private void isiFormDariBaris() {
        Buku b = bukuTerpilih();
        if (b == null) {
            return;
        }
        txtJudul.setText(b.getJudul());
        txtPengarang.setText(b.getPengarang() == null ? "" : b.getPengarang());
        txtPenerbit.setText(b.getPenerbit() == null ? "" : b.getPenerbit());
        txtTahun.setText(b.getTahunTerbit() == null ? "" : String.valueOf(b.getTahunTerbit()));
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).getId() == b.getIdKategori()) {
                cmbKategori.setSelectedIndex(i);
            }
        }
        perbaruiLabelEksemplar(b);
    }

    private void perbaruiLabelEksemplar(Buku buku) {
        kerjakan(() -> service.hitungEksemplar(buku.getId()), jumlah -> lblEksemplar.setText(
                "Eksemplar: " + jumlah[0] + " (tersedia " + jumlah[1] + ")"));
    }

    private void kosongkan() {
        tabel.clearSelection();
        txtJudul.setText("");
        txtPengarang.setText("");
        txtPenerbit.setText("");
        txtTahun.setText("");
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        }
        lblEksemplar.setText("Eksemplar: pilih buku di tabel");
    }

    // Pekerjaan DB berjalan di luar EDT; hasilnya diproses kembali di EDT.
    private <T> void kerjakan(Callable<T> kerja, Consumer<T> selesai) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.call();
            }

            @Override
            protected void done() {
                try {
                    selesai.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause();
                    String pesan = sebab instanceof SQLException
                            ? "Gagal mengakses database: " + sebab.getMessage() : sebab.getMessage();
                    JOptionPane.showMessageDialog(FormBuku.this, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}