package studiofoto.service;

import studiofoto.exception.DataAksesException;
import studiofoto.exception.JadwalBentrokException;
import studiofoto.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Induk semua Service: membuka koneksi (try-with-resources), mengatur
 * commit/rollback, dan membungkus SQLException menjadi DataAksesException.
 */
public abstract class BaseService {
    @FunctionalInterface
    protected interface Kerja<T> {
        T jalankan(Connection c) throws SQLException;
    }

    /** Operasi baca / satu langkah (autocommit). */
    protected <T> T baca(Kerja<T> kerja) {
        try (Connection c = KoneksiDatabase.getConnection()) {
            return kerja.jalankan(c);
        } catch (SQLException e) {
            throw petakan(e);
        }
    }

    /** Operasi bertahap dalam satu transaksi: commit bila sukses, rollback bila gagal. */
    protected <T> T transaksi(Kerja<T> kerja) {
        try (Connection c = KoneksiDatabase.getConnection()) {
            c.setAutoCommit(false);
            try {
                T hasil = kerja.jalankan(c);
                c.commit();
                return hasil;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw petakan(e);
        }
    }

    private RuntimeException petakan(SQLException e) {
        if ("23P01".equals(e.getSQLState()))   // exclusion_violation: dijaga constraint database
            return new JadwalBentrokException("Jadwal bentrok: fotografer atau studio sudah terpakai pada jam tersebut");
        if ("08001".equals(e.getSQLState()) || "08004".equals(e.getSQLState()) || "28P01".equals(e.getSQLState()))
            return new DataAksesException("Tidak dapat terhubung ke database. Periksa db.properties dan pastikan PostgreSQL berjalan.", e);
        return new DataAksesException("Kesalahan database: " + e.getMessage(), e);
    }
}
