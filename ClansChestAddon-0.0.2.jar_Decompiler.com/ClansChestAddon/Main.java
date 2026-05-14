package ClansChestAddon;

import Clans.ClanConfiguration;
import Clans.AddonHandler.AddonAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
   private static Main m;
   private Messages messages;
   private Settings settings;
   private PrivateClanChestHandler privateClanChestHandler;

   public void onEnable() {
      m = this;
      this.messages = new Messages();
      this.settings = new Settings();
      Bukkit.getPluginManager().registerEvents(this.privateClanChestHandler = new PrivateClanChestHandler(), this);
      AddonAPI.registerAddonHook(new ChestHook(this.getSettings().getValue("Command"), this.getMessages().getMessage("Commands.DisplayChest")));
   }

   public void onDisable() {
   }

   public static Main getPlugin() {
      return m;
   }

   public Messages getMessages() {
      return this.messages;
   }

   public Settings getSettings() {
      return this.settings;
   }

   public PrivateClanChestHandler getPrivateClanChestHandler() {
      return this.privateClanChestHandler;
   }

   public ClanConfiguration getClanConfiguration() {
      return Clans.Main.getPlugin().getClanConfiguration();
   }
}
