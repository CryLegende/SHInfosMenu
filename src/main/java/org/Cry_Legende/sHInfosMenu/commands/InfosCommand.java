package org.Cry_Legende.sHInfosMenu.commands;

import java.util.function.Function;
import org.Cry_Legende.sHInfosMenu.SHInfosMenu;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class InfosCommand implements CommandExecutor {

    private final SHInfosMenu plugin;

    public InfosCommand(SHInfosMenu plugin) {
        this.plugin = plugin;
    }

    /**
     * Joueur désigné par un pseudo tapé. Les UUID hors ligne dépendent des majuscules : joueur connecté à ce nom, sinon
     * joueur déjà venu (majuscules ignorées dans les deux cas), sinon le nom tel qu'il est tapé.
     */
    @SuppressWarnings("deprecation")
    static OfflinePlayer joueur(String nom) {
        return premier(nom, Bukkit::getPlayerExact, Bukkit::getOfflinePlayerIfCached, Bukkit::getOfflinePlayer);
    }

    /** Première source qui connaît le nom ; la dernière répond toujours. */
    static <T> T premier(String nom, Function<String, ? extends T> connecte, Function<String, ? extends T> dejaVenu,
                         Function<String, ? extends T> tape) {
        T joueur = connecte.apply(nom);
        if (joueur == null) joueur = dejaVenu.apply(nom);
        return joueur != null ? joueur : tape.apply(nom);
    }

    /** Connecté aux yeux de l'appelant. */
    static boolean enLigne(boolean connecte, boolean cache) {
        return connecte && !cache;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.message("console-not-allowed"));
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("shinfosmenu.use")) {
            player.sendMessage(plugin.message("no-permission"));
            plugin.son(player, "refus");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(plugin.message("usage"));
            return true;
        }

        String targetName = args[0];
        OfflinePlayer target = joueur(targetName);
        // Une cible connectée que l'appelant ne peut pas voir est traitée comme un joueur hors ligne
        Player connecte = target.getPlayer();
        boolean cache = connecte != null && !player.canSee(connecte);
        boolean enLigne = enLigne(target.isOnline(), cache);

        // Vérifier si le joueur est dans la blacklist
        if (plugin.getConfig().getStringList("blacklist").stream().anyMatch(name -> name.equalsIgnoreCase(targetName))) {
            player.sendMessage(plugin.message("player-blacklisted"));
            plugin.son(player, "refus");
            return true;
        }

        // Vérifier si le joueur a déjà joué sur le serveur
        if (!target.hasPlayedBefore() && !target.isOnline() && !cache) {
            player.sendMessage(plugin.message("player-not-found", "%target%", targetName));
            plugin.son(player, "refus");
            return true;
        }

        // Vérifier si le joueur doit être en ligne
        if (plugin.getConfig().getBoolean("check-if-online") && !enLigne) {
            player.sendMessage(plugin.message("player-offline", "%target%", targetName));
            plugin.son(player, "refus");
            return true;
        }

        // Ouvrir le menu
        plugin.getMenuManager().openMenu(player, target);
        return true;
    }
}
