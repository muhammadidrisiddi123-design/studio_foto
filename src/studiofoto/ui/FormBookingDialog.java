package studiofoto.ui;

import studiofoto.dto.PermintaanBooking;
import studiofoto.model.Admin;
import studiofoto.model.Booking;
import studiofoto.model.Fotografer;
import studiofoto.model.PaketFoto;
import studiofoto.model.Pelanggan;
import studiofoto.model.Studio;
import studiofoto.service.BookingService;
import studiofoto.service.MasterService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

/** Form pemesanan: Cek Jadwal -> Hitung Biaya -> Simpan (Bab 6.d langkah 1-3). */
public class FormBookingDialog extends JDialog {
    // Palet warna serasi (Clean Blue Desktop UI)
    private static final Color BG_DIALOG      = new Color(244, 245, 247); // #F4F5F7
    private static final Color BG_INPUT       = Color.WHITE;
    private static final Color BG_DISABLED    = new Color(241, 243, 245); // #F1F3F5
    private static final Color BORDER_INPUT   = new Color(208, 215, 222); // #D0D7DE
    private static final Color TEXT_LABEL     = new Color(55, 65, 81);    // #374151

    // Warna Tombol
    private static final Color BIRU_UTAMA     = new Color(26, 115, 232);  // #1A73E8
    private static final Color BIRU_HOVER     = new Color(21, 93, 188);
    private static final Color BIRU_LEMBUT    = new Color(232, 241, 252); // #E8F1FC
    private static final Color BIRU_LEMBUT_HV = new Color(214, 230, 250);
    private static final Color MERAH_LEMBUT   = new Color(253, 238, 238); // #FDEEEE
    private static final Color MERAH_HOVER    = new Color(249, 218, 218);
    private static final Color MERAH_TEKS     = new Color(198, 40, 40);   // #C62828

    // Warna Kotak Total Biaya
    private static final Color BG_TOTAL       = new Color(240, 246, 254);
    private static final Color BORDER_TOTAL   = new Color(198, 218, 248);

    private final BookingService bookingService = new BookingService();
    private final MasterService master = new MasterService();
    private final Admin admin;

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<PaketFoto> cmbPaket = new JComboBox<>();
    private final JComboBox<Fotografer> cmbFotografer = new JComboBox<>();
    private final JComboBox<Studio> cmbStudio = new JComboBox<>();
    private final JSpinner spTanggal = Tampilan.spinnerTanggal(LocalDate.now().plusDays(1));
    private final JSpinner spMulai = Tampilan.spinnerJam(9, 0);
    private final JSpinner spSelesai = Tampilan.spinnerJam(11, 0);
    private final JSpinner spOrang = new JSpinner(new SpinnerNumberModel(1, 0, 500, 1));
    private final JSpinner spItem = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
    private final JSpinner spJamTambahan = new JSpinner(new SpinnerNumberModel(0, 0, 24, 1));
    private final JTextField txtDp = new JTextField(12);
    private final JLabel lblTotal = new JLabel("Total biaya: -");

    private final JButton btnTambahPelanggan = Tampilan.tombol("+ Baru", e -> pelangganBaru());
    private final JButton btnCekJadwal = Tampilan.tombol("Cek Jadwal", e -> cekJadwal());
    private final JButton btnHitungBiaya = Tampilan.tombol("Hitung Biaya", e -> hitungBiaya());
    private final JButton btnSimpan = Tampilan.tombol("Simpan", e -> simpan());
    private final JButton btnBatal = Tampilan.tombol("Batal", e -> dispose());

    private boolean tersimpan = false;

    public FormBookingDialog(JFrame induk, Admin admin) {
        super(induk, "Booking Baru", true);
        this.admin = admin;

        getContentPane().setBackground(BG_DIALOG);
        pasangGayaKomponen();
        pasangWarnaTombol();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG_DIALOG);
        form.setBorder(new EmptyBorder(18, 22, 10, 22));

        // Panel khusus Pelanggan + tombol + Baru agar rata penuh
        JPanel panelPelanggan = new JPanel(new BorderLayout(8, 0));
        panelPelanggan.setOpaque(false);
        panelPelanggan.add(cmbPelanggan, BorderLayout.CENTER);
        btnTambahPelanggan.setPreferredSize(new Dimension(88, 34));
        panelPelanggan.add(btnTambahPelanggan, BorderLayout.EAST);

        int r = 0;
        baris(form, r++, "Pelanggan", panelPelanggan);
        baris(form, r++, "Paket", cmbPaket);
        baris(form, r++, "Fotografer", cmbFotografer);
        baris(form, r++, "Studio", cmbStudio);
        baris(form, r++, "Tanggal sesi", spTanggal);
        baris(form, r++, "Jam mulai", spMulai);
        baris(form, r++, "Jam selesai", spSelesai);
        baris(form, r++, "Jumlah orang", spOrang);
        baris(form, r++, "Jumlah item", spItem);
        baris(form, r++, "Jam tambahan", spJamTambahan);
        baris(form, r++, "Nominal DP (Rp)", txtDp);

        // Kotak sorotan Total Biaya
        JPanel panelTotal = new JPanel(new BorderLayout());
        panelTotal.setBackground(BG_TOTAL);
        panelTotal.setBorder(new CompoundBorder(
                new LineBorder(BORDER_TOTAL, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotal.setForeground(new Color(17, 24, 39));
        panelTotal.add(lblTotal, BorderLayout.WEST);

        GridBagConstraints gTotal = new GridBagConstraints();
        gTotal.insets = new Insets(10, 0, 4, 0);
        gTotal.gridy = r;
        gTotal.gridx = 0;
        gTotal.gridwidth = 2;
        gTotal.fill = GridBagConstraints.HORIZONTAL;
        form.add(panelTotal, gTotal);

        // Panel Tombol Bawah
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        tombol.setBackground(BG_DIALOG);
        tombol.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_INPUT),
                new EmptyBorder(2, 16, 4, 16)
        ));
        Dimension ukTombol = new Dimension(112, 36);
        btnCekJadwal.setPreferredSize(ukTombol);
        btnHitungBiaya.setPreferredSize(ukTombol);
        btnSimpan.setPreferredSize(new Dimension(96, 36));
        btnBatal.setPreferredSize(new Dimension(90, 36));

        tombol.add(btnCekJadwal);
        tombol.add(btnHitungBiaya);
        tombol.add(btnSimpan);
        tombol.add(btnBatal);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnSimpan);

        cmbPaket.addActionListener(e -> sesuaikanIsian());
        muatPilihan();
        sesuaikanIsian();
        setMinimumSize(new Dimension(520, 560));
        pack();
        setLocationRelativeTo(induk);
    }

    private void pasangGayaKomponen() {
        Font fontInput = new Font("Segoe UI", Font.PLAIN, 13);
        JComponent[] daftarInput = {
                cmbPelanggan, cmbPaket, cmbFotografer, cmbStudio,
                spTanggal, spMulai, spSelesai, spOrang, spItem, spJamTambahan, txtDp
        };

        for (JComponent comp : daftarInput) {
            comp.setFont(fontInput);
            comp.setPreferredSize(new Dimension(310, 34));
            if (comp instanceof JTextField) {
                comp.setBackground(BG_INPUT);
                comp.setBorder(new CompoundBorder(
                        new LineBorder(BORDER_INPUT, 1, true),
                        new EmptyBorder(4, 10, 4, 10)
                ));
            } else if (comp instanceof JComboBox) {
                comp.setBackground(BG_INPUT);
                comp.setBorder(new LineBorder(BORDER_INPUT, 1, true));
            } else if (comp instanceof JSpinner) {
                comp.setBorder(new LineBorder(BORDER_INPUT, 1, true));
                JComponent editor = ((JSpinner) comp).getEditor();
                if (editor instanceof JSpinner.DefaultEditor) {
                    JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
                    tf.setFont(fontInput);
                    tf.setBorder(new EmptyBorder(4, 10, 4, 10));
                    tf.setBackground(BG_INPUT);
                }
            }
        }
    }

    private void pasangWarnaTombol() {
        Tampilan.warnaiTombol(btnTambahPelanggan, BIRU_UTAMA, BIRU_HOVER, Color.WHITE);
        Tampilan.warnaiTombol(btnCekJadwal, BIRU_LEMBUT, BIRU_LEMBUT_HV, BIRU_UTAMA);
        Tampilan.warnaiTombol(btnHitungBiaya, BIRU_UTAMA, BIRU_HOVER, Color.WHITE);
        Tampilan.warnaiTombol(btnSimpan, BIRU_UTAMA, BIRU_HOVER, Color.WHITE);
        Tampilan.warnaiTombol(btnBatal, MERAH_LEMBUT, MERAH_HOVER, MERAH_TEKS);
    }

    public boolean isTersimpan() {
        return tersimpan;
    }

    private static void baris(JPanel p, int r, String label, JComponent isi) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 0, 6, 12);
        g.gridy = r;
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_LABEL);
        p.add(lbl, g);

        g.insets = new Insets(6, 0, 6, 0);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        p.add(isi, g);
    }

    private void muatPilihan() {
        try {
            muatPelanggan();
            for (PaketFoto p : master.daftarPaket()) cmbPaket.addItem(p);
            for (Fotografer f : master.daftarFotograferAktif()) cmbFotografer.addItem(f);
            for (Studio s : master.daftarStudio()) cmbStudio.addItem(s);
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }

    private void muatPelanggan() {
        cmbPelanggan.removeAllItems();
        for (Pelanggan p : master.daftarPelanggan()) cmbPelanggan.addItem(p);
    }

    private void pelangganBaru() {
        Pelanggan p = DialogPelanggan.tampilkan(this);
        if (p == null) return;
        muatPelanggan();
        for (int i = 0; i < cmbPelanggan.getItemCount(); i++)
            if (cmbPelanggan.getItemAt(i).getIdPelanggan() == p.getIdPelanggan()) cmbPelanggan.setSelectedIndex(i);
    }

    /** Aktifkan hanya isian yang dipakai jenis paket terpilih dan beri warna latar abu-abu lembut saat nonaktif. */
    private void sesuaikanIsian() {
        PaketFoto p = (PaketFoto) cmbPaket.getSelectedItem();
        boolean butuhOrang = p != null && p.butuhJumlahOrang();
        boolean butuhItem = p != null && p.butuhJumlahItem();
        boolean butuhJam = p != null && p.butuhJamTambahan();

        aturStatusSpinner(spOrang, butuhOrang);
        aturStatusSpinner(spItem, butuhItem);
        aturStatusSpinner(spJamTambahan, butuhJam);

        if (butuhOrang && (Integer) spOrang.getValue() == 0) spOrang.setValue(1);
        if (butuhItem && (Integer) spItem.getValue() == 0) spItem.setValue(1);
        if (!butuhOrang) spOrang.setValue(0);
        if (!butuhItem) spItem.setValue(0);
        if (!butuhJam) spJamTambahan.setValue(0);
    }

    private void aturStatusSpinner(JSpinner sp, boolean aktif) {
        sp.setEnabled(aktif);
        JComponent editor = sp.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) editor).getTextField().setBackground(aktif ? BG_INPUT : BG_DISABLED);
        }
    }

    private int idDari(Object o) {
        if (o instanceof Pelanggan) return ((Pelanggan) o).getIdPelanggan();
        if (o instanceof PaketFoto) return ((PaketFoto) o).getIdPaket();
        if (o instanceof Fotografer) return ((Fotografer) o).getIdFotografer();
        if (o instanceof Studio) return ((Studio) o).getIdStudio();
        throw new IllegalArgumentException("Pilihan belum lengkap");
    }

    private void cekJadwal() {
        try {
            boolean aman = bookingService.cekJadwal(idDari(cmbFotografer.getSelectedItem()),
                    idDari(cmbStudio.getSelectedItem()), Tampilan.ambilTanggal(spTanggal),
                    Tampilan.ambilJam(spMulai), Tampilan.ambilJam(spSelesai));
            Tampilan.info(this, aman ? "Jadwal tersedia, tidak ada bentrok." : "Jadwal BENTROK: fotografer atau studio sudah terpakai.");
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }

    private double hitungBiaya() {
        try {
            double total = bookingService.hitungBiaya(idDari(cmbPaket.getSelectedItem()),
                    (Integer) spOrang.getValue(), (Integer) spItem.getValue(), (Integer) spJamTambahan.getValue());
            lblTotal.setText("Total biaya: " + Tampilan.rupiah(total));
            if (txtDp.getText().trim().isEmpty()) txtDp.setText(String.valueOf(Math.round(total / 2)));  // saran DP 50%
            return total;
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
            return -1;
        }
    }

    private void simpan() {
        try {
            String digit = txtDp.getText().replaceAll("[^0-9]", "");
            if (digit.isEmpty()) throw new IllegalArgumentException("Nominal DP wajib diisi (klik Hitung Biaya untuk saran 50%)");
            PermintaanBooking q = new PermintaanBooking();
            q.idPelanggan = idDari(cmbPelanggan.getSelectedItem());
            q.idPaket = idDari(cmbPaket.getSelectedItem());
            q.idFotografer = idDari(cmbFotografer.getSelectedItem());
            q.idStudio = idDari(cmbStudio.getSelectedItem());
            q.tanggal = Tampilan.ambilTanggal(spTanggal);
            q.jamMulai = Tampilan.ambilJam(spMulai);
            q.jamSelesai = Tampilan.ambilJam(spSelesai);
            q.jumlahOrang = (Integer) spOrang.getValue();
            q.jumlahItem = (Integer) spItem.getValue();
            q.jamTambahan = (Integer) spJamTambahan.getValue();
            q.nominalDp = Double.parseDouble(digit);
            Booking b = bookingService.buatBooking(q, admin);
            tersimpan = true;
            Tampilan.info(this, String.format("Booking BK%03d berhasil disimpan.\nTotal: %s | DP: %s\nBatas bayar DP: %s",
                    b.getIdBooking(), Tampilan.rupiah(b.getTotalBiaya()), Tampilan.rupiah(b.getNominalDp()),
                    b.getBatasBayarDp().toString().replace('T', ' ').substring(0, 16)));
            dispose();
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        }
    }
}
