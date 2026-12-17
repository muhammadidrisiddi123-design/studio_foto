package studiofoto.dao;

import studiofoto.dto.BarisBooking;
import studiofoto.dto.BarisJadwalHariIni;
import studiofoto.model.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingDao implements CrudDao<Booking> {
    private final PelangganDao pelangganDao = new PelangganDao();
    private final PaketFotoDao paketDao = new PaketFotoDao();
    private final JadwalSesiDao jadwalDao = new JadwalSesiDao();
    private final AdminDao adminDao = new AdminDao();
    private final PembayaranDao pembayaranDao = new PembayaranDao();
    private final PemakaianPropertiDao pemakaianDao = new PemakaianPropertiDao();

    @Override public Booking simpan(Connection c, Booking b) throws SQLException {
        String sql = "INSERT INTO booking (id_pelanggan, id_paket, id_jadwal, id_admin, jumlah_orang, jumlah_item, "
                + "jam_tambahan, total_biaya, nominal_dp, status, batas_bayar_dp) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_booking";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getPelanggan().getIdPelanggan());
            ps.setInt(2, b.getPaket().getIdPaket());
            ps.setInt(3, b.getJadwal().getIdJadwal());
            ps.setInt(4, b.getAdmin().getIdAdmin());
            ps.setInt(5, b.getJumlahOrang());
            ps.setInt(6, b.getJumlahItem());
            ps.setInt(7, b.getJamTambahan());
            ps.setBigDecimal(8, Sql.bd(b.getTotalBiaya()));
            ps.setBigDecimal(9, Sql.bd(b.getNominalDp()));
            ps.setString(10, b.getStatus());
            Sql.waktuAtauNull(ps, 11, b.getBatasBayarDp());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); b.setIdBooking(rs.getInt(1)); }
        }
        return b;
    }

    @Override public void ubah(Connection c, Booking b) throws SQLException {
        String sql = "UPDATE booking SET jumlah_orang = ?, jumlah_item = ?, jam_tambahan = ?, total_biaya = ?, "
                + "nominal_dp = ?, status = ?, batas_bayar_dp = ? WHERE id_booking = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getJumlahOrang());
            ps.setInt(2, b.getJumlahItem());
            ps.setInt(3, b.getJamTambahan());
            ps.setBigDecimal(4, Sql.bd(b.getTotalBiaya()));
            ps.setBigDecimal(5, Sql.bd(b.getNominalDp()));
            ps.setString(6, b.getStatus());
            Sql.waktuAtauNull(ps, 7, b.getBatasBayarDp());
            ps.setInt(8, b.getIdBooking());
            ps.executeUpdate();
        }
    }

    public void ubahStatus(Connection c, int idBooking, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE booking SET status = ? WHERE id_booking = ?")) {
            ps.setString(1, status);
            ps.setInt(2, idBooking);
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM booking WHERE id_booking = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Memuat booking lengkap beserta pelanggan, paket, jadwal, admin, pembayaran, dan pemakaian properti. */
    @Override public Optional<Booking> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM booking WHERE id_booking = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Booking b = new Booking();
                b.setIdBooking(rs.getInt("id_booking"));
                b.setJumlahOrang(rs.getInt("jumlah_orang"));
                b.setJumlahItem(rs.getInt("jumlah_item"));
                b.setJamTambahan(rs.getInt("jam_tambahan"));
                b.setTotalBiaya(rs.getDouble("total_biaya"));
                b.setNominalDp(rs.getDouble("nominal_dp"));
                b.setStatusDariDatabase(rs.getString("status"));
                Timestamp batas = rs.getTimestamp("batas_bayar_dp");
                b.setBatasBayarDp(batas == null ? null : batas.toLocalDateTime());
                b.setPelanggan(pelangganDao.cari(c, rs.getInt("id_pelanggan")).orElse(null));
                b.setPaket(paketDao.cari(c, rs.getInt("id_paket")).orElse(null));
                b.setJadwal(jadwalDao.cari(c, rs.getInt("id_jadwal")).orElse(null));
                b.setAdmin(adminDao.cari(c, rs.getInt("id_admin")).orElse(null));
                b.getDaftarPembayaran().addAll(pembayaranDao.daftarByBooking(c, b.getIdBooking()));
                b.getDaftarPemakaian().addAll(pemakaianDao.daftarByBooking(c, b.getIdBooking()));
                return Optional.of(b);
            }
        }
    }

    @Override public List<Booking> semua(Connection c) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT id_booking FROM booking ORDER BY id_booking");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ids.add(rs.getInt(1));
        }
        List<Booking> hasil = new ArrayList<>();
        for (int id : ids) cari(c, id).ifPresent(hasil::add);
        return hasil;
    }

    // ---------- query untuk layar (membaca view v_daftar_booking) ----------

    public List<BarisBooking> daftarRingkas(Connection c, String kata, String status, LocalDate tanggal) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM v_daftar_booking WHERE 1 = 1");
        List<Object> param = new ArrayList<>();
        if (kata != null && !kata.trim().isEmpty()) {
            String angka = kata.replaceAll("[^0-9]", "");
            sql.append(" AND (LOWER(pelanggan) LIKE ?");
            param.add("%" + kata.trim().toLowerCase() + "%");
            if (!angka.isEmpty()) { sql.append(" OR id_booking = ?"); param.add(Integer.parseInt(angka)); }
            sql.append(")");
        }
        if (status != null && !status.isEmpty()) { sql.append(" AND status = ?"); param.add(status); }
        if (tanggal != null) { sql.append(" AND tanggal = ?"); param.add(tanggal); }
        sql.append(" ORDER BY id_booking DESC");

        List<BarisBooking> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < param.size(); i++) ps.setObject(i + 1, param.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new BarisBooking(rs.getInt("id_booking"), rs.getString("pelanggan"), rs.getString("paket"),
                            rs.getObject("tanggal", LocalDate.class), rs.getObject("jam_mulai", LocalTime.class),
                            rs.getObject("jam_selesai", LocalTime.class), rs.getString("fotografer"), rs.getString("studio"),
                            rs.getDouble("total_biaya"), rs.getDouble("nominal_dp"), rs.getString("status"),
                            rs.getString("label_status")));
                }
            }
        }
        return hasil;
    }

    /** Booking DIPESAN yang melewati batas bayar DP otomatis dibatalkan (trigger membebaskan jadwal). */
    public int batalkanKedaluwarsa(Connection c) throws SQLException {
        String sql = "UPDATE booking SET status = 'DIBATALKAN' WHERE status = 'DIPESAN' "
                + "AND batas_bayar_dp IS NOT NULL AND batas_bayar_dp < now()";
        try (PreparedStatement ps = c.prepareStatement(sql)) { return ps.executeUpdate(); }
    }

    private int hitung(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int hitungHariIni(Connection c) throws SQLException {
        return hitung(c, "SELECT COUNT(*) FROM booking b JOIN jadwal_sesi j ON j.id_jadwal = b.id_jadwal "
                + "WHERE j.tanggal = CURRENT_DATE AND b.status <> 'DIBATALKAN'");
    }

    public int hitungMenungguDp(Connection c) throws SQLException {
        return hitung(c, "SELECT COUNT(*) FROM booking WHERE status = 'DIPESAN'");
    }

    public int hitungSesiMingguIni(Connection c) throws SQLException {
        return hitung(c, "SELECT COUNT(*) FROM booking b JOIN jadwal_sesi j ON j.id_jadwal = b.id_jadwal "
                + "WHERE b.status <> 'DIBATALKAN' AND j.tanggal >= date_trunc('week', CURRENT_DATE) "
                + "AND j.tanggal < date_trunc('week', CURRENT_DATE) + interval '7 days'");
    }

    public List<BarisJadwalHariIni> jadwalHariIni(Connection c) throws SQLException {
        String sql = "SELECT j.jam_mulai, j.jam_selesai, pl.nama AS pelanggan, pk.nama_paket, s.nama_studio, f.nama AS fotografer "
                + "FROM booking b JOIN jadwal_sesi j ON j.id_jadwal = b.id_jadwal "
                + "JOIN pelanggan pl ON pl.id_pelanggan = b.id_pelanggan JOIN paket_foto pk ON pk.id_paket = b.id_paket "
                + "JOIN studio s ON s.id_studio = j.id_studio JOIN fotografer f ON f.id_fotografer = j.id_fotografer "
                + "WHERE j.tanggal = CURRENT_DATE AND b.status <> 'DIBATALKAN' ORDER BY j.jam_mulai";
        List<BarisJadwalHariIni> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String jam = rs.getObject("jam_mulai", LocalTime.class) + " - " + rs.getObject("jam_selesai", LocalTime.class);
                hasil.add(new BarisJadwalHariIni(jam, rs.getString("pelanggan"), rs.getString("nama_paket"),
                        rs.getString("nama_studio"), rs.getString("fotografer")));
            }
        }
        return hasil;
    }
}
