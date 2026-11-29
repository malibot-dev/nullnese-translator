package dev.malibot.nullnese;

public final class CaesarCipher {
    private static final int ALPHABET_SIZE = 26;
    private static final int SHIFT = 8;

    private CaesarCipher() {
    }

    public static String toNullnese(String text) {
        return shift(text, SHIFT);
    }

    public static String toEnglish(String text) {
        return shift(text, -SHIFT);
    }

    private static String shift(String text, int amount) {
        StringBuilder translated = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character >= 'A' && character <= 'Z') {
                translated.append((char) ('A' + Math.floorMod(character - 'A' + amount, ALPHABET_SIZE)));
            } else if (character >= 'a' && character <= 'z') {
                translated.append((char) ('a' + Math.floorMod(character - 'a' + amount, ALPHABET_SIZE)));
            } else {
                translated.append(character);
            }
        }
        return translated.toString();
    }
}
