package server;

import java.util.concurrent.ConcurrentHashMap;

public class Store {
    private final ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();

    public void put(String key, String value) {
        map.put(key, value);
    }

    public String get(String key) {
        return map.get(key);
    }

    public boolean del(String key) {
        return map.remove(key) != null;
    }
}
