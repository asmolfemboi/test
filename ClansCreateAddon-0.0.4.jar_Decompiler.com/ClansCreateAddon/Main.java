package ClansCreateAddon;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
   private static Main m;
   private Messages messages;

   public void onEnable() {
      m = this;
      this.messages = new Messages();
      Bukkit.getPluginManager().registerEvents(new ClanCreateHandler(), this);
   }

   public void onDisable() {
   }

   public static Main getPlugin() {
      return m;
   }

   public Messages getMessages() {
      return this.messages;
   }
}
