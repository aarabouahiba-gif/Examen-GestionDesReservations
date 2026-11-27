import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReservationDAO {

    private static final String SELECT =
        "SELECT r.*, s.nom AS nomSalle, u.nom AS nomUtilisateur " +
        "FROM Reservation r JOIN Salle s ON r.idSalle = s.id " +
        "JOIN Utilisateur u ON r.idUtilisateur = u.id ";

    private Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation(
            rs.getInt("id"), rs.getInt("idUtilisateur"), rs.getInt("idSalle"),
            rs.getDate("date").toLocalDate(),
            rs.getTime("heureDebut").toLocalTime(), rs.getTime("heureFin").toLocalTime(),
            rs.getString("motif"), rs.getString("statut"));
        r.setNomSalle(rs.getString("nomSalle"));
        r.setNomUtilisateur(rs.getString("nomUtilisateur"));
        return r;
    }

    public List<Reservation> find(Integer userId, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        boolean hasKw = keyword != null && !keyword.trim().isEmpty();
        if (userId != null) sql.append(" AND r.idUtilisateur = ?");
        if (hasKw) sql.append(" AND (LOWER(s.nom) LIKE ? OR LOWER(u.nom) LIKE ? OR LOWER(r.motif) LIKE ? " +
                              "OR LOWER(r.statut) LIKE ? OR CAST(r.date AS VARCHAR) LIKE ?)");
        sql.append(" ORDER BY r.date DESC, r.heureDebut");

        List<Reservation> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int i = 1;
            if (userId != null) ps.setInt(i++, userId);
            if (hasKw) {
                String k = "%" + keyword.trim().toLowerCase() + "%";
                for (int n = 0; n < 5; n++) ps.setString(i++, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int add(Reservation r) throws SQLException, ReservationConflictException {
        validate(r);
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                ensureFree(c, r, 0);
                String sql = "INSERT INTO Reservation " +
                    "(idUtilisateur, idSalle, date, heureDebut, heureFin, motif, statut) VALUES (?,?,?,?,?,?,'CONFIRMEE')";
                int id;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, r.getIdUtilisateur());
                    ps.setInt(2, r.getIdSalle());
                    ps.setDate(3, Date.valueOf(r.getDate()));
                    ps.setTime(4, Time.valueOf(r.getHeureDebut()));
                    ps.setTime(5, Time.valueOf(r.getHeureFin()));
                    ps.setString(6, r.getMotif());
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                }
                c.commit();
                return id;
            } catch (SQLException | ReservationConflictException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public boolean update(Reservation r) throws SQLException, ReservationConflictException {
        validate(r);
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                ensureFree(c, r, r.getId());
                String sql = "UPDATE Reservation SET idSalle=?, date=?, heureDebut=?, heureFin=?, motif=? WHERE id=?";
                int n;
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, r.getIdSalle());
                    ps.setDate(2, Date.valueOf(r.getDate()));
                    ps.setTime(3, Time.valueOf(r.getHeureDebut()));
                    ps.setTime(4, Time.valueOf(r.getHeureFin()));
                    ps.setString(5, r.getMotif());
                    ps.setInt(6, r.getId());
                    n = ps.executeUpdate();
                }
                c.commit();
                return n > 0;
            } catch (SQLException | ReservationConflictException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public boolean cancel(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE Reservation SET statut='ANNULEE' WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Reservation WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int ownerOf(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT idUtilisateur FROM Reservation WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : -1; }
        }
    }

    public Map<String, Integer> stats(Integer userId) throws SQLException {
        Map<String, Integer> m = new HashMap<>();
        String w = userId == null ? "" : " AND idUtilisateur=" + userId.intValue();
        try (Connection c = DatabaseConnection.getConnection()) {
            m.put("totalReservations", count(c, "SELECT COUNT(*) FROM Reservation WHERE 1=1" + w));
            m.put("confirmees",        count(c, "SELECT COUNT(*) FROM Reservation WHERE statut='CONFIRMEE'" + w));
            m.put("annulees",          count(c, "SELECT COUNT(*) FROM Reservation WHERE statut='ANNULEE'" + w));
            m.put("aujourdhui",        count(c, "SELECT COUNT(*) FROM Reservation WHERE date=CURRENT_DATE AND statut<>'ANNULEE'" + w));
            m.put("totalSalles",       count(c, "SELECT COUNT(*) FROM Salle"));
            m.put("sallesDisponibles", count(c, "SELECT COUNT(*) FROM Salle WHERE disponible=TRUE"));
        }
        return m;
    }

    private int count(Connection c, String sql) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void validate(Reservation r) throws ReservationConflictException {
        if (r.getDate() == null || r.getHeureDebut() == null || r.getHeureFin() == null)
            throw new ReservationConflictException("Date et horaires obligatoires.");
        if (!r.getHeureFin().isAfter(r.getHeureDebut()))
            throw new ReservationConflictException("L'heure de fin doit etre apres l'heure de debut.");
        if (r.getDate().isBefore(LocalDate.now()))
            throw new ReservationConflictException("Impossible de reserver dans le passe.");
    }

    private void ensureFree(Connection c, Reservation r, int excludeId)
            throws SQLException, ReservationConflictException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM Salle WHERE id=? AND disponible=TRUE FOR UPDATE")) {
            ps.setInt(1, r.getIdSalle());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    throw new ReservationConflictException("Salle inexistante ou indisponible.");
            }
        }
        String sql = "SELECT COUNT(*) FROM Reservation WHERE idSalle=? AND date=? AND statut<>'ANNULEE' " +
                     "AND id<>? AND heureDebut < ? AND heureFin > ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getIdSalle());
            ps.setDate(2, Date.valueOf(r.getDate()));
            ps.setInt(3, excludeId);
            ps.setTime(4, Time.valueOf(r.getHeureFin()));
            ps.setTime(5, Time.valueOf(r.getHeureDebut()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0)
                    throw new ReservationConflictException(
                        "Salle indisponible : un creneau chevauchant existe deja pour cette date.");
            }
        }
    }
}
