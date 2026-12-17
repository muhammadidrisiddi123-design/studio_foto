package studiofoto.ui;

import studiofoto.model.Admin;
import studiofoto.service.AuthService;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.prefs.Preferences;

/** Layar Login dua lajur dengan ikon kamera + panel galeri biru muda di kiri, dan tombol biru muda di kanan. */
public class LoginFrame extends JFrame {
    private static final String KUNCI_USER = "username_terakhir";
    private static final String PATH_GAMBAR_STUDIO = "assets/studio.jpg";

    private final AuthService auth = new AuthService();
    private final Preferences prefs = Preferences.userNodeForPackage(LoginFrame.class);
    private final JTextField txtUser = new JTextField(20);
    private final JPasswordField txtPass = new JPasswordField(20);
    private final JCheckBox chkIngat = new JCheckBox("Ingat saya");
    private final Image gambarStudio = muatGambarStudio();

    public LoginFrame() {
        super("Masuk - Studio Foto");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        // --- Panel Kiri: Ikon Kamera + Panel Galeri Biru Muda + Teks Sejajar Tengah ---
        JPanel kiriWrapper = new JPanel(new GridBagLayout());
        kiriWrapper.setBackground(Color.WHITE);
        kiriWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Tampilan.GARIS_HALUS));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);
        kiri.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel barisVisual = new JPanel();
        barisVisual.setLayout(new BoxLayout(barisVisual, BoxLayout.X_AXIS));
        barisVisual.setOpaque(false);
        barisVisual.setAlignmentX(Component.CENTER_ALIGNMENT);

        barisVisual.add(buatIkonKamera());
        barisVisual.add(Box.createHorizontalStrut(14));
        barisVisual.add(buatPanelGambar());

        kiri.add(barisVisual);
        kiri.add(Box.createVerticalStrut(24));

        JLabel nama = new JLabel("Studio Foto", SwingConstants.CENTER);
        nama.setFont(nama.getFont().deriveFont(Font.BOLD, 28f));
        nama.setForeground(Tampilan.TEKS_UTAMA);
        nama.setAlignmentX(Component.CENTER_ALIGNMENT);
        kiri.add(nama);
        kiri.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel("<html><div style='text-align: center;'>Sistem Manajemen<br>Studio Foto</div></html>", SwingConstants.CENTER);
        sub.setFont(sub.getFont().deriveFont(Font.PLAIN, 14f));
        sub.setForeground(Tampilan.TEKS_REDUP);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setMaximumSize(new Dimension(260, 44));
        kiri.add(sub);
        kiri.add(Box.createVerticalStrut(22));

        JLabel deskripsi = new JLabel("<html><div style='text-align: center;'>Kelola booking, jadwal,<br>dan pembayaran dalam<br>satu tempat.</div></html>", SwingConstants.CENTER);
        deskripsi.setFont(deskripsi.getFont().deriveFont(Font.PLAIN, 13.5f));
        deskripsi.setForeground(Tampilan.TEKS_UTAMA);
        deskripsi.setAlignmentX(Component.CENTER_ALIGNMENT);
        deskripsi.setMaximumSize(new Dimension(260, 64));
        kiri.add(deskripsi);

        kiriWrapper.add(kiri);
        add(kiriWrapper);

        // --- Panel Kanan: Form Masuk dengan Tombol Biru Muda ---
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel masuk = new JLabel("Masuk");
        masuk.setFont(masuk.getFont().deriveFont(Font.BOLD, 24f));
        masuk.setForeground(Tampilan.TEKS_UTAMA);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 18, 0);
        form.add(masuk, g);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(lblUser.getFont().deriveFont(Font.PLAIN, 13f));
        lblUser.setForeground(Tampilan.TEKS_UTAMA);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 6, 0);
        form.add(lblUser, g);

        Tampilan.gayaInput(txtUser);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 14, 0);
        form.add(txtUser, g);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(lblPass.getFont().deriveFont(Font.PLAIN, 13f));
        lblPass.setForeground(Tampilan.TEKS_UTAMA);
        g.gridy = 3;
        g.insets = new Insets(0, 0, 6, 0);
        form.add(lblPass, g);

        Tampilan.gayaInput(txtPass);
        g.gridy = 4;
        g.insets = new Insets(0, 0, 12, 0);
        form.add(txtPass, g);

        JPanel opsi = new JPanel(new BorderLayout());
        opsi.setOpaque(false);
        chkIngat.setOpaque(false);
        chkIngat.setForeground(Tampilan.TEKS_UTAMA);
        chkIngat.setFont(chkIngat.getFont().deriveFont(Font.PLAIN, 12.5f));
        opsi.add(chkIngat, BorderLayout.WEST);

        JButton lupa = new JButton("<html><u>Lupa password?</u></html>");
        lupa.setBorderPainted(false);
        lupa.setContentAreaFilled(false);
        lupa.setFocusPainted(false);
        lupa.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lupa.setForeground(Tampilan.TEKS_UTAMA);
        lupa.setFont(lupa.getFont().deriveFont(Font.PLAIN, 12.5f));
        lupa.addActionListener(e -> Tampilan.info(this, "Hubungi administrator utama studio untuk mengatur ulang password."));
        opsi.add(lupa, BorderLayout.EAST);

        g.gridy = 5;
        g.insets = new Insets(0, 0, 18, 0);
        form.add(opsi, g);

        JButton btnMasuk = Tampilan.tombolBiruMuda("Masuk", e -> masuk());
        btnMasuk.setPreferredSize(new Dimension(260, 42));
        g.gridy = 6;
        g.insets = new Insets(0, 0, 0, 0);
        form.add(btnMasuk, g);

        kanan.add(form);
        add(kanan);
        getRootPane().setDefaultButton(btnMasuk);

        String terakhir = prefs.get(KUNCI_USER, "");
        if (!terakhir.isEmpty()) {
            txtUser.setText(terakhir);
            chkIngat.setSelected(true);
        }

        setSize(820, 460);
        setLocationRelativeTo(null);
    }

    private Image muatGambarStudio() {
        try {
            File file = new File(PATH_GAMBAR_STUDIO);
            if (file.exists() && file.isFile()) {
                return ImageIO.read(file);
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private JComponent buatPanelGambar() {
        return new JComponent() {
            {
                Dimension ukuran = new Dimension(118, 84);
                setPreferredSize(ukuran);
                setMinimumSize(ukuran);
                setMaximumSize(ukuran);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                RoundRectangle2D bingkai = new RoundRectangle2D.Float(1, 1, w - 2f, h - 2f, 12, 12);

                g2.setClip(bingkai);

                if (gambarStudio != null) {
                    int iw = gambarStudio.getWidth(null);
                    int ih = gambarStudio.getHeight(null);
                    if (iw > 0 && ih > 0) {
                        double skala = Math.max((double) w / iw, (double) h / ih);
                        int nw = (int) Math.round(iw * skala);
                        int nh = (int) Math.round(ih * skala);
                        int nx = (w - nw) / 2;
                        int ny = (h - nh) / 2;
                        g2.drawImage(gambarStudio, nx, ny, nw, nh, null);
                    }
                } else {
                    g2.setPaint(new GradientPaint(0, 0, new Color(239, 246, 255), w, h, new Color(219, 234, 254)));
                    g2.fillRect(0, 0, w, h);

                    g2.setColor(new Color(56, 189, 248));
                    g2.fillOval(w - 34, 14, 16, 16);

                    g2.setColor(new Color(96, 165, 250, 180));
                    int[] xGunung = {8, 42, 68, 92, w - 8, w - 8, 8};
                    int[] yGunung = {h - 12, 42, 60, 46, h - 22, h - 12, h - 12};
                    g2.fillPolygon(xGunung, yGunung, xGunung.length);
                }

                g2.setClip(null);
                g2.setColor(new Color(191, 219, 254));
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(bingkai);

                g2.dispose();
            }
        };
    }

    private JComponent buatIkonKamera() {
        return new JComponent() {
            {
                Dimension ukuran = new Dimension(106, 84);
                setPreferredSize(ukuran);
                setMinimumSize(ukuran);
                setMaximumSize(ukuran);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tampilan.TEKS_UTAMA);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2.draw(new RoundRectangle2D.Float(14, 28, 66, 44, 10, 10));
                g2.drawLine(30, 28, 36, 19);
                g2.drawLine(36, 19, 54, 19);
                g2.drawLine(54, 19, 60, 28);

                g2.drawOval(35, 38, 24, 24);
                g2.drawOval(42, 45, 10, 10);

                g2.drawRect(66, 33, 8, 6);

                g2.drawLine(83, 20, 92, 12);
                g2.drawLine(88, 27, 99, 23);
                g2.drawLine(78, 15, 82, 7);

                g2.dispose();
            }
        };
    }

    private void masuk() {
        char[] sandi = txtPass.getPassword();
        try {
            Admin a = auth.login(txtUser.getText(), new String(sandi));
            if (chkIngat.isSelected()) {
                prefs.put(KUNCI_USER, txtUser.getText().trim());
            } else {
                prefs.remove(KUNCI_USER);
            }
            new MainFrame(a).setVisible(true);
            dispose();
        } catch (RuntimeException e) {
            Tampilan.error(this, e);
        } finally {
            Arrays.fill(sandi, '\0');
        }
    }
}
