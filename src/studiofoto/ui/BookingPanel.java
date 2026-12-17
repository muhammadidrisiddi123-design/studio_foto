package studiofoto.ui;

import studiofoto.dto.BarisBooking;
import studiofoto.model.Admin;
import studiofoto.model.Booking;
import studiofoto.model.Pembayaran;
import studiofoto.service.BookingService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Layar Daftar Booking + aksi tiap tahap alur pesanan bergaya modern. */
public class BookingPanel extends JPanel implements Penyegar {
    private static final String SEMUA = "Semua status";
    private static final String[] STATUS = {SEMUA, Booking.DIPESAN, Booking.DP_DIBAYAR, Booking.SESI_BERLANGSUNG,
            Booking.EDITING, Booking.LUNAS, Booking.SELESAI, Booking.DIBATALKAN};

    private final MainFrame utama;
    private final Admin admin;
    private final BookingService service = new BookingService();
    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbStatus = new JComboBox<>(STATUS);
    private final JTextField txtTanggal = new JTextField(10);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Pelanggan", "Paket", "Jadwal sesi", "Total biaya", "Nominal DP", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private List<BarisBooking> data = new ArrayList<>();

    private final JButton btnCari = Tampilan.tombolBiruMuda("Cari", e -> segarkan());
    private final JButton btnReset = Tampilan.tombolSekunder("Reset", e -> resetFilter());
    private final JButton btnBaru = Tampilan.tombolBiruMuda("+ Booking Baru", null);

    private final JButton btnBayarDp = Tampilan.tombolBiruMuda("Bayar DP", e -> bayarDp());
    private final JButton btnProperti = Tampilan.tombolBiruMuda("Properti", e -> properti());
    private final JButton btnMulai = Tampilan.tombolBiruMuda("Mulai Sesi", e -> jalankan("Sesi dimulai.", id -> service.mulaiSesi(id)));
    private final JButton btnEditing = Tampilan.tombolBiruMuda("Selesai Sesi (Editing)", e -> jalankan("Status menjadi EDITING.", id -> service.mulaiEditing(id)));
    private final JButton btnLunas = Tampilan.tombolBiruMuda("Pelunasan", e -> pelunasan());
    private final JButton btnSelesai = Tampilan.tombolBiruMuda("Serahkan Hasil (Selesai)", e -> jalankan("Booking SELESAI.", id -> service.selesaikan(id)));
    private final JButton btnBatal = Tampilan.tombol("Batalkan", e -> batalkan());

    private interface Aksi {
        void jalankan(int idBooking);
    }

    public BookingPanel(MainFrame utama, Admin admin) {
        this.utama = utama;
        this.admin = admin;
        btnBaru.addActionListener(e -> this.utama.bukaFormBooking());

        setLayout(new BorderLayout(12, 14));
        setBackground(Tampilan.LATAR_HALAMAN);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // --- Header & Bar Filter ---
        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);

        JPanel judulBar = new JPanel(new BorderLayout());
        judulBar.setOpaque(false);
        judulBar.add(Tampilan.judul("Booking"), BorderLayout.WEST);
        judulBar.add(btnBaru, BorderLayout.EAST);
        atas.add(judulBar, BorderLayout.NORTH);

        JPanel kartuFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        kartuFilter.setBackground(Color.WHITE);
        kartuFilter.setBorder(BorderFactory.createLineBorder(Tampilan.GARIS_HALUS, 1));

        Tampilan.gayaInput(txtCari);
        Tampilan.gayaInput(txtTanggal);
        cmbStatus.setBackground(Color.WHITE);
        cmbStatus.setForeground(Tampilan.TEKS_UTAMA);
        cmbStatus.setPreferredSize(new Dimension(165, 36));

        JLabel lblCari = new JLabel("Cari (ID / nama):");
        lblCari.setForeground(Tampilan.TEKS_UTAMA);
        JLabel lblTgl = new JLabel("Tanggal (yyyy-MM-dd):");
        lblTgl.setForeground(Tampilan.TEKS_UTAMA);

        kartuFilter.add(lblCari);
        kartuFilter.add(txtCari);
        kartuFilter.add(cmbStatus);
        kartuFilter.add(lblTgl);
        kartuFilter.add(txtTanggal);
        kartuFilter.add(btnCari);
        kartuFilter.add(btnReset);

        atas.add(kartuFilter, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        // --- Tabel Utama Modern & Lega ---
        JScrollPane scroll = new JScrollPane(tabel);
        Tampilan.gayaTabel(tabel, scroll);
        aturLebarKolom();
        tabel.getSelectionModel().addListSelectionListener(e -> aturTombol());
        add(scroll, BorderLayout.CENTER);

        // --- Bar Tombol Aksi Alur Pesanan ---
        JPanel kartuAksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        kartuAksi.setBackground(Color.WHITE);
        kartuAksi.setBorder(BorderFactory.createLineBorder(Tampilan.GARIS_HALUS, 1));

        Tampilan.warnaiTombol(btnBatal, new Color(220, 38, 38), new Color(185, 28, 28), Color.WHITE);

        kartuAksi.add(btnBayarDp);
        kartuAksi.add(btnProperti);
        kartuAksi.add(btnMulai);
        kartuAksi.add(btnEditing);
        kartuAksi.add(btnLunas);
        kartuAksi.add(btnSelesai);
        kartuAksi.add(btnBatal);
        add(kartuAksi, BorderLayout.SOUTH);

        aturTombol();
    }

    private void aturLebarKolom() {
        int[] lebar = {85, 165, 130, 195, 125, 120, 130};
        for (int i = 0; i < lebar.length && i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private void resetFilter() {
        txtCari.setText("");
        txtTanggal.setText("");
        cmbStatus.setSelectedIndex(0);
        segarkan();
    }

    private BarisBooking terpilih() {
        int i = tabel.getSelectedRow();
        return i < 0 ? null : data.get(i);
    }

    /** Tombol hanya aktif bila aksinya masuk akal untuk status baris terpilih. */
    private void aturTombol() {
        BarisBooking b = terpilih();
        String s = b == null ? "" : b.status;
        btnBayarDp.setEnabled(Booking.DIPESAN.equals(s));
        btnProperti.setEnabled(Booking.DP_DIBAYAR.equals(s) || Booking.SESI_BERLANGSUNG.equals(s) || Booking.EDITING.equals(s));
        btnMulai.setEnabled(Booking.DP_DIBAYAR.equals(s));
        btnEditing.setEnabled(Booking.SESI_BERLANGSUNG.equals(s));
        btnLunas.setEnabled(Booking.EDITING.equals(s));
        btnSelesai.setEnabled(Booking.LUNAS.equals(s));
        btnBatal.setEnabled(Booking.DIPESAN.equals(s) || Booking.DP_DIBAYAR.equals(s));
    }

    @Override
    public void segarkan() {
        try {
            String status = SEMUA.equals(cmbStatus.getSelectedItem()) ? null : (String) cmbStatus.getSelectedItem();
            LocalDate tgl = txtTanggal.getText().trim().isEmpty() ? null : LocalDate.parse(txtTanggal.getText().trim());
            data = service.daftar(txtCari.getText(), status, tgl);
            model.setRowCount(0);
            for (BarisBooking b : data) {
                model.addRow(new Object[]{
                        b.kodeBooking(),
                        b.pelanggan,
                        b.paket,
                        b.tanggal + " " + b.jamMulai + "-" + b.jamSelesai,
                        Tampilan.rupiah(b.totalBiaya),
                        Tampilan.rupiah(b.nominalDp),
                        b.labelStatus
                });
            }
            aturTombol();
        } catch (java.time.format.DateTimeParseException e) {
            Tampilan.info(this, "Format tanggal harus yyyy-MM-dd, contoh 2026-12-15.");
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }

    private String pilihMetode(String judul) {
        return (String) JOptionPane.showInputDialog(
                this,
                "Metode pembayaran:",
                judul,
                JOptionPane.QUESTION_MESSAGE,
                null,
                Pembayaran.daftarMetode(),
                "TUNAI"
        );
    }

    private void jalankan(String sukses, Aksi aksi) {
        BarisBooking b = terpilih();
        if (b == null) return;
        try {
            aksi.jalankan(b.idBooking);
            Tampilan.info(this, sukses);
            utama.segarkanSemua();
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
            segarkan();
        }
    }

    private void bayarDp() {
        BarisBooking b = terpilih();
        if (b == null) return;
        String metode = pilihMetode("Bayar DP " + Tampilan.rupiah(b.nominalDp));
        if (metode == null) return;
        jalankan("DP dicatat dan menunggu verifikasi admin.", id -> service.bayarDp(id, metode, admin));
    }

    private void pelunasan() {
        BarisBooking b = terpilih();
        if (b == null) return;
        String metode = pilihMetode("Pelunasan " + Tampilan.rupiah(b.totalBiaya - b.nominalDp));
        if (metode == null) return;
        jalankan("Pelunasan dicatat (LUNAS) dan menunggu verifikasi admin.", id -> service.pelunasan(id, metode, admin));
    }

    private void batalkan() {
        BarisBooking b = terpilih();
        if (b == null) return;
        if (JOptionPane.showConfirmDialog(
                this,
                "Batalkan booking " + b.kodeBooking() + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) return;
        jalankan("Booking dibatalkan dan jadwal dibebaskan.", id -> service.batalkan(id));
    }

    private void properti() {
        BarisBooking b = terpilih();
        if (b == null) return;
        new PropertiDialog(utama, b.idBooking).setVisible(true);
        utama.segarkanSemua();
    }
}
