package de.maxzwo.tpodcore;

import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

final class DrillCharge585 implements Listener {
   static DrillCharge585 listener;

   static void install(JavaPlugin var0) {
      listener = new DrillCharge585();
      Bukkit.getPluginManager().registerEvents(listener, var0);
   }

   static int count(Player var0, DrillCharge585.Menu var1) {
      int var2 = 0;
      ItemStack var3 = new ItemStack(var1.material);

      for (int var4 = 0; var4 < 36; var4++) {
         ItemStack var5 = var0.getInventory().getItem(var4);
         if (var4 != var1.tool.slot && var5 != null && var5.isSimilar(var3)) {
            var2 += var5.getAmount();
         }
      }

      return var2;
   }

   static int maximum(Player var0, DrillCharge585.Menu var1) {
      return Math.min(count(var0, var1), (1000000 - LuxurySystems582.charges(var1.tool.token)) / var1.gain);
   }

   static String price(int var0, String var1) {
      int var2 = var0 / 64;
      int var3 = var0 % 64;
      String var4 = var1.equals("Böenruten") ? "Böenrute" : (var1.equals("Redstone-Blöcke") ? "Redstone-Block" : var1);
      String var5 = var1.equals("Schwerer Kern") ? "Schwere Kerne" : var1;
      return var2 == 0 ? var0 + " " + (var0 == 1 ? var4 : var5) : var2 + (var2 == 1 ? " Stack" : " Stacks") + (var3 == 0 ? "" : " und " + var3) + " " + var5;
   }

   static void open(Player var0, LuxurySystems582.DrillMenu var1, int var2) throws Exception {
      DrillCharge585.Menu var3 = new DrillCharge585.Menu();
      var3.tool = var1;
      var3.material = var2 == 5 ? Material.HEAVY_CORE : (var2 == 6 ? Material.BREEZE_ROD : Material.REDSTONE_BLOCK);
      var3.gain = var2 == 5 ? 750 : (var2 == 6 ? 10 : 4);
      var3.label = var2 == 5 ? "Schwerer Kern" : (var2 == 6 ? "Böenruten" : "Redstone-Blöcke");
      if (maximum(var0, var3) < 1) {
         SpecialRewards576.no(var0);
      } else {
         var3.inv = QuantityMenu586.create(var0, var3);
         render(var3);
         var0.openInventory(var3.inv);
      }
   }

   static void render(DrillCharge585.Menu var0) throws Exception {
      QuantityMenu586.set(var0.inv, 0, (ItemStack)VoteMenus552.icon(false, "&cAbbrechen", List.of()));
      QuantityMenu586.set(
         var0.inv,
         1,
         BeginnerItems577.named("RED_DYE", "&cAnzahl reduzieren", "&8• &7Linksklick: &f&oAnzahl um 1", "&8• &7Shift + Linksklick: &f&oMinimale Anzahl")
      );
      ItemStack var1 = var0.tool.token.clone();
      var1.setType(Material.PAPER);
      ItemMeta var2 = var1.getItemMeta();
      var2.setMaxStackSize(64);
      var2.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE});
      var2.displayName(SpecialRewards576.text("&e" + var0.amount * var0.gain + " Ladungen"));
      var2.lore(List.of(SpecialRewards576.text("&8► &fPreis: &e" + price(var0.amount, var0.label))));
      var1.setItemMeta(var2);
      var1.setAmount(Math.min(64, var0.amount));
      ItemMeta var3 = var1.getItemMeta();
      var3.setEnchantmentGlintOverride(true);
      var1.setItemMeta(var3);
      QuantityMenu586.set(var0.inv, 2, var1);
      QuantityMenu586.set(
         var0.inv,
         3,
         BeginnerItems577.named("LIME_DYE", "&aAnzahl erhöhen", "&8• &7Linksklick: &f&oAnzahl um 1", "&8• &7Shift + Linksklick: &f&oMaximale Anzahl")
      );
      QuantityMenu586.set(
         var0.inv,
         4,
         (ItemStack)VoteMenus552.icon(true, "&e" + var0.amount * var0.gain + " Ladungen aufladen", List.of("&8► &fPreis: &e" + price(var0.amount, var0.label)))
      );
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof DrillCharge585.Menu var2 && var1.getWhoClicked() instanceof Player var3) {
         var1.setCancelled(true);
         if (!Objects.equals(var2.tool.token, var3.getInventory().getItem(var2.tool.slot))) {
            var3.closeInventory();
         } else {
            try {
               int var11 = QuantityMenu586.raw(var1);
               if (var11 == 0) {
                  SpecialRewards576.later(() -> LuxurySystems582.drillMenu(var3));
                  return;
               }

               if (var11 == 1) {
                  var2.amount = var1.isShiftClick() ? 1 : Math.max(1, var2.amount - 1);
               } else {
                  if (var11 != 3) {
                     if (var11 != 4) {
                        return;
                     }

                     if (maximum(var3, var2) < var2.amount) {
                        SpecialRewards576.no(var3);
                        var2.amount = Math.max(1, maximum(var3, var2));
                        render(var2);
                        return;
                     }

                     int var5 = var2.amount;

                     for (int var6 = 0; var6 < 36 && var5 > 0; var6++) {
                        ItemStack var7 = var3.getInventory().getItem(var6);
                        if (var6 != var2.tool.slot && var7 != null && var7.isSimilar(new ItemStack(var2.material))) {
                           int var8 = Math.min(var5, var7.getAmount());
                           if (var8 == var7.getAmount()) {
                              var3.getInventory().setItem(var6, null);
                           } else {
                              var7.setAmount(var7.getAmount() - var8);
                           }

                           var5 -= var8;
                        }
                     }

                     ItemStack var12 = LuxuryItems582.drill(LuxurySystems582.charges(var2.tool.token) + var2.amount * var2.gain);
                     var3.getInventory().setItem(var2.tool.slot, var12);
                     var3.saveData();
                     var3.closeInventory();
                     SpecialRewards576.title(var3, "&a✔", "&e" + var2.amount * var2.gain + " Ladungen aufgeladen!");
                     var3.playSound(var3.getLocation(), "block.beacon.power_select", 1.0F, 1.0F);
                     return;
                  }

                  var2.amount = var1.isShiftClick() ? Math.max(1, maximum(var3, var2)) : Math.min(Math.max(1, maximum(var3, var2)), var2.amount + 1);
               }

               render(var2);
            } catch (Exception var9) {
               LuxurySystems582.plugin.getLogger().log(Level.WARNING, "Bohrer-Aufladung", var9);
               SpecialRewards576.no(var3);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof DrillCharge585.Menu) {
         var1.setCancelled(true);
      }
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      LuxurySystems582.DrillMenu tool;
      Material material;
      int gain;
      int amount = 1;
      String label;

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
