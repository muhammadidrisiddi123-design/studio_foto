package studiofoto.ui;

import studiofoto.dto.BarisBooking;
import studiofoto.model.Admin;
import studiofoto.model.Fotografer;
import studiofoto.model.PaketFoto;
import studiofoto.model.Pelanggan;
import studiofoto.model.Properti;
import studiofoto.model.Studio;
import studiofoto.service.BookingService;
import studiofoto.service.MasterService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Jendela utama: sidebar modern dengan ikon kamera + panel isi (CardLayout). */
public class MainFrame extends JFrame {
    private static final Color BIRU_AKTIF_LATAR = new Color(224, 242, 254); // Sky 100
    private static final Color BIRU_HOVER_LATAR = new Color(240, 249, 255); // Sky 50
    private static final Color BIRU_AKTIF_TEKS  = new Color(2, 132, 199);   // Sky 600

    private final Admin admin;
    private final MasterService master = new MasterService();
    private final BookingService bookingService = new BookingService();
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Map<String, Penyegar> panel = new LinkedHashMap<>();
    private final Map<String, JButton> tombolMenu = new LinkedHashMap<>();

    private String aktif = "Dashboard";

    public MainFrame(Admin admin) {
        super("Studio Foto - Sistem Manajemen Studio Foto");
        this.admin = admin;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1140, 700);
        setLocationRelativeTo(null);

        isi.setBackground(Tampilan.LATAR_HALAMAN);

        tambah("Dashboard", new DashboardPanel(this, admin));
        tambah("Booking", new BookingPanel(this, admin));
        tambah("Jadwal Sesi", new TabelPanel("Jadwal Sesi",
                new String[]{"Tanggal", "Jam", "Fotografer", "Studio", "Pelanggan", "Status"}, this::dataJadwal));
        tambah("Pembayaran", new VerifikasiPanelBungkus(admin));
        tambah("Properti", new TabelPanel("Properti",
                new String[]{"ID", "Nama", "Kategori", "Stok total", "Stok tersedia"}, this::dataProperti));

        JButton tambahPelanggan = Tampilan.tombolBiruMuda("+ Pelanggan", e -> {
            if (DialogPelanggan.tampilkan(this) != null) panel.get("Pelanggan").segarkan();
        });
        tambah("Pelanggan", new TabelPanel("Pelanggan",
                new String[]{"ID", "Nama", "No. telepon", "Email"}, this::dataPelanggan, tambahPelanggan));
        tambah("Paket Foto", new TabelPanel("Paket Foto",
                new String[]{"ID", "Nama paket", "Jenis", "Durasi (jam)", "Tarif dasar"}, this::dataPaket));
        tambah("Fotografer & Studio", new TabelPanel("Fotografer & Studio",
                new String[]{"Jenis", "Nama", "Keterangan"}, this::dataFotograferStudio));

        // --- Sidebar Kiri Modern ---
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tampilan.GARIS_HALUS),
                new EmptyBorder(20, 14, 18, 14)
        ));

        // Header Brand: Ikon Kamera + Judul Studio Foto
        JPanel headerBrand = new JPanel();
        headerBrand.setLayout(new BoxLayout(headerBrand, BoxLayout.X_AXIS));
        headerBrand.setOpaque(false);
        headerBrand.setBorder(new EmptyBorder(0, 4, 18, 4));

        headerBrand.add(buatIkonKameraMini());
        headerBrand.add(Box.createHorizontalStrut(10));

        JPanel teksBrand = new JPanel();
        teksBrand.setLayout(new BoxLayout(teksBrand, BoxLayout.Y_AXIS));
        teksBrand.setOpaque(false);

        JLabel logo = new JLabel("Studio Foto");
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 18f));
        logo.setForeground(Tampilan.TEKS_UTAMA);
        teksBrand.add(logo);

        JLabel subLogo = new JLabel("Sistem Manajemen");
        subLogo.setFont(subLogo.getFont().deriveFont(Font.PLAIN, 11.5f));
        subLogo.setForeground(Tampilan.TEKS_REDUP);
        teksBrand.add(subLogo);

        headerBrand.add(teksBrand);
        sidebar.add(headerBrand, BorderLayout.NORTH);

        // Daftar Menu Navigasi Flat
        JPanel daftarMenu = new JPanel();
        daftarMenu.setLayout(new BoxLayout(daftarMenu, BoxLayout.Y_AXIS));
        daftarMenu.setOpaque(false);
        daftarMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tampilan.GARIS_HALUS),
                new EmptyBorder(14, 0, 0, 0)
        ));

        for (String nama : panel.keySet()) {
            JButton b = buatTombolMenu(nama);
            tombolMenu.put(nama, b);
            daftarMenu.add(b);
            daftarMenu.add(Box.createVerticalStrut(4));
        }
        sidebar.add(daftarMenu, BorderLayout.CENTER);

        // Footer Sidebar: Info Admin + Tombol Keluar
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tampilan.GARIS_HALUS),
                new EmptyBorder(14, 2, 0, 2)
        ));

        JLabel lblMasukSebagai = new JLabel("Masuk sebagai");
        lblMasukSebagai.setFont(lblMasukSebagai.getFont().deriveFont(Font.PLAIN, 11f));
        lblMasukSebagai.setForeground(Tampilan.TEKS_REDUP);
        lblMasukSebagai.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(lblMasukSebagai);
        footer.add(Box.createVerticalStrut(2));

        JLabel lblAdmin = new JLabel("Admin: " + admin.getNama());
        lblAdmin.setFont(lblAdmin.getFont().deriveFont(Font.BOLD, 13f));
        lblAdmin.setForeground(Tampilan.TEKS_UTAMA);
        lblAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(lblAdmin);
        footer.add(Box.createVerticalStrut(12));

        JButton keluar = Tampilan.tombolSekunder("Keluar (Logout)", e -> keluar());
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        footer.add(keluar);

        sidebar.add(footer, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);
        tampilkan("Dashboard");
    }

    /** Ikon kamera vector bernuansa biru muda untuk header sidebar. */
    private JComponent buatIkonKameraMini() {
        return new JComponent() {
            {
                Dimension d = new Dimension(40, 40);
                setPreferredSize(d);
                setMinimumSize(d);
                setMaximumSize(d);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Kotak latar biru muda membulat
                g2.setColor(BIRU_AKTIF_LATAR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Garis kamera biru langit pekat
                g2.setColor(BIRU_AKTIF_TEKS);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2.draw(new RoundRectangle2D.Float(8, 14, 24, 16, 4, 4));
                g2.drawLine(14, 14, 16, 11);
                g2.drawLine(16, 11, 22, 11);
                g2.drawLine(22, 11, 24, 14);

                // Lensa kamera
                g2.drawOval(16, 18, 8, 8);

                // Titik flash
                g2.fillOval(27, 16, 2, 2);

                g2.dispose();
            }
        };
    }

    /** Membuat tombol navigasi sidebar flat dengan efek hover dan highlight menu aktif. */
    private JButton buatTombolMenu(String nama) {
        JButton btn = new JButton(nama) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean isAktif = nama.equals(aktif);
                boolean isHover = getModel().isRollover();

                if (isAktif || isHover) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(isAktif ? BIRU_AKTIF_LATAR : BIRU_HOVER_LATAR);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };

        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(200, 38));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setFont(btn.getFont().deriveFont(Font.PLAIN, 13.5f));
        btn.setForeground(Tampilan.TEKS_UTAMA);

        btn.addActionListener(e -> tampilkan(nama));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.repaint();
            }
        });

        return btn;
    }

    private void perbaruiGayaMenuAktif() {
        for (Map.Entry<String, JButton> entry : tombolMenu.entrySet()) {
            boolean isAktif = entry.getKey().equals(aktif);
            JButton b = entry.getValue();
            b.setFont(b.getFont().deriveFont(isAktif ? Font.BOLD : Font.PLAIN, 13.5f));
            b.setForeground(isAktif ? BIRU_AKTIF_TEKS : Tampilan.TEKS_UTAMA);
            b.repaint();
        }
    }

    /** Pembungkus agar menu Pembayaran memakai VerifikasiPanel yang sama dengan dashboard. */
    private class VerifikasiPanelBungkus extends JPanel implements Penyegar {
        private final VerifikasiPanel vp;

        VerifikasiPanelBungkus(Admin a) {
            setLayout(new BorderLayout(10, 10));
            setBackground(Tampilan.LATAR_HALAMAN);
            setBorder(new EmptyBorder(18, 20, 18, 20));
            add(Tampilan.judul("Pembayaran"), BorderLayout.NORTH);
            vp = new VerifikasiPanel(a, MainFrame.this::segarkanSemua);
            add(vp, BorderLayout.CENTER);
        }

        @Override
        public void segarkan() {
            vp.segarkan();
        }
    }

    private void tambah(String nama, JPanel p) {
        isi.add(p, nama);
        panel.put(nama, (Penyegar) p);
    }

    private void tampilkan(String nama) {
        aktif = nama;
        perbaruiGayaMenuAktif();
        kartu.show(isi, nama);
        panel.get(nama).segarkan();
    }

    public void segarkanSemua() {
        panel.get(aktif).segarkan();
    }

    public void bukaFormBooking() {
        FormBookingDialog d = new FormBookingDialog(this, admin);
        d.setVisible(true);
        if (d.isTersimpan()) tampilkan("Booking");
    }

    private void keluar() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    // ---- sumber data tabel (diambil lewat Service, bukan SQL) ----

    private List<Object[]> dataJadwal() {
        List<Object[]> r = new ArrayList<>();
        for (BarisBooking b : bookingService.daftar(null, null, null))
            r.add(new Object[]{b.tanggal, b.jamMulai + "-" + b.jamSelesai, b.fotografer, b.studio, b.pelanggan, b.labelStatus});
        return r;
    }

    private List<Object[]> dataProperti() {
        List<Object[]> r = new ArrayList<>();
        for (Properti p : master.daftarProperti())
            r.add(new Object[]{p.getIdProperti(), p.getNamaProperti(), p.getKategori(), p.getStokTotal(), p.getStokTersedia()});
        return r;
    }

    private List<Object[]> dataPelanggan() {
        List<Object[]> r = new ArrayList<>();
        for (Pelanggan p : master.daftarPelanggan())
            r.add(new Object[]{p.getIdPelanggan(), p.getNama(), p.getNoTelepon(), p.getEmail()});
        return r;
    }

    private List<Object[]> dataPaket() {
        List<Object[]> r = new ArrayList<>();
        for (PaketFoto p : master.daftarPaket())
            r.add(new Object[]{p.getIdPaket(), p.getNamaPaket(), p.getJenisPaket(), p.getDurasiJam(), Tampilan.rupiah(p.getTarifDasar())});
        return r;
    }

    private List<Object[]> dataFotograferStudio() {
        List<Object[]> r = new ArrayList<>();
        for (Fotografer f : master.daftarFotografer())
            r.add(new Object[]{"Fotografer", f.getNama(), (f.getSpesialisasi() == null ? "" : f.getSpesialisasi())
                    + (f.isStatusAktif() ? " (aktif)" : " (nonaktif)")});
        for (Studio s : master.daftarStudio())
            r.add(new Object[]{"Studio", s.getNamaStudio(), "Kapasitas " + s.getKapasitas() + " orang"});
        return r;
    }
}
