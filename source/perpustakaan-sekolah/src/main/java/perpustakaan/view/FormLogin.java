package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import perpustakaan.model.Pengguna;
import perpustakaan.service.AuthService;
import perpustakaan.util.Tampilan;

public class FormLogin extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JButton btnMasuk = new JButton("Masuk");
    private final JLabel lblPesan = new JLabel(" ");

    public FormLogin() {
        super(Tampilan.NAMA_APLIKASI + " - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel(Tampilan.NAMA_APLIKASI);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        JPanel atas = new JPanel(new GridLayout(0, 1, 0, 4));
        atas.add(judul);
        atas.add(new JLabel("Sistem Informasi Perpustakaan Sekolah"));
        atas.add(new JLabel("Selamat datang! Silakan masuk untuk melanjutkan."));
                
        JPanel isian = Tampilan.formIsian(null, new String[] {"Username", "Password"},
                new JComponent[] {txtUsername, txtPassword});

        lblPesan.setForeground(new Color(180, 30, 30));
        JPanel bawah = new JPanel(new GridLayout(0, 1, 0, 8));
        bawah.add(btnMasuk);
        bawah.add(lblPesan);

        JPanel kartu = new JPanel(new BorderLayout(0, 12));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY), new EmptyBorder(24, 28, 24, 28)));
        kartu.add(atas, BorderLayout.NORTH);
        kartu.add(isian, BorderLayout.CENTER);
        kartu.add(bawah, BorderLayout.SOUTH);

        // GridBagLayout tanpa fill menaruh kartu di tengah dengan ukuran aslinya, berapa pun lebar jendela.
        JPanel tengah = new JPanel(new GridBagLayout());
        tengah.add(kartu);
        setContentPane(tengah);

        btnMasuk.addActionListener(e -> masuk());
        txtPassword.addActionListener(e -> masuk());
        getRootPane().setDefaultButton(btnMasuk);
        setSize(560, 420);
        setMinimumSize(new Dimension(480, 380));
        setLocationRelativeTo(null);
    }

    private void masuk() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        btnMasuk.setEnabled(false);
        lblPesan.setText("Memeriksa...");

        // Query DB dijalankan di luar EDT supaya jendela tidak membeku.
        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws SQLException {
                return authService.login(username, password);
            }

            @Override
            protected void done() {
                btnMasuk.setEnabled(true);
                try {
                    Pengguna pengguna = get();
                    if (pengguna == null) {
                        lblPesan.setText("Username atau password salah.");
                        return;
                    }
                    new FormUtama(pengguna).setVisible(true);
                    dispose();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    lblPesan.setText("Gagal login: " + e.getCause().getMessage());
                }
            }
        }.execute();
    }
}