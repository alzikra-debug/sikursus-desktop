package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public final class ReportService {

    private ReportService() {
    }

    // ==========================================
    // LAPORAN PESERTA (dari Praktikum 12)
    // ==========================================
    public static void tampilkanLaporanPeserta() {
        try (Connection conn = Database.getConnection()) {
            InputStream in = ReportService.class.getResourceAsStream("/report/laporan_peserta.jasper");
            if (in == null) {
                throw new IllegalStateException("File laporan_peserta.jasper tidak ditemukan di resource.");
            }
            JasperPrint print = JasperFillManager.fillReport(in, new HashMap<>(), conn);
            JasperViewer.viewReport(print, false);
        } catch (Throwable e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                null,
                "Gagal membuka laporan: " + e.getMessage(),
                "Laporan Peserta",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================
    // LAPORAN PENDAFTARAN (Praktikum 13)
    // ==========================================
    public static void cetakPendaftaran(int idPendaftaran) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class.getResourceAsStream("/report/laporan_pendaftaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException("File laporan_pendaftaran.jasper tidak ditemukan di resource.");
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint print = JasperFillManager.fillReport(reportStream, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan tidak ditemukan untuk ID " + idPendaftaran);
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Throwable ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan: " + ex.getMessage());
        }
    }

    // ==========================================
    // KUITANSI PEMBAYARAN (UAS II - BARU)
    // ==========================================
    public static void cetakKuitansi(int idPembayaran) {
        System.out.println(">>> [DEBUG] cetakKuitansi dipanggil, id=" + idPembayaran);

        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_PEMBAYARAN", idPembayaran);

        try (Connection conn = Database.getConnection()) {

            JasperPrint print;

            // STRATEGI 1: pakai .jasper pre-compiled (pola Praktikum 12/13 - paling aman)
            InputStream jasperStream = ReportService.class.getResourceAsStream("/report/kuitansi_pembayaran.jasper");
            if (jasperStream != null) {
                System.out.println(">>> [DEBUG] .jasper ditemukan -> fillReport langsung");
                print = JasperFillManager.fillReport(jasperStream, params, conn);
            } else {
                // STRATEGI 2: fallback compile .jrxml on-the-fly
                System.out.println(">>> [DEBUG] .jasper TIDAK ada -> compile .jrxml on-the-fly...");
                InputStream jrxmlStream = ReportService.class.getResourceAsStream("/report/kuitansi_pembayaran.jrxml");
                if (jrxmlStream == null) {
                    throw new IllegalStateException("File kuitansi_pembayaran.jasper / .jrxml tidak ditemukan di resource.");
                }
                JasperReport report = JasperCompileManager.compileReport(jrxmlStream);
                print = JasperFillManager.fillReport(report, params, conn);
            }

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data kuitansi tidak ditemukan untuk ID " + idPembayaran);
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Throwable ex) {
            // Throwable = menangkap Exception DAN Error (NoClassDefFoundError, dll)
            // Supaya TIDAK ADA lagi crash diam-diam tanpa dialog
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "Gagal mencetak kuitansi:\n[" + ex.getClass().getSimpleName() + "] " + ex.getMessage(),
                "Kuitansi Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}