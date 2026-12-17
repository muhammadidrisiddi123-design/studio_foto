package studiofoto.dao;

import studiofoto.model.PemakaianProperti;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PemakaianPropertiDao {
    private static final String DASAR =
            "SELECT pp.jumlah, pp.waktu_kembali, p.id_properti, p.nama_properti, p.kategori, p.stok_total, p.stok_tersedia "
            + "FROM pemakaian_properti pp JOIN properti p ON p.id_properti = pp.id_properti ";

    private static PemakaianProperti petakan(ResultSet rs) throws SQLException {
        PemakaianProperti pm = new PemakaianProperti();
        pm.setProperti(PropertiDao.petakan(rs));
        pm.setJumlah(rs.getInt("jumlah"));
        Timestamp t = rs.getTimestamp("waktu_kembali");
        pm.setWaktuKembali(t == null ? null : t.toLocalDateTime());
        return pm;
    }

    /** Menambah pemakaian; bila pasangan booking-properti sudah ada, jumlahnya ditambah. */
    public void tambah(Connection c, int idBooking, int idProperti, int jumlah) throws SQLException {
        String sql = "INSERT INTO pemakaian_properti (id_booking, id_properti, jumlah) VALUES (?, ?, ?) "
                + "ON CONFLICT (id_booking, id_properti) DO UPDATE SET "
                + "jumlah = CASE WHEN pemakaian_properti.waktu_kembali IS NULL "
                + "THEN pemakaian_properti.jumlah + EXCLUDED.jumlah ELSE EXCLUDED.jumlah END, "
                + "waktu_kembali = NULL";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBooking);
            ps.setInt(2, idProperti);
            ps.setInt(3, jumlah);
            ps.executeUpdate();
        }
    }

    public void tandaiKembali(Connection c, int idBooking, int idProperti) throws SQLException {
        String sql = "UPDATE pemakaian_properti SET waktu_kembali = now() "
                + "WHERE id_booking = ? AND id_properti = ? AND waktu_kembali IS NULL";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBooking);
            ps.setInt(2, idProperti);
            ps.executeUpdate();
        }
    }

    public Optional<PemakaianProperti> cari(Connection c, int idBooking, int idProperti) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(DASAR + "WHERE pp.id_booking = ? AND pp.id_properti = ?")) {
            ps.setInt(1, idBooking);
            ps.setInt(2, idProperti);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<PemakaianProperti>empty(); }
        }
    }

    public List<PemakaianProperti> daftarByBooking(Connection c, int idBooking) throws SQLException {
        List<PemakaianProperti> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(DASAR + "WHERE pp.id_booking = ? ORDER BY p.nama_properti")) {
            ps.setInt(1, idBooking);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) hasil.add(petakan(rs)); }
        }
        return hasil;
    }
}
