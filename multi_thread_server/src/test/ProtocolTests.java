package server;

import org.junit.jupiter.api.Test;
import java.io.BufferedWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

public class ProtocolTest {
    @Test
    void putGetDel() throws Exception {
        Store store = new Store();
        Subscriptions subs = new Subscriptions();

        StringWriter sw = new StringWriter();
        BufferedWriter out = new BufferedWriter(sw);

        Protocol.Result r1 = Protocol.handle("PUT a 123", store, subs, out);
        assertEquals("OK\n", r1.response);

        Protocol.Result r2 = Protocol.handle("GET a", store, subs, out);
        assertEquals("VAL 123\n", r2.response);

        Protocol.Result r3 = Protocol.handle("DEL a", store, subs, out);
        assertEquals("OK\n", r3.response);

        Protocol.Result r4 = Protocol.handle("GET a", store, subs, out);
        assertEquals("NULL\n", r4.response);
    }
}
