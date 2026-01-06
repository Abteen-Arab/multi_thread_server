package server;

import java.io.BufferedWriter;
import java.io.IOException;

public class Protocol {
    public static class Result {
        public final String response;
        public final boolean close;
        public Result(String response, boolean close) {
            this.response = response;
            this.close = close;
        }
    }

    public static Result handle(String line, Store store, Subscriptions subs, BufferedWriter out) throws IOException {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) return new Result("ERR empty\n", false);

        String[] parts = trimmed.split("\\s+", 3);
        String cmd = parts[0].toUpperCase();

        switch (cmd) {
            case "PING":
                return new Result("PONG\n", false);

            case "PUT": {
                if (parts.length < 3) return new Result("ERR usage: PUT key value\n", false);
                String key = parts[1];
                String value = parts[2];
                store.put(key, value);
                subs.notifyKey(key, "EVENT " + key + " " + value + "\n");
                return new Result("OK\n", false);
            }

            case "GET": {
                if (parts.length < 2) return new Result("ERR usage: GET key\n", false);
                String key = parts[1];
                String v = store.get(key);
                return v == null ? new Result("NULL\n", false) : new Result("VAL " + v + "\n", false);
            }

            case "DEL": {
                if (parts.length < 2) return new Result("ERR usage: DEL key\n", false);
                String key = parts[1];
                boolean removed = store.del(key);
                if (removed) subs.notifyKey(key, "EVENT " + key + " <deleted>\n");
                return new Result(removed ? "OK\n" : "NULL\n", false);
            }

            case "SUB": {
                if (parts.length < 2) return new Result("ERR usage: SUB key\n", false);
                subs.subscribe(out, keyOf(parts));
                return new Result("OK\n", false);
            }

            case "UNSUB": {
                if (parts.length < 2) return new Result("ERR usage: UNSUB key\n", false);
                subs.unsubscribe(out, keyOf(parts));
                return new Result("OK\n", false);
            }

            case "QUIT":
                return new Result("BYE\n", true);

            default:
                return new Result("ERR unknown_command\n", false);
        }
    }

    private static String keyOf(String[] parts) {
        return parts[1];
    }
}
