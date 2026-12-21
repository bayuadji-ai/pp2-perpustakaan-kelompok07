package perpustakaan;

import javax.swing.SwingUtilities;
import perpustakaan.view.FormLogin;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}