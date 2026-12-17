package studiofoto.model;

/**
 * Keluarga = tarif dasar + (tarif per jam x jam tambahan)
 *          + (biaya tambahan orang x orang di atas batas dasar 4 orang).
 */
public class PaketKeluarga extends PaketFoto {
    public static final int BATAS_DASAR_ORANG = 4;

    private double tarifPerJam;
    private double biayaTambahanOrang;

    public PaketKeluarga(double tarifPerJam, double biayaTambahanOrang) {
        setTarifPerJam(tarifPerJam);
        setBiayaTambahanOrang(biayaTambahanOrang);
    }

    @Override public String getJenisPaket() { return KELUARGA; }
    @Override public boolean butuhJumlahOrang() { return true; }
    @Override public boolean butuhJamTambahan() { return true; }
    public double getTarifPerJam() { return tarifPerJam; }
    public void setTarifPerJam(double v) { this.tarifPerJam = tarifValid(v, "Tarif per jam"); }
    public double getBiayaTambahanOrang() { return biayaTambahanOrang; }
    public void setBiayaTambahanOrang(double v) { this.biayaTambahanOrang = tarifValid(v, "Biaya tambahan orang"); }

    @Override public double hitungBiaya(int jumlahOrang, int jumlahItem, int jamTambahan) {
        if (jumlahOrang <= 0) throw new IllegalArgumentException("Jumlah orang wajib diisi untuk paket Keluarga");
        if (jamTambahan < 0) throw new IllegalArgumentException("Jam tambahan tidak boleh negatif");
        int kelebihan = Math.max(0, jumlahOrang - BATAS_DASAR_ORANG);
        return getTarifDasar() + tarifPerJam * jamTambahan + biayaTambahanOrang * kelebihan;
    }
}
