package studiofoto.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Satu baris untuk tabel Daftar Booking / Jadwal Sesi (dibaca dari view v_daftar_booking). */
public class BarisBooking {
    public final int idBooking;
    public final String pelanggan, paket, fotografer, studio, status, labelStatus;
    public final LocalDate tanggal;
    public final LocalTime jamMulai, jamSelesai;
    public final double totalBiaya, nominalDp;

    public BarisBooking(int idBooking, String pelanggan, String paket, LocalDate tanggal, LocalTime jamMulai,
                        LocalTime jamSelesai, String fotografer, String studio, double totalBiaya,
                        double nominalDp, String status, String labelStatus) {
        this.idBooking = idBooking; this.pelanggan = pelanggan; this.paket = paket; this.tanggal = tanggal;
        this.jamMulai = jamMulai; this.jamSelesai = jamSelesai; this.fotografer = fotografer; this.studio = studio;
        this.totalBiaya = totalBiaya; this.nominalDp = nominalDp; this.status = status; this.labelStatus = labelStatus;
    }

    public String kodeBooking() { return String.format("BK%03d", idBooking); }
}
