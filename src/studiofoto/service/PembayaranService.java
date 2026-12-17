package studiofoto.service;

import studiofoto.dao.BookingDao;
import studiofoto.dao.PembayaranDao;
import studiofoto.dto.BarisVerifikasi;
import studiofoto.exception.StatusTidakValidException;
import studiofoto.model.Admin;
import studiofoto.model.Booking;
import studiofoto.model.Pembayaran;

import java.util.List;

public class PembayaranService extends BaseService {
    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final BookingDao bookingDao = new BookingDao();

    public List<BarisVerifikasi> menungguVerifikasi() {
        return baca(c -> pembayaranDao.menungguVerifikasi(c));
    }

    /** Terima atau tolak pembayaran. Bila ditolak, status booking dikembalikan satu langkah. */
    public void verifikasi(final int idPembayaran, final Admin admin, final boolean terima) {
        transaksi(c -> {
            Pembayaran p = pembayaranDao.cari(c, idPembayaran)
                    .orElseThrow(() -> new IllegalArgumentException("Pembayaran tidak ditemukan"));
            if (!Pembayaran.MENUNGGU.equals(p.getStatusVerifikasi()))
                throw new StatusTidakValidException("Pembayaran ini sudah diproses");
            p.setStatusVerifikasi(terima ? Pembayaran.TERVERIFIKASI : Pembayaran.DITOLAK);
            p.setVerifikator(admin);
            pembayaranDao.ubah(c, p);

            if (!terima) {
                Booking b = bookingDao.cari(c, p.getIdBooking())
                        .orElseThrow(() -> new IllegalArgumentException("Booking tidak ditemukan"));
                if (Pembayaran.DP.equals(p.getJenisPembayaran()) && Booking.DP_DIBAYAR.equals(b.getStatus())) {
                    b.ubahStatus(Booking.DIPESAN);
                    bookingDao.ubahStatus(c, b.getIdBooking(), b.getStatus());
                } else if (Pembayaran.PELUNASAN.equals(p.getJenisPembayaran()) && Booking.LUNAS.equals(b.getStatus())) {
                    b.ubahStatus(Booking.EDITING);
                    bookingDao.ubahStatus(c, b.getIdBooking(), b.getStatus());
                }
            }
            return null;
        });
    }
}
