package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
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
import perpustakaan.model.Anggota;
import perpustakaan.model.Guru;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;
import perpustakaan.service.AnggotaService;

public class FormAnggota extends JFrame {

    private static final String SISWA = "Siswa";
    private static final String GURU = "Guru";

    private final AnggotaService service = new AnggotaService();
    private final List<Anggota> data = new ArrayList<>();
    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new Object[] {"ID", "No Induk", "Nama", "Tipe", "Kelas", "Status", "Tgl Daftar"}, 0) {
        @Override
        public boolean isCellEditable(int baris, int kolom) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel);
    private final JTextField txtNoInduk = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbTipe = new JComboBox<>(new String[] {SISWA, GURU});
    private final JTextField txtKelas = new JTextField();
    private final JComboBox<StatusAnggota> cmbStatus = new JComboBox<>(StatusAnggota.values());

    public FormAnggota() {
        super("Manajemen Anggota");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        tabel.setAutoCreateRowSorter(true);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });
        cmbTipe.addActionListener(e -> txtKelas.setEnabled(SISWA.equals(cmbTipe.getSelectedItem())));

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(new EmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("No Induk (NIS/NIP)"));
        form.add(txtNoInduk);
        form.add(new JLabel("Nama"));
        form.add(txtNama);
        form.add(new JLabel("Tipe"));
        form.add(cmbTipe);
        form.add(new JLabel("Kelas (siswa)"));
        form.add(txtKelas);
        form.add(new JLabel("Status"));
        form.add(cmbStatus);

        JButton btnSimpan = new JButton("Simpan baru");
        JButton btnUbah = new JButton("Ubah terpilih");
        JButton btnKosongkan = new JButton("Kosongkan form");
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnKosongkan.addActionListener(e -> kosongkan());
        JPanel tombol = new JPanel();
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnKosongkan);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        setSize(760, 520);
        setLocationRelativeTo(null);
        muatData();
    }

    private void muatData() {
        kerjakan(service::daftar, hasil -> {
            data.clear();
            data.addAll(hasil);
            modelTabel.setRowCount(0);
            for (Anggota a : hasil) {
                boolean siswa = a instanceof Siswa;
                modelTabel.addRow(new Object[] {a.getId(), a.getNoInduk(), a.getNama(),
                    siswa ? SISWA : GURU, siswa ? ((Siswa) a).getKelas() : "-",
                    a.getStatus(), a.getTglDaftar()});
            }
        });
    }

    private void simpan() {
        Anggota baru;
        try {
            baru = bangun(0, txtNoInduk.getText(), LocalDate.now());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kerjakan(() -> {
            service.daftarkan(baru);
            return null;
        }, hasil -> {
            kosongkan();
            muatData();
        });
    }

    private void ubah() {
        Anggota lama = anggotaTerpilih();
        if (lama == null) {
            JOptionPane.showMessageDialog(this, "Pilih anggota di tabel dulu.", "Belum dipilih",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Anggota diubah;
        try {
            // Nomor induk, tipe, dan tanggal daftar tidak boleh berubah.
            diubah = bangun(lama.getId(), lama.getNoInduk(), lama.getTglDaftar());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        kerjakan(() -> {
            service.perbarui(diubah);
            return null;
        }, hasil -> {
            kosongkan();
            muatData();
        });
    }

    private Anggota bangun(int id, String noInduk, LocalDate tglDaftar) {
        StatusAnggota status = (StatusAnggota) cmbStatus.getSelectedItem();
        if (SISWA.equals(cmbTipe.getSelectedItem())) {
            return new Siswa(id, noInduk, txtNama.getText(), txtKelas.getText(), status, tglDaftar);
        }
        return new Guru(id, noInduk, txtNama.getText(), status, tglDaftar);
    }

    private Anggota anggotaTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : data.get(tabel.convertRowIndexToModel(baris));
    }

    private void isiFormDariBaris() {
        Anggota a = anggotaTerpilih();
        if (a == null) {
            return;
        }
        boolean siswa = a instanceof Siswa;
        txtNoInduk.setText(a.getNoInduk());
        txtNoInduk.setEnabled(false);
        txtNama.setText(a.getNama());
        cmbTipe.setSelectedItem(siswa ? SISWA : GURU);
        cmbTipe.setEnabled(false);
        txtKelas.setText(siswa ? ((Siswa) a).getKelas() : "");
        cmbStatus.setSelectedItem(a.getStatus());
    }

    private void kosongkan() {
        tabel.clearSelection();
        txtNoInduk.setText("");
        txtNoInduk.setEnabled(true);
        txtNama.setText("");
        cmbTipe.setSelectedItem(SISWA);
        cmbTipe.setEnabled(true);
        txtKelas.setText("");
        cmbStatus.setSelectedItem(StatusAnggota.AKTIF);
    }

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
                    JOptionPane.showMessageDialog(FormAnggota.this, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}