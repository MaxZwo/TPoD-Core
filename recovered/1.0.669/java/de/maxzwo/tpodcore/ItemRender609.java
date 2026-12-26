package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class ItemRender609 implements Listener {
   static JavaPlugin plugin;
   static ItemRender609 listener;
   static BukkitTask timer;
   static final Set<UUID> queued = new HashSet<>();

   public static Object object(Object var0) {
      return var0 instanceof ItemStack var1 ? ItemText584.normalize(var1) : var0;
   }

   public static List<ItemStack> winnings(List<ItemStack> var0) {
      ArrayList var1 = new ArrayList();

      for (ItemStack var3 : var0) {
         var1.add(VanillaReward611.clean(ItemText584.normalize(var3)));
      }

      return var1;
   }

   static void inventory(Inventory var0) {
      ItemText584.inventory(var0);
   }

   static void refresh(Player var0, boolean var1) {
      if (var0.isOnline()) {
         if (var1) {
            inventory(var0.getInventory());
         } else {
            int var2 = var0.getInventory().getHeldItemSlot();
            ItemStack var3 = var0.getInventory().getItem(var2);
            ItemStack var4 = ItemText584.normalize(var3);
            if (var3 != var4) {
               var0.getInventory().setItem(var2, var4);
            }

            ItemStack var5 = var0.getInventory().getItemInOffHand();
            ItemStack var6 = ItemText584.normalize(var5);
            if (var5 != var6) {
               var0.getInventory().setItemInOffHand(var6);
            }
         }
      }
   }

   static void later(Player var0) {
      if (queued.add(var0.getUniqueId())) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            queued.remove(var0.getUniqueId());
            refresh(var0, true);
         });
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void held(PlayerItemHeldEvent var1) {
      later(var1.getPlayer());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void swap(PlayerSwapHandItemsEvent var1) {
      later(var1.getPlayer());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void clicked(InventoryClickEvent var1) {
      if (var1.getWhoClicked() instanceof Player var2) {
         later(var2);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void opened(InventoryOpenEvent var1) {
      inventory(var1.getInventory());
      if (var1.getPlayer() instanceof Player var2) {
         refresh(var2, true);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void joined(PlayerJoinEvent var1) {
      refresh(var1.getPlayer(), true);
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void command(PlayerCommandPreprocessEvent var1) {
      refresh(var1.getPlayer(), true);
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void pickup(EntityPickupItemEvent var1) {
      if (var1.getEntity() instanceof Player var2) {
         later(var2);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void spawned(ItemSpawnEvent var1) {
      ItemStack var2 = var1.getEntity().getItemStack();
      ItemStack var3 = ItemText584.normalize(var2);
      if (var2 != var3) {
         var1.getEntity().setItemStack(var3);
      }
   }

   static void templates() {
      for (CrateEngine556.Type var1 : CrateEngine556.types.values()) {
         for (CrateEngine556.Reward var3 : var1.rewards) {
            ItemStack var4 = ItemText584.normalize(var3.display);
            if (var4 != var3.display) {
               var3.display.setType(var4.getType());
               var3.display.setItemMeta(var4.getItemMeta());
            }

            for (int var5 = 0; var5 < var3.items.size(); var5++) {
               var3.items.set(var5, ItemText584.normalize(var3.items.get(var5)));
            }
         }
      }
   }

   public static void install(JavaPlugin var0) {
      if (listener == null) {
         plugin = var0;
         templates();

         for (Player var2 : Bukkit.getOnlinePlayers()) {
            refresh(var2, true);
         }

         listener = new ItemRender609();
         Bukkit.getPluginManager().registerEvents(listener, var0);
         timer = Bukkit.getScheduler().runTaskTimer(var0, () -> {
            for (Player var1 : Bukkit.getOnlinePlayers()) {
               refresh(var1, false);
            }
         }, 20L, 20L);
      }
   }

   public static void close() {
      if (timer != null) {
         timer.cancel();
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      queued.clear();
      plugin = null;
   }
}
