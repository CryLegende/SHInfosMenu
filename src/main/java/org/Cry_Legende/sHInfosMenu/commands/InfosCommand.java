package org.Cry_Legende.sHInfosMenu.commands;

import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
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

    /** Joueur absent : son menu quand « check-if-online » est coupé, sinon sa dernière visite et son profil. */
    private void montrerAbsent(Player player, String tape, OfflinePlayer target, long vu) {
        if (!plugin.getConfig().getBoolean("check-if-online")) {
            plugin.getMenuManager().openMenu(player, target);
            return;
        }
        String nom = target.getName() != null ? target.getName() : tape;
        if (vu <= 0) {
            player.sendMessage(plugin.message("player-offline", "%target%", nom));
        } else {
            player.sendMessage(plugin.message("player-last-seen", "%target%", nom, "%ago%",
                    Anciennete.texte(System.currentTimeMillis() - vu, plugin::message)));
        }
        String url = plugin.getConfig().getString("profile-url", "").replace("%target%", nom);
        if (!url.isEmpty()) {
            Component ligne = LegacyComponentSerializer.legacySection().deserialize(plugin.message("player-profile", "%url%", url));
            player.sendMessage(ligne.clickEvent(ClickEvent.openUrl(url)));
        }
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

        // Vérifier si le joueur est dans la blacklist
        if (plugin.getConfig().getStringList("blacklist").stream().anyMatch(name -> name.equalsIgnoreCase(targetName))) {
            player.sendMessage(plugin.message("player-blacklisted"));
            plugin.son(player, "refus");
            return true;
        }

        Player connecte = Bukkit.getPlayerExact(targetName);
        if (connecte != null && player.canSee(connecte)) {
            plugin.getMenuManager().openMenu(player, connecte);
            return true;
        }
        if (connecte != null) {
            // Joueur caché : il se présente comme un absent, à la date de sa visite d'avant (getLastPlayed d'un connecté). La date
            // de son arrivée d'aujourd'hui dirait qu'il est là
            montrerAbsent(player, targetName, connecte, connecte.getLastPlayed());
            return true;
        }
        // Un joueur absent se lit sur le disque : hors du fil principal
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            OfflinePlayer target = joueur(targetName);
            boolean connu = target.hasPlayedBefore();
            long vu = connu ? target.getLastSeen() : 0;
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) {
                    return;
                }
                if (!connu && !target.isOnline()) {
                    player.sendMessage(plugin.message("player-not-found", "%target%", targetName));
                    plugin.son(player, "refus");
                    return;
                }
                montrerAbsent(player, targetName, target, vu);
            });
        });
        return true;
    }
}
