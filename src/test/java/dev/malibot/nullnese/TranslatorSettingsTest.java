package dev.malibot.nullnese;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TranslatorSettingsTest {
    @TempDir
    Path directory;

    @Test
    void persistsToggleAndResetAcrossInstances() throws IOException {
        Path file = directory.resolve("config/nullnese-translator.properties");

        TranslatorSettings settings = new TranslatorSettings(file);
        assertFalse(settings.isAutoTranslate());
        assertEquals("Hello", settings.translateOutgoing("Hello"));

        settings.setAutoTranslate(true);
        assertEquals("Pmttw", settings.translateOutgoing("Hello"));
        assertTrue(new TranslatorSettings(file).isAutoTranslate());

        settings.setAutoTranslate(false);
        assertEquals("Hello", settings.translateOutgoing("Hello"));
        assertFalse(new TranslatorSettings(file).isAutoTranslate());
    }
}
