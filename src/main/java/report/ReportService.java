package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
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
        } catch (Exception e) {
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
    // LAPORAN PENDAFTARAN (Praktikum 13 - BARU)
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

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan: " + ex.getMessage());
        }
    }
}