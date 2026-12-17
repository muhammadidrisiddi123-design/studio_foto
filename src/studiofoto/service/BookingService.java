package studiofoto.service;

import studiofoto.dao.BookingDao;
import studiofoto.dao.FotograferDao;
import studiofoto.dao.JadwalSesiDao;
import studiofoto.dao.PaketFotoDao;
import studiofoto.dao.PelangganDao;
import studiofoto.dao.PembayaranDao;
import studiofoto.dao.PemakaianPropertiDao;
import studiofoto.dao.PropertiDao;
import studiofoto.dao.StudioDao;
import studiofoto.dto.BarisBooking;
import studiofoto.dto.PermintaanBooking;
import studiofoto.exception.JadwalBentrokException;
import studiofoto.exception.StatusTidakValidException;
import studiofoto.model.Admin;
import studiofoto.model.Booking;
import studiofoto.model.Fotografer;
import studiofoto.model.JadwalSesi;
import studiofoto.model.PaketFoto;
import studiofoto.model.Pelanggan;
import studiofoto.model.Pembayaran;
import studiofoto.model.PemakaianProperti;
import studiofoto.model.Properti;
import studiofoto.model.Studio;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Proses bisnis utama: Booking Sesi Foto (Bab 6.d proposal). Setiap langkah = satu transaksi. */
public class BookingService extends BaseService {
    public static final int BATAS_JAM_BAYAR_DP = 24;

    private final BookingDao bookingDao = new BookingDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private final PaketFotoDao paketDao = new PaketFotoDao();
    private final FotograferDao fotograferDao = new FotograferDao();
    private final StudioDao studioDao = new StudioDao();
    private final JadwalSesiDao jadwalDao = new JadwalSesiDao();
    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final PropertiDao propertiDao = new PropertiDao();
    private final PemakaianPropertiDao pemakaianDao = new PemakaianPropertiDao();

    // ---------------- langkah 1: cek jadwal ----------------

    /** @return true bila jadwal AMAN (tidak bentrok). */
    public boolean cekJadwal(final int idFotografer, final int idStudio, final LocalDate tanggal,
                             final LocalTime mulai, final LocalTime selesai) {
        JadwalSesi j = new JadwalSesi();
        j.setTanggal(tanggal);
        j.setJamMulai(mulai);
        j.setJamSelesai(selesai);
        j.validasiJam();
        return baca(c -> !jadwalDao.adaBentrok(c, idFotografer, idStudio, tanggal, mulai, selesai));
    }

    // ---------------- langkah 2: hitung biaya ----------------

    public double hitungBiaya(final int idPaket, final int orang, final int item, final int jamTambahan) {
        PaketFoto paket = baca(c -> paketDao.cari(c, idPaket)
                .orElseThrow(() -> new IllegalArgumentException("Paket tidak ditemukan")));
        return paket.hitungBiaya(orang, item, jamTambahan);
    }

    // ---------------- langkah 3: simpan booking ----------------

    public Booking buatBooking(final PermintaanBooking r, final Admin admin) {
        if (r.tanggal == null || r.jamMulai == null || r.jamSelesai == null)
            throw new IllegalArgumentException("Tanggal dan jam sesi wajib diisi");
        if (r.tanggal.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Tanggal sesi tidak boleh di masa lalu");
        if (r.nominalDp <= 0) throw new IllegalArgumentException("DP harus lebih dari 0");

        return transaksi(c -> {
            Pelanggan pel = pelangganDao.cari(c, r.idPelanggan)
                    .orElseThrow(() -> new IllegalArgumentException("Pelanggan belum dipilih"));
            PaketFoto paket = paketDao.cari(c, r.idPaket)
                    .orElseThrow(() -> new IllegalArgumentException("Paket belum dipilih"));
            Fotografer fot = fotograferDao.cari(c, r.idFotografer)
                    .orElseThrow(() -> new IllegalArgumentException("Fotografer belum dipilih"));
            Studio stu = studioDao.cari(c, r.idStudio)
                    .orElseThrow(() -> new IllegalArgumentException("Studio belum dipilih"));
            if (!fot.isStatusAktif()) throw new IllegalArgumentException("Fotografer " + fot.getNama() + " tidak aktif");
            if (r.jumlahOrang > stu.getKapasitas())
                throw new IllegalArgumentException("Jumlah orang melebihi kapasitas " + stu.getNamaStudio()
                        + " (maks " + stu.getKapasitas() + ")");

            JadwalSesi jadwal = new JadwalSesi();
            jadwal.setTanggal(r.tanggal);
            jadwal.setJamMulai(r.jamMulai);
            jadwal.setJamSelesai(r.jamSelesai);
            jadwal.setFotografer(fot);
            jadwal.setStudio(stu);
            jadwal.validasiJam();
            if (jadwalDao.adaBentrok(c, fot.getIdFotografer(), stu.getIdStudio(), r.tanggal, r.jamMulai, r.jamSelesai))
                throw new JadwalBentrokException("Jadwal bentrok: fotografer atau studio sudah terpakai pada jam tersebut");

            Booking b = new Booking();
            b.setPelanggan(pel);
            b.setPaket(paket);
            b.setJadwal(jadwal);
            b.setAdmin(admin);
            b.setJumlahOrang(r.jumlahOrang);
            b.setJumlahItem(r.jumlahItem);
            b.setJamTambahan(r.jamTambahan);
            b.hitungTotal();
            b.setNominalDp(r.nominalDp);
            b.setBatasBayarDp(LocalDateTime.now().plusHours(BATAS_JAM_BAYAR_DP));

            jadwalDao.simpan(c, jadwal);   // INSERT ... RETURNING id_jadwal
            bookingDao.simpan(c, b);       // INSERT ... RETURNING id_booking
            return b;
        });
    }

    // ---------------- langkah 4: bayar DP ----------------

    public void bayarDp(final int idBooking, final String metode, final Admin admin) {
        transaksi(c -> {
            Booking b = muat(c, idBooking);
            if (!Booking.DIPESAN.equals(b.getStatus()))
                throw new StatusTidakValidException("DP hanya dapat dibayar pada booking berstatus DIPESAN");
            if (b.getBatasBayarDp() != null && b.getBatasBayarDp().isBefore(LocalDateTime.now()))
                throw new StatusTidakValidException("Batas waktu bayar DP sudah lewat");

            Pembayaran p = baru(idBooking, Pembayaran.DP, b.getNominalDp(), metode, admin);
            pembayaranDao.simpan(c, p);
            b.ubahStatus(Booking.DP_DIBAYAR);
            bookingDao.ubahStatus(c, idBooking, b.getStatus());
            return null;
        });
    }

    // ---------------- langkah 5: sesi & properti ----------------

    public void mulaiSesi(final int idBooking) {
        transaksi(c -> {
            Booking b = muat(c, idBooking);
            if (!pembayaranDao.adaTerverifikasi(c, idBooking, Pembayaran.DP))
                throw new StatusTidakValidException("DP belum diverifikasi admin");
            b.ubahStatus(Booking.SESI_BERLANGSUNG);
            bookingDao.ubahStatus(c, idBooking, b.getStatus());
            return null;
        });
    }

    public void pakaiProperti(final int idBooking, final int idProperti, final int jumlah) {
        transaksi(c -> {
            Booking b = muat(c, idBooking);
            if (!Booking.DP_DIBAYAR.equals(b.getStatus()) && !Booking.SESI_BERLANGSUNG.equals(b.getStatus()))
                throw new StatusTidakValidException("Properti hanya dapat dipakai saat status DP_DIBAYAR atau SESI_BERLANGSUNG");
            Properti p = propertiDao.cariUntukUpdate(c, idProperti)
                    .orElseThrow(() -> new IllegalArgumentException("Properti tidak ditemukan"));
            p.pakai(jumlah);                                  // aturan stok ada di kelas Properti
            propertiDao.ubah(c, p);                           // UPDATE properti SET stok_tersedia ...
            pemakaianDao.tambah(c, idBooking, idProperti, jumlah); // INSERT INTO pemakaian_properti
            return null;
        });
    }

    public void kembalikanProperti(final int idBooking, final int idProperti) {
        transaksi(c -> {
            PemakaianProperti pm = pemakaianDao.cari(c, idBooking, idProperti)
                    .orElseThrow(() -> new IllegalArgumentException("Data pemakaian tidak ditemukan"));
            if (pm.sudahKembali()) throw new IllegalArgumentException("Properti sudah dikembalikan");
            Properti p = propertiDao.cariUntukUpdate(c, idProperti)
                    .orElseThrow(() -> new IllegalArgumentException("Properti tidak ditemukan"));
            p.kembalikan(pm.getJumlah());
            propertiDao.ubah(c, p);
            pemakaianDao.tandaiKembali(c, idBooking, idProperti);
            return null;
        });
    }

    public List<PemakaianProperti> daftarPemakaian(final int idBooking) {
        return baca(c -> pemakaianDao.daftarByBooking(c, idBooking));
    }

    public void mulaiEditing(final int idBooking) {
        transaksi(c -> {
            Booking b = muat(c, idBooking);
            for (PemakaianProperti pm : b.getDaftarPemakaian())
                if (!pm.sudahKembali())
                    throw new StatusTidakValidException("Kembalikan dulu properti: " + pm.getProperti().getNamaProperti());
            b.ubahStatus(Booking.EDITING);
            bookingDao.ubahStatus(c, idBooking, b.getStatus());
            return null;
        });
    }

    // ---------------- langkah 6: pelunasan & selesai ----------------

    public void pelunasan(final int idBooking, final String metode, final Admin admin) {
        transaksi(c -> {
            Booking b = muat(c, idBooking);
            if (!Booking.EDITING.equals(b.getStatus()))
                throw new StatusTidakValidException("Pelunasan dilakukan saat status EDITING");
            if (b.sisaPelunasan() > 0) {
                pembayaranDao.simpan(c, baru(idBooking, Pembayaran.PELUNASAN, b.sisaPelunasan(), metode, admin));
            }
            b.ubahStatus(Booking.LUNAS);
            bookingDao.ubahStatus(c, idBooking, b.getStatus());
            return null;
        });
    }

    public void selesaikan(final int idBooking) {
        transaksi(c -> {
            Booking b = muat(c, idBooking);
            if (b.sisaPelunasan() > 0 && !pembayaranDao.adaTerverifikasi(c, idBooking, Pembayaran.PELUNASAN))
                throw new StatusTidakValidException("Pelunasan belum diverifikasi admin");
            b.ubahStatus(Booking.SELESAI);
            bookingDao.ubahStatus(c, idBooking, b.getStatus());
            return null;
        });
    }

    public void batalkan(final int idBooking) {
        transaksi(c -> {
            Booking b = muat(c, idBooking);
            b.ubahStatus(Booking.DIBATALKAN);   // trigger di database membebaskan jadwal
            bookingDao.ubahStatus(c, idBooking, b.getStatus());
            return null;
        });
    }

    // ---------------- daftar untuk layar ----------------

    public List<BarisBooking> daftar(final String kata, final String status, final LocalDate tanggal) {
        return baca(c -> bookingDao.daftarRingkas(c, kata, status, tanggal));
    }

    // ---------------- bantu ----------------

    private Booking muat(Connection c, int idBooking) throws SQLException {
        return bookingDao.cari(c, idBooking)
                .orElseThrow(() -> new IllegalArgumentException("Booking tidak ditemukan"));
    }

    private Pembayaran baru(int idBooking, String jenis, double jumlah, String metode, Admin admin) {
        Pembayaran p = new Pembayaran();
        p.setIdBooking(idBooking);
        p.setJenisPembayaran(jenis);
        p.setJumlah(jumlah);
        p.setMetode(metode);
        p.setAdmin(admin);
        if (!p.validasi()) throw new IllegalArgumentException("Data pembayaran tidak valid (periksa metode dan jumlah)");
        return p;
    }
}
