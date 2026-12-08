package view;

import dao.PembayaranDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Pembayaran;
import report.ReportService;

/**
 * Halaman Pembayaran dengan JTable + tombol Cetak Kuitansi + Sort.
 *
 * @author Mhd. Abdi Al Zikra (2924037)
 */
public class PembayaranFrame extends JFrame {

    private final PembayaranDAO dao = new PembayaranDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter; // ===== UAS II: SORT =====
    private JButton btnRefresh, btnCetakKuitansi, btnHapus, btnTutup;

    // Theme Colors (sama dengan DashboardFrame agar konsisten)
    private final Color WARNA_HEADER = new Color(26, 82, 118);
    private final Color WARNA_BG     = new Color(236, 240, 241);

    public PembayaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        loadData();
    }

    private void initComponents() {
        setTitle("Pembayaran - SIKURSUS Desktop");
        setSize(950, 520);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== HEADER =====
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        header.setBackground(WARNA_HEADER);
        JLabel lblTitle = new JLabel("Transaksi Pembayaran");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        // ===== TABEL =====
        String[] kolom = {
            "No. Pembayaran", "Nama Peserta", "NIM", "Kursus",
            "Kelas", "Tanggal Bayar", "Nominal", "Metode", "Status"
        };
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Tahoma", Font.PLAIN, 13));
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // ===== UAS II: FITUR SORT TABEL =====
        // Aktifkan sorter agar user bisa klik header kolom untuk sort A-Z / Z-A / DESC
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Default sort: No. Pembayaran DESCENDING (pembayaran terbaru di atas)
        sorter.setSortKeys(Collections.singletonList(
            new RowSorter.SortKey(0, SortOrder.DESCENDING)
        ));

        // ===== TANGANI KASUS NULL =====
        // Kolom no_hp, email, keterangan bisa NULL di DB.
        // Comparator default akan error saat sort kolom yang ada null-nya.
        // Kita set comparator yang null-safe untuk semua kolom.
        sorter.setComparator(1, nullSafeComparator());
        sorter.setComparator(2, nullSafeComparator());
        sorter.setComparator(3, nullSafeComparator());
        sorter.setComparator(4, nullSafeComparator());
        sorter.setComparator(5, nullSafeComparator());
        sorter.setComparator(7, nullSafeComparator());
        sorter.setComparator(8, nullSafeComparator());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(scroll, BorderLayout.CENTER);

        // ===== PANEL TOMBOL =====
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        btnPanel.setBackground(WARNA_BG);

        btnRefresh = new JButton("Refresh");
        btnCetakKuitansi = new JButton("Cetak Kuitansi");
        btnHapus = new JButton("Hapus");
        btnTutup = new JButton("Tutup");

        styleButton(btnRefresh, new Color(46, 134, 193));
        styleButton(btnCetakKuitansi, new Color(39, 174, 96));
        styleButton(btnHapus, new Color(192, 57, 43));
        styleButton(btnTutup, new Color(127, 140, 141));

        btnPanel.add(btnRefresh);
        btnPanel.add(btnCetakKuitansi);
        btnPanel.add(btnHapus);
        btnPanel.add(btnTutup);
        add(btnPanel, BorderLayout.SOUTH);

        // ===== EVENT HANDLER =====
        btnRefresh.addActionListener(e -> loadData());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansi());
        btnHapus.addActionListener(e -> hapusTerpilih());
        btnTutup.addActionListener(e -> dispose());
    }

    // ===== UAS II: HELPER SORT NULL-SAFE =====
    // Comparator yang tidak crash jika value null
    private java.util.Comparator<Object> nullSafeComparator() {
        return (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return 1;
            if (b == null) return -1;
            return a.toString().compareToIgnoreCase(b.toString());
        };
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Tahoma", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 38));
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Pembayaran> list = dao.findAll();
            for (Pembayaran pb : list) {
                tableModel.addRow(new Object[]{
                    pb.getIdPembayaran(),
                    pb.getNamaPeserta(),
                    pb.getNim(),
                    pb.getNamaKursus(),
                    pb.getNamaKelas(),
                    pb.getTanggalBayar(),
                    pb.getNominal(),
                    pb.getMetode(),
                    pb.getStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Gagal memuat data: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== UAS II: PERBAIKAN BUG SORT =====
    // WAJIB pakai convertRowIndexToModel() karena setelah sort,
    // view row != model row. Tanpa ini, Cetak Kuitansi akan SALAH ID.
    private int getIdTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Silakan pilih satu baris pembayaran terlebih dahulu.",
                "Belum Ada Pilihan", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        // Konversi index view (setelah sort) -> index model (data asli)
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object value = tableModel.getValueAt(modelRow, 0);
        return (int) value;
    }

    // ===== CETAK KUITANSI =====
    private void cetakKuitansi() {
        int id = getIdTerpilih();
        if (id < 0) return;
        ReportService.cetakKuitansi(id);
    }

    // ===== HAPUS =====
    private void hapusTerpilih() {
        int id = getIdTerpilih();
        if (id < 0) return;
        int pilih = JOptionPane.showConfirmDialog(this,
            "Hapus pembayaran No. " + id + "?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilih == JOptionPane.YES_OPTION) {
            try {
                dao.delete(id);
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                loadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Gagal menghapus: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PembayaranFrame().setVisible(true));
    }
}