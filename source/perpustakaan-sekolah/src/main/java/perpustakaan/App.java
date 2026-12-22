package perpustakaan;

import javax.swing.SwingUtilities;
import perpustakaan.view.FormLogin;
import perpustakaan.util.Tampilan;

public class App {
    public static void main(String[] args) {
        Tampilan.terapkan();
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}