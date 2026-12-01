package dao;

import config.Database;
import model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfileDAO {

    // ==========================================
    // 1. AMBIL DATA PROFIL LENGKAP (UNTUK LOAD FORM)
    // ==========================================
    public User getUserByUsername(String username) {
        String sql = "SELECT id_user, username, password_hash, role, aktif, " +
                     "nama_lengkap, email, no_hp, foto_profil " +
                     "FROM users WHERE username = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return new User(
                    rs.getInt("id_user"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getBoolean("aktif"),
                    rs.getString("nama_lengkap"),
                    rs.getString("email"),
                    rs.getString("no_hp"),
                    rs.getString("foto_profil")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ==========================================
    // 2. UPDATE PROFIL (NAMA, EMAIL, HP, FOTO)
    // ==========================================
    public boolean updateProfile(User user) {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? WHERE id_user=?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setString(1, user.getNamaLengkap());
            pst.setString(2, user.getEmail());
            pst.setString(3, user.getNoHp());
            pst.setString(4, user.getFotoProfil());
            pst.setInt(5, user.getIdUser());
            
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ==========================================
    // 3. UPDATE PASSWORD
    // ==========================================
    public boolean updatePassword(int idUser, String passwordHash) {
        String sql = "UPDATE users SET password_hash=? WHERE id_user=?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            
            pst.setString(1, passwordHash);
            pst.setInt(2, idUser);
            
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ==========================================
    // 4. AMBIL PASSWORD HASH (UNTUK VERIFY LAMA) - BARU
    // ==========================================
    public String getPasswordHash(int idUser) {
        String sql = "SELECT password_hash FROM users WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, idUser);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getString("password_hash");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}