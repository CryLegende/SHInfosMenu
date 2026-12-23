package org.Cry_Legende.sHInfosMenu.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class AncienneteTest {

    private static String de(long secondes) {
        return Anciennete.texte(secondes * 1000L, (cle, valeurs) -> cle + Arrays.toString(valeurs));
    }

    @Test
    void plusGrandeUnite() {
        assertEquals("ago.now[]", de(30));
        assertEquals("ago.minute[%n%, 1]", de(60));
        assertEquals("ago.hours[%n%, 2]", de(2 * 3600 + 59));
        assertEquals("ago.days[%n%, 3]", de(3 * 86400));
        assertEquals("ago.months[%n%, 3]", de(95 * 86400));
        assertEquals("ago.years[%n%, 2]", de(800L * 86400));
    }
}
