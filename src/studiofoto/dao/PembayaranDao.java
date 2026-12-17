package studiofoto.dao;

import studiofoto.dto.BarisVerifikasi;
import studiofoto.model.Pembayaran;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PembayaranDao implements CrudDao<Pembayaran> {
    private final AdminDao adminDao = new AdminDao();

    private Pembayaran petakan(Connection c, ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran();
        p.setIdPembayaran(rs.getInt("id_pembayaran"));
        p.setIdBooking(rs.getInt("id_booking"));
        p.setJenisPembayaran(rs.getString("jenis_pembayaran"));
        p.setJumlah(rs.getDouble("jumlah"));
        p.setMetode(rs.getString("metode"));
        p.setTanggalBayar(rs.getTimestamp("tanggal_bayar").toLocalDateTime());
        p.setStatusVerifikasi(rs.getString("status_verifikasi"));
        int idAdmin = rs.getInt("id_admin");
        int idVerif = rs.getInt("id_verifikator");
        boolean verifNull = rs.wasNull();
        p.setAdmin(adminDao.cari(c, idAdmin).orElse(null));
        p.setVerifikator(verifNull ? null : adminDao.cari(c, idVerif).orElse(null));
        return p;
    }

    @Override public Pembayaran simpan(Connection c, Pembayaran p) throws SQLException {
        String sql = "INSERT INTO pembayaran (id_booking, id_admin, jenis_pembayaran, jumlah, metode, tanggal_bayar, "
                + "status_verifikasi, id_verifikator) VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_pembayaran";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getIdBooking());
            ps.setInt(2, p.getAdmin().getIdAdmin());
            ps.setString(3, p.getJenisPembayaran());
            ps.setBigDecimal(4, Sql.bd(p.getJumlah()));
            ps.setString(5, p.getMetode());
            Sql.waktuAtauNull(ps, 6, p.getTanggalBayar());
            ps.setString(7, p.getStatusVerifikasi());
            if (p.getVerifikator() == null) ps.setNull(8, Types.INTEGER); else ps.setInt(8, p.getVerifikator().getIdAdmin());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); p.setIdPembayaran(rs.getInt(1)); }
        }
        return p;
    }

    @Override public void ubah(Connection c, Pembayaran p) throws SQLException {
        String sql = "UPDATE pembayaran SET jumlah = ?, metode = ?, status_verifikasi = ?, id_verifikator = ? WHERE id_pembayaran = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, Sql.bd(p.getJumlah()));
            ps.setString(2, p.getMetode());
            ps.setString(3, p.getStatusVerifikasi());
            if (p.getVerifikator() == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, p.getVerifikator().getIdAdmin());
            ps.setInt(5, p.getIdPembayaran());
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM pembayaran WHERE id_pembayaran = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public Optional<Pembayaran> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM pembayaran WHERE id_pembayaran = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(c, rs)) : Optional.<Pembayaran>empty(); }
        }
    }

    @Override public List<Pembayaran> semua(Connection c) throws SQLException {
        List<Pembayaran> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM pembayaran ORDER BY tanggal_bayar DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(c, rs));
        }
        return hasil;
    }

    public List<Pembayaran> daftarByBooking(Connection c, int idBooking) throws SQLException {
        List<Pembayaran> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM pembayaran WHERE id_booking = ? ORDER BY tanggal_bayar")) {
            ps.setInt(1, idBooking);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) hasil.add(petakan(c, rs)); }
        }
        return hasil;
    }

    public boolean adaTerverifikasi(Connection c, int idBooking, String jenis) throws SQLException {
        String sql = "SELECT 1 FROM pembayaran WHERE id_booking = ? AND jenis_pembayaran = ? AND status_verifikasi = 'TERVERIFIKASI'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBooking);
            ps.setString(2, jenis);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public List<BarisVerifikasi> menungguVerifikasi(Connection c) throws SQLException {
        String sql = "SELECT p.id_pembayaran, p.id_booking, pl.nama, p.jenis_pembayaran, p.jumlah, p.metode, p.tanggal_bayar "
                + "FROM pembayaran p JOIN booking b ON b.id_booking = p.id_booking "
                + "JOIN pelanggan pl ON pl.id_pelanggan = b.id_pelanggan "
                + "WHERE p.status_verifikasi = 'MENUNGGU' ORDER BY p.tanggal_bayar";
        List<BarisVerifikasi> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp t = rs.getTimestamp("tanggal_bayar");
                hasil.add(new BarisVerifikasi(rs.getInt("id_pembayaran"), rs.getInt("id_booking"), rs.getString("nama"),
                        rs.getString("jenis_pembayaran"), rs.getDouble("jumlah"), rs.getString("metode"), t.toLocalDateTime()));
            }
        }
        return hasil;
    }
}
