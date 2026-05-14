package ClansChestAddon;

import Clans.AddonHandler.CustomAddonHook;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class ChestHook extends CustomAddonHook {
   public ChestHook(String command, String message) {
      super(command, message);
   }

   public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
      Player player = (Player)sender;
      if (args.length == 0 && this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanChest"))) {
         sender.sendMessage(this.getMessage().replace("%command%", this.getCommand()));
      }

      if (args.length == 1 && args[0].equalsIgnoreCase(this.getCommand())) {
         if (!this.getClanConfiguration().hasPermission(player, Main.getPlugin().getSettings().getValue("PermissionClanChest"))) {
            player.sendMessage(this.getClanConfiguration().getMessages().getMessage("Commands.NoPermission"));
            return false;
         }

         String clan = this.getClanConfiguration().getClan(player);
         if (clan == null) {
            player.sendMessage(this.getClanConfiguration().getMessages().getMessage("Commands.MessageNoClan"));
            return false;
         }

         Inventory inventory = Main.getPlugin().getPrivateClanChestHandler().open(clan);
         if (inventory != null) {
            player.openInventory(inventory);
         }
      }

      return false;
   }
}
