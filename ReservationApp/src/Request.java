import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String LOGIN = "LOGIN";
    public static final String LIST_SALLES = "LIST_SALLES";
    public static final String LIST_RESERVATIONS = "LIST_RESERVATIONS";
    public static final String ADD_RESERVATION = "ADD_RESERVATION";
    public static final String UPDATE_RESERVATION = "UPDATE_RESERVATION";
    public static final String CANCEL_RESERVATION = "CANCEL_RESERVATION";
    public static final String DELETE_RESERVATION = "DELETE_RESERVATION";
    public static final String STATS = "STATS";
    public static final String ADD_SALLE = "ADD_SALLE";
    public static final String UPDATE_SALLE = "UPDATE_SALLE";
    public static final String DELETE_SALLE = "DELETE_SALLE";

    private final String action;
    private String email;
    private String motDePasse;
    private Reservation reservation;
    private Salle salle;
    private int id;
    private String keyword;

    public Request(String action) { this.action = action; }

    public Request email(String e) { this.email = e; return this; }
    public Request motDePasse(String m) { this.motDePasse = m; return this; }
    public Request reservation(Reservation r) { this.reservation = r; return this; }
    public Request salle(Salle s) { this.salle = s; return this; }
    public Request id(int id) { this.id = id; return this; }
    public Request keyword(String k) { this.keyword = k; return this; }

    public String getAction() { return action; }
    public String getEmail() { return email; }
    public String getMotDePasse() { return motDePasse; }
    public Reservation getReservation() { return reservation; }
    public Salle getSalle() { return salle; }
    public int getId() { return id; }
    public String getKeyword() { return keyword; }
}
