package org.Cry_Legende.sHInfosMenu.commands;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** « bob » tapé doit désigner « Bob » : connecté, sinon déjà venu, sinon le nom tapé. */
class PseudoTest {

    private final Map<String, String> connectes = Map.of("bob", "Bob connecté");
    private final Map<String, String> venus = Map.of("bob", "Bob déjà venu", "alice", "Alice déjà venue");

    private String resoudre(String nom) {
        return InfosCommand.premier(nom, n -> connectes.get(n.toLowerCase()), n -> venus.get(n.toLowerCase()), n -> "tapé " + n);
    }

    @Test
    void unJoueurInvisibleCompteCommeHorsLigne() {
        org.junit.jupiter.api.Assertions.assertFalse(InfosCommand.enLigne(true, true));
        org.junit.jupiter.api.Assertions.assertTrue(InfosCommand.enLigne(true, false));
        org.junit.jupiter.api.Assertions.assertFalse(InfosCommand.enLigne(false, false));
    }

    @Test
    void leConnectePasseDAbord() {
        assertEquals("Bob connecté", resoudre("BOB"));
    }

    @Test
    void puisLeJoueurDejaVenu() {
        assertEquals("Alice déjà venue", resoudre("aLiCe"));
    }

    @Test
    void sinonLeNomTelQuIlEstTape() {
        assertEquals("tapé Zoe", resoudre("Zoe"));
    }
}
