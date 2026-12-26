package de.maxzwo.tpodcore;

import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextDecoration.State;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class UiPolish628 implements Listener {
   static JavaPlugin plugin;
   static UiPolish628 listener;
   static BukkitTask tick;

   public static ItemStack clean(ItemStack var0) {
      if (var0 != null && var0.hasItemMeta()) {
         ItemMeta var1 = var0.getItemMeta();
         if (var0.getType().name().endsWith("STAINED_GLASS_PANE")
            && (var1.displayName() == null || PlainTextComponentSerializer.plainText().serialize(var1.displayName()).isBlank())
            && !var1.isHideTooltip()) {
            var1.setHideTooltip(true);
            var0.setItemMeta(var1);
         }

         return var0;
      } else {
         return var0;
      }
   }

   static boolean crossed(Component var0) {
      return var0 != null && (var0.decoration(TextDecoration.STRIKETHROUGH) == State.TRUE || var0.children().stream().anyMatch(UiPolish628::crossed));
   }

   static void normalize(Inventory var0) {
      if (Set.of(InventoryType.CHEST, InventoryType.HOPPER).contains(var0.getType()) && !(var0.getHolder() instanceof BlockState)) {
         for (int var1 = 0; var1 < var0.getSize(); var1++) {
            ItemStack var2 = var0.getItem(var1);
            if (var2 != null) {
               ItemStack var3 = clean(var2.clone());
               ItemMeta var4 = var3.getItemMeta();
               if (var4 != null) {
                  String var5 = var4.displayName() == null ? "" : PlainTextComponentSerializer.plainText().serialize(var4.displayName()).trim();
                  String var6 = var4.hasItemModel() ? var4.getItemModel().getKey() : "";
                  boolean var7 = (
                        var3.getType() == Material.ARROW
                           || var3.getType() == Material.SPECTRAL_ARROW
                           || var3.getType() == Material.PLAYER_HEAD
                           || var3.getType() == Material.PAPER
                     )
                     && (
                        var5.startsWith("Zurück")
                           || var5.startsWith("Vorherige")
                           || var5.startsWith("Nächste")
                           || var5.startsWith("Weiter")
                           || var5.matches("Zur .*Seite")
                           || var5.matches("[«»<>]")
                     );
                  if (var6.contains("arrow") || var7) {
                     boolean var8 = var6.contains("right") || var5.startsWith("Nächste") || var5.startsWith("Weiter") || var5.equals("»") || var5.equals(">");
                     boolean var9 = var6.contains("disabled") || crossed(var4.displayName());
                     var3.setType(Material.PAPER);
                     var4 = var3.getItemMeta();
                     var4.setItemModel(
                        NamespacedKey.minecraft(
                           var5.startsWith("Zurück") ? "tpod/gui/back_arrow" : "tpod/gui/crate_arrow_" + (var8 ? "right" : "left") + (var9 ? "_disabled" : "")
                        )
                     );
                     var3.setItemMeta(var4);
                  }
               }

               if (!var3.equals(var2)) {
                  var0.setItem(var1, var3);
               }
            }
         }
      }
   }

   public static void transparent(Object var0) {
      if (var0 instanceof TextDisplay var1) {
         var1.setDefaultBackground(false);
         var1.setBackgroundColor(Color.fromARGB(0));
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void spawned(EntitySpawnEvent var1) {
      if (var1.getEntity() instanceof TextDisplay var2) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            if (var2.isValid()) {
               transparent(var2);
            }
         });
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void chunk(ChunkLoadEvent var1) {
      for (Entity var5 : var1.getChunk().getEntities()) {
         transparent(var5);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void open(InventoryOpenEvent var1) {
      if (var1.getInventory().getHolder() == null || var1.getInventory().getHolder().getClass().getName().startsWith("de.maxzwo.")) {
         normalize(var1.getInventory());
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;

      for (World var2 : Bukkit.getWorlds()) {
         for (Entity var4 : var2.getEntities()) {
            transparent(var4);
         }
      }

      listener = new UiPolish628();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      tick = Bukkit.getScheduler()
         .runTaskTimer(
            var0,
            () -> {
               for (Player var1 : Bukkit.getOnlinePlayers()) {
                  if ((
                        var1.getOpenInventory().getTopInventory().getHolder() == null
                           || var1.getOpenInventory().getTopInventory().getHolder().getClass().getName().startsWith("de.maxzwo.")
                     )
                     && var1.getOpenInventory().getTopInventory().getType() != InventoryType.CRAFTING) {
                     normalize(var1.getOpenInventory().getTopInventory());
                  }
               }
            },
            5L,
            5L
         );
   }

   static void close() {
      if (tick != null) {
         tick.cancel();
      }

      tick = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      plugin = null;
   }
}
