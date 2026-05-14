package ClansShowAddon;

import Clans.AddonHandler.CustomAddonHook;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShowHook extends CustomAddonHook {
   public ShowHook(String command, String message) {
      super(command, message);
   }

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      Player player = (Player)sender;
      if (args.length == 0 && this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanShow"))) {
         sender.sendMessage(this.getMessage().replace("%command%", this.getCommand()));
      }

      if (args.length == 2 && args[0].equalsIgnoreCase(this.getCommand())) {
         if (!this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanShow"))) {
            player.sendMessage(this.getClanConfiguration().getMessages().getMessage("Commands.NoPermission"));
            return false;
         }

         String name = args[1];
         Player targetPlayer = Bukkit.getPlayer(name);
         if (targetPlayer == null) {
            player.sendMessage(Main.getPlugin().getMessages().getMessage("PlayerNotOnline").replace("%player%", name));
            return false;
         }

         String clan = this.getClanConfiguration().getClan(targetPlayer);
         if (clan == null) {
            player.sendMessage(Main.getPlugin().getMessages().getMessage("EmptyPlayerClan").replace("%player%", targetPlayer.getName()));
            return false;
         }

         player.sendMessage(Main.getPlugin().getMessages().getMessage("Show.MessageFormat").replace("%clanName%", clan).replace("%player%", targetPlayer.getName()));
      }

      return false;
   }
}
