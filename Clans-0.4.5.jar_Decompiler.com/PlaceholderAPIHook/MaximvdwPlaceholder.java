package PlaceholderAPIHook;

import Clans.ClanConfiguration;
import Clans.Main;
import be.maximvdw.placeholderapi.PlaceholderAPI;
import be.maximvdw.placeholderapi.PlaceholderReplaceEvent;
import be.maximvdw.placeholderapi.PlaceholderReplacer;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class MaximvdwPlaceholder {
   private static ClanConfiguration clanConfiguration;

   public void load() {
      setClanConfiguration(new ClanConfiguration());
      (new BukkitRunnable() {
         public void run() {
            if (Bukkit.getPluginManager().getPlugin("MVdWPlaceholderAPI") != null && Bukkit.getPluginManager().isPluginEnabled("MVdWPlaceholderAPI")) {
               PlaceholderAPI.registerPlaceholder(Main.getPlugin(), "clan_leader", new PlaceholderReplacer() {
                  public String onPlaceholderReplace(PlaceholderReplaceEvent e) {
                     String clan = MaximvdwPlaceholder.clanConfiguration.getClan(e.getPlayer());
                     return clan != null ? MaximvdwPlaceholder.clanConfiguration.getClanOwner(clan) : "";
                  }
               });
               PlaceholderAPI.registerPlaceholder(Main.getPlugin(), "clan_kills", new PlaceholderReplacer() {
                  public String onPlaceholderReplace(PlaceholderReplaceEvent e) {
                     String clan = MaximvdwPlaceholder.clanConfiguration.getClan(e.getPlayer());
                     return clan != null ? String.valueOf(MaximvdwPlaceholder.clanConfiguration.getClanKills(clan)) : "";
                  }
               });
               PlaceholderAPI.registerPlaceholder(Main.getPlugin(), "colored_clan_tag", new PlaceholderReplacer() {
                  public String onPlaceholderReplace(PlaceholderReplaceEvent e) {
                     String clan = MaximvdwPlaceholder.clanConfiguration.getClan(e.getPlayer());
                     return clan != null ? MaximvdwPlaceholder.clanConfiguration.getPrefix(clan) : "";
                  }
               });
               PlaceholderAPI.registerPlaceholder(Main.getPlugin(), "clan_tag", new PlaceholderReplacer() {
                  public String onPlaceholderReplace(PlaceholderReplaceEvent e) {
                     String clan = MaximvdwPlaceholder.clanConfiguration.getClan(e.getPlayer());
                     return clan != null ? clan : "";
                  }
               });
               this.cancel();
            }

         }
      }).runTaskTimer(Main.getPlugin(), 5L, 5L);
   }

   public static void setClanConfiguration(ClanConfiguration clanConfiguration) {
      MaximvdwPlaceholder.clanConfiguration = clanConfiguration;
   }
}
