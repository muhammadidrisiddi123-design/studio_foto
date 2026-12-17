package studiofoto.service;

import studiofoto.dao.BookingDao;
import studiofoto.dao.PembayaranDao;
import studiofoto.dao.PropertiDao;
import studiofoto.dto.RingkasanDashboard;

public class DashboardService extends BaseService {
    /** Properti dengan stok tersedia <= batas ini dihitung "menipis". */
    public static final int BATAS_STOK_MENIPIS = 1;

    private final BookingDao bookingDao = new BookingDao();
    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final PropertiDao propertiDao = new PropertiDao();

    public RingkasanDashboard ringkasan() {
        return transaksi(c -> {
            bookingDao.batalkanKedaluwarsa(c);  // DP lewat batas waktu -> DIBATALKAN
            return new RingkasanDashboard(
                    bookingDao.hitungHariIni(c),
                    bookingDao.hitungMenungguDp(c),
                    bookingDao.hitungSesiMingguIni(c),
                    propertiDao.hitungMenipis(c, BATAS_STOK_MENIPIS),
                    bookingDao.jadwalHariIni(c),
                    pembayaranDao.menungguVerifikasi(c));
        });
    }
}
