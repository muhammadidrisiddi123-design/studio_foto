package studiofoto.model;

/**
 * Kelas abstrak untuk semua jenis paket. Setiap subkelas menghitung biayanya
 * sendiri (polimorfisme); pemanggil cukup memanggil hitungBiaya() (abstraksi).
 */
public abstract class PaketFoto {
    public static final String PREWEDDING = "PREWEDDING";
    public static final String WISUDA = "WISUDA";
    public static final String KELUARGA = "KELUARGA";
    public static final String PRODUK = "PRODUK";

    private int idPaket;
    private String namaPaket;
    private int durasiJam = 1;
    private double tarifDasar;

    public abstract String getJenisPaket();

    /** Hitung biaya paket. Parameter yang tidak relevan untuk jenis tertentu diabaikan. */
    public abstract double hitungBiaya(int jumlahOrang, int jumlahItem, int jamTambahan);

    /** Petunjuk untuk layar: kolom isian mana yang dipakai paket ini. */
    public boolean butuhJumlahOrang() { return false; }
    public boolean butuhJumlahItem() { return false; }
    public boolean butuhJamTambahan() { return false; }

    public int getIdPaket() { return idPaket; }
    public void setIdPaket(int idPaket) { this.idPaket = idPaket; }
    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) {
        if (namaPaket == null || namaPaket.trim().isEmpty()) throw new IllegalArgumentException("Nama paket wajib diisi");
        this.namaPaket = namaPaket.trim();
    }
    public int getDurasiJam() { return durasiJam; }
    public void setDurasiJam(int durasiJam) {
        if (durasiJam <= 0) throw new IllegalArgumentException("Durasi harus lebih dari 0 jam");
        this.durasiJam = durasiJam;
    }
    public double getTarifDasar() { return tarifDasar; }
    public void setTarifDasar(double tarifDasar) {
        if (tarifDasar < 0) throw new IllegalArgumentException("Tarif dasar tidak boleh negatif");
        this.tarifDasar = tarifDasar;
    }

    protected static double tarifValid(double nilai, String nama) {
        if (nilai < 0) throw new IllegalArgumentException(nama + " tidak boleh negatif");
        return nilai;
    }

    @Override public String toString() { return namaPaket + " [" + getJenisPaket() + "]"; }
}
