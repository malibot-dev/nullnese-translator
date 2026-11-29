package dev.malibot.nullnese;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormattedPlayerChatTest {
    @Test
    void parsesFormattedPlayerLinesAndOptionalPrefixes() {
        assertEquals(new FormattedPlayerChat.PlayerMessage("die_Flunderrr", "hi"),
                FormattedPlayerChat.parse("die_Flunderrr » hi").orElseThrow());
        assertEquals(new FormattedPlayerChat.PlayerMessage("Alice", "hello"),
                FormattedPlayerChat.parse("<Alice> hello").orElseThrow());
        assertEquals(new FormattedPlayerChat.PlayerMessage("Bob_2", "hello there"),
                FormattedPlayerChat.parse("[Bob_2] » hello there").orElseThrow());
        assertEquals(new FormattedPlayerChat.PlayerMessage("Carol", "hi"),
                FormattedPlayerChat.parse("Carol: hi").orElseThrow());
        assertEquals(new FormattedPlayerChat.PlayerMessage("Dave", "hello"),
                FormattedPlayerChat.parse("[VIP] [Global] Dave » hello").orElseThrow());
        assertEquals(new FormattedPlayerChat.PlayerMessage("Eve", "hello"),
                FormattedPlayerChat.parse("[VIP] Eve: hello").orElseThrow());
        assertEquals(new FormattedPlayerChat.PlayerMessage("die_Flunderrr", "hi"),
                FormattedPlayerChat.parse("[CHAT] die_Flunderrr » hi").orElseThrow());
        assertEquals(new FormattedPlayerChat.PlayerMessage("die_Flunderrr", "hi"),
                FormattedPlayerChat.parse(
                        "[16:10:58] [Render thread] [net.minecraft.class_338/INFO]: [CHAT] die_Flunderrr » hi")
                        .orElseThrow());
    }

    @Test
    void ignoresUnrelatedSystemMessagesAndInvalidPlayerNames() {
        assertTrue(FormattedPlayerChat.parse("Welcome to the server!").isEmpty());
        assertTrue(FormattedPlayerChat.parse("name with spaces » hi").isEmpty());
        assertTrue(FormattedPlayerChat.parse("Welcome to server » hi").isEmpty());
        assertTrue(FormattedPlayerChat.parse("[Server] Welcome to the server").isEmpty());
        assertTrue(FormattedPlayerChat.parse("<this name is too long> hello").isEmpty());
    }
}
