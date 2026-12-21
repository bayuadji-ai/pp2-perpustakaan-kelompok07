package perpustakaan.model;

public class Pengguna {

    private final int id;
    private final String username;
    private final String passwordHash;
    private final String nama;
    private final Role role;

    public Pengguna(int id, String username, String passwordHash, String nama, Role role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nama = nama;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNama() {
        return nama;
    }

    public Role getRole() {
        return role;
    }
}