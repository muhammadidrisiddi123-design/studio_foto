package studiofoto.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak operasi dasar. Connection dikirim dari Service agar beberapa DAO
 * dapat berbagi satu transaksi (commit/rollback diatur Service).
 */
public interface CrudDao<T> {
    T simpan(Connection c, T obj) throws SQLException;
    void ubah(Connection c, T obj) throws SQLException;
    void hapus(Connection c, int id) throws SQLException;
    Optional<T> cari(Connection c, int id) throws SQLException;
    List<T> semua(Connection c) throws SQLException;
}
