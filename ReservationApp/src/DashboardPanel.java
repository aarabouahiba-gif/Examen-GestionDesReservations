import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class DashboardPanel extends JPanel implements MainFrame.Refreshable {
    private final MainFrame frame;
    private final String[][] cards = {
        {"totalReservations", "Reservations (total)"},
        {"confirmees", "Confirmees"},
        {"annulees", "Annulees"},
        {"aujourdhui", "Aujourd'hui"},
        {"totalSalles", "Salles (total)"},
        {"sallesDisponibles", "Salles disponibles"},
    };
    private final JLabel[] values = new JLabel[cards.length];

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel grid = new JPanel(new GridLayout(2, 3, 15, 15));
        for (int i = 0; i < cards.length; i++) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
            values[i] = new JLabel("-", SwingConstants.CENTER);
            values[i].setFont(values[i].getFont().deriveFont(Font.BOLD, 36f));
            JLabel title = new JLabel(cards[i][1], SwingConstants.CENTER);
            card.add(values[i], BorderLayout.CENTER);
            card.add(title, BorderLayout.SOUTH);
            grid.add(card);
        }
        JButton refresh = new JButton("Actualiser");
        refresh.addActionListener(e -> refresh());
        add(new JLabel("Bonjour " + frame.user().getNom() + " - statistiques "
                       + (frame.user().isAdmin() ? "globales" : "de vos reservations")), BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        add(refresh, BorderLayout.SOUTH);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void refresh() {
        frame.call(new Request(Request.STATS), resp -> {
            if (!resp.isSuccess()) { JOptionPane.showMessageDialog(this, resp.getMessage()); return; }
            Map<String, Integer> m = (Map<String, Integer>) resp.getData();
            for (int i = 0; i < cards.length; i++)
                values[i].setText(String.valueOf(m.getOrDefault(cards[i][0], 0)));
        });
    }
}
