package studiofoto.dao;

import studiofoto.model.PaketFoto;
import studiofoto.model.PaketKeluarga;
import studiofoto.model.PaketPrewedding;
import studiofoto.model.PaketProduk;
import studiofoto.model.PaketWisuda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Membaca jenis_paket lalu membuat subkelas PaketFoto yang sesuai. */
public class PaketFotoDao implements CrudDao<PaketFoto> {
    static PaketFoto petakan(ResultSet rs) throws SQLException {
        String jenis = rs.getString("jenis_paket");
        PaketFoto p;
        switch (jenis) {
            case PaketFoto.PREWEDDING: p = new PaketPrewedding(rs.getDouble("biaya_lokasi")); break;
            case PaketFoto.WISUDA:     p = new PaketWisuda(rs.getDouble("tarif_per_orang")); break;
            case PaketFoto.KELUARGA:   p = new PaketKeluarga(rs.getDouble("tarif_per_jam"), rs.getDouble("biaya_tambahan_orang")); break;
            case PaketFoto.PRODUK:     p = new PaketProduk(rs.getDouble("tarif_per_item")); break;
            default: throw new SQLException("jenis_paket tidak dikenal: " + jenis);
        }
        p.setIdPaket(rs.getInt("id_paket"));
        p.setNamaPaket(rs.getString("nama_paket"));
        p.setDurasiJam(rs.getInt("durasi_jam"));
        p.setTarifDasar(rs.getDouble("tarif_dasar"));
        return p;
    }

    /** Mengisi parameter 1..9: nama, jenis, durasi, dasar, lokasi, per_orang, per_jam, tambahan_orang, per_item. */
    private void isi(PreparedStatement ps, PaketFoto p) throws SQLException {
        ps.setString(1, p.getNamaPaket());
        ps.setString(2, p.getJenisPaket());
        ps.setInt(3, p.getDurasiJam());
        ps.setBigDecimal(4, Sql.bd(p.getTarifDasar()));
        Double lokasi = null, perOrang = null, perJam = null, tambahan = null, perItem = null;
        if (p instanceof PaketPrewedding) lokasi = ((PaketPrewedding) p).getBiayaLokasi();
        if (p instanceof PaketWisuda) perOrang = ((PaketWisuda) p).getTarifPerOrang();
        if (p instanceof PaketKeluarga) {
            perJam = ((PaketKeluarga) p).getTarifPerJam();
            tambahan = ((PaketKeluarga) p).getBiayaTambahanOrang();
        }
        if (p instanceof PaketProduk) perItem = ((PaketProduk) p).getTarifPerItem();
        Sql.desimalAtauNull(ps, 5, lokasi);
        Sql.desimalAtauNull(ps, 6, perOrang);
        Sql.desimalAtauNull(ps, 7, perJam);
        Sql.desimalAtauNull(ps, 8, tambahan);
        Sql.desimalAtauNull(ps, 9, perItem);
    }

    @Override public PaketFoto simpan(Connection c, PaketFoto p) throws SQLException {
        String sql = "INSERT INTO paket_foto (nama_paket, jenis_paket, durasi_jam, tarif_dasar, biaya_lokasi, "
                + "tarif_per_orang, tarif_per_jam, biaya_tambahan_orang, tarif_per_item) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_paket";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); p.setIdPaket(rs.getInt(1)); }
        }
        return p;
    }

    @Override public void ubah(Connection c, PaketFoto p) throws SQLException {
        String sql = "UPDATE paket_foto SET nama_paket = ?, jenis_paket = ?, durasi_jam = ?, tarif_dasar = ?, "
                + "biaya_lokasi = ?, tarif_per_orang = ?, tarif_per_jam = ?, biaya_tambahan_orang = ?, "
                + "tarif_per_item = ? WHERE id_paket = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(10, p.getIdPaket());
            ps.executeUpdate();
        }
    }

    @Override public void hapus(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM paket_foto WHERE id_paket = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override public Optional<PaketFoto> cari(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM paket_foto WHERE id_paket = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(petakan(rs)) : Optional.<PaketFoto>empty(); }
        }
    }

    @Override public List<PaketFoto> semua(Connection c) throws SQLException {
        List<PaketFoto> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM paket_foto ORDER BY id_paket");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
        }
        return hasil;
    }
}
