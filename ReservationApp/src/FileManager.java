import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final Path LOG_FILE = Paths.get("logs.txt");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private FileManager() {}

    public static synchronized void log(String utilisateur, String operation, String resultat) {
        String line = LocalDateTime.now().format(FMT) + " | " + utilisateur + " | " + operation + " | " + resultat
                      + System.lineSeparator();
        try {
            Files.write(LOG_FILE, line.getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Impossible d'ecrire dans logs.txt : " + e.getMessage());
        }
    }

    public static void exportCSV(List<Reservation> list, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            pw.write('﻿');
            pw.println("id;salle;utilisateur;date;heureDebut;heureFin;motif;statut");
            for (Reservation r : list) {
                pw.println(String.join(";",
                    String.valueOf(r.getId()), esc(r.getNomSalle()), esc(r.getNomUtilisateur()),
                    String.valueOf(r.getDate()), String.valueOf(r.getHeureDebut()),
                    String.valueOf(r.getHeureFin()), esc(r.getMotif()), esc(r.getStatut())));
            }
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    public static void saveBinary(List<Reservation> list, File file) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(new ArrayList<>(list));
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Reservation> loadBinary(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Reservation>) ois.readObject();
        }
    }
}
