import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

public class UserDAO {

    public static String hash(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public Utilisateur authenticate(String email, String motDePasse) throws SQLException {
        String sql = "SELECT id, nom, email, role FROM Utilisateur WHERE email=? AND motDePasse=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hash(motDePasse));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return new Utilisateur(rs.getInt("id"), rs.getString("nom"),
                                           rs.getString("email"), rs.getString("role"));
            }
        }
        return null;
    }
}
