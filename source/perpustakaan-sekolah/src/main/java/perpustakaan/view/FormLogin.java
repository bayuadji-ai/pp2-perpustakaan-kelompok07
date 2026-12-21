package perpustakaan.view;

import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import perpustakaan.model.Pengguna;
import perpustakaan.service.AuthService;

public class FormLogin extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JButton btnMasuk = new JButton("Masuk");
    private final JLabel lblPesan = new JLabel(" ");

    public FormLogin() {
        super("Login Perpustakaan Sekolah");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel isi = new JPanel(new GridLayout(0, 1, 6, 6));
        isi.setBorder(new EmptyBorder(16, 16, 16, 16));
        isi.add(new JLabel("Username"));
        isi.add(txtUsername);
        isi.add(new JLabel("Password"));
        isi.add(txtPassword);
        isi.add(btnMasuk);
        isi.add(lblPesan);
        setContentPane(isi);

        btnMasuk.addActionListener(e -> masuk());
        txtPassword.addActionListener(e -> masuk());
        getRootPane().setDefaultButton(btnMasuk);
        pack();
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
                } catch (java.util.concurrent.ExecutionException e) {
                    lblPesan.setText("Gagal login: " + e.getCause().getMessage());
                }
            }
        }.execute();
    }
}