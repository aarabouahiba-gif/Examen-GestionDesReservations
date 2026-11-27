import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ReservationClient implements Closeable {
    private final String host;
    private final int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private String lastEmail, lastPassword;

    public ReservationClient(String host, int port) { this.host = host; this.port = port; }

    public synchronized void connect() throws IOException {
        close();
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 3000);
        socket.setSoTimeout(15000);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized Response send(Request req) throws IOException, ClassNotFoundException {
        if (socket == null || socket.isClosed()) throw new IOException("Non connecte au serveur.");
        out.writeObject(req);
        out.flush();
        out.reset();
        return (Response) in.readObject();
    }

    public synchronized Response login(String email, String password) throws IOException, ClassNotFoundException {
        Response r = send(new Request(Request.LOGIN).email(email).motDePasse(password));
        if (r.isSuccess()) { lastEmail = email; lastPassword = password; }
        return r;
    }

    public synchronized void reconnect() throws IOException, ClassNotFoundException {
        connect();
        if (lastEmail != null) {
            Response r = login(lastEmail, lastPassword);
            if (!r.isSuccess()) throw new IOException("Re-authentification refusee : " + r.getMessage());
        }
    }

    @Override
    public synchronized void close() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        socket = null;
    }
}
