package view;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class PendaftaranFrame extends javax.swing.JFrame {

    public PendaftaranFrame() {
        initComponents();
        setLocationRelativeTo(null);
        loadTabelPendaftaran();
    }

    private void loadTabelPendaftaran() {
        DefaultTableModel model = (DefaultTableModel) tblPendaftaran.getModel();
        model.setRowCount(0);

        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, " +
                     "kls.nama_kelas, p.tanggal_daftar, p.status " +
                     "FROM pendaftaran p " +
                     "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta " +
                     "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas " +
                     "ORDER BY p.id_pendaftaran";

        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_pendaftaran"),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kelas"),
                    rs.getString("tanggal_daftar"),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblPendaftaran = new javax.swing.JTable();
        btnCetakTerpilih = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Form Pendaftaran - Praktikum 13");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14));
        jLabel1.setText("DATA PENDAFTARAN KURSUS");

        tblPendaftaran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "ID", "NIM", "Nama Peserta", "Kelas", "Tanggal Daftar", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, 
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPendaftaran.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane1.setViewportView(tblPendaftaran);
        if (tblPendaftaran.getColumnModel().getColumnCount() > 0) {
            tblPendaftaran.getColumnModel().getColumn(0).setPreferredWidth(40);
            tblPendaftaran.getColumnModel().getColumn(0).setMaxWidth(60);
        }

        btnCetakTerpilih.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCetakTerpilih.setText("CETAK TERPILIH");
        btnCetakTerpilih.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCetakTerpilihActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnCetakTerpilih)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCetakTerpilih)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>

    // ==========================================
    // TAHAP 6 + 7: OUTPUT ID & KIRIM PARAMETER
    // ==========================================
    private void btnCetakTerpilihActionPerformed(java.awt.event.ActionEvent evt) {
        // 1. Cek apakah ada baris yang dipilih
        int row = tblPendaftaran.getSelectedRow();
        
        if (row == -1) {
            JOptionPane.showMessageDialog(this, 
                "Pilih satu data pendaftaran terlebih dahulu.", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Ambil ID dari kolom pertama (indeks 0)
        int idPendaftaran = Integer.parseInt(tblPendaftaran.getValueAt(row, 0).toString());
        
        // 3. Tampilkan di Output NetBeans (BUKTI 6)
        System.out.println("=== TAHAP 6: UJI ID TERPILIH ===");
        System.out.println("ID terpilih: " + idPendaftaran);
        System.out.println("================================");
        
        // 4. Kirim ke ReportService untuk menampilkan report (BUKTI 7)
        report.ReportService.cetakPendaftaran(idPendaftaran);
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PendaftaranFrame().setVisible(true);
            }
        });
    }

    // Variables declaration
    private javax.swing.JButton btnCetakTerpilih;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblPendaftaran;
}