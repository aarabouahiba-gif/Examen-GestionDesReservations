import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {

    private static final Object RESERVATION_LOCK = new Object();

    private final Socket socket;
    private Utilisateur current;

    private final UserDAO userDAO = new UserDAO();
    private final SalleDAO salleDAO = new SalleDAO();
    private final ReservationDAO resDAO = new ReservationDAO();

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        String who = socket.getRemoteSocketAddress().toString();
        System.out.println("[+] Client connecte : " + who + " (thread " + Thread.currentThread().getName() + ")");
        try (Socket s = socket;
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream())) {
            out.flush();
            try (ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {
                while (true) {
                    Request req = (Request) in.readObject();
                    Response resp = handle(req);
                    out.writeObject(resp);
                    out.flush();
                    out.reset();
                }
            }
        } catch (EOFException | java.net.SocketException e) {
            System.out.println("[~] Connexion fermee : " + who);
        } catch (Exception e) {
            System.err.println("[!] Erreur client " + who + " : " + e);
        } finally {
            System.out.println("[-] Client deconnecte : " + who);
            FileManager.log(name(), "DECONNEXION", "OK");
        }
    }

    private String name() { return current == null ? "anonyme" : current.getEmail(); }

    private Response handle(Request req) {
        String action = req.getAction();
        try {

            if (Request.LOGIN.equals(action)) {
                Utilisateur u = userDAO.authenticate(req.getEmail(), req.getMotDePasse());
                if (u == null) {
                    FileManager.log(String.valueOf(req.getEmail()), action, "ECHEC identifiants");
                    return Response.error("Email ou mot de passe incorrect.");
                }
                current = u;
                FileManager.log(u.getEmail(), action, "SUCCES");
                return Response.ok("Bienvenue " + u.getNom(), u);
            }
            if (current == null) return Response.error("Authentification requise.");

            Response resp;
            switch (action) {
                case Request.LIST_SALLES:
                    resp = Response.ok("OK", new ArrayList<>(salleDAO.findAll()));
                    break;

                case Request.LIST_RESERVATIONS:
                    resp = Response.ok("OK", new ArrayList<>(
                        resDAO.find(current.isAdmin() ? null : current.getId(), req.getKeyword())));
                    break;

                case Request.STATS:
                    resp = Response.ok("OK", new java.util.HashMap<>(
                        resDAO.stats(current.isAdmin() ? null : current.getId())));
                    break;

                case Request.ADD_RESERVATION: {
                    Reservation r = req.getReservation();
                    r.setIdUtilisateur(current.getId());
                    synchronized (RESERVATION_LOCK) {
                        int id = resDAO.add(r);
                        resp = Response.ok("Reservation #" + id + " confirmee.");
                    }
                    break;
                }

                case Request.UPDATE_RESERVATION: {
                    Reservation r = req.getReservation();
                    if (!canTouch(r.getId())) { resp = Response.error("Acces refuse."); break; }
                    synchronized (RESERVATION_LOCK) {
                        resp = resDAO.update(r) ? Response.ok("Reservation modifiee.")
                                                : Response.error("Reservation introuvable.");
                    }
                    break;
                }

                case Request.CANCEL_RESERVATION:
                    if (!canTouch(req.getId())) { resp = Response.error("Acces refuse."); break; }
                    synchronized (RESERVATION_LOCK) {
                        resp = resDAO.cancel(req.getId()) ? Response.ok("Reservation annulee.")
                                                          : Response.error("Reservation introuvable.");
                    }
                    break;

                case Request.DELETE_RESERVATION:
                    if (!canTouch(req.getId())) { resp = Response.error("Acces refuse."); break; }
                    synchronized (RESERVATION_LOCK) {
                        resp = resDAO.delete(req.getId()) ? Response.ok("Reservation supprimee.")
                                                          : Response.error("Reservation introuvable.");
                    }
                    break;

                case Request.ADD_SALLE:
                case Request.UPDATE_SALLE:
                case Request.DELETE_SALLE:
                    if (!current.isAdmin()) { resp = Response.error("Reserve a l'administrateur."); break; }
                    if (Request.ADD_SALLE.equals(action)) {
                        salleDAO.add(req.getSalle());
                        resp = Response.ok("Salle ajoutee.");
                    } else if (Request.UPDATE_SALLE.equals(action)) {
                        resp = salleDAO.update(req.getSalle()) ? Response.ok("Salle modifiee.")
                                                               : Response.error("Salle introuvable.");
                    } else {
                        resp = salleDAO.delete(req.getId()) ? Response.ok("Salle supprimee.")
                                                            : Response.error("Salle introuvable.");
                    }
                    break;

                default:
                    resp = Response.error("Action inconnue : " + action);
            }
            FileManager.log(current.getEmail(), action, resp.isSuccess() ? "SUCCES" : "ECHEC : " + resp.getMessage());
            return resp;

        } catch (ReservationConflictException e) {
            FileManager.log(name(), action, "REFUSE : " + e.getMessage());
            return Response.error(e.getMessage());
        } catch (Exception e) {
            FileManager.log(name(), action, "ERREUR : " + e.getMessage());
            return Response.error("Erreur serveur : " + e.getMessage());
        }
    }

    private boolean canTouch(int reservationId) throws Exception {
        return current.isAdmin() || resDAO.ownerOf(reservationId) == current.getId();
    }
}
