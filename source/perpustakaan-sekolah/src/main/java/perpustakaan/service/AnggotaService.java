package perpustakaan.service;

import java.sql.SQLException;
import java.util.List;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.AnggotaDaoJdbc;
import perpustakaan.model.Anggota;

public class AnggotaService {

    private final AnggotaDao anggotaDao;

    public AnggotaService() {
        this(new AnggotaDaoJdbc());
    }

    public AnggotaService(AnggotaDao anggotaDao) {
        this.anggotaDao = anggotaDao;
    }

    public List<Anggota> daftar() throws SQLException {
        return anggotaDao.cariSemua();
    }

    public void daftarkan(Anggota baru) throws SQLException {
        if (anggotaDao.cariByNoInduk(baru.getNoInduk()) != null) {
            throw new IllegalArgumentException("Nomor induk " + baru.getNoInduk() + " sudah terdaftar.");
        }
        anggotaDao.simpan(baru);
    }

    public void perbarui(Anggota diubah) throws SQLException {
        anggotaDao.ubah(diubah);
    }
}