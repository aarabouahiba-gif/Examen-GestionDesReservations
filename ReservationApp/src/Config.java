import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class Config {
    private static final Properties P = new Properties();

    static {
        P.setProperty("db.url", "jdbc:h2:./data/ReservationDB;DB_CLOSE_DELAY=-1");
        P.setProperty("db.user", "sa");
        P.setProperty("db.password", "");
        P.setProperty("server.host", "localhost");
        P.setProperty("server.port", "5000");
        try (InputStreamReader r = new InputStreamReader(
                new FileInputStream("config.properties"), StandardCharsets.UTF_8)) {
            P.load(r);
        } catch (IOException ignored) {
        }
    }

    private Config() {}

    public static String dbUrl() { return P.getProperty("db.url").trim(); }
    public static String dbUser() { return P.getProperty("db.user").trim(); }
    public static String dbPassword() { return P.getProperty("db.password"); }
    public static String host() { return P.getProperty("server.host").trim(); }
    public static int port() { return Integer.parseInt(P.getProperty("server.port").trim()); }
}
