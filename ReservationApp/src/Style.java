import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class Style {
    public static final Color BLEU = new Color(37, 99, 235);
    public static final Color ROUGE = new Color(220, 38, 38);
    public static final Color GRIS = new Color(243, 244, 246);
    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public static void init() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        UIManager.put("Label.font", FONT);
        UIManager.put("Button.font", FONT);
        UIManager.put("TextField.font", FONT);
        UIManager.put("Table.font", FONT);
        UIManager.put("TabbedPane.font", FONT);
    }

    public static JButton bouton(String texte, Color couleur) {
        JButton b = new JButton(texte);
        b.setBackground(couleur);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void table(JTable t) {
        t.setRowHeight(28);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(229, 231, 235));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(Color.BLACK);
        JTableHeader h = t.getTableHeader();
        h.setBackground(BLEU);
        h.setForeground(Color.WHITE);
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
        h.setPreferredSize(new Dimension(0, 32));
    }

    public static JPanel barre(JComponent... composants) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        p.setBackground(GRIS);
        for (JComponent c : composants) p.add(c);
        return p;
    }
}
