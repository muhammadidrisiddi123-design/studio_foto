package studiofoto.model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class Pembayaran {
    public static final String DP = "DP";
    public static final String PELUNASAN = "PELUNASAN";
    public static final String MENUNGGU = "MENUNGGU";
    public static final String TERVERIFIKASI = "TERVERIFIKASI";
    public static final String DITOLAK = "DITOLAK";
    private static final List<String> METODE = Arrays.asList("TUNAI", "TRANSFER", "QRIS", "DEBIT");

    private int idPembayaran;
    private int idBooking;
    private String jenisPembayaran;
    private double jumlah;
    private String metode;
    private LocalDateTime tanggalBayar = LocalDateTime.now();
    private String statusVerifikasi = MENUNGGU;
    private Admin admin;        // admin yang mencatat
    private Admin verifikator;  // admin yang memverifikasi (null bila belum)

    public static String[] daftarMetode() { return METODE.toArray(new String[0]); }

    /** Cek kelengkapan dan kewajaran data pembayaran. */
    public boolean validasi() {
        return (DP.equals(jenisPembayaran) || PELUNASAN.equals(jenisPembayaran))
                && jumlah > 0 && METODE.contains(metode)
                && tanggalBayar != null && admin != null;
    }

    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int idPembayaran) { this.idPembayaran = idPembayaran; }
    public int getIdBooking() { return idBooking; }
    public void setIdBooking(int idBooking) { this.idBooking = idBooking; }
    public String getJenisPembayaran() { return jenisPembayaran; }
    public void setJenisPembayaran(String jenisPembayaran) { this.jenisPembayaran = jenisPembayaran; }
    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0");
        this.jumlah = jumlah;
    }
    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }
    public LocalDateTime getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(LocalDateTime tanggalBayar) { this.tanggalBayar = tanggalBayar; }
    public String getStatusVerifikasi() { return statusVerifikasi; }
    public void setStatusVerifikasi(String statusVerifikasi) { this.statusVerifikasi = statusVerifikasi; }
    public Admin getAdmin() { return admin; }
    public void setAdmin(Admin admin) { this.admin = admin; }
    public Admin getVerifikator() { return verifikator; }
    public void setVerifikator(Admin verifikator) { this.verifikator = verifikator; }
}
