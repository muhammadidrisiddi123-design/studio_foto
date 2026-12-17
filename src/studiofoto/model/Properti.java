package studiofoto.model;

public class Properti {
    public static final String BACKDROP = "BACKDROP";
    public static final String PROPERTI = "PROPERTI";

    private int idProperti;
    private String namaProperti;
    private String kategori = PROPERTI;
    private int stokTotal;
    private int stokTersedia;

    public int getIdProperti() { return idProperti; }
    public void setIdProperti(int idProperti) { this.idProperti = idProperti; }
    public String getNamaProperti() { return namaProperti; }
    public void setNamaProperti(String namaProperti) {
        if (namaProperti == null || namaProperti.trim().isEmpty()) throw new IllegalArgumentException("Nama properti wajib diisi");
        this.namaProperti = namaProperti.trim();
    }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) {
        if (!BACKDROP.equals(kategori) && !PROPERTI.equals(kategori))
            throw new IllegalArgumentException("Kategori harus BACKDROP atau PROPERTI");
        this.kategori = kategori;
    }
    public int getStokTotal() { return stokTotal; }
    public void setStokTotal(int stokTotal) {
        if (stokTotal < 0) throw new IllegalArgumentException("Stok total tidak boleh negatif");
        this.stokTotal = stokTotal;
    }
    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int stokTersedia) {
        if (stokTersedia < 0) throw new IllegalArgumentException("Stok tidak boleh minus");
        if (stokTersedia > stokTotal) throw new IllegalArgumentException("Stok tersedia melebihi stok total");
        this.stokTersedia = stokTersedia;
    }

    /** Kurangi stok saat properti dipakai sesi. */
    public void pakai(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        if (jumlah > stokTersedia)
            throw new IllegalArgumentException("Stok " + namaProperti + " tidak cukup (tersedia " + stokTersedia + ")");
        stokTersedia -= jumlah;
    }

    /** Tambah stok saat properti dikembalikan. */
    public void kembalikan(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        if (stokTersedia + jumlah > stokTotal)
            throw new IllegalArgumentException("Pengembalian melebihi stok total " + namaProperti);
        stokTersedia += jumlah;
    }

    @Override public String toString() { return namaProperti + " (tersedia " + stokTersedia + "/" + stokTotal + ")"; }
}
