package studiofoto.model;

/** Produk = tarif dasar + (tarif per item x jumlah item). */
public class PaketProduk extends PaketFoto {
    private double tarifPerItem;

    public PaketProduk(double tarifPerItem) { setTarifPerItem(tarifPerItem); }

    @Override public String getJenisPaket() { return PRODUK; }
    @Override public boolean butuhJumlahItem() { return true; }
    public double getTarifPerItem() { return tarifPerItem; }
    public void setTarifPerItem(double v) { this.tarifPerItem = tarifValid(v, "Tarif per item"); }

    @Override public double hitungBiaya(int jumlahOrang, int jumlahItem, int jamTambahan) {
        if (jumlahItem <= 0) throw new IllegalArgumentException("Jumlah item wajib diisi untuk paket Produk");
        return getTarifDasar() + tarifPerItem * jumlahItem;
    }
}
