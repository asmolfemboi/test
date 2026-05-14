package ClansKillAddon;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathHandler implements Listener {
   @EventHandler
   public void killClanPlayer(PlayerDeathEvent e) {
      Player player = e.getEntity();
      Player damager = player.getKiller();
      if (damager != null) {
         String deathClan = Clans.Main.getPlugin().getClanConfiguration().getClan(player);
         String killerClan = Clans.Main.getPlugin().getClanConfiguration().getClan(damager);
         if (deathClan != null && killerClan != null) {
            e.setDeathMessage(Main.getPlugin().getMessages().getMessage("KillClanPlayer").replace("%killer%", damager.getName()).replace("%deathPlayer%", player.getName()).replace("%killerClan%", killerClan).replace("%deathClan%", deathClan));
         }
      }

   }
}
