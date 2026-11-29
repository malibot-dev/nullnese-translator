package dev.malibot.nullnese;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class PlayerMessageHistory {
    public static final int MAX_MESSAGES_PER_PLAYER = 100;

    private final Map<String, PlayerMessages> messagesByPlayer = new HashMap<>();

    public void add(String username, String message) {
        PlayerMessages playerMessages = messagesByPlayer.computeIfAbsent(
                username.toLowerCase(Locale.ROOT), ignored -> new PlayerMessages(username));
        playerMessages.messages.addFirst(message);
        if (playerMessages.messages.size() > MAX_MESSAGES_PER_PLAYER) {
            playerMessages.messages.removeLast();
        }
    }

    public Optional<StoredMessage> get(String username, int newestFirstIndex) {
        if (newestFirstIndex < 1) {
            return Optional.empty();
        }
        PlayerMessages playerMessages = messagesByPlayer.get(username.toLowerCase(Locale.ROOT));
        if (playerMessages == null || newestFirstIndex > playerMessages.messages.size()) {
            return Optional.empty();
        }
        return Optional.of(new StoredMessage(
                playerMessages.username,
                newestFirstIndex,
                playerMessages.messages.stream().skip(newestFirstIndex - 1L).findFirst().orElseThrow()));
    }

    public void clear() {
        messagesByPlayer.clear();
    }

    public record StoredMessage(String username, int index, String message) {
    }

    private static final class PlayerMessages {
        private final String username;
        private final ArrayDeque<String> messages = new ArrayDeque<>();

        private PlayerMessages(String username) {
            this.username = username;
        }
    }
}
