package ClansChatAddon;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PrivateClanChatHandler implements Listener {
   private List<Player> privatePlayers = new ArrayList();

   @EventHandler
   public void privateChat(AsyncPlayerChatEvent e) {
      Player player = e.getPlayer();
      if (this.privatePlayers.contains(player)) {
         String clan = Main.getPlugin().getClanConfiguration().getClan(player);
         if (clan != null) {
            e.setCancelled(true);
            String message = Main.getPlugin().getMessages().getMessage("Chat.MessageFormat").replace("%clan%", clan).replace("%message%", e.getMessage()).replace("%player%", player.getName());

            for(String clanMember : ChatColor.stripColor(Main.getPlugin().getClanConfiguration().getClanMembers(clan)).replace(" ", "").split(",")) {
               if (clanMember != null) {
                  Player onlinePlayer = Bukkit.getPlayerExact(clanMember);
                  if (onlinePlayer != null) {
                     onlinePlayer.sendMessage(message);
                  }
               }
            }
         }
      }

   }

   @EventHandler
   public void disconnectReset(PlayerQuitEvent e) {
      this.removePlayer(e.getPlayer());
   }

   @EventHandler
   public void kickReset(PlayerKickEvent e) {
      this.removePlayer(e.getPlayer());
   }

   public boolean addPlayer(Player player) {
      if (!this.privatePlayers.contains(player)) {
         this.privatePlayers.add(player);
         return true;
      } else {
         return false;
      }
   }

   public boolean removePlayer(Player player) {
      if (this.privatePlayers.contains(player)) {
         this.privatePlayers.remove(player);
         return true;
      } else {
         return false;
      }
   }

   public boolean hasPlayer(Player player) {
      return this.privatePlayers.contains(player);
   }
}
