import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class TestClient {
    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + name);
        if (ok) pass++; else fail++;
    }

    static ReservationClient newClient(String email, String pwd) throws Exception {
        ReservationClient c = new ReservationClient(Config.host(), Config.port());
        c.connect();
        c.login(email, pwd);
        return c;
    }

    static Reservation resa(int salle, LocalDate d, String debut, String fin, String motif) {
        Reservation r = new Reservation();
        r.setIdSalle(salle); r.setDate(d);
        r.setHeureDebut(LocalTime.parse(debut)); r.setHeureFin(LocalTime.parse(fin));
        r.setMotif(motif);
        return r;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {

        System.out.println("== 6.1 Authentification et CRUD ==");
        ReservationClient bad = new ReservationClient(Config.host(), Config.port());
        bad.connect();
        check("Login incorrect refuse", !bad.login("o.aarab3070@uca.ac.ma", "faux").isSuccess());
        check("Action sans login refusee", !bad.send(new Request(Request.LIST_SALLES)).isSuccess());
        bad.close();

        ReservationClient ahmed = newClient("rkia.elwahidi@gmail.com", "user123");
        check("Login correct accepte", ahmed.send(new Request(Request.STATS)).isSuccess());

        List<Salle> salles = (List<Salle>) ahmed.send(new Request(Request.LIST_SALLES)).getData();
        check("Liste des salles non vide", !salles.isEmpty());
        int salleId = salles.get(0).getId();

        LocalDate d = LocalDate.now().plusDays(200 + (int) (Math.random() * 100));
        Response add = ahmed.send(new Request(Request.ADD_RESERVATION).reservation(resa(salleId, d, "09:00", "10:00", "Test CRUD")));
        check("CREATE reservation", add.isSuccess());

        List<Reservation> mine = (List<Reservation>) ahmed.send(new Request(Request.LIST_RESERVATIONS).keyword("Test CRUD")).getData();
        check("READ / recherche par motif", !mine.isEmpty());
        Reservation r = mine.get(0);

        Reservation upd = resa(salleId, d, "09:00", "11:00", "Test CRUD modifie");
        upd.setId(r.getId());
        check("UPDATE reservation", ahmed.send(new Request(Request.UPDATE_RESERVATION).reservation(upd)).isSuccess());

        ReservationClient sara = newClient("sunduss.dah123@gmail.com", "user123");
        check("Un autre utilisateur ne peut pas supprimer", !sara.send(new Request(Request.DELETE_RESERVATION).id(r.getId())).isSuccess());
        check("Un USER ne peut pas ajouter de salle",
              !sara.send(new Request(Request.ADD_SALLE).salle(new Salle(0, "X", "X", 1, true))).isSuccess());
        check("CANCEL reservation", ahmed.send(new Request(Request.CANCEL_RESERVATION).id(r.getId())).isSuccess());
        check("DELETE reservation", ahmed.send(new Request(Request.DELETE_RESERVATION).id(r.getId())).isSuccess());

        System.out.println("== 6.2 Trois clients simultanes ==");
        AtomicInteger okCount = new AtomicInteger();
        String[][] creds = {{"o.aarab3070@uca.ac.ma", "Ouahiba"}, {"rkia.elwahidi@gmail.com", "user123"}, {"sunduss.dah123@gmail.com", "user123"}};
        CountDownLatch done3 = new CountDownLatch(3);
        for (String[] cr : creds) {
            new Thread(() -> {
                try (ReservationClient c = newClient(cr[0], cr[1])) {
                    if (c.send(new Request(Request.LIST_RESERVATIONS)).isSuccess()) okCount.incrementAndGet();
                } catch (Exception e) { e.printStackTrace(); }
                done3.countDown();
            }).start();
        }
        done3.await();
        check("3 clients connectes en meme temps servis correctement", okCount.get() == 3);

        System.out.println("== 6.3 Reservations concurrentes ==");
        LocalDate d2 = LocalDate.now().plusDays(400 + (int) (Math.random() * 100));
        AtomicInteger success = new AtomicInteger(), refused = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1), done = new CountDownLatch(2);
        String[][] two = {{"rkia.elwahidi@gmail.com", "user123", "09:00", "11:00"}, {"sunduss.dah123@gmail.com", "user123", "10:00", "12:00"}};
        for (String[] t : two) {
            new Thread(() -> {
                try (ReservationClient c = newClient(t[0], t[1])) {
                    start.await();
                    Response resp = c.send(new Request(Request.ADD_RESERVATION).reservation(resa(salleId, d2, t[2], t[3], "Concurrent")));
                    System.out.println("   " + t[0] + " -> " + resp.getMessage());
                    (resp.isSuccess() ? success : refused).incrementAndGet();
                } catch (Exception e) { e.printStackTrace(); }
                done.countDown();
            }).start();
        }
        start.countDown();
        done.await();
        check("Exactement 1 reservation acceptee", success.get() == 1);
        check("Le 2e client recoit un message d'indisponibilite", refused.get() == 1);

        ReservationClient admin = newClient("o.aarab3070@uca.ac.ma", "Ouahiba");
        for (Reservation x : (List<Reservation>) admin.send(new Request(Request.LIST_RESERVATIONS).keyword("Concurrent")).getData())
            admin.send(new Request(Request.DELETE_RESERVATION).id(x.getId()));

        System.out.println("== 6.4 Fichiers logs / CSV / binaire ==");
        List<Reservation> all = (List<Reservation>) admin.send(new Request(Request.LIST_RESERVATIONS)).getData();
        java.io.File csv = new java.io.File("test_export.csv"), bin = new java.io.File("test_save.bin");
        FileManager.exportCSV(all, csv);
        check("Export CSV cree", csv.exists() && csv.length() > 0);
        FileManager.saveBinary(all, bin);
        check("Sauvegarde binaire relue identique", FileManager.loadBinary(bin).size() == all.size());
        check("logs.txt cree (cote serveur, meme dossier)", new java.io.File("logs.txt").exists());

        System.out.println("== 6.5 Perte de connexion ==");
        ReservationClient lost = newClient("rkia.elwahidi@gmail.com", "user123");
        lost.close();
        boolean detected;
        try { lost.send(new Request(Request.STATS)); detected = false; }
        catch (java.io.IOException e) { detected = true; }
        check("Perte de connexion detectee (IOException)", detected);
        lost.reconnect();
        check("Reconnexion + re-login automatiques", lost.send(new Request(Request.STATS)).isSuccess());
        System.out.println("   (Test manuel : arretez le serveur pendant que la GUI tourne -> message 'Connexion perdue')");

        for (ReservationClient c : new ReservationClient[]{ahmed, sara, admin, lost}) c.close();
        System.out.println("\nRESULTAT : " + pass + " reussis, " + fail + " echoues");
        System.exit(fail == 0 ? 0 : 1);
    }
}
