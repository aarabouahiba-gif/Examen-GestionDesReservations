import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class MainFrame extends JFrame {
    private final ReservationClient client;
    private final Utilisateur user;

    public MainFrame(ReservationClient client, Utilisateur user) {
        super("Reservation de salles - " + user);
        this.client = client;
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);

        DashboardPanel dashboard = new DashboardPanel(this);
        ReservationPanel reservations = new ReservationPanel(this);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tableau de bord", dashboard);
        tabs.addTab("Reservations", reservations);
        if (user.isAdmin()) tabs.addTab("Administration (salles)", new AdminPanel(this));
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Refreshable) ((Refreshable) c).refresh();
        });
        add(tabs);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { client.close(); }
        });
        dashboard.refresh();
    }

    public ReservationClient client() { return client; }
    public Utilisateur user() { return user; }

    public interface Refreshable { void refresh(); }

    public void handleError(Exception ex, Runnable retryAction) {
        if (ex instanceof IOException) {
            int choice = JOptionPane.showConfirmDialog(this,
                "Connexion avec le serveur perdue (" + ex.getMessage() + ").\nSe reconnecter ?",
                "Connexion perdue", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                Async.run(() -> { client.reconnect(); return Boolean.TRUE; },
                    ok -> { if (retryAction != null) retryAction.run(); },
                    e2 -> JOptionPane.showMessageDialog(this, "Reconnexion impossible : " + e2.getMessage(),
                                                        "Erreur", JOptionPane.ERROR_MESSAGE));
            }
        } else {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void call(Request req, java.util.function.Consumer<Response> onResponse) {
        Async.run(() -> client.send(req), onResponse, ex -> handleError(ex, () -> call(req, onResponse)));
    }
}
