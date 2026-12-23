package perpustakaan.util;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public final class Tampilan {

    public static final String NAMA_APLIKASI = "SiPerpus";

    private Tampilan() {
    }

    public static void terapkan() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
        }
    }

    public static void beriJarak(JFrame form) {
        ((JComponent) form.getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    public static void rapikanTabel(JTable tabel) {
        tabel.setRowHeight(26);
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setReorderingAllowed(false);
    }

    public static JPanel formIsian(String judul, String[] label, JComponent[] isi) {
        JPanel panel = new JPanel(new GridBagLayout());
        if (judul != null) {
            panel.setBorder(BorderFactory.createTitledBorder(judul));
        }
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < label.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            panel.add(new JLabel(label[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add(isi[i], c);
        }
        return panel;
    }
}