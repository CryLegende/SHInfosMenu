package org.Cry_Legende.sHInfosMenu.menu;

import me.clip.placeholderapi.PlaceholderAPI;
import org.Cry_Legende.sHInfosMenu.SHInfosMenu;
import org.Cry_Legende.sHInfosMenu.utils.PlayerHeads;
import org.Cry_Legende.socle.Couleurs;
import org.Cry_Legende.socle.NomsJeu;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;
import java.util.Locale;

public class MenuManager {

    private final SHInfosMenu plugin;

    public MenuManager(SHInfosMenu plugin) {
        this.plugin = plugin;
    }

    public void openMenu(Player viewer, OfflinePlayer target) {
        FileConfiguration menuConfig = plugin.getMenuConfig();

        String title = parse(viewer, target, menuConfig.getString("menu_title", "Infos de %player_name%"));
        // un nombre de cases que le jeu refuse est ramené à des rangées entières
        int rows = Math.clamp((menuConfig.getInt("size", 27) + 8) / 9, 1, 6);

        InfosHolder holder = new InfosHolder(target);
        Inventory menu = Bukkit.createInventory(holder, rows * 9, Couleurs.composant(title));
        holder.setInventory(menu);
        fill(viewer, target, holder);

        viewer.openInventory(menu);

        // Exécuter les commandes d'ouverture
        for (String cmd : menuConfig.getStringList("open_commands")) {
            executeCommand(viewer, target, cmd);
        }
    }

    /** Pose les boutons dans le menu ; rappelé sur un menu ouvert, il le met à jour sans le rouvrir. */
    private void fill(Player viewer, OfflinePlayer target, InfosHolder holder) {
        FileConfiguration menuConfig = plugin.getMenuConfig();
        Inventory menu = holder.getInventory();
        int size = menu.getSize();
        menu.clear();
        holder.boutons().clear();

        // Parcourir les items définis dans menu.yml
        for (String key : menuConfig.getConfigurationSection("items").getKeys(false)) {
            String path = "items." + key;

            if (!montre(viewer, target, menuConfig.getStringList(path + ".show_if"))) {
                continue;
            }

            // Matériau
            String materialString = menuConfig.getString(path + ".material", "STONE");
            materialString = parse(viewer, target, materialString);

            ItemStack item;
            if (materialString.toLowerCase().startsWith("head-")) {
                item = new ItemStack(Material.PLAYER_HEAD);
                SkullMeta skullMeta = (SkullMeta) item.getItemMeta();
                PlayerHeads.apply(skullMeta, target.getUniqueId(), target.getName());
                item.setItemMeta(skullMeta);
            } else {
                Material material = NomsJeu.materiau(materialString, plugin.getLogger(), "menu.yml, items." + key + ".material");
                item = new ItemStack(material == null || !material.isItem() || material.isAir() ? Material.STONE : material);
            }

            ItemMeta meta = item.getItemMeta();

            // Nom de l'item
            String displayName = menuConfig.getString(path + ".display_name", "");
            if (!displayName.isEmpty()) {
                meta.setDisplayName(Couleurs.codes(parse(viewer, target, displayName)));
            }

            // Lore de l'item
            List<String> lore = menuConfig.getStringList(path + ".lore");
            if (!lore.isEmpty()) {
                meta.setLore(lore.stream().map(line -> Couleurs.codes(parse(viewer, target, line))).toList());
            }

            item.setItemMeta(meta);

            // Placer l'item dans les slots
            if (menuConfig.contains(path + ".slot")) {
                int slot = menuConfig.getInt(path + ".slot");
                if (slot >= 0 && slot < size) {
                    menu.setItem(slot, item);
                    holder.boutons().put(slot, key);
                }
            } else if (menuConfig.contains(path + ".slots")) {
                for (int slot : menuConfig.getIntegerList(path + ".slots")) {
                    if (slot >= 0 && slot < size) {
                        menu.setItem(slot, item);
                        holder.boutons().put(slot, key);
                    }
                }
            }
        }
    }

    /**
     * Après « /ignore » : le bouton prend son nouvel état. S'il n'a pas changé (membre du staff, liste pleine), le menu
     * se ferme pour que la raison se lise dans le chat.
     */
    private void refreshAfterIgnore(Player viewer, OfflinePlayer target) {
        Boolean before = Ignores.ignore(viewer.getUniqueId(), target.getUniqueId());
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!(viewer.getOpenInventory().getTopInventory().getHolder(false) instanceof InfosHolder holder)
                || !holder.getTarget().getUniqueId().equals(target.getUniqueId())) {
                return;
            }
            if (java.util.Objects.equals(before, Ignores.ignore(viewer.getUniqueId(), target.getUniqueId()))) {
                viewer.closeInventory();
            } else {
                fill(viewer, target, holder);
            }
        }, 3L);
    }

    /** Vrai si toutes les conditions « show_if » d'un bouton sont remplies ; sans condition, il est toujours montré. */
    private static boolean montre(Player viewer, OfflinePlayer target, List<String> conditions) {
        Player present = Bukkit.getPlayer(target.getUniqueId());
        for (String condition : conditions) {
            boolean oui = switch (condition.strip().toLowerCase(Locale.ROOT)) {
                case "online" -> present != null && viewer.canSee(present);
                case "other" -> !viewer.getUniqueId().equals(target.getUniqueId());
                case "ignored" -> Boolean.TRUE.equals(Ignores.ignore(viewer.getUniqueId(), target.getUniqueId()));
                case "not_ignored" -> Boolean.FALSE.equals(Ignores.ignore(viewer.getUniqueId(), target.getUniqueId()));
                default -> Condition.vraie(parse(viewer, target, condition));
            };
            if (!oui) {
                return false;
            }
        }
        return true;
    }

    /**
     * Placeholders du joueur cible ; %viewer% est d'abord remplacé par le nom de celui qui ouvre le menu, ce qui
     * permet des placeholders relatifs à lui (ex. %shisvalues_acces_allowed_%viewer%% : permissions de la cible
     * sur l'île de celui qui regarde).
     */
    static String parse(Player viewer, OfflinePlayer target, String text) {
        if (text == null) return null;
        return PlaceholderAPI.setPlaceholders(target, viewer == null ? text : text.replace("%viewer%", viewer.getName()));
    }

    /** Nombre à la position donnée de « [sound] <son> [volume] [pitch] » ; 1 s'il manque ou s'il est illisible. */
    private static float number(String[] parts, int index) {
        if (index >= parts.length) {
            return 1.0f;
        }
        try {
            return Float.parseFloat(parts[index].replace(',', '.'));
        } catch (NumberFormatException e) {
            return 1.0f;
        }
    }

    /**
     * Le joueur tape la commande au tick suivant, comme au clavier : ce qui la lui refuserait (combat, mini-jeu, délai) la refuse
     * aussi depuis le menu.
     */
    private void type(Player viewer, String command) {
        // chat() déconnecte un joueur qui envoie un § ou un caractère de contrôle, et un placeholder peut en contenir
        String typed = command.replaceAll("§.|[\\p{Cntrl}§]", "");
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (Bukkit.getPlayer(viewer.getUniqueId()) == viewer) {
                viewer.chat(typed.startsWith("/") ? typed : "/" + typed);
            }
        });
    }

    // Méthode pour exécuter les commandes (utilisée aussi par le Listener)
    public void executeCommand(Player viewer, OfflinePlayer target, String command) {
        command = parse(viewer, target, command);

        if (command.startsWith("[player] ") || command.startsWith("[type] ")) {
            type(viewer, command.substring(command.indexOf(' ') + 1).strip());
        } else if (command.startsWith("[console] ")) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.substring(10));
        } else if (command.equalsIgnoreCase("[refresh-ignore]")) {
            refreshAfterIgnore(viewer, target);
        } else if (command.equalsIgnoreCase("[close]")) {
            viewer.closeInventory();
        } else if (command.toLowerCase().startsWith("[sound] ")) {
            // [sound] <son> [volume] [pitch] : volume et pitch valent 1 s'ils sont absents
            String[] parts = command.substring(8).trim().split("\\s+");
            Sound sound = NomsJeu.son(parts[0], plugin.getLogger(), "menu.yml, « " + command + " »");
            if (sound != null) {
                viewer.playSound(viewer.getLocation(), sound, number(parts, 1), number(parts, 2));
            }
        } else {
            // Par défaut, exécuter en tant que console
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
    }
}
