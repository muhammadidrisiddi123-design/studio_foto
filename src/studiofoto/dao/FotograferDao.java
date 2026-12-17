package studiofoto.dao;

import studiofoto.model.Fotografer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FotograferDao implements CrudDao<Fotografer> {
    static Fotografer petakan(ResultSet rs) throws SQLException {
        Fotografer f = new Fotografer();
        f.setIdFotografer(rs.getInt("id_fotografer"));
        f.setNama(rs.getString("nama"));
        f.setNoTelepon(rs.getString("no_telepon"));
        f.setSpesialisasi(rs.getString("spesialisasi"));
        f.setStatusAktif(rs.getBoolean("status_aktif"));
        return f;
    }

    @Override public Fotografer simpan(Connection c, Fotografer f) throws SQLException {
        String sql = "INSERT INTO fotografer (nama, no_telepon, spesialisasi, status_aktif) VALUES (?, ?, ?, ?) RETURNING id_fotografer";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNama());
            ps.setString(2, f.getNoTelepon());
            ps.setString(3, f.getSpesialisasi());
            ps.setBoolean(4, f.isStatusAktif());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); f.setIdFotografer(rs.getInt(1)); }
        }
        return f;
    }

    @Override public void ubah(Connection c, Fotografer f) throws SQLException {
        String sql = "UPDATE fotografer SET nama = ?, no_telepon = ?, spesialisasi = ?, status_aktif = ? WHERE id_fotografer = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNama());
            ps.setString(2, f.getNoTelepon());
            ps.setString(3, f.getSpesialisasi());
            ps.setBoolean(4, f.isStatusAktif());
            ps.setInt(5, f.getIdFotografer());
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM fotografer WHERE id_fotografer = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public Optional<Fotografer> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM fotografer WHERE id_fotografer = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<Fotografer>empty(); }
        }
    }

    @Override public List<Fotografer> semua(Connection c) throws SQLException {
        List<Fotografer> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM fotografer ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        }
        return hasil;
    }
}
