package studiofoto.dao;

import studiofoto.model.Pelanggan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PelangganDao implements CrudDao<Pelanggan> {
    static Pelanggan petakan(ResultSet rs) throws SQLException {
        return new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"),
                rs.getString("no_telepon"), rs.getString("email"));
    }

    @Override public Pelanggan simpan(Connection c, Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_telepon, email) VALUES (?, ?, ?) RETURNING id_pelanggan";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoTelepon());
            ps.setString(3, p.getEmail());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); p.setIdPelanggan(rs.getInt(1)); }
        }
        return p;
    }

    @Override public void ubah(Connection c, Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_telepon = ?, email = ? WHERE id_pelanggan = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoTelepon());
            ps.setString(3, p.getEmail());
            ps.setInt(4, p.getIdPelanggan());
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public Optional<Pelanggan> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<Pelanggan>empty(); }
        }
    }

    @Override public List<Pelanggan> semua(Connection c) throws SQLException {
        List<Pelanggan> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM pelanggan ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        }
        return hasil;
    }
}
