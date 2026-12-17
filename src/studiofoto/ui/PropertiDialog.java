package studiofoto.ui;

import studiofoto.model.PemakaianProperti;
import studiofoto.model.Properti;
import studiofoto.service.BookingService;
import studiofoto.service.MasterService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Mencatat pemakaian dan pengembalian properti/backdrop untuk satu booking. */
public class PropertiDialog extends JDialog {
    private final BookingService service = new BookingService();
    private final MasterService master = new MasterService();
    private final int idBooking;
    private final JComboBox<Properti> cmbProperti = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Properti", "Jumlah", "Dikembalikan"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private List<PemakaianProperti> data = new ArrayList<>();

    public PropertiDialog(JFrame induk, int idBooking) {
        super(induk, String.format("Properti Booking BK%03d", idBooking), true);
        this.idBooking = idBooking;
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Properti:"));
        atas.add(cmbProperti);
        atas.add(new JLabel("Jumlah:"));
        atas.add(spJumlah);
        atas.add(Tampilan.tombol("Pakai", e -> pakai()));
        add(atas, BorderLayout.NORTH);

        tabel.setRowHeight(24);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(Tampilan.tombol("Kembalikan yang dipilih", e -> kembalikan()));
        bawah.add(Tampilan.tombol("Tutup", e -> dispose()));
        add(bawah, BorderLayout.SOUTH);

        muat();
        setSize(620, 380);
        setLocationRelativeTo(induk);
    }

    private void muat() {
        try {
            cmbProperti.removeAllItems();
            for (Properti p : master.daftarProperti()) cmbProperti.addItem(p);
            data = service.daftarPemakaian(idBooking);
            model.setRowCount(0);
            for (PemakaianProperti pm : data)
                model.addRow(new Object[]{pm.getProperti().getNamaProperti(), pm.getJumlah(),
                        pm.sudahKembali() ? pm.getWaktuKembali().toString().replace('T', ' ') : "belum"});
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }

    private void pakai() {
        Properti p = (Properti) cmbProperti.getSelectedItem();
        if (p == null) return;
        try {
            service.pakaiProperti(idBooking, p.getIdProperti(), (Integer) spJumlah.getValue());
            muat();
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }

    private void kembalikan() {
        int i = tabel.getSelectedRow();
        if (i < 0) { Tampilan.info(this, "Pilih baris pemakaian dulu."); return; }
        try {
            service.kembalikanProperti(idBooking, data.get(i).getProperti().getIdProperti());
            muat();
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }
}
