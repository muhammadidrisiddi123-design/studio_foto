package studiofoto.dto;

import java.time.LocalDateTime;

public class BarisVerifikasi {
    public final int idPembayaran, idBooking;
    public final String pelanggan, jenis, metode;
    public final double jumlah;
    public final LocalDateTime tanggalBayar;

    public BarisVerifikasi(int idPembayaran, int idBooking, String pelanggan, String jenis, double jumlah,
                           String metode, LocalDateTime tanggalBayar) {
        this.idPembayaran = idPembayaran; this.idBooking = idBooking; this.pelanggan = pelanggan;
        this.jenis = jenis; this.jumlah = jumlah; this.metode = metode; this.tanggalBayar = tanggalBayar;
    }

    public String kodeBooking() { return String.format("BK%03d", idBooking); }
}
