package studiofoto.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class JadwalSesi {
    private int idJadwal;
    private LocalDate tanggal;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private boolean aktif = true;
    private Fotografer fotografer;
    private Studio studio;

    public int getIdJadwal() { return idJadwal; }
    public void setIdJadwal(int idJadwal) { this.idJadwal = idJadwal; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public void setJamSelesai(LocalTime jamSelesai) { this.jamSelesai = jamSelesai; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public Fotografer getFotografer() { return fotografer; }
    public void setFotografer(Fotografer fotografer) { this.fotografer = fotografer; }
    public Studio getStudio() { return studio; }
    public void setStudio(Studio studio) { this.studio = studio; }

    /** Jam selesai harus setelah jam mulai. */
    public void validasiJam() {
        if (tanggal == null || jamMulai == null || jamSelesai == null)
            throw new IllegalArgumentException("Tanggal dan jam sesi wajib diisi");
        if (!jamSelesai.isAfter(jamMulai))
            throw new IllegalArgumentException("Jam selesai harus lebih besar dari jam mulai");
    }

    /** True bila dua jadwal aktif memakai fotografer atau studio yang sama pada waktu beririsan. */
    public boolean bentrok(JadwalSesi lain) {
        if (lain == null || !aktif || !lain.aktif || !tanggal.equals(lain.tanggal)) return false;
        boolean sumberSama = fotografer.getIdFotografer() == lain.fotografer.getIdFotografer()
                || studio.getIdStudio() == lain.studio.getIdStudio();
        return sumberSama && jamMulai.isBefore(lain.jamSelesai) && jamSelesai.isAfter(lain.jamMulai);
    }
}
