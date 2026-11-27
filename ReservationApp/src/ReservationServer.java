import java.net.ServerSocket;
import java.net.Socket;

public class ReservationServer {
    public static final int PORT = Config.port();

    public static void main(String[] args) throws Exception {
        try {
            DatabaseInit.init();
        } catch (Exception e) {
            System.err.println("ERREUR base de donnees : " + e);
            System.err.println("Verifiez que h2-2.x.x.jar est dans le dossier lib et lancez depuis le dossier du projet.");
            System.exit(1);
        }
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Serveur de reservation demarre sur le port " + PORT);
            FileManager.log("serveur", "DEMARRAGE", "port " + PORT);
            while (true) {
                Socket client = server.accept();
                new Thread(new ClientHandler(client)).start();
            }
        }
    }
}
