package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class Server {
    private final int port;
    private final ExecutorService pool;
    private final AtomicBoolean running = new AtomicBoolean(false);

    private ServerSocket serverSocket;

    private final Store store = new Store();
    private final Subscriptions subs = new Subscriptions();
    private final Metrics metrics = new Metrics();

    public Server(int port, int threads) {
        this.port = port;
        this.pool = new ThreadPoolExecutor(
                threads, threads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(),
                r -> {
                    Thread t = new Thread(r);
                    t.setName("worker-" + t.getId());
                    t.setDaemon(true);
                    return t;
                }
        );
    }

    public void start() throws IOException {
        if (!running.compareAndSet(false, true)) return;

        serverSocket = new ServerSocket(port);
        while (running.get()) {
            try {
                Socket client = serverSocket.accept();
                client.setSoTimeout(30_000);
                pool.submit(new ClientHandler(client, store, subs, metrics));
            } catch (IOException e) {
                if (running.get()) throw e;
            }
        }
    }

    public void stop() {
        running.set(false);
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        pool.shutdown();
        try { pool.awaitTermination(3, TimeUnit.SECONDS); } catch (InterruptedException ignored) {}
        pool.shutdownNow();
        subs.closeAll();
    }
}
