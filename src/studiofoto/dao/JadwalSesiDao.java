package studiofoto.dao;

import studiofoto.model.Fotografer;
import studiofoto.model.JadwalSesi;
import studiofoto.model.Studio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JadwalSesiDao implements CrudDao<JadwalSesi> {
    private static final String DASAR =
            "SELECT j.id_jadwal, j.tanggal, j.jam_mulai, j.jam_selesai, j.aktif, "
            + "f.id_fotografer, f.nama, f.no_telepon, f.spesialisasi, f.status_aktif, "
            + "s.id_studio, s.nama_studio, s.kapasitas "
            + "FROM jadwal_sesi j JOIN fotografer f ON f.id_fotografer = j.id_fotografer "
            + "JOIN studio s ON s.id_studio = j.id_studio ";

    private static JadwalSesi petakan(ResultSet rs) throws SQLException {
        JadwalSesi j = new JadwalSesi();
        j.setIdJadwal(rs.getInt("id_jadwal"));
        j.setTanggal(rs.getObject("tanggal", LocalDate.class));
        j.setJamMulai(rs.getObject("jam_mulai", LocalTime.class));
        j.setJamSelesai(rs.getObject("jam_selesai", LocalTime.class));
        j.setAktif(rs.getBoolean("aktif"));
        Fotografer f = FotograferDao.petakan(rs);
        Studio s = StudioDao.petakan(rs);
        j.setFotografer(f);
        j.setStudio(s);
        return j;
    }

    /**
     * Cek bentrok (sama dengan Bab 6.d proposal): fotografer ATAU studio yang sama,
     * pada tanggal yang sama, dengan jam beririsan. Hanya jadwal aktif (booking tidak dibatalkan).
     */
    public boolean adaBentrok(Connection c, int idFotografer, int idStudio, LocalDate tanggal,
                              LocalTime mulai, LocalTime selesai) throws SQLException {
        String sql = "SELECT 1 FROM jadwal_sesi j WHERE j.aktif AND j.tanggal = ? "
                + "AND (j.id_fotografer = ? OR j.id_studio = ?) AND j.jam_mulai < ? AND j.jam_selesai > ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, tanggal);
            ps.setInt(2, idFotografer);
            ps.setInt(3, idStudio);
            ps.setObject(4, selesai);
            ps.setObject(5, mulai);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override public JadwalSesi simpan(Connection c, JadwalSesi j) throws SQLException {
        String sql = "INSERT INTO jadwal_sesi (id_fotografer, id_studio, tanggal, jam_mulai, jam_selesai) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id_jadwal";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, j.getFotografer().getIdFotografer());
            ps.setInt(2, j.getStudio().getIdStudio());
            ps.setObject(3, j.getTanggal());
            ps.setObject(4, j.getJamMulai());
            ps.setObject(5, j.getJamSelesai());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); j.setIdJadwal(rs.getInt(1)); }
        }
        return j;
    }

    @Override public void ubah(Connection c, JadwalSesi j) throws SQLException {
        String sql = "UPDATE jadwal_sesi SET id_fotografer = ?, id_studio = ?, tanggal = ?, jam_mulai = ?, "
                + "jam_selesai = ?, aktif = ? WHERE id_jadwal = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, j.getFotografer().getIdFotografer());
            ps.setInt(2, j.getStudio().getIdStudio());
            ps.setObject(3, j.getTanggal());
            ps.setObject(4, j.getJamMulai());
            ps.setObject(5, j.getJamSelesai());
            ps.setBoolean(6, j.isAktif());
            ps.setInt(7, j.getIdJadwal());
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM jadwal_sesi WHERE id_jadwal = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public Optional<JadwalSesi> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(DASAR + "WHERE j.id_jadwal = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<JadwalSesi>empty(); }
        }
    }

    @Override public List<JadwalSesi> semua(Connection c) throws SQLException {
        List<JadwalSesi> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(DASAR + "ORDER BY j.tanggal, j.jam_mulai");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        }
        return hasil;
    }
}
