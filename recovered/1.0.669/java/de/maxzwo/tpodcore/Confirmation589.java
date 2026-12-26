package de.maxzwo.tpodcore;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;

public final class Confirmation589 implements Listener {
   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void opened(InventoryOpenEvent var1) {
      if (var1.getPlayer() instanceof Player var2 && var1.getInventory().getSize() == 5) {
         Inventory var4 = var1.getInventory();
         Bukkit.getScheduler().runTask(SpecialRewards576.plugin, () -> {
            if (var2.isOnline() && var2.getOpenInventory().getTopInventory() == var4) {
               try {
                  Confirm552.style(var2, var4);
               } catch (Exception var3) {
                  SpecialRewards576.plugin.getLogger().warning("Bestätigungsmenü: " + var3.getMessage());
               }
            }
         });
      }
   }
}
