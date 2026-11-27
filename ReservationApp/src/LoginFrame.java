import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField emailField = new JTextField("o.aarab3070@uca.ac.ma", 20);
    private final JPasswordField passField = new JPasswordField("Ouahiba", 20);
    private final JButton loginBtn = Style.bouton("Se connecter", Style.BLEU);
    private final JLabel status = new JLabel(" ");

    public LoginFrame() {
        super("Reservation de salles - Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Email :"), g);
        g.gridx = 1; form.add(emailField, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Mot de passe :"), g);
        g.gridx = 1; form.add(passField, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER;
        form.add(loginBtn, g);
        g.gridy = 3; form.add(status, g);

        add(form);
        getRootPane().setDefaultButton(loginBtn);
        loginBtn.addActionListener(e -> doLogin());
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String pwd = new String(passField.getPassword());
        if (email.isEmpty() || pwd.isEmpty()) {
            status.setText("Veuillez remplir tous les champs.");
            return;
        }
        loginBtn.setEnabled(false);
        status.setText("Connexion en cours...");

        ReservationClient client = new ReservationClient(Config.host(), Config.port());

        Async.run(() -> { client.connect(); return client.login(email, pwd); },
            resp -> {
                loginBtn.setEnabled(true);
                if (resp.isSuccess()) {
                    Utilisateur u = (Utilisateur) resp.getData();
                    new MainFrame(client, u).setVisible(true);
                    dispose();
                } else {
                    status.setText(resp.getMessage());
                    client.close();
                }
            },
            ex -> {
                loginBtn.setEnabled(true);
                status.setText("Serveur injoignable : " + ex.getMessage());
                client.close();
            });
    }

    public static void main(String[] args) {
        Style.init();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
