package server;

import java.util.concurrent.atomic.AtomicLong;

public class Metrics {
    private final AtomicLong requests = new AtomicLong(0);
    private final AtomicLong errors = new AtomicLong(0);

    public void incRequests() { requests.incrementAndGet(); }
    public void incErrors() { errors.incrementAndGet(); }

    public long getRequests() { return requests.get(); }
    public long getErrors() { return errors.get(); }
}
