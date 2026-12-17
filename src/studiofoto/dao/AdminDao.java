package studiofoto.dao;

import studiofoto.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Hanya membaca: dipakai untuk login dan untuk mengisi relasi Booking/Pembayaran. */
public class AdminDao {
    static Admin petakan(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setIdAdmin(rs.getInt("id_admin"));
        a.setNama(rs.getString("nama"));
        a.setUsername(rs.getString("username"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setEmail(rs.getString("email"));
        a.setNoTelepon(rs.getString("no_telepon"));
        return a;
    }

    public Optional<Admin> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM admin WHERE id_admin = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<Admin>empty(); }
        }
    }

    /** Password dicocokkan di database dengan crypt() terhadap password_hash (bcrypt). */
    public Optional<Admin> login(Connection c, String username, String password) throws SQLException {
        String sql = "SELECT * FROM admin WHERE username = ? AND password_hash = crypt(?, password_hash)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<Admin>empty(); }
        }
    }
}
