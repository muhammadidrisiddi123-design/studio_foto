package studiofoto.ui;

import studiofoto.dto.BarisJadwalHariIni;
import studiofoto.dto.RingkasanDashboard;
import studiofoto.model.Admin;
import studiofoto.service.DashboardService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public class DashboardPanel extends JPanel implements Penyegar {
    // Palet warna serasi (Clean Blue Desktop UI)
    private static final Color BG_HALAMAN     = new Color(244, 245, 247); // #F4F5F7
    private static final Color BIRU_UTAMA     = new Color(26, 115, 232);  // #1A73E8
    private static final Color BIRU_HOVER     = new Color(21, 93, 188);
    private static final Color BORDER_HALUS   = new Color(208, 215, 222); // #D0D7DE
    private static final Color TEKS_GELAP     = new Color(17, 24, 39);    // #111827
    private static final Color TEKS_ABU       = new Color(75, 85, 99);    // #4B5563

    private final DashboardService service = new DashboardService();
    private final JLabel lblHariIni = angka(), lblMenungguDp = angka(), lblMinggu = angka(), lblStok = angka();
    private final DefaultTableModel modelJadwal = new DefaultTableModel(
            new String[]{"Jam", "Pelanggan", "Paket", "Studio", "Fotografer"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final VerifikasiPanel verifikasi;

    public DashboardPanel(MainFrame utama, Admin admin) {
        setLayout(new BorderLayout(12, 18));
        setBackground(BG_HALAMAN);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // --- Header & 4 Kartu Ringkasan ---
        JPanel atas = new JPanel(new BorderLayout(0, 16));
        atas.setOpaque(false);

        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);

        JLabel lblJudulHalaman = Tampilan.judul("Dashboard");
        lblJudulHalaman.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudulHalaman.setForeground(TEKS_GELAP);
        baris.add(lblJudulHalaman, BorderLayout.WEST);

        JButton btnBookingBaru = Tampilan.tombol("+ Booking Baru", e -> utama.bukaFormBooking());
        btnBookingBaru.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBookingBaru.setPreferredSize(new Dimension(142, 36));
        Tampilan.warnaiTombol(btnBookingBaru, BIRU_UTAMA, BIRU_HOVER, Color.WHITE);
        baris.add(btnBookingBaru, BorderLayout.EAST);
        atas.add(baris, BorderLayout.NORTH);

        JPanel kartu = new JPanel(new GridLayout(1, 4, 14, 0));
        kartu.setOpaque(false);
        kartu.add(kartu("Booking hari ini", lblHariIni));
        kartu.add(kartu("Menunggu DP", lblMenungguDp));
        kartu.add(kartu("Sesi minggu ini", lblMinggu));
        kartu.add(kartu("Stok menipis", lblStok));
        atas.add(kartu, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        // --- Dua Tabel Utama: Jadwal Hari Ini & Menunggu Verifikasi ---
        JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 18));
        tengah.setOpaque(false);

        JPanel jadwal = new JPanel(new BorderLayout(0, 8));
        jadwal.setOpaque(false);
        JLabel j = new JLabel("Jadwal sesi hari ini");
        j.setFont(new Font("Segoe UI", Font.BOLD, 15));
        j.setForeground(TEKS_GELAP);
        jadwal.add(j, BorderLayout.NORTH);

        JTable t = new JTable(modelJadwal);
        JScrollPane scrollJadwal = new JScrollPane(t);
        Tampilan.gayaTabel(t, scrollJadwal);
        scrollJadwal.setBorder(new LineBorder(BORDER_HALUS, 1, true));
        scrollJadwal.getViewport().setBackground(Color.WHITE);
        jadwal.add(scrollJadwal, BorderLayout.CENTER);
        tengah.add(jadwal);

        verifikasi = new VerifikasiPanel(admin, utama::segarkanSemua);
        tengah.add(verifikasi);
        add(tengah, BorderLayout.CENTER);
    }

    private static JLabel angka() {
        JLabel l = new JLabel("0", SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 30));
        l.setForeground(TEKS_GELAP);
        return l;
    }

    private static JPanel kartu(String judul, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, BIRU_UTAMA),
                new CompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 0, BORDER_HALUS),
                        new EmptyBorder(14, 14, 14, 14)
                )
        ));

        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblJudul.setForeground(TEKS_ABU);

        p.add(lblJudul, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void segarkan() {
        try {
            RingkasanDashboard r = service.ringkasan();
            lblHariIni.setText(String.valueOf(r.bookingHariIni));
            lblMenungguDp.setText(String.valueOf(r.menungguDp));
            lblMinggu.setText(String.valueOf(r.sesiMingguIni));
            lblStok.setText(String.valueOf(r.stokMenipis));
            modelJadwal.setRowCount(0);
            for (BarisJadwalHariIni b : r.jadwalHariIni) {
                modelJadwal.addRow(new Object[]{b.jam, b.pelanggan, b.paket, b.studio, b.fotografer});
            }
            verifikasi.tampilkan(r.menungguVerifikasi);
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }
}
