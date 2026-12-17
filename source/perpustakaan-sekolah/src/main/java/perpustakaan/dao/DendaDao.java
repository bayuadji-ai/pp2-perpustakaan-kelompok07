package perpustakaan.dao;

import perpustakaan.model.Denda;
import perpustakaan.model.StatusDenda;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface DendaDao {
    int tambah(Connection koneksi, Denda denda) throws SQLException;
    Denda cariById(int idDenda) throws SQLException;
    Denda cariByIdPengembalian(int idPengembalian) throws SQLException;
    List<Denda> ambilSemua() throws SQLException;
    List<Denda> ambilByStatus(StatusDenda status) throws SQLException;
    boolean bayarJikaBelumLunas(Connection koneksi, int idDenda, LocalDate tglBayar, int idPengguna) throws SQLException;
}