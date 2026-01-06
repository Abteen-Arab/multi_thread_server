package server;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Store store;
    private final Subscriptions subs;
    private final Metrics metrics;

    public ClientHandler(Socket socket, Store store, Subscriptions subs, Metrics metrics) {
        this.socket = socket;
        this.store = store;
        this.subs = subs;
        this.metrics = metrics;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))
        ) {
            out.write("OK READY\n");
            out.flush();

            String line;
            while ((line = in.readLine()) != null) {
                metrics.incRequests();

                Protocol.Result res = Protocol.handle(line, store, subs, out);
                out.write(res.response);
                out.flush();

                if (res.close) break;
            }
        } catch (Exception e) {
            metrics.incErrors();
        } finally {
            subs.detachAll(socket);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }
}
