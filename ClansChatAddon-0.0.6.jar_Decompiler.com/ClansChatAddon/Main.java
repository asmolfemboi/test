package ClansChatAddon;

import Clans.ClanConfiguration;
import Clans.AddonHandler.AddonAPI;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
   private static Main m;
   private Messages messages;
   private Settings settings;
   private PrivateClanChatHandler privateClanChatHandler;

   public void onEnable() {
      m = this;
      this.messages = new Messages();
      this.settings = new Settings();
      Bukkit.getPluginManager().registerEvents(this.privateClanChatHandler = new PrivateClanChatHandler(), this);
      AddonAPI.registerAddonHook(new ChatHook(this.getSettings().getValue("Command"), this.getMessages().getMessage("Commands.DisplayChat")));
      AddonAPI.registerAddonHook(new ChatToggleHook(this.getSettings().getValue("CommandToggleChat"), this.getMessages().getMessage("Commands.DisplayToggleChat")));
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

   public PrivateClanChatHandler getPrivateClanChatHandler() {
      return this.privateClanChatHandler;
   }

   public ClanConfiguration getClanConfiguration() {
      return Clans.Main.getPlugin().getClanConfiguration();
   }
}
