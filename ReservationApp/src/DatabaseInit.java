import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInit {
    private DatabaseInit() {}

    public static void init() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS Utilisateur ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nom VARCHAR(100) NOT NULL, "
                + "email VARCHAR(150) NOT NULL UNIQUE, "
                + "motDePasse VARCHAR(255) NOT NULL, "
                + "role VARCHAR(10) NOT NULL DEFAULT 'USER')");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS Salle ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "nom VARCHAR(100) NOT NULL, "
                + "type VARCHAR(50) NOT NULL, "
                + "capacite INT NOT NULL, "
                + "disponible BOOLEAN NOT NULL DEFAULT TRUE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS Reservation ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "idUtilisateur INT NOT NULL, "
                + "idSalle INT NOT NULL, "
                + "date DATE NOT NULL, "
                + "heureDebut TIME NOT NULL, "
                + "heureFin TIME NOT NULL, "
                + "motif VARCHAR(255), "
                + "statut VARCHAR(20) NOT NULL DEFAULT 'CONFIRMEE', "
                + "CONSTRAINT fk_res_user FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(id) ON DELETE CASCADE, "
                + "CONSTRAINT fk_res_salle FOREIGN KEY (idSalle) REFERENCES Salle(id) ON DELETE CASCADE, "
                + "CONSTRAINT chk_heures CHECK (heureFin > heureDebut))");

            if (count(st, "SELECT COUNT(*) FROM Utilisateur") == 0) {
                String[][] users = {
                    {"AARAB Ouahiba", "o.aarab3070@uca.ac.ma", "Ouahiba", "ADMIN"},
                    {"rkia el wahidi", "rkia.elwahidi@gmail.com", "user123", "USER"},
                    {"sunduss dahmani", "sunduss.dah123@gmail.com", "user123", "USER"}
                };
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Utilisateur (nom, email, motDePasse, role) VALUES (?,?,?,?)")) {
                    for (String[] u : users) {
                        ps.setString(1, u[0]);
                        ps.setString(2, u[1]);
                        ps.setString(3, UserDAO.hash(u[2]));
                        ps.setString(4, u[3]);
                        ps.executeUpdate();
                    }
                }
            }
            if (count(st, "SELECT COUNT(*) FROM Salle") == 0) {
                Object[][] salles = {
                    {"Salle A101", "Cours", 40},
                    {"Salle B202", "Reunion", 15},
                    {"Amphi 1", "Amphi", 200},
                    {"Labo Info 3", "Laboratoire", 30}
                };
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO Salle (nom, type, capacite, disponible) VALUES (?,?,?,TRUE)")) {
                    for (Object[] s : salles) {
                        ps.setString(1, (String) s[0]);
                        ps.setString(2, (String) s[1]);
                        ps.setInt(3, (Integer) s[2]);
                        ps.executeUpdate();
                    }
                }
            }
        }
    }

    private static int count(Statement st, String sql) throws SQLException {
        try (ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
