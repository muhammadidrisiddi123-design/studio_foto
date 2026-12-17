package studiofoto.model;

/** Wisuda = tarif dasar + (tarif per orang x jumlah orang). */
public class PaketWisuda extends PaketFoto {
    private double tarifPerOrang;

    public PaketWisuda(double tarifPerOrang) { setTarifPerOrang(tarifPerOrang); }

    @Override public String getJenisPaket() { return WISUDA; }
    @Override public boolean butuhJumlahOrang() { return true; }
    public double getTarifPerOrang() { return tarifPerOrang; }
    public void setTarifPerOrang(double v) { this.tarifPerOrang = tarifValid(v, "Tarif per orang"); }

    @Override public double hitungBiaya(int jumlahOrang, int jumlahItem, int jamTambahan) {
        if (jumlahOrang <= 0) throw new IllegalArgumentException("Jumlah orang wajib diisi untuk paket Wisuda");
        return getTarifDasar() + tarifPerOrang * jumlahOrang;
    }
}
