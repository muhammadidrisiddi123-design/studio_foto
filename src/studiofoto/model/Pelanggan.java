package studiofoto.model;

public class Pelanggan {
    private int idPelanggan;
    private String nama;
    private String noTelepon;
    private String email;

    public Pelanggan() { }

    public Pelanggan(int idPelanggan, String nama, String noTelepon, String email) {
        this.idPelanggan = idPelanggan;
        setNama(nama);
        setNoTelepon(noTelepon);
        this.email = email;
    }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama pelanggan wajib diisi");
        this.nama = nama.trim();
    }
    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) {
        if (noTelepon == null || noTelepon.trim().isEmpty()) throw new IllegalArgumentException("No. telepon wajib diisi");
        this.noTelepon = noTelepon.trim();
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override public String toString() { return nama + " (" + noTelepon + ")"; }
}
