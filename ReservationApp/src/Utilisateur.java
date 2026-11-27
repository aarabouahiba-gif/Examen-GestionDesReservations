import java.io.Serializable;

public class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nom;
    private String email;
    private String role;

    public Utilisateur(int id, String nom, String email, String role) {
        this.id = id; this.nom = nom; this.email = email; this.role = role;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    @Override public String toString() { return nom + " (" + role + ")"; }
}
