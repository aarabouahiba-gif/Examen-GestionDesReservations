import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminPanel extends JPanel implements MainFrame.Refreshable {
    private final MainFrame frame;
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Nom", "Type", "Capacite", "Disponible"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Salle> salles = new ArrayList<>();

    public AdminPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Style.table(table);

        JButton add = Style.bouton("Ajouter", Style.BLEU);
        JButton edit = Style.bouton("Modifier", Style.BLEU);
        JButton del = Style.bouton("Supprimer", Style.ROUGE);
        JButton ref = Style.bouton("Actualiser", Style.BLEU);

        add.addActionListener(e -> {
            Salle s = showForm(null);
            if (s != null) frame.call(new Request(Request.ADD_SALLE).salle(s), this::afterWrite);
        });
        edit.addActionListener(e -> {
            Salle sel = selected();
            if (sel == null) return;
            Salle s = showForm(sel);
            if (s != null) frame.call(new Request(Request.UPDATE_SALLE).salle(s), this::afterWrite);
        });
        del.addActionListener(e -> {
            Salle sel = selected();
            if (sel == null) return;
            int ok = JOptionPane.showConfirmDialog(this, "Supprimer " + sel.getNom() + " ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION)
                frame.call(new Request(Request.DELETE_SALLE).id(sel.getId()), this::afterWrite);
        });
        ref.addActionListener(e -> refresh());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Style.barre(add, edit, del, ref), BorderLayout.SOUTH);
    }

    @SuppressWarnings("unchecked")
    public void refresh() {
        frame.call(new Request(Request.LIST_SALLES), r -> {
            if (!r.isSuccess()) return;
            salles = (List<Salle>) r.getData();
            model.setRowCount(0);
            for (Salle s : salles)
                model.addRow(new Object[]{s.getId(), s.getNom(), s.getType(),
                                          s.getCapacite(), s.isDisponible() ? "Oui" : "Non"});
        });
    }

    private Salle selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selectionnez une salle.");
            return null;
        }
        return salles.get(row);
    }

    private void afterWrite(Response resp) {
        JOptionPane.showMessageDialog(this, resp.getMessage());
        if (resp.isSuccess()) refresh();
    }

    private Salle showForm(Salle s) {
        JTextField nom = new JTextField(s == null ? "" : s.getNom());
        JTextField type = new JTextField(s == null ? "Cours" : s.getType());
        JTextField cap = new JTextField(s == null ? "30" : "" + s.getCapacite());
        JCheckBox dispo = new JCheckBox("Disponible", s == null || s.isDisponible());

        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Nom :"));      p.add(nom);
        p.add(new JLabel("Type :"));     p.add(type);
        p.add(new JLabel("Capacite :")); p.add(cap);
        p.add(new JLabel(""));           p.add(dispo);

        int ok = JOptionPane.showConfirmDialog(this, p, "Salle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return null;
        try {
            int c = Integer.parseInt(cap.getText().trim());
            if (nom.getText().trim().isEmpty() || c <= 0) throw new NumberFormatException();
            return new Salle(s == null ? 0 : s.getId(), nom.getText().trim(),
                             type.getText().trim(), c, dispo.isSelected());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nom obligatoire et capacite positive.");
            return null;
        }
    }
}
