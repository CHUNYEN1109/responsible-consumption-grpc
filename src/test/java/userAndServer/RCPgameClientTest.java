package userAndServer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RCPgameClientTest {

    @Test
    void fallsBackToLocalhostWhenNothingWasDiscovered() {
        assertEquals("localhost", RCPgameClient.pickHost(null));
    }
}
