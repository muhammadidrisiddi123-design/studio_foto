package studiofoto;

import studiofoto.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Cek cepat koneksi JDBC ke PostgreSQL (tanpa GUI). */
public class UjiKoneksi {
    public static void main(String[] args) {
        try (Connection c = KoneksiDatabase.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT current_database(), version()")) {
            rs.next();
            System.out.println("BERHASIL terhubung ke database: " + rs.getString(1));
            System.out.println(rs.getString(2));
            try (ResultSet r2 = st.executeQuery("SELECT COUNT(*) FROM booking")) {
                r2.next();
                System.out.println("Jumlah baris tabel booking: " + r2.getInt(1));
            }
        } catch (SQLException e) {
            System.out.println("GAGAL terhubung: " + e.getMessage());
        }
    }
}
