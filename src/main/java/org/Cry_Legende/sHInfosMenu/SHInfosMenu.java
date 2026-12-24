package org.Cry_Legende.sHInfosMenu;

import org.Cry_Legende.sHInfosMenu.commands.AdminCommand;
import org.Cry_Legende.sHInfosMenu.commands.InfosCommand;
import org.Cry_Legende.sHInfosMenu.menu.InfosHolder;
import org.Cry_Legende.sHInfosMenu.menu.MenuListener;
import org.Cry_Legende.sHInfosMenu.menu.MenuManager;
import org.Cry_Legende.socle.Couleurs;
import org.Cry_Legende.socle.FichierConfig;
import org.Cry_Legende.socle.Socle;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class SHInfosMenu extends JavaPlugin {

    /** Les boutons sont ceux du serveur : un bouton retiré, ou une ligne retirée d'un bouton, ne revient pas du jar. */
    private static final String CONTENU_MENU = "items";

    private MenuManager menuManager;
    private FileConfiguration settings;
    private FileConfiguration menuConfig;
    private FileConfiguration messages;

    /** Erreur de lecture d'un fichier de configuration : nom du fichier et cause. */
    public static final class ConfigException extends Exception {
        private final String file;

        ConfigException(String file, String message) {
            super(message);
            this.file = file;
        }

        public String getFile() {
            return file;
        }
    }

    @Override
    public void onEnable() {
        Socle.demarrer(this);
        settings = readOrBundled("config.yml");
        menuConfig = readOrBundled("menu.yml", CONTENU_MENU);
        messages = readOrBundled("messages.yml");

        this.menuManager = new MenuManager(this);

        // Enregistrement des commandes et des événements
        getCommand("infos").setExecutor(new InfosCommand(this));
        PluginCommand admin = getCommand("shinfosmenu");
        if (admin != null) {
            AdminCommand executor = new AdminCommand(this);
            admin.setExecutor(executor);
            admin.setTabCompleter(executor);
        }
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);
    }

    /** Sans le plugin, plus rien ne protège les objets d'un menu resté ouvert : un joueur pourrait les prendre. */
    @Override
    public void onDisable() {
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            if (joueur.getOpenInventory().getTopInventory().getHolder(false) instanceof InfosHolder) {
                joueur.closeInventory();
            }
        }
    }

    public MenuManager getMenuManager() {
        return menuManager;
    }

    /** config.yml (réglages), tel que lu par le dernier chargement réussi. */
    @Override
    public FileConfiguration getConfig() {
        return settings != null ? settings : super.getConfig();
    }

    /** Joue au joueur un son de la section « sons » de config.yml. */
    public void son(Player joueur, String cle) {
        Sons.joue(joueur, getConfig(), cle, getLogger());
    }

    public FileConfiguration getMenuConfig() {
        return menuConfig;
    }

    /** Texte de messages.yml, couleurs appliquées ; les paires de remplacements sont (placeholder, valeur). */
    public String message(String key, String... replacements) {
        String text = messages.getString(key);
        if (text == null) {
            return key;
        }
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return Couleurs.codes(text);
    }

    /**
     * Relit config.yml, menu.yml et messages.yml, complétés des options nouvelles du jar. Rien n'est remplacé tant que les trois ne
     * sont pas lus sans erreur : sinon l'ancienne configuration reste en place.
     */
    public void loadFiles() throws ConfigException {
        FileConfiguration newSettings = read("config.yml");
        FileConfiguration newMenu = read("menu.yml", CONTENU_MENU);
        FileConfiguration newMessages = read("messages.yml");
        settings = newSettings;
        menuConfig = newMenu;
        messages = newMessages;
    }

    private YamlConfiguration read(String name, String... contents) throws ConfigException {
        try {
            return FichierConfig.charger(this, name, contents);
        } catch (IOException | InvalidConfigurationException e) {
            // FichierConfig nomme déjà le fichier dans les erreurs de syntaxe : le fichier est donné à part
            Throwable source = e instanceof InvalidConfigurationException && e.getCause() != null ? e.getCause() : e;
            throw new ConfigException(name, String.valueOf(source.getMessage()));
        }
    }

    /** Au démarrage, un fichier illisible laisse la place à celui du jar, le temps qu'il soit corrigé ; les autres sont gardés. */
    private YamlConfiguration readOrBundled(String name, String... contents) {
        try {
            return read(name, contents);
        } catch (ConfigException e) {
            getLogger().severe("Fichier " + name + " illisible, valeurs du jar utilisées : " + e.getMessage());
            return YamlConfiguration.loadConfiguration(new InputStreamReader(getResource(name), StandardCharsets.UTF_8));
        }
    }
}
