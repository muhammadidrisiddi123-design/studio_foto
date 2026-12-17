package studiofoto.dto;

import java.util.List;

public class RingkasanDashboard {
    public final int bookingHariIni, menungguDp, sesiMingguIni, stokMenipis;
    public final List<BarisJadwalHariIni> jadwalHariIni;
    public final List<BarisVerifikasi> menungguVerifikasi;

    public RingkasanDashboard(int bookingHariIni, int menungguDp, int sesiMingguIni, int stokMenipis,
                              List<BarisJadwalHariIni> jadwalHariIni, List<BarisVerifikasi> menungguVerifikasi) {
        this.bookingHariIni = bookingHariIni; this.menungguDp = menungguDp; this.sesiMingguIni = sesiMingguIni;
        this.stokMenipis = stokMenipis; this.jadwalHariIni = jadwalHariIni; this.menungguVerifikasi = menungguVerifikasi;
    }
}
