package studiofoto.model;

/** Prewedding = tarif dasar + biaya lokasi. */
public class PaketPrewedding extends PaketFoto {
    private double biayaLokasi;

    public PaketPrewedding(double biayaLokasi) { setBiayaLokasi(biayaLokasi); }

    @Override public String getJenisPaket() { return PREWEDDING; }
    public double getBiayaLokasi() { return biayaLokasi; }
    public void setBiayaLokasi(double v) { this.biayaLokasi = tarifValid(v, "Biaya lokasi"); }

    @Override public double hitungBiaya(int jumlahOrang, int jumlahItem, int jamTambahan) {
        return getTarifDasar() + biayaLokasi;
    }
}
