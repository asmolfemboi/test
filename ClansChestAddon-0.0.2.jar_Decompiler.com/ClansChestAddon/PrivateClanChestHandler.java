package ClansChestAddon;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class PrivateClanChestHandler implements Listener {
   private Map<String, Inventory> inventories = new HashMap();

   public Inventory open(String clan) {
      File clanFile = Main.getPlugin().getClanConfiguration().getClanFile(clan);
      if (clanFile != null) {
         Inventory inventory;
         if (this.inventories.containsKey(clanFile.getName())) {
            inventory = (Inventory)this.inventories.get(clanFile.getName());
         } else {
            String clanNameWithPrefix = Main.getPlugin().getClanConfiguration().getPrefix(clan);
            inventory = Bukkit.createInventory((InventoryHolder)null, 54, clanNameWithPrefix.substring(0, Math.min(clanNameWithPrefix.length(), 30)));
            this.inventories.put(clanFile.getName(), inventory);
         }

         FileConfiguration fileConfiguration = Main.getPlugin().getClanConfiguration().getClanFileConfiguration(clan);

         for(int slotId = 0; slotId < 54; ++slotId) {
            String path = fileConfiguration.getString("InventoryItems.Slot-" + slotId);
            if (path != null) {
               ItemStack itemStack = fileConfiguration.getItemStack("InventoryItems.Slot-" + slotId);
               inventory.setItem(slotId, itemStack);
            }
         }

         return inventory;
      } else {
         return null;
      }
   }

   private void updateItems(Player player) {
      String clanName = Main.getPlugin().getClanConfiguration().getClan(player);
      if (clanName != null) {
         FileConfiguration fileConfiguration = Main.getPlugin().getClanConfiguration().getClanFileConfiguration(clanName);
         File file = Main.getPlugin().getClanConfiguration().getClanFile(clanName);
         if (this.inventories.containsKey(file.getName())) {
            Inventory inventory = (Inventory)this.inventories.get(file.getName());
            fileConfiguration.set("InventoryItems", (Object)null);
            FileUtils.save(file, fileConfiguration);

            for(int slotId = 0; slotId < inventory.getSize(); ++slotId) {
               ItemStack itemStack = inventory.getItem(slotId);
               if (itemStack != null && itemStack.getType() != Material.AIR) {
                  fileConfiguration.set("InventoryItems.Slot-" + slotId, itemStack);
               }
            }

            FileUtils.save(file, fileConfiguration);
         }
      }

   }

   @EventHandler
   public void clickClanInventory(InventoryClickEvent e) {
      final HumanEntity humanEntity = e.getWhoClicked();

      for(Inventory inventory : this.inventories.values()) {
         if (inventory.getViewers().contains(humanEntity) && humanEntity instanceof Player) {
            (new BukkitRunnable() {
               public void run() {
                  PrivateClanChestHandler.this.updateItems((Player)humanEntity);
               }
            }).runTaskLaterAsynchronously(Main.getPlugin(), 5L);
         }
      }

   }

   @EventHandler
   public void creativeClanInventory(InventoryCreativeEvent e) {
      HumanEntity humanEntity = e.getWhoClicked();

      for(Inventory inventory : this.inventories.values()) {
         if (inventory.getViewers().contains(humanEntity) && humanEntity instanceof Player) {
            this.updateItems((Player)humanEntity);
         }
      }

   }

   @EventHandler
   public void dragClanInventory(InventoryDragEvent e) {
      HumanEntity humanEntity = e.getWhoClicked();

      for(Inventory inventory : this.inventories.values()) {
         if (inventory.getViewers().contains(humanEntity) && humanEntity instanceof Player) {
            this.updateItems((Player)humanEntity);
         }
      }

   }

   @EventHandler
   public void interactClanInventory(InventoryInteractEvent e) {
      HumanEntity humanEntity = e.getWhoClicked();

      for(Inventory inventory : this.inventories.values()) {
         if (inventory.getViewers().contains(humanEntity) && humanEntity instanceof Player) {
            this.updateItems((Player)humanEntity);
         }
      }

   }

   @EventHandler
   public void moveClanInventory(InventoryMoveItemEvent e) {
      Inventory destination = e.getDestination();

      for(Inventory inventory : this.inventories.values()) {
         if (inventory.equals(destination)) {
            for(HumanEntity humanEntity : inventory.getViewers()) {
               if (humanEntity instanceof Player) {
                  this.updateItems((Player)humanEntity);
               }
            }
         }
      }

   }

   @EventHandler
   public void pickupClanInventory(InventoryPickupItemEvent e) {
      Inventory destination = e.getInventory();

      for(Inventory inventory : this.inventories.values()) {
         if (inventory.equals(destination)) {
            for(HumanEntity humanEntity : inventory.getViewers()) {
               if (humanEntity instanceof Player) {
                  this.updateItems((Player)humanEntity);
               }
            }
         }
      }

   }
}
