package org.Cry_Legende.sHInfosMenu.commands;

import java.util.function.BiFunction;

/** « il y a 3 jours » : la plus grande unité entière, avec les mots de messages.yml. */
final class Anciennete {

    private Anciennete() {
    }

    static String texte(long millis, BiFunction<String, String[], String> message) {
        long minutes = Math.max(0, millis) / 60_000L;
        if (minutes < 1) {
            return message.apply("ago.now", new String[0]);
        }
        long nombre;
        String unite;
        if (minutes < 60) {
            nombre = minutes;
            unite = "minute";
        } else if (minutes < 60 * 24) {
            nombre = minutes / 60;
            unite = "hour";
        } else if (minutes < 60 * 24 * 60) {
            nombre = minutes / (60 * 24);
            unite = "day";
        } else if (minutes < 60 * 24 * 365 * 2L) {
            nombre = minutes / (60 * 24 * 30);
            unite = "month";
        } else {
            nombre = minutes / (60 * 24 * 365);
            unite = "year";
        }
        return message.apply("ago." + unite + (nombre > 1 ? "s" : ""), new String[] {"%n%", Long.toString(nombre)});
    }
}
