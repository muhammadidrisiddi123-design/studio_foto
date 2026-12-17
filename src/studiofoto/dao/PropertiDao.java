package studiofoto.dao;

import studiofoto.model.Properti;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PropertiDao implements CrudDao<Properti> {
    static Properti petakan(ResultSet rs) throws SQLException {
        Properti p = new Properti();
        p.setIdProperti(rs.getInt("id_properti"));
        p.setNamaProperti(rs.getString("nama_properti"));
        p.setKategori(rs.getString("kategori"));
        p.setStokTotal(rs.getInt("stok_total"));
        p.setStokTersedia(rs.getInt("stok_tersedia"));
        return p;
    }

    @Override public Properti simpan(Connection c, Properti p) throws SQLException {
        String sql = "INSERT INTO properti (nama_properti, kategori, stok_total, stok_tersedia) VALUES (?, ?, ?, ?) RETURNING id_properti";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNamaProperti());
            ps.setString(2, p.getKategori());
            ps.setInt(3, p.getStokTotal());
            ps.setInt(4, p.getStokTersedia());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); p.setIdProperti(rs.getInt(1)); }
        }
        return p;
    }

    @Override public void ubah(Connection c, Properti p) throws SQLException {
        String sql = "UPDATE properti SET nama_properti = ?, kategori = ?, stok_total = ?, stok_tersedia = ? WHERE id_properti = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNamaProperti());
            ps.setString(2, p.getKategori());
            ps.setInt(3, p.getStokTotal());
            ps.setInt(4, p.getStokTersedia());
            ps.setInt(5, p.getIdProperti());
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM properti WHERE id_properti = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public Optional<Properti> cari(Connection c, int id) throws SQLException {
        return cari(c, id, false);
    }

    /** Mengunci baris selama transaksi agar dua admin tidak memakai stok yang sama bersamaan. */
    public Optional<Properti> cariUntukUpdate(Connection c, int id) throws SQLException {
        return cari(c, id, true);
    }

    private Optional<Properti> cari(Connection c, int id, boolean kunci) throws SQLException {
        String sql = "SELECT * FROM properti WHERE id_properti = ?" + (kunci ? " FOR UPDATE" : "");
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<Properti>empty(); }
        }
    }

    @Override public List<Properti> semua(Connection c) throws SQLException {
        List<Properti> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM properti ORDER BY kategori, nama_properti");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        }
        return hasil;
    }

    public int hitungMenipis(Connection c, int batas) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM properti WHERE stok_tersedia <= ?")) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }
}
