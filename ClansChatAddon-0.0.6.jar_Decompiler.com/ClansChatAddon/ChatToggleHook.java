package ClansChatAddon;

import Clans.AddonHandler.CustomAddonHook;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ChatToggleHook extends CustomAddonHook {
   public ChatToggleHook(String command, String message) {
      super(command, message);
   }

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      Player player = (Player)sender;
      if (args.length == 0 && this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanToggleChat"))) {
         sender.sendMessage(this.getMessage().replace("%command%", this.getCommand()));
      }

      if (args.length >= 1 && args[0].equalsIgnoreCase(this.getCommand())) {
         if (!this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanToggleChat"))) {
            player.sendMessage(this.getClanConfiguration().getMessages().getMessage("Commands.NoPermission"));
            return false;
         }

         String clan = this.getClanConfiguration().getClan(player);
         if (clan == null) {
            player.sendMessage(this.getClanConfiguration().getMessages().getMessage("Commands.MessageNoClan"));
            return false;
         }

         if (Main.getPlugin().getPrivateClanChatHandler().hasPlayer(player)) {
            player.sendMessage(Main.getPlugin().getMessages().getMessage("Chat.ToggleDisabled"));
            Main.getPlugin().getPrivateClanChatHandler().removePlayer(player);
         } else {
            player.sendMessage(Main.getPlugin().getMessages().getMessage("Chat.ToggleEnabled"));
            Main.getPlugin().getPrivateClanChatHandler().addPlayer(player);
         }
      }

      return false;
   }
}
