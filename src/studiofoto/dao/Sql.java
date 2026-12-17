package studiofoto.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;

/** Fungsi bantu kecil untuk PreparedStatement. */
final class Sql {
    private Sql() { }

    static BigDecimal bd(double v) { return BigDecimal.valueOf(v); }

    static void desimalAtauNull(PreparedStatement ps, int i, Double v) throws SQLException {
        if (v == null) ps.setNull(i, Types.NUMERIC); else ps.setBigDecimal(i, bd(v));
    }

    static void waktuAtauNull(PreparedStatement ps, int i, LocalDateTime v) throws SQLException {
        if (v == null) ps.setNull(i, Types.TIMESTAMP); else ps.setObject(i, v, Types.TIMESTAMP);
    }
}
