package studiofoto.model;

import java.time.LocalDateTime;

/** Kelas penghubung Booking dan Properti (relasi M:N). */
public class PemakaianProperti {
    private Properti properti;
    private int jumlah;
    private LocalDateTime waktuKembali;

    public Properti getProperti() { return properti; }
    public void setProperti(Properti properti) { this.properti = properti; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.jumlah = jumlah;
    }
    public LocalDateTime getWaktuKembali() { return waktuKembali; }
    public void setWaktuKembali(LocalDateTime waktuKembali) { this.waktuKembali = waktuKembali; }
    public boolean sudahKembali() { return waktuKembali != null; }
}
