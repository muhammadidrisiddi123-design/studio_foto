package studiofoto.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Isian form "Booking Baru" yang dikirim layar ke BookingService. */
public class PermintaanBooking {
    public int idPelanggan, idPaket, idFotografer, idStudio;
    public LocalDate tanggal;
    public LocalTime jamMulai, jamSelesai;
    public int jumlahOrang, jumlahItem, jamTambahan;
    public double nominalDp;
}
