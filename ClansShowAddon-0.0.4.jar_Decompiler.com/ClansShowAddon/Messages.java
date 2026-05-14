package ClansShowAddon;

import java.io.File;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class Messages {
   private FileConfiguration configuration;

   public Messages() {
      File file = new File(Main.getPlugin().getDataFolder(), "Settings/messages.yml");
      this.configuration = YamlConfiguration.loadConfiguration(file);
      this.configuration.options().copyDefaults(true);
      this.configuration.addDefault("Prefix", "&7[&cClans&7]");
      this.configuration.addDefault("Commands.DisplayShow", "%prefix% /clan show <name> | &eShow Player's Clan");
      this.configuration.addDefault("Show.MessageFormat", "%prefix% &a%player% &7is in the clan &6%clanName%");
      this.configuration.addDefault("PlayerNotOnline", "%prefix% &a%player% &cis not online!");
      this.configuration.addDefault("EmptyPlayerClan", "%prefix% &a%player% &cis not in a clan!");
      FileUtils.save(file, this.configuration);
   }

   public String getMessage(String path) {
      String value = ChatColor.translateAlternateColorCodes('&', this.configuration.getString(path));
      value = value.replace("%prefix%", ChatColor.translateAlternateColorCodes('&', this.configuration.getString("Prefix")));
      return value;
   }
}
