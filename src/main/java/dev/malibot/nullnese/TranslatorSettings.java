package dev.malibot.nullnese;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class TranslatorSettings {
    private static final String AUTO_TRANSLATE_KEY = "autoTranslate";

    private final Path file;
    private boolean autoTranslate;

    public TranslatorSettings(Path file) {
        this.file = file;
        load();
    }

    public boolean isAutoTranslate() {
        return autoTranslate;
    }

    public String translateOutgoing(String message) {
        return autoTranslate ? CaesarCipher.toNullnese(message) : message;
    }

    public void setAutoTranslate(boolean enabled) throws IOException {
        if (autoTranslate == enabled) {
            return;
        }
        save(enabled);
        autoTranslate = enabled;
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            properties.load(reader);
            autoTranslate = Boolean.parseBoolean(properties.getProperty(AUTO_TRANSLATE_KEY, "false"));
        } catch (IOException exception) {
            NullneseTranslatorClient.LOGGER.error("Could not read Nullnese Translator settings from {}", file, exception);
        }
    }

    private void save(boolean enabled) throws IOException {
        Files.createDirectories(file.getParent());
        Properties properties = new Properties();
        properties.setProperty(AUTO_TRANSLATE_KEY, Boolean.toString(enabled));
        try (var writer = Files.newBufferedWriter(file)) {
            properties.store(writer, "Nullnese Translator settings");
        }
    }
}
