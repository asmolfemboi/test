package ClansCreateAddon;

import Clans.Events.ClanCreateEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class ClanCreateHandler implements Listener {
   @EventHandler
   public void privateChat(ClanCreateEvent e) {
      Player owner = e.getOwner();
      String clan = e.getClanName();
      String message = Main.getPlugin().getMessages().getMessage("ClanCreate").replace("%player%", owner.getName()).replace("%name%", clan);

      for(Player players : Bukkit.getOnlinePlayers()) {
         players.sendMessage(message);
      }

   }
}
