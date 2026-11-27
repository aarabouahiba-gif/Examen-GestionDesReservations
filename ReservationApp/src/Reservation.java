import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int idUtilisateur;
    private int idSalle;
    private LocalDate date;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String motif;
    private String statut = "CONFIRMEE";

    private String nomSalle;
    private String nomUtilisateur;

    public Reservation() {}

    public Reservation(int id, int idUtilisateur, int idSalle, LocalDate date,
                       LocalTime heureDebut, LocalTime heureFin, String motif, String statut) {
        this.id = id; this.idUtilisateur = idUtilisateur; this.idSalle = idSalle;
        this.date = date; this.heureDebut = heureDebut; this.heureFin = heureFin;
        this.motif = motif; this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int v) { this.idUtilisateur = v; }
    public int getIdSalle() { return idSalle; }
    public void setIdSalle(int v) { this.idSalle = v; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate d) { this.date = d; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime t) { this.heureDebut = t; }
    public LocalTime getHeureFin() { return heureFin; }
    public void setHeureFin(LocalTime t) { this.heureFin = t; }
    public String getMotif() { return motif; }
    public void setMotif(String m) { this.motif = m; }
    public String getStatut() { return statut; }
    public void setStatut(String s) { this.statut = s; }
    public String getNomSalle() { return nomSalle; }
    public void setNomSalle(String n) { this.nomSalle = n; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String n) { this.nomUtilisateur = n; }
}
