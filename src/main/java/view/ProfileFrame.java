package view;

import dao.ProfileDAO;
import model.User;
import util.PasswordUtil;
import util.UserSession;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.awt.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ProfileFrame extends javax.swing.JFrame {

    private final ProfileDAO profileDAO = new ProfileDAO();
    private User user;
    private String pathFotoTerpilih = null;

    // ========== KOMPONEN GUI ==========
    private JLabel lblInfoUsername, lblInfoRole, lblInfoStatus;
    private JTextField txtNamaLengkap, txtEmail, txtNoHp;
    private JLabel lblFotoPreview, lblFotoPath;
    private JButton btnPilihFoto, btnSimpanProfil;
    private JPasswordField pwdLama, pwdBaru, pwdKonfirmasi;
    private JCheckBox chkTampilkanPassword; // BARU: Checkbox Tampilkan Password
    private JButton btnGantiPassword;

    public ProfileFrame() {
        initComponents();
        setLocationRelativeTo(null);
        loadProfil();
    }

    // ==========================================
    // LAYOUT FORM
    // ==========================================
    private void initComponents() {
        setTitle("Profil Saya - SIKURSUS");
        setSize(520, 680); // Tinggi ditambah sedikit untuk checkbox
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ---------- INFO AKUN ----------
        JLabel h1 = new JLabel("=== INFORMASI AKUN ===");
        h1.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(h1, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; mainPanel.add(new JLabel("Username :"), gbc);
        gbc.gridx = 1; lblInfoUsername = new JLabel("-");
        lblInfoUsername.setFont(new Font("SansSerif", Font.BOLD, 12)); mainPanel.add(lblInfoUsername, gbc);

        gbc.gridy = 2; gbc.gridx = 0; mainPanel.add(new JLabel("Role :"), gbc);
        gbc.gridx = 1; lblInfoRole = new JLabel("-"); mainPanel.add(lblInfoRole, gbc);

        gbc.gridy = 3; gbc.gridx = 0; mainPanel.add(new JLabel("Status :"), gbc);
        gbc.gridx = 1; lblInfoStatus = new JLabel("-"); mainPanel.add(lblInfoStatus, gbc);

        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        mainPanel.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;

        // ---------- BAGIAN A ----------
        JLabel hA = new JLabel("=== BAGIAN A: EDIT PROFIL ===");
        hA.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        mainPanel.add(hA, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 6; gbc.gridx = 0; mainPanel.add(new JLabel("Nama Lengkap :"), gbc);
        gbc.gridx = 1; txtNamaLengkap = new JTextField(20); mainPanel.add(txtNamaLengkap, gbc);

        gbc.gridy = 7; gbc.gridx = 0; mainPanel.add(new JLabel("Email :"), gbc);
        gbc.gridx = 1; txtEmail = new JTextField(20); mainPanel.add(txtEmail, gbc);

        gbc.gridy = 8; gbc.gridx = 0; mainPanel.add(new JLabel("No. HP :"), gbc);
        gbc.gridx = 1; txtNoHp = new JTextField(20); mainPanel.add(txtNoHp, gbc);

        gbc.gridy = 9; gbc.gridx = 0; mainPanel.add(new JLabel("Foto Profil :"), gbc);
        gbc.gridx = 1;
        JPanel panelFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lblFotoPreview = new JLabel("No Photo");
        lblFotoPreview.setPreferredSize(new Dimension(60, 60));
        lblFotoPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblFotoPreview.setOpaque(true);
        lblFotoPreview.setBackground(Color.LIGHT_GRAY);
        btnPilihFoto = new JButton("Pilih File...");
        lblFotoPath = new JLabel("Belum ada foto");
        panelFoto.add(lblFotoPreview);
        panelFoto.add(btnPilihFoto);
        panelFoto.add(lblFotoPath);
        mainPanel.add(panelFoto, gbc);

        gbc.gridy = 10; gbc.gridx = 0; gbc.gridwidth = 2;
        btnSimpanProfil = new JButton("SIMPAN PERUBAHAN PROFIL");
        btnSimpanProfil.setBackground(new Color(0, 128, 0));
        btnSimpanProfil.setForeground(Color.WHITE);
        btnSimpanProfil.setFocusPainted(false);
        mainPanel.add(btnSimpanProfil, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 11; gbc.gridx = 0; gbc.gridwidth = 2;
        mainPanel.add(new JSeparator(), gbc);
        gbc.gridwidth = 1;

        // ---------- BAGIAN B ----------
        JLabel hB = new JLabel("=== BAGIAN B: GANTI PASSWORD ===");
        hB.setFont(new Font("SansSerif", Font.BOLD, 14));
        gbc.gridy = 12; gbc.gridx = 0; gbc.gridwidth = 2;
        mainPanel.add(hB, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 13; gbc.gridx = 0; mainPanel.add(new JLabel("Password Lama :"), gbc);
        gbc.gridx = 1; pwdLama = new JPasswordField(20); mainPanel.add(pwdLama, gbc);

        gbc.gridy = 14; gbc.gridx = 0; mainPanel.add(new JLabel("Password Baru :"), gbc);
        gbc.gridx = 1; pwdBaru = new JPasswordField(20); mainPanel.add(pwdBaru, gbc);

        gbc.gridy = 15; gbc.gridx = 0; mainPanel.add(new JLabel("Konfirmasi Baru :"), gbc);
        gbc.gridx = 1; pwdKonfirmasi = new JPasswordField(20); mainPanel.add(pwdKonfirmasi, gbc);

        // ===== BARU: CHECKBOX TAMPILKAN PASSWORD =====
        gbc.gridy = 16; gbc.gridx = 0; gbc.gridwidth = 2;
        chkTampilkanPassword = new JCheckBox("Tampilkan Password");
        mainPanel.add(chkTampilkanPassword, gbc);
        gbc.gridwidth = 1;

        gbc.gridy = 17; gbc.gridx = 0; gbc.gridwidth = 2;
        btnGantiPassword = new JButton("GANTI PASSWORD");
        btnGantiPassword.setBackground(new Color(0, 0, 160));
        btnGantiPassword.setForeground(Color.WHITE);
        btnGantiPassword.setFocusPainted(false);
        mainPanel.add(btnGantiPassword, gbc);
        gbc.gridwidth = 1;

        add(mainPanel);

        // ---------- HUBUNGKAN TOMBOL ----------
        btnPilihFoto.addActionListener(e -> pilihFoto());
        btnSimpanProfil.addActionListener(e -> simpanProfil());
        btnGantiPassword.addActionListener(e -> gantiPassword());

        // ===== BARU: LOGIC TAMPILKAN/SEMBUNYIKAN PASSWORD =====
        chkTampilkanPassword.addActionListener(e -> {
            // Jika dicentang, echo char jadi '\0' (teks biasa). Jika tidak, jadi '•'
            char echoChar = chkTampilkanPassword.isSelected() ? '\0' : '•';
            pwdLama.setEchoChar(echoChar);
            pwdBaru.setEchoChar(echoChar);
            pwdKonfirmasi.setEchoChar(echoChar);
        });
    }

    // ==========================================
    // LOGIKA LOAD & SIMPAN PROFIL
    // ==========================================
    private void loadProfil() {
        User sessionUser = UserSession.getCurrentUser();
        if (sessionUser == null) {
            JOptionPane.showMessageDialog(this,
                "Belum ada user yang login.",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        user = profileDAO.getUserByUsername(sessionUser.getUsername());
        if (user == null) {
            JOptionPane.showMessageDialog(this,
                "Data user tidak ditemukan di database.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        lblInfoUsername.setText(user.getUsername());
        lblInfoRole.setText(user.getRole());
        lblInfoStatus.setText(user.isAktif() ? "AKTIF" : "NONAKTIF");

        txtNamaLengkap.setText(user.getNamaLengkap() == null ? "" : user.getNamaLengkap());
        txtEmail.setText(user.getEmail() == null ? "" : user.getEmail());
        txtNoHp.setText(user.getNoHp() == null ? "" : user.getNoHp());

        if (user.getFotoProfil() != null && !user.getFotoProfil().isEmpty()) {
            tampilkanFoto(user.getFotoProfil());
            lblFotoPath.setText(new File(user.getFotoProfil()).getName());
        } else {
            lblFotoPath.setText("Belum ada foto");
        }
    }

    private void simpanProfil() {
        if (user == null) return;

        user.setNamaLengkap(txtNamaLengkap.getText().trim());
        user.setEmail(txtEmail.getText().trim());
        user.setNoHp(txtNoHp.getText().trim());

        if (pathFotoTerpilih != null) {
            user.setFotoProfil(pathFotoTerpilih);
        }

        boolean ok = profileDAO.updateProfile(user);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                "Profil berhasil disimpan.",
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
            pathFotoTerpilih = null;
        } else {
            JOptionPane.showMessageDialog(this,
                "Gagal menyimpan profil.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(
            "File Gambar (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File sumber = chooser.getSelectedFile();
            try {
                File folder = new File("images");
                if (!folder.exists()) folder.mkdirs();
                File tujuan = new File(folder, sumber.getName());
                Files.copy(sumber.toPath(), tujuan.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

                pathFotoTerpilih = tujuan.getPath();
                tampilkanFoto(pathFotoTerpilih);
                lblFotoPath.setText(sumber.getName());
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                    "Gagal menyalin foto: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void tampilkanFoto(String path) {
        File f = new File(path);
        if (f.exists()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            lblFotoPreview.setIcon(new ImageIcon(img));
            lblFotoPreview.setText("");
        } else {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("No Photo");
        }
    }

    // ==========================================
    // LOGIKA GANTI PASSWORD (4 VALIDASI)
    // ==========================================
    private void gantiPassword() {
        if (user == null) return;

        char[] lama = pwdLama.getPassword();
        char[] baru = pwdBaru.getPassword();
        char[] konfirmasi = pwdKonfirmasi.getPassword();

        String storedHash = profileDAO.getPasswordHash(user.getIdUser());
        if (storedHash == null) {
            JOptionPane.showMessageDialog(this,
                "Data user tidak ditemukan di database.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // VALIDASI 1
        if (!PasswordUtil.verify(lama, storedHash)) {
            JOptionPane.showMessageDialog(this,
                "Password lama salah.",
                "Gagal", JOptionPane.ERROR_MESSAGE);
            pwdLama.setText("");
            return;
        }

        // VALIDASI 2
        if (baru.length == 0) {
            JOptionPane.showMessageDialog(this,
                "Password baru tidak boleh kosong.",
                "Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // VALIDASI 3
        if (!Arrays.equals(baru, konfirmasi)) {
            JOptionPane.showMessageDialog(this,
                "Konfirmasi password tidak sama dengan password baru.",
                "Gagal", JOptionPane.ERROR_MESSAGE);
            pwdKonfirmasi.setText("");
            return;
        }

        // VALIDASI 4
        if (PasswordUtil.verify(baru, storedHash)) {
            JOptionPane.showMessageDialog(this,
                "Password baru tidak boleh sama dengan password lama.",
                "Gagal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // SUKSES
        String hashBaru = PasswordUtil.hash(baru);
        boolean ok = profileDAO.updatePassword(user.getIdUser(), hashBaru);

        if (ok) {
            JOptionPane.showMessageDialog(this,
                "Password berhasil diganti. Silakan login ulang dengan password baru.",
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
            pwdLama.setText("");
            pwdBaru.setText("");
            pwdKonfirmasi.setText("");
            chkTampilkanPassword.setSelected(false); // Reset checkbox
        } else {
            JOptionPane.showMessageDialog(this,
                "Gagal mengganti password.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                if (!UserSession.isLoggedIn()) {
                    UserSession.setCurrentUser(
                        new ProfileDAO().getUserByUsername("admin"));
                }
                new ProfileFrame().setVisible(true);
            }
        });
    }
}