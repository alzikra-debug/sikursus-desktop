package model;

import java.sql.Date;

/**
 * Class model untuk entitas Pembayaran.
 * Menyimpan data transaksi pembayaran beserta data terkait
 * (peserta, kelas, kursus) hasil JOIN query untuk keperluan kuitansi.
 *
 * @author Mhd. Abdi Al Zikra (2924037)
 */
public class Pembayaran {

    // ===== FIELD DARI TABEL pembayaran =====
    private int idPembayaran;
    private int idPendaftaran;
    private Date tanggalBayar;
    private double nominal;
    private String metode;
    private String status;

    // ===== FIELD HASIL JOIN (untuk Kuitansi JasperReports) =====
    private String namaPeserta;
    private String nim;
    private String namaKelas;
    private String namaKursus;

    // 1. CONSTRUCTOR KOSONG (WAJIB ADA agar DAO bisa instantiate)
    public Pembayaran() {
    }

    // 2. CONSTRUCTOR BERPARAMETER (data inti pembayaran)
    public Pembayaran(int idPembayaran, int idPendaftaran, Date tanggalBayar,
                      double nominal, String metode, String status) {
        this.idPembayaran = idPembayaran;
        this.idPendaftaran = idPendaftaran;
        this.tanggalBayar = tanggalBayar;
        this.nominal = nominal;
        this.metode = metode;
        this.status = status;
    }

    // --- GETTER & SETTER FIELD INTI ---
    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int idPembayaran) { this.idPembayaran = idPembayaran; }

    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }

    public Date getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(Date tanggalBayar) { this.tanggalBayar = tanggalBayar; }

    public double getNominal() { return nominal; }
    public void setNominal(double nominal) { this.nominal = nominal; }

    public String getMetode() { return metode; }
    public void setMetode(String metode) { this.metode = metode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // --- GETTER & SETTER FIELD JOIN (KUITANSI) ---
    public String getNamaPeserta() { return namaPeserta; }
    public void setNamaPeserta(String namaPeserta) { this.namaPeserta = namaPeserta; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }

    public String getNamaKursus() { return namaKursus; }
    public void setNamaKursus(String namaKursus) { this.namaKursus = namaKursus; }
}