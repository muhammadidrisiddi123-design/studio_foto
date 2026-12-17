package studiofoto.ui;

import studiofoto.dto.BarisVerifikasi;
import studiofoto.model.Admin;
import studiofoto.service.PembayaranService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/** Daftar pembayaran yang menunggu verifikasi + tombol Verifikasi bergaya modern. */
public class VerifikasiPanel extends JPanel implements Penyegar {
    // Palet warna serasi (Clean Blue Desktop UI)
    private static final Color BIRU_UTAMA   = new Color(26, 115, 232);  // #1A73E8
    private static final Color BIRU_HOVER   = new Color(21, 93, 188);
    private static final Color BORDER_HALUS = new Color(208, 215, 222); // #D0D7DE
    private static final Color TEKS_GELAP   = new Color(17, 24, 39);    // #111827

    private final PembayaranService service = new PembayaranService();
    private final Admin admin;
    private final Runnable setelahVerifikasi;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Booking", "Pelanggan", "Jenis", "Jumlah", "Metode", "Tanggal bayar"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private List<BarisVerifikasi> data = new ArrayList<>();

    public VerifikasiPanel(Admin admin, Runnable setelahVerifikasi) {
        this.admin = admin;
        this.setelahVerifikasi = setelahVerifikasi;
        setLayout(new BorderLayout(0, 8));
        setOpaque(false);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);

        JLabel judul = new JLabel("Menunggu verifikasi");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 15));
        judul.setForeground(TEKS_GELAP);
        atas.add(judul, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);

        JButton btnVerifikasi = Tampilan.tombol("Verifikasi", e -> verifikasi());
        btnVerifikasi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnVerifikasi.setPreferredSize(new Dimension(110, 34));
        Tampilan.warnaiTombol(btnVerifikasi, BIRU_UTAMA, BIRU_HOVER, Color.WHITE);
        kanan.add(btnVerifikasi);

        atas.add(kanan, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tabel);
        Tampilan.gayaTabel(tabel, scroll);
        scroll.setBorder(new LineBorder(BORDER_HALUS, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        aturLebarKolom();
        add(scroll, BorderLayout.CENTER);
    }

    private void aturLebarKolom() {
        int[] lebar = {90, 170, 95, 135, 105, 175};
        for (int i = 0; i < lebar.length && i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    /** Dipanggil Dashboard yang sudah memegang datanya, agar tidak query dua kali. */
    public void tampilkan(List<BarisVerifikasi> baris) {
        data = baris;
        model.setRowCount(0);
        for (BarisVerifikasi b : baris) {
            String tgl = b.tanggalBayar.toString().replace('T', ' ');
            if (tgl.length() > 19) {
                tgl = tgl.substring(0, 19);
            }
            model.addRow(new Object[]{
                    b.kodeBooking(),
                    b.pelanggan,
                    b.jenis,
                    Tampilan.rupiah(b.jumlah),
                    b.metode,
                    tgl
            });
        }
    }

    @Override
    public void segarkan() {
        try {
            tampilkan(service.menungguVerifikasi());
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }

    private void verifikasi() {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            Tampilan.info(this, "Pilih satu pembayaran di tabel dulu.");
            return;
        }
        BarisVerifikasi b = data.get(i);
        String[] pilihan = {"Terima", "Tolak", "Batal"};
        int p = JOptionPane.showOptionDialog(
                this,
                b.kodeBooking() + " - " + b.pelanggan + "\n" + b.jenis + " " + Tampilan.rupiah(b.jumlah) + " via " + b.metode,
                "Verifikasi Pembayaran",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                pilihan,
                pilihan[0]
        );
        if (p != 0 && p != 1) return;
        try {
            service.verifikasi(b.idPembayaran, admin, p == 0);
            Tampilan.info(this, p == 0 ? "Pembayaran diterima." : "Pembayaran ditolak.");
            setelahVerifikasi.run();
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }
}
