package org.Cry_Legende.sHInfosMenu.menu;

/** Condition « valeur > nombre » d'un bouton, une fois ses placeholders remplis. */
final class Condition {

    private Condition() {
    }

    /** « 3 > 0 » est vrai. Une valeur qui n'est pas un nombre, ou une condition illisible, est fausse. */
    static boolean vraie(String condition) {
        String[] parties = condition.split(">", -1);
        if (parties.length != 2) {
            return false;
        }
        try {
            return Double.parseDouble(parties[0].strip()) > Double.parseDouble(parties[1].strip());
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
