package studiofoto.model;

public class Studio {
    private int idStudio;
    private String namaStudio;
    private int kapasitas;

    public int getIdStudio() { return idStudio; }
    public void setIdStudio(int idStudio) { this.idStudio = idStudio; }
    public String getNamaStudio() { return namaStudio; }
    public void setNamaStudio(String namaStudio) {
        if (namaStudio == null || namaStudio.trim().isEmpty()) throw new IllegalArgumentException("Nama studio wajib diisi");
        this.namaStudio = namaStudio.trim();
    }
    public int getKapasitas() { return kapasitas; }
    public void setKapasitas(int kapasitas) {
        if (kapasitas <= 0) throw new IllegalArgumentException("Kapasitas harus lebih dari 0");
        this.kapasitas = kapasitas;
    }

    @Override public String toString() { return namaStudio + " (maks " + kapasitas + " orang)"; }
}
