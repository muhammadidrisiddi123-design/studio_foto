package studiofoto.ui;

import studiofoto.model.Pelanggan;
import studiofoto.service.MasterService;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;

/** Form kecil tambah pelanggan (dipakai di form booking dan menu Pelanggan). */
public final class DialogPelanggan {
    private DialogPelanggan() { }

    /** @return pelanggan yang tersimpan, atau null bila dibatalkan / gagal. */
    public static Pelanggan tampilkan(Component induk) {
        JTextField nama = new JTextField(20), telp = new JTextField(20), email = new JTextField(20);
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Nama")); p.add(nama);
        p.add(new JLabel("No. telepon")); p.add(telp);
        p.add(new JLabel("Email (opsional)")); p.add(email);
        if (JOptionPane.showConfirmDialog(induk, p, "Pelanggan Baru", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        try {
            return new MasterService().simpanPelanggan(nama.getText(), telp.getText(), email.getText());
        } catch (RuntimeException e) {
            Tampilan.error(induk, e);
            return null;
        }
    }
}
