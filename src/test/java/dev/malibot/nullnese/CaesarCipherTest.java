package dev.malibot.nullnese;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CaesarCipherTest {
    @Test
    void translatesExamplesAndWrapsBothCases() {
        assertEquals("Pmttw", CaesarCipher.toNullnese("Hello"));
        assertEquals("Ewztl", CaesarCipher.toNullnese("World"));
        assertEquals("Amkzmb", CaesarCipher.toNullnese("Secret"));
        assertEquals("Hello", CaesarCipher.toEnglish("Pmttw"));
        assertEquals("World", CaesarCipher.toEnglish("Ewztl"));
        assertEquals("Secret", CaesarCipher.toEnglish("Amkzmb"));
    }

    @Test
    void preservesNonLettersAndCapitalization() {
        String message = "Zebra! 09 #Ä";
        assertEquals("Hmjzi! 09 #Ä", CaesarCipher.toNullnese(message));
        assertEquals(message, CaesarCipher.toEnglish(CaesarCipher.toNullnese(message)));
    }
}
