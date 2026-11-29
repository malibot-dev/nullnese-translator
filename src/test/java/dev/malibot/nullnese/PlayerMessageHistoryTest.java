package dev.malibot.nullnese;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerMessageHistoryTest {
    @Test
    void indexesNewestMessagesSeparatelyForEachPlayer() {
        PlayerMessageHistory history = new PlayerMessageHistory();
        history.add("Alice", "first");
        history.add("Bob", "bob message");
        history.add("Alice", "second");

        assertEquals("second", history.get("alice", 1).orElseThrow().message());
        assertEquals("first", history.get("ALICE", 2).orElseThrow().message());
        assertEquals("bob message", history.get("Bob", 1).orElseThrow().message());
        assertTrue(history.get("Alice", 3).isEmpty());
    }

    @Test
    void keepsOnlyTheLatestHundredMessages() {
        PlayerMessageHistory history = new PlayerMessageHistory();
        for (int i = 1; i <= 101; i++) {
            history.add("Alice", "message " + i);
        }

        assertEquals("message 101", history.get("Alice", 1).orElseThrow().message());
        assertEquals("message 2", history.get("Alice", 100).orElseThrow().message());
        assertTrue(history.get("Alice", 101).isEmpty());
    }
}
