package server;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

public class StoreConcurrencyTest {
    @Test
    void concurrentPuts() throws Exception {
        Store store = new Store();
        int n = 1000;

        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int i = 0; i < n; i++) {
            final int idx = i;
            pool.submit(() -> store.put("k" + idx, "v" + idx));
        }
        pool.shutdown();
        assertTrue(pool.awaitTermination(2, TimeUnit.SECONDS));

        for (int i = 0; i < n; i++) {
            assertEquals("v" + i, store.get("k" + i));
        }
    }
}
