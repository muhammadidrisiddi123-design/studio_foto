package studiofoto.dao;

import studiofoto.model.Studio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudioDao implements CrudDao<Studio> {
    static Studio petakan(ResultSet rs) throws SQLException {
        Studio s = new Studio();
        s.setIdStudio(rs.getInt("id_studio"));
        s.setNamaStudio(rs.getString("nama_studio"));
        s.setKapasitas(rs.getInt("kapasitas"));
        return s;
    }

    @Override public Studio simpan(Connection c, Studio s) throws SQLException {
        String sql = "INSERT INTO studio (nama_studio, kapasitas) VALUES (?, ?) RETURNING id_studio";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNamaStudio());
            ps.setInt(2, s.getKapasitas());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); s.setIdStudio(rs.getInt(1)); }
        }
        return s;
    }

    @Override public void ubah(Connection c, Studio s) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE studio SET nama_studio = ?, kapasitas = ? WHERE id_studio = ?")) {
            ps.setString(1, s.getNamaStudio());
            ps.setInt(2, s.getKapasitas());
            ps.setInt(3, s.getIdStudio());
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM studio WHERE id_studio = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public Optional<Studio> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM studio WHERE id_studio = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<Studio>empty(); }
        }
    }

    @Override public List<Studio> semua(Connection c) throws SQLException {
        List<Studio> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM studio ORDER BY nama_studio");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        }
        return hasil;
    }
}
