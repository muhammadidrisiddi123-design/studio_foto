package studiofoto.service;

import studiofoto.dao.FotograferDao;
import studiofoto.dao.PaketFotoDao;
import studiofoto.dao.PelangganDao;
import studiofoto.dao.PropertiDao;
import studiofoto.dao.StudioDao;
import studiofoto.model.Fotografer;
import studiofoto.model.PaketFoto;
import studiofoto.model.Pelanggan;
import studiofoto.model.Properti;
import studiofoto.model.Studio;

import java.util.ArrayList;
import java.util.List;

/** Data master: pelanggan, fotografer, studio, paket foto, properti. */
public class MasterService extends BaseService {
    private final PelangganDao pelangganDao = new PelangganDao();
    private final FotograferDao fotograferDao = new FotograferDao();
    private final StudioDao studioDao = new StudioDao();
    private final PaketFotoDao paketDao = new PaketFotoDao();
    private final PropertiDao propertiDao = new PropertiDao();

    public List<Pelanggan> daftarPelanggan() { return baca(c -> pelangganDao.semua(c)); }

    public Pelanggan simpanPelanggan(String nama, String noTelepon, String email) {
        final Pelanggan p = new Pelanggan();
        p.setNama(nama);
        p.setNoTelepon(noTelepon);
        p.setEmail(email == null || email.trim().isEmpty() ? null : email.trim());
        return baca(c -> pelangganDao.simpan(c, p));
    }

    public List<Fotografer> daftarFotografer() { return baca(c -> fotograferDao.semua(c)); }

    public List<Fotografer> daftarFotograferAktif() {
        List<Fotografer> aktif = new ArrayList<>();
        for (Fotografer f : daftarFotografer()) if (f.isStatusAktif()) aktif.add(f);
        return aktif;
    }

    public List<Studio> daftarStudio() { return baca(c -> studioDao.semua(c)); }
    public List<PaketFoto> daftarPaket() { return baca(c -> paketDao.semua(c)); }
    public List<Properti> daftarProperti() { return baca(c -> propertiDao.semua(c)); }
}
