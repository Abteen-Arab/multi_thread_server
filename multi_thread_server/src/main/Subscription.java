package server;

import java.io.BufferedWriter;
import java.io.IOException;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.*;

public class Subscriptions {
    private final ConcurrentHashMap<String, CopyOnWriteArraySet<BufferedWriter>> byKey = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Socket, Set<BufferedWriter>> bySocket = new ConcurrentHashMap<>();

    public void subscribe(BufferedWriter out, String key) {
        byKey.computeIfAbsent(key, k -> new CopyOnWriteArraySet<>()).add(out);
    }

    public void unsubscribe(BufferedWriter out, String key) {
        CopyOnWriteArraySet<BufferedWriter> set = byKey.get(key);
        if (set != null) set.remove(out);
    }

    public void notifyKey(String key, String msg) {
        CopyOnWriteArraySet<BufferedWriter> set = byKey.get(key);
        if (set == null) return;

        for (BufferedWriter out : set) {
            try {
                out.write(msg);
                out.flush();
            } catch (IOException ignored) {}
        }
    }

    public void detachAll(Socket socket) {
        Set<BufferedWriter> outs = bySocket.remove(socket);
        if (outs == null) return;
        for (CopyOnWriteArraySet<BufferedWriter> set : byKey.values()) {
            set.removeAll(outs);
        }
    }

    public void closeAll() {
        for (CopyOnWriteArraySet<BufferedWriter> set : byKey.values()) {
            for (BufferedWriter out : set) {
                try { out.close(); } catch (IOException ignored) {}
            }
        }
        byKey.clear();
        bySocket.clear();
    }
}
