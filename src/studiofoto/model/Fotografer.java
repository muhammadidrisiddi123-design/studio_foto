package studiofoto.model;

public class Fotografer {
    private int idFotografer;
    private String nama;
    private String noTelepon;
    private String spesialisasi;
    private boolean statusAktif = true;

    public int getIdFotografer() { return idFotografer; }
    public void setIdFotografer(int idFotografer) { this.idFotografer = idFotografer; }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama fotografer wajib diisi");
        this.nama = nama.trim();
    }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public String getSpesialisasi() { return spesialisasi; }
    public void setSpesialisasi(String spesialisasi) { this.spesialisasi = spesialisasi; }
    public boolean isStatusAktif() { return statusAktif; }
    public void setStatusAktif(boolean statusAktif) { this.statusAktif = statusAktif; }

    @Override public String toString() { return nama + (spesialisasi == null ? "" : " - " + spesialisasi); }
}
