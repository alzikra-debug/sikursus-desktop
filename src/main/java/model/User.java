package model;

public class User {

    // ========== FIELD FINAL (DATA SESSION - TIDAK BERUBAH) ==========
    private final int idUser;
    private final String username;
    private final String role;
    private final boolean aktif;

    // ========== FIELD PROFIL BARU (MUTABLE - BISA DIEDIT) ==========
    private String namaLengkap;
    private String email;
    private String noHp;
    private String fotoProfil;

    // ========== KONSTRUKTOR 1: UNTUK SESSION (4 PARAMETER, SUDAH ADA) ==========
    public User(int idUser, String username, String role, boolean aktif) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
    }

    // ========== KONSTRUKTOR 2: UNTUK LOAD DARI DB (8 PARAMETER, BARU) ==========
    public User(int idUser, String username, String role, boolean aktif,
                String namaLengkap, String email, String noHp, String fotoProfil) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.noHp = noHp;
        this.fotoProfil = fotoProfil;
    }

    // ========== GETTER FIELD FINAL (SUDAH ADA) ==========
    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAktif() { return aktif; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    // ========== GETTER & SETTER FIELD PROFIL (BARU) ==========
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getFotoProfil() { return fotoProfil; }
    public void setFotoProfil(String fotoProfil) { this.fotoProfil = fotoProfil; }

    // ========== toString ==========
    @Override
    public String toString() {
        return "User{" +
                "id=" + idUser +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", aktif=" + aktif +
                ", namaLengkap='" + namaLengkap + '\'' +
                ", email='" + email + '\'' +
                ", noHp='" + noHp + '\'' +
                '}';
    }
}