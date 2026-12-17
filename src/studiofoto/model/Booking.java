package studiofoto.model;

import studiofoto.exception.StatusTidakValidException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pusat transaksi: memuat pilihan pelanggan, biaya, DP, dan status pesanan. */
public class Booking {
    public static final String DIPESAN = "DIPESAN";
    public static final String DP_DIBAYAR = "DP_DIBAYAR";
    public static final String SESI_BERLANGSUNG = "SESI_BERLANGSUNG";
    public static final String EDITING = "EDITING";
    public static final String LUNAS = "LUNAS";
    public static final String SELESAI = "SELESAI";
    public static final String DIBATALKAN = "DIBATALKAN";

    private static final Map<String, List<String>> TRANSISI = new HashMap<>();
    static {
        TRANSISI.put(DIPESAN, Arrays.asList(DP_DIBAYAR, DIBATALKAN));
        TRANSISI.put(DP_DIBAYAR, Arrays.asList(SESI_BERLANGSUNG, DIPESAN, DIBATALKAN)); // DIPESAN: DP ditolak
        TRANSISI.put(SESI_BERLANGSUNG, Arrays.asList(EDITING));
        TRANSISI.put(EDITING, Arrays.asList(LUNAS));
        TRANSISI.put(LUNAS, Arrays.asList(SELESAI, EDITING));                           // EDITING: pelunasan ditolak
        TRANSISI.put(SELESAI, Collections.<String>emptyList());
        TRANSISI.put(DIBATALKAN, Collections.<String>emptyList());
    }

    private int idBooking;
    private int jumlahOrang;
    private int jumlahItem;
    private int jamTambahan;
    private double totalBiaya;
    private double nominalDp;
    private String status = DIPESAN;
    private LocalDateTime batasBayarDp;

    private Pelanggan pelanggan;
    private PaketFoto paket;
    private JadwalSesi jadwal;
    private Admin admin;
    private final List<Pembayaran> daftarPembayaran = new ArrayList<>();
    private final List<PemakaianProperti> daftarPemakaian = new ArrayList<>();

    /** Hitung ulang total biaya dari paket yang dipilih (abstraksi rumus). */
    public double hitungTotal() {
        if (paket == null) throw new IllegalStateException("Paket belum dipilih");
        totalBiaya = paket.hitungBiaya(jumlahOrang, jumlahItem, jamTambahan);
        return totalBiaya;
    }

    /** Satu-satunya jalan mengubah status; menolak transisi yang tidak sah. */
    public void ubahStatus(String baru) {
        List<String> boleh = TRANSISI.get(status);
        if (baru == null || boleh == null || !boleh.contains(baru))
            throw new StatusTidakValidException("Status tidak boleh berubah dari " + status + " ke " + baru);
        status = baru;
    }

    /** Hanya untuk DAO saat memuat data dari database (tanpa cek transisi). */
    public void setStatusDariDatabase(String status) {
        if (!TRANSISI.containsKey(status)) throw new IllegalArgumentException("Status tidak dikenal: " + status);
        this.status = status;
    }

    public double sisaPelunasan() { return Math.max(0, totalBiaya - nominalDp); }

    public int getIdBooking() { return idBooking; }
    public void setIdBooking(int idBooking) { this.idBooking = idBooking; }
    public int getJumlahOrang() { return jumlahOrang; }
    public void setJumlahOrang(int v) { if (v < 0) throw new IllegalArgumentException("Jumlah orang tidak boleh negatif"); this.jumlahOrang = v; }
    public int getJumlahItem() { return jumlahItem; }
    public void setJumlahItem(int v) { if (v < 0) throw new IllegalArgumentException("Jumlah item tidak boleh negatif"); this.jumlahItem = v; }
    public int getJamTambahan() { return jamTambahan; }
    public void setJamTambahan(int v) { if (v < 0) throw new IllegalArgumentException("Jam tambahan tidak boleh negatif"); this.jamTambahan = v; }
    public double getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(double v) { if (v < 0) throw new IllegalArgumentException("Total biaya tidak boleh negatif"); this.totalBiaya = v; }
    public double getNominalDp() { return nominalDp; }
    public void setNominalDp(double v) {
        if (v < 0) throw new IllegalArgumentException("DP tidak boleh negatif");
        if (v > totalBiaya) throw new IllegalArgumentException("DP tidak boleh melebihi total biaya");
        this.nominalDp = v;
    }
    public String getStatus() { return status; }
    public LocalDateTime getBatasBayarDp() { return batasBayarDp; }
    public void setBatasBayarDp(LocalDateTime batasBayarDp) { this.batasBayarDp = batasBayarDp; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public void setPelanggan(Pelanggan pelanggan) { this.pelanggan = pelanggan; }
    public PaketFoto getPaket() { return paket; }
    public void setPaket(PaketFoto paket) { this.paket = paket; }
    public JadwalSesi getJadwal() { return jadwal; }
    public void setJadwal(JadwalSesi jadwal) { this.jadwal = jadwal; }
    public Admin getAdmin() { return admin; }
    public void setAdmin(Admin admin) { this.admin = admin; }
    public List<Pembayaran> getDaftarPembayaran() { return daftarPembayaran; }
    public List<PemakaianProperti> getDaftarPemakaian() { return daftarPemakaian; }
}
