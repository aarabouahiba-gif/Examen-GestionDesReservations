import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ReservationPanel extends JPanel implements MainFrame.Refreshable {
    private final MainFrame frame;
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Salle", "Utilisateur", "Date", "Debut", "Fin", "Motif", "Statut"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(15);
    private final JLabel info = new JLabel(" ");

    private List<Reservation> shown = new ArrayList<>();
    private List<Salle> salles = new ArrayList<>();

    public ReservationPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        Style.table(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchBtn = new JButton("Rechercher");
        JButton resetBtn = new JButton("Tout afficher");
        top.add(new JLabel("Recherche :")); top.add(searchField); top.add(searchBtn); top.add(resetBtn);
        searchBtn.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        resetBtn.addActionListener(e -> { searchField.setText(""); refresh(); });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Ajouter"), edit = new JButton("Modifier"),
                cancel = new JButton("Annuler resa"), del = new JButton("Supprimer"),
                csv = new JButton("Export CSV"), save = new JButton("Sauvegarde binaire"),
                load = new JButton("Lire sauvegarde");
        for (JButton b : new JButton[]{add, edit, cancel, del, csv, save, load}) bottom.add(b);
        add.addActionListener(e -> onAdd());
        edit.addActionListener(e -> onEdit());
        cancel.addActionListener(e -> onCancel());
        del.addActionListener(e -> onDelete());
        csv.addActionListener(e -> onExportCsv());
        save.addActionListener(e -> onSaveBinary());
        load.addActionListener(e -> onLoadBinary());

        JPanel south = new JPanel(new BorderLayout());
        south.add(bottom, BorderLayout.CENTER);
        south.add(info, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void refresh() {
        frame.call(new Request(Request.LIST_SALLES), r -> { if (r.isSuccess()) salles = (List<Salle>) r.getData(); });
        frame.call(new Request(Request.LIST_RESERVATIONS).keyword(searchField.getText()), r -> {
            if (r.isSuccess()) { fill((List<Reservation>) r.getData()); info.setText(shown.size() + " reservation(s)."); }
            else info.setText(r.getMessage());
        });
    }

    private void fill(List<Reservation> list) {
        shown = list;
        model.setRowCount(0);
        for (Reservation r : list)
            model.addRow(new Object[]{r.getId(), r.getNomSalle(), r.getNomUtilisateur(), r.getDate(),
                                      r.getHeureDebut(), r.getHeureFin(), r.getMotif(), r.getStatut()});
    }

    private Reservation selected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Selectionnez une reservation."); return null; }
        int modelRow = table.convertRowIndexToModel(row);
        return shown.get(modelRow);
    }

    private void onAdd() {
        Reservation r = showForm(null);
        if (r == null) return;
        frame.call(new Request(Request.ADD_RESERVATION).reservation(r), this::afterWrite);
    }

    private void onEdit() {
        Reservation sel = selected();
        if (sel == null) return;
        Reservation r = showForm(sel);
        if (r == null) return;
        r.setId(sel.getId());
        frame.call(new Request(Request.UPDATE_RESERVATION).reservation(r), this::afterWrite);
    }

    private void onCancel() {
        Reservation sel = selected();
        if (sel == null) return;
        frame.call(new Request(Request.CANCEL_RESERVATION).id(sel.getId()), this::afterWrite);
    }

    private void onDelete() {
        Reservation sel = selected();
        if (sel == null) return;
        if (JOptionPane.showConfirmDialog(this, "Supprimer definitivement la reservation #" + sel.getId() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        frame.call(new Request(Request.DELETE_RESERVATION).id(sel.getId()), this::afterWrite);
    }

    private void afterWrite(Response resp) {
        JOptionPane.showMessageDialog(this, resp.getMessage(), resp.isSuccess() ? "Succes" : "Refuse",
            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        if (resp.isSuccess()) refresh();
    }

    private File choose(String name, boolean save) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(name));
        int res = save ? fc.showSaveDialog(this) : fc.showOpenDialog(this);
        return res == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    private void onExportCsv() {
        File f = choose("reservations.csv", true);
        if (f == null) return;
        List<Reservation> copy = new ArrayList<>(shown);
        Async.run(() -> { FileManager.exportCSV(copy, f); return f; },
            file -> {
                FileManager.log(frame.user().getEmail(), "EXPORT_CSV", "SUCCES " + file.getName());
                info.setText("Export CSV : " + file.getAbsolutePath());
            },
            ex -> JOptionPane.showMessageDialog(this, "Export impossible : " + ex.getMessage()));
    }

    private void onSaveBinary() {
        File f = choose("reservations.bin", true);
        if (f == null) return;
        List<Reservation> copy = new ArrayList<>(shown);
        Async.run(() -> { FileManager.saveBinary(copy, f); return f; },
            file -> {
                FileManager.log(frame.user().getEmail(), "SAVE_BINARY", "SUCCES " + file.getName());
                info.setText("Sauvegarde binaire : " + file.getAbsolutePath());
            },
            ex -> JOptionPane.showMessageDialog(this, "Sauvegarde impossible : " + ex.getMessage()));
    }

    private void onLoadBinary() {
        File f = choose("reservations.bin", false);
        if (f == null) return;
        Async.run(() -> FileManager.loadBinary(f),
            list -> {
                fill(list);
                FileManager.log(frame.user().getEmail(), "LOAD_BINARY", "SUCCES " + f.getName());
                info.setText(list.size() + " reservation(s) lues depuis " + f.getName()
                             + " (cliquez sur 'Tout afficher' pour revenir a la base)");
            },
            ex -> JOptionPane.showMessageDialog(this, "Lecture impossible : " + ex.getMessage()));
    }

    private Reservation showForm(Reservation existing) {
        if (salles.isEmpty()) { JOptionPane.showMessageDialog(this, "Aucune salle chargee, reessayez."); refresh(); return null; }
        JComboBox<Salle> salleBox = new JComboBox<>(salles.toArray(new Salle[0]));
        JTextField date = new JTextField(LocalDate.now().plusDays(1).toString());
        JTextField debut = new JTextField("09:00");
        JTextField fin = new JTextField("10:00");
        JTextField motif = new JTextField();
        if (existing != null) {
            for (int i = 0; i < salleBox.getItemCount(); i++)
                if (salleBox.getItemAt(i).getId() == existing.getIdSalle()) salleBox.setSelectedIndex(i);
            date.setText(existing.getDate().toString());
            debut.setText(existing.getHeureDebut().toString());
            fin.setText(existing.getHeureFin().toString());
            motif.setText(existing.getMotif());
        }
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Salle :")); p.add(salleBox);
        p.add(new JLabel("Date (yyyy-MM-dd) :")); p.add(date);
        p.add(new JLabel("Debut (HH:mm) :")); p.add(debut);
        p.add(new JLabel("Fin (HH:mm) :")); p.add(fin);
        p.add(new JLabel("Motif :")); p.add(motif);

        if (JOptionPane.showConfirmDialog(this, p, existing == null ? "Nouvelle reservation" : "Modifier la reservation",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
        try {
            Reservation r = new Reservation();
            r.setIdSalle(((Salle) salleBox.getSelectedItem()).getId());
            r.setDate(LocalDate.parse(date.getText().trim()));
            r.setHeureDebut(LocalTime.parse(debut.getText().trim()));
            r.setHeureFin(LocalTime.parse(fin.getText().trim()));
            r.setMotif(motif.getText().trim());
            return r;
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format de date ou d'heure invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
