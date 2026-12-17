package studiofoto.ui;

import studiofoto.exception.DataAksesException;
import studiofoto.exception.JadwalBentrokException;
import studiofoto.exception.StatusTidakValidException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Fungsi bantu tampilan: tema Clean Blue Desktop UI, format rupiah, dialog pesan, gaya tabel/input, spinner tanggal/jam. */
public final class Tampilan {
    // Palet warna serasi (Clean Blue Desktop UI)
    public static final Color BIRU          = new Color(26, 115, 232);  // #1A73E8
    public static final Color BIRU_HOVER    = new Color(21, 93, 188);
    public static final Color BIRU_TEKAN    = new Color(17, 74, 150);
    public static final Color BIRU_LEMBUT   = new Color(232, 241, 252); // #E8F1FC
    public static final Color ABU           = new Color(244, 245, 247); // #F4F5F7

    public static final Color LATAR_HALAMAN = new Color(244, 245, 247); // #F4F5F7
    public static final Color KARTU_PUTIH   = Color.WHITE;
    public static final Color GARIS_HALUS   = new Color(208, 215, 222); // #D0D7DE
    public static final Color TEKS_UTAMA    = new Color(17, 24, 39);    // #111827
    public static final Color TEKS_REDUP    = new Color(75, 85, 99);    // #4B5563

    public static final Color TEAL_UTAMA    = new Color(15, 118, 110);
    public static final Color TEAL_HOVER    = new Color(13, 148, 136);
    public static final Color TEAL_TEKAN    = new Color(17, 94, 89);
    public static final Color TEAL_MATI     = new Color(153, 246, 228);

    private static final Font FONT_UI       = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_UI_BOLD  = new Font("Segoe UI", Font.BOLD, 13);

    private static final NumberFormat ANGKA = NumberFormat.getNumberInstance(new Locale("id", "ID"));
    static { ANGKA.setMaximumFractionDigits(0); }

    private Tampilan() { }

    public static String rupiah(double v) { return "Rp " + ANGKA.format(v); }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Menampilkan exception lewat JOptionPane (sesuai rancangan Bab 6.c). */
    public static void error(Component induk, Throwable e) {
        String judul = "Peringatan";
        int jenis = JOptionPane.WARNING_MESSAGE;
        if (e instanceof JadwalBentrokException) judul = "Jadwal Bentrok";
        else if (e instanceof StatusTidakValidException) judul = "Status Tidak Valid";
        else if (e instanceof DataAksesException) { judul = "Kesalahan Database"; jenis = JOptionPane.ERROR_MESSAGE; }
        else if (!(e instanceof IllegalArgumentException)) { judul = "Kesalahan"; jenis = JOptionPane.ERROR_MESSAGE; }
        JOptionPane.showMessageDialog(induk, e.getMessage() == null ? e.toString() : e.getMessage(), judul, jenis);
    }

    public static JButton tombol(String teks, ActionListener aksi) {
        JButton b = new JButton(teks);
        b.setFont(FONT_UI_BOLD);
        b.addActionListener(aksi);
        return b;
    }

    /** Tombol modern warna teal pekat dengan teks putih mencolok. */
    public static JButton tombolTeal(String teks, ActionListener aksi) {
        return tombolKustom(teks, TEAL_UTAMA, TEAL_HOVER, TEAL_TEKAN, TEAL_MATI, Color.WHITE, aksi);
    }

    /** Tombol biru utama (#1A73E8) dengan teks putih. */
    public static JButton tombolBiru(String teks, ActionListener aksi) {
        return tombolKustom(
                teks,
                BIRU,
                BIRU_HOVER,
                BIRU_TEKAN,
                new Color(147, 197, 253),
                Color.WHITE,
                aksi
        );
    }

    /** Tombol biru lembut (#E8F1FC) dengan teks biru utama (#1A73E8). */
    public static JButton tombolBiruMuda(String teks, ActionListener aksi) {
        return tombolKustom(
                teks,
                BIRU_LEMBUT,
                new Color(214, 230, 250),
                new Color(191, 219, 254),
                new Color(241, 245, 249),
                BIRU,
                aksi
        );
    }

    /** Tombol abu lembut untuk aksi sekunder (seperti Refresh / Segarkan / Reset). */
    public static JButton tombolSekunder(String teks, ActionListener aksi) {
        return tombolKustom(
                teks,
                new Color(241, 245, 249),
                new Color(226, 232, 240),
                new Color(203, 213, 225),
                new Color(248, 250, 252),
                TEKS_UTAMA,
                aksi
        );
    }

    private static JButton tombolKustom(
            String teks,
            Color normal,
            Color hover,
            Color tekan,
            Color nonaktif,
            Color warnaTeks,
            ActionListener aksi
    ) {
        JButton btn = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color latar = normal;
                if (!isEnabled()) {
                    latar = nonaktif;
                } else if (getModel().isPressed()) {
                    latar = tekan;
                } else if (getModel().isRollover()) {
                    latar = hover;
                }

                g2.setColor(latar);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();

                super.paintComponent(g);
            }
        };

        if (aksi != null) {
            btn.addActionListener(aksi);
        }

        btn.setForeground(warnaTeks);
        btn.setFont(FONT_UI_BOLD);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

        return btn;
    }

    /** Mempercantik JTextField / JPasswordField dengan border tipis dan padding lega. */
    public static void gayaInput(JTextField field) {
        field.setFont(FONT_UI);
        field.setForeground(TEKS_UTAMA);
        field.setBackground(Color.WHITE);
        Border luar = BorderFactory.createLineBorder(GARIS_HALUS, 1, true);
        Border dalam = BorderFactory.createEmptyBorder(6, 10, 6, 10);
        field.setBorder(BorderFactory.createCompoundBorder(luar, dalam));
    }

    /** Mempercantik JTable dan JScrollPane agar bergaya modern, lega, dan serasi dengan Clean Blue UI. */
    public static void gayaTabel(JTable tabel, JScrollPane scroll) {
        tabel.setRowHeight(38);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(GARIS_HALUS);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFillsViewportHeight(true);
        tabel.setBackground(Color.WHITE);
        tabel.setForeground(TEKS_UTAMA);
        tabel.setFont(FONT_UI);
        tabel.setSelectionBackground(BIRU_LEMBUT);
        tabel.setSelectionForeground(TEKS_UTAMA);

        DefaultTableCellRenderer selRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                setFont(FONT_UI);
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                return this;
            }
        };
        tabel.setDefaultRenderer(Object.class, selRenderer);
        tabel.setDefaultRenderer(Number.class, selRenderer);
        tabel.setDefaultRenderer(Integer.class, selRenderer);

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setBackground(new Color(244, 245, 247));
        header.setForeground(TEKS_REDUP);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS_HALUS));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, false, false, row, column);
                setBackground(new Color(244, 245, 247));
                setForeground(TEKS_REDUP);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS_HALUS),
                        BorderFactory.createEmptyBorder(0, 14, 0, 14)
                ));
                return this;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        if (scroll != null) {
            scroll.getViewport().setBackground(Color.WHITE);
            scroll.setBorder(BorderFactory.createLineBorder(GARIS_HALUS, 1, true));
        }
    }

    /** Mewarnai tombol dengan efek hover dan tekan bergaya flat modern (tanpa border bawaan Windows). */
    public static void warnaiTombol(JButton btn, Color bgNormal, Color bgHover, Color fgColor) {
        btn.setBackground(bgNormal);
        btn.setForeground(fgColor);
        btn.setFont(FONT_UI_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(bgHover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(bgNormal);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(bgHover.darker());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(btn.contains(e.getPoint()) ? bgHover : bgNormal);
            }
        });
    }

    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(TEKS_UTAMA);
        l.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return l;
    }

    // ---- spinner tanggal & jam (java.util.Date <-> java.time) ----

    public static JSpinner spinnerTanggal(LocalDate awal) {
        Date d = Date.from(awal.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner sp = new JSpinner(new SpinnerDateModel(d, null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(sp, "yyyy-MM-dd");
        editor.getTextField().setFont(FONT_UI);
        sp.setEditor(editor);
        return sp;
    }

    public static JSpinner spinnerJam(int jam, int menit) {
        Date d = Date.from(LocalDate.now().atTime(jam, menit).atZone(ZoneId.systemDefault()).toInstant());
        JSpinner sp = new JSpinner(new SpinnerDateModel(d, null, null, Calendar.MINUTE));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(sp, "HH:mm");
        editor.getTextField().setFont(FONT_UI);
        sp.setEditor(editor);
        return sp;
    }

    public static LocalDate ambilTanggal(JSpinner sp) {
        return ((Date) sp.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static LocalTime ambilJam(JSpinner sp) {
        return ((Date) sp.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
    }
}
