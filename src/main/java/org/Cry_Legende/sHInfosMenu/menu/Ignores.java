package org.Cry_Legende.sHInfosMenu.menu;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.UUID;

/** La liste des joueurs ignorés, par l'API publique de SHIgnore (softdepend). */
final class Ignores {

    private Ignores() {
    }

    /** Vrai si « joueur » ignore « cible » ; null sans SHIgnore. */
    static Boolean ignore(UUID joueur, UUID cible) {
        Plugin plugin = Bukkit.getPluginManager().getPlugin("SHIgnore");
        if (plugin == null || !plugin.isEnabled()) {
            return null;
        }
        try {
            Method ignore = Class.forName("org.Cry_Legende.sHIgnore.SHIgnoreAPI", true, plugin.getClass().getClassLoader())
                .getMethod("ignore", UUID.class, UUID.class);
            return (Boolean) ignore.invoke(null, joueur, cible);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
