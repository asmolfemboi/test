package PlaceholderAPIHook;

import Clans.ClanConfiguration;
import Clans.Main;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;

public class ClipPlaceholder extends PlaceholderExpansion {
   private static ClanConfiguration clanConfiguration;

   public void load() {
      setClanConfiguration(new ClanConfiguration());
      this.register();
   }

   public static void setClanConfiguration(ClanConfiguration clanConfiguration) {
      ClipPlaceholder.clanConfiguration = clanConfiguration;
   }

   public boolean persist() {
      return true;
   }

   public boolean canRegister() {
      return true;
   }

   public String getIdentifier() {
      return "clans";
   }

   public String getAuthor() {
      return Main.getPlugin().getDescription().getAuthors().toString();
   }

   public String getVersion() {
      return Main.getPlugin().getDescription().getVersion();
   }

   public String onPlaceholderRequest(Player player, String identifier) {
      if (player == null) {
         return "";
      } else if (identifier.equals("clan_leader")) {
         String clan = clanConfiguration.getClan(player);
         return clan != null ? String.valueOf(clanConfiguration.getClanOwner(clan)) : "";
      } else if (identifier.equals("clan_kills")) {
         String clan = clanConfiguration.getClan(player);
         return clan != null ? String.valueOf(clanConfiguration.getClanKills(clan)) : "";
      } else if (identifier.equals("colored_clan_tag")) {
         String clan = clanConfiguration.getClan(player);
         return clan != null ? clanConfiguration.getPrefix(clan) : "";
      } else if (identifier.equals("clan_tag")) {
         String clan = clanConfiguration.getClan(player);
         return clan != null ? clan : "";
      } else {
         return null;
      }
   }
}
