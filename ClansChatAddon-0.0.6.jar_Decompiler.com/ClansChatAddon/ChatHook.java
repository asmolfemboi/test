package ClansChatAddon;

import Clans.AddonHandler.CustomAddonHook;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ChatHook extends CustomAddonHook {
   public ChatHook(String command, String message) {
      super(command, message);
   }

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      Player player = (Player)sender;
      if (args.length == 0 && this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanChat"))) {
         sender.sendMessage(this.getMessage().replace("%command%", this.getCommand()));
      }

      if (args.length >= 2 && args[0].equalsIgnoreCase(this.getCommand())) {
         if (!this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanChat"))) {
            player.sendMessage(this.getClanConfiguration().getMessages().getMessage("Commands.NoPermission"));
            return false;
         }

         StringBuilder builder = new StringBuilder();

         for(int i = 1; i < args.length; ++i) {
            builder.append(args[i] + (args.length > i + 1 ? " " : ""));
         }

         String clan = this.getClanConfiguration().getClan(player);
         if (clan == null) {
            player.sendMessage(this.getClanConfiguration().getMessages().getMessage("Commands.MessageNoClan"));
            return false;
         }

         String message = Main.getPlugin().getMessages().getMessage("Chat.MessageFormat").replace("%clan%", clan).replace("%message%", builder.toString()).replace("%player%", player.getName());

         for(String clanMember : ChatColor.stripColor(this.getClanConfiguration().getClanMembers(clan)).replace(" ", "").split(",")) {
            if (clanMember != null) {
               Player onlinePlayer = Bukkit.getPlayerExact(clanMember);
               if (onlinePlayer != null) {
                  onlinePlayer.sendMessage(message);
               }
            }
         }
      }

      return false;
   }
}
