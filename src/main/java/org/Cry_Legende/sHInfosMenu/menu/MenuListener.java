package org.Cry_Legende.sHInfosMenu.menu;

import org.Cry_Legende.sHInfosMenu.SHInfosMenu;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class MenuListener implements Listener {

    private final SHInfosMenu plugin;

    public MenuListener(SHInfosMenu plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent event) {
        // Le menu est reconnu par son holder : le titre vient de la config et peut contenir n'importe quoi.
        // getHolder(false) : pas de copie d'état du bloc (coffre, tonneau...) à chaque clic dans n'importe quel inventaire du serveur
        if (!(event.getView().getTopInventory().getHolder(false) instanceof InfosHolder holder)) {
            return;
        }

        // Tout clic est annulé tant que le menu est ouvert, y compris dans l'inventaire du joueur
        // (shift-clic, double-clic, bundle) : rien ne doit entrer ni sortir du menu.
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)
            || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType().isAir()) {
            return;
        }

        int clickedSlot = event.getSlot();
        OfflinePlayer target = holder.getTarget();
        FileConfiguration menuConfig = plugin.getMenuConfig();

        String key = holder.boutons().get(clickedSlot);
        if (key == null) {
            return;
        }
        for (String command : menuConfig.getStringList("items." + key + ".click_commands")) {
            plugin.getMenuManager().executeCommand(player, target, command);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof InfosHolder) {
            event.setCancelled(true);
        }
    }
}
