package dev.malibot.nullnese;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class FormattedPlayerChat {
    private static final Pattern LOGGER_PREFIX = Pattern.compile(
            "^\\[\\d{2}:\\d{2}:\\d{2}] \\[[^]\\r\\n]+] \\[[^]\\r\\n]+/(?:INFO|WARN|ERROR|DEBUG|TRACE)]: ");
    private static final Pattern CHAT_PREFIX = Pattern.compile("^\\[CHAT]\\s*");
    private static final Pattern PLAYER_LINE = Pattern.compile(
            "^([A-Za-z0-9_]{1,16})\\s*»\\s?(.*)$", Pattern.DOTALL);
    private static final Pattern ANGLE_PLAYER_LINE = Pattern.compile(
            "^<([A-Za-z0-9_]{1,16})>\\s+(.+)$", Pattern.DOTALL);
    private static final Pattern BRACKET_PLAYER_LINE = Pattern.compile(
            "^\\[([A-Za-z0-9_]{1,16})]\\s*(?:»|>|:)\\s+(.+)$", Pattern.DOTALL);
    private static final Pattern COLON_PLAYER_LINE = Pattern.compile(
            "^([A-Za-z0-9_]{1,16}):\\s+(.+)$", Pattern.DOTALL);
    private static final Pattern TAGGED_PLAYER_LINE = Pattern.compile(
            "^(?:\\[[^]\\r\\n]{1,24}]\\s+){1,3}([A-Za-z0-9_]{1,16})\\s*(?:»|>|:)\\s+(.+)$",
            Pattern.DOTALL);
    private static final Pattern[] PLAYER_LINE_FORMATS = {
            PLAYER_LINE,
            ANGLE_PLAYER_LINE,
            TAGGED_PLAYER_LINE,
            BRACKET_PLAYER_LINE,
            COLON_PLAYER_LINE
    };

    private FormattedPlayerChat() {
    }

    public static Optional<PlayerMessage> parse(String text) {
        String chatText = text;

        Matcher loggerPrefix = LOGGER_PREFIX.matcher(chatText);
        if (loggerPrefix.find()) {
            chatText = chatText.substring(loggerPrefix.end());
        }

        Matcher chatPrefix = CHAT_PREFIX.matcher(chatText);
        if (chatPrefix.find()) {
            chatText = chatText.substring(chatPrefix.end());
        }

        for (Pattern format : PLAYER_LINE_FORMATS) {
            Matcher playerLine = format.matcher(chatText);
            if (playerLine.matches()) {
                return Optional.of(new PlayerMessage(playerLine.group(1), playerLine.group(2)));
            }
        }
        return Optional.empty();
    }

    public record PlayerMessage(String username, String message) {
    }
}
