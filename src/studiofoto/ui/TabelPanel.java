package studiofoto.ui;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Supplier;

/** Panel tabel baca-saja serbaguna bergaya modern untuk menu Jadwal Sesi, Properti, Pelanggan, Paket Foto, dsb. */
public class TabelPanel extends JPanel implements Penyegar {
    private final DefaultTableModel model;
    private final Supplier<List<Object[]>> sumber;

    public TabelPanel(String judul, String[] kolom, Supplier<List<Object[]>> sumber, JButton... aksi) {
        this.sumber = sumber;
        setLayout(new BorderLayout(12, 14));
        setBackground(Tampilan.LATAR_HALAMAN);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(Tampilan.judul(judul), BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        for (JButton b : aksi) {
            kanan.add(b);
        }
        kanan.add(Tampilan.tombolSekunder("Segarkan", e -> segarkan()));
        atas.add(kanan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable tabel = new JTable(model);
        JScrollPane scroll = new JScrollPane(tabel);
        Tampilan.gayaTabel(tabel, scroll);

        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void segarkan() {
        try {
            List<Object[]> baris = sumber.get();
            model.setRowCount(0);
            for (Object[] b : baris) {
                model.addRow(b);
            }
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }
}
