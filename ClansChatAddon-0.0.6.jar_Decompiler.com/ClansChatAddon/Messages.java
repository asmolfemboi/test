package ClansChatAddon;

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
      this.configuration.addDefault("Commands.DisplayChat", "%prefix% /clan %command% <message> | &eSend a Clan Message");
      this.configuration.addDefault("Commands.DisplayToggleChat", "%prefix% /clan %command% | &eToggle your Private Chat");
      this.configuration.addDefault("Chat.MessageFormat", "&7[%clan%&7] &f<&e%player%&f> &7:&f %message%");
      this.configuration.addDefault("Chat.ToggleEnabled", "%prefix% &7Your Private Clan Chat has been &aEnabled");
      this.configuration.addDefault("Chat.ToggleDisabled", "%prefix% &7Your Private Clan Chat has been &cDisabled");
      FileUtils.save(file, this.configuration);
   }

   public String getMessage(String path) {
      String value = ChatColor.translateAlternateColorCodes('&', this.configuration.getString(path));
      value = value.replace("%prefix%", ChatColor.translateAlternateColorCodes('&', this.configuration.getString("Prefix")));
      return value;
   }
}
