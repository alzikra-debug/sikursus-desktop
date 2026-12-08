package dao;

import config.Database;
import model.Pembayaran;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk entitas Pembayaran.
 * Menggunakan query JOIN 5 tabel (pembayaran, pendaftaran, peserta, kelas, kursus)
 * agar satu object Pembayaran sudah berisi semua data yang dibutuhkan kuitansi.
 *
 * @author Mhd. Abdi Al Zikra (2924037)
 */
public class PembayaranDAO {

    // Query JOIN dasar — dipakai ulang oleh findAll() dan getById()
    private static final String SQL_BASE =
        "SELECT p.id_pembayaran, p.id_pendaftaran, p.tanggal_bayar, "
      + "       p.nominal, p.metode, p.status, "
      + "       pe.nama AS nama_peserta, pe.nim, "
      + "       k.nama_kelas, "
      + "       ku.nama_kursus "
      + "FROM pembayaran p "
      + "JOIN pendaftaran pd ON p.id_pendaftaran = pd.id_pendaftaran "
      + "JOIN peserta pe     ON pd.id_peserta   = pe.id_peserta "
      + "JOIN kelas k        ON pd.id_kelas     = k.id_kelas "
      + "JOIN kursus ku      ON k.id_kursus     = ku.id_kursus ";

    // ===== HELPER MAPPING =====
    // Satu method ini dipakai oleh findAll() dan getById()
    // agar tidak terjadi duplikasi kode (DRY principle)
    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran pb = new Pembayaran();

        // --- Field dari tabel pembayaran ---
        pb.setIdPembayaran(rs.getInt("id_pembayaran"));
        pb.setIdPendaftaran(rs.getInt("id_pendaftaran"));
        pb.setTanggalBayar(rs.getDate("tanggal_bayar"));
        pb.setNominal(rs.getDouble("nominal"));
        pb.setMetode(rs.getString("metode"));
        pb.setStatus(rs.getString("status"));

        // --- Field hasil JOIN (untuk kuitansi) ---
        pb.setNamaPeserta(rs.getString("nama_peserta"));
        pb.setNim(rs.getString("nim"));
        pb.setNamaKelas(rs.getString("nama_kelas"));
        pb.setNamaKursus(rs.getString("nama_kursus"));

        return pb;
    }

    // ===== READ SEMUA (untuk mengisi JTable di PembayaranFrame) =====
    public List<Pembayaran> findAll() throws SQLException {
        List<Pembayaran> data = new ArrayList<>();
        String sql = SQL_BASE + "ORDER BY p.id_pembayaran DESC";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(mapRow(rs));
            }
        }
        return data;
    }

    // ===== READ BY ID (untuk KUITANSI — sesuai soal UAS) =====
    // Return null jika id tidak ditemukan, agar View bisa handle dengan jelas
    public Pembayaran getById(int idPembayaran) throws SQLException {
        String sql = SQL_BASE + "WHERE p.id_pembayaran = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // ===== INSERT =====
    public boolean insert(Pembayaran pb) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                   + "(id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                   + "VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql,
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pb.getIdPendaftaran());
            ps.setDate(2, pb.getTanggalBayar());
            ps.setDouble(3, pb.getNominal());
            ps.setString(4, pb.getMetode());
            ps.setString(5, pb.getStatus());
            ps.executeUpdate();

            // Ambil id_pembayaran yang baru dibuat (untuk refresh JTable)
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pb.setIdPembayaran(keys.getInt(1));
                }
            }
            return true;
        }
    }

    // ===== UPDATE =====
    public boolean update(Pembayaran pb) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, "
                   + "nominal=?, metode=?, status=? WHERE id_pembayaran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pb.getIdPendaftaran());
            ps.setDate(2, pb.getTanggalBayar());
            ps.setDouble(3, pb.getNominal());
            ps.setString(4, pb.getMetode());
            ps.setString(5, pb.getStatus());
            ps.setInt(6, pb.getIdPembayaran());
            return ps.executeUpdate() > 0;
        }
    }

    // ===== DELETE =====
    public boolean delete(int idPembayaran) throws SQLException {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPembayaran);
            return ps.executeUpdate() > 0;
        }
    }
}