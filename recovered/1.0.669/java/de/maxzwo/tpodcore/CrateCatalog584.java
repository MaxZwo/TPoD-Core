package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class CrateCatalog584 implements Listener {
   static JavaPlugin plugin;
   static CrateCatalog584 listener;
   static final List<String> BEGINNER;
   static final List<String> EXPERT = MiniSkin625.extendCatalog(clean(ExpertSystems580.CATALOG));
   static final List<String> LUXUS = clean(LuxurySystems582.CATALOG);
   static final List<String> IDS;
   static final Set<String> OMIT = Set.of("random_pet", "booster_bomb", "luxury_trident", "tp-taler", "moebeltokens");

   static List<String> clean(List<String> var0) {
      return var0.stream().filter(var0x -> !Set.of("random_pet", "booster_bomb", "luxury_trident", "tp-taler", "moebeltokens").contains(var0x)).toList();
   }

   public static int pages(String var0) {
      return var0.equalsIgnoreCase("crate") ? 5 : 1;
   }

   public static int pages(Inventory var0) {
      try {
         return pages(Vote552.call(var0.getHolder(), "getCategory").toString());
      } catch (Exception var2) {
         return 2;
      }
   }

   public static void fill(Inventory var0, String var1, int var2) {
      Catalog589.fill(var0, var1, var2);
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      listener = new CrateCatalog584();
      Bukkit.getPluginManager().registerEvents(listener, var0);
   }

   public static boolean handle(InventoryClickEvent var0) {
      if (!(var0.getWhoClicked() instanceof Player var1)) {
         return false;
      } else {
         Inventory var9 = var0.getView().getTopInventory();
         if (var9.getHolder() != null && var9.getHolder().getClass().getName().equals("de.maxzwo.tpodcore.special.specialitem.SpecialMenuHolder")) {
            try {
               String var3 = Vote552.call(var9.getHolder(), "getCategory").toString();
               int var4 = ((Number)Vote552.call(var9.getHolder(), "getPage")).intValue();
               int var5 = var0.getRawSlot();
               if (var5 != 45 && var5 != 53) {
                  if ((var3.equalsIgnoreCase("crate") || var3.equalsIgnoreCase("special") && var4 == 1) && var5 >= 9 && var5 < 45) {
                     var0.setCancelled(true);
                     if (var5 >= 18 && SpecialSystems573.catalogPermission(var1, "")) {
                        ItemStack var10 = var9.getItem(var5);
                        if (var10 != null && !var10.getType().isAir()) {
                           ItemStack var7 = var10.clone();
                           SpecialRewards576.later(() -> {
                              if (Crates555.room(var1, List.of(var7))) {
                                 var1.getInventory().addItem(new ItemStack[]{var7});
                                 var1.saveData();
                              } else {
                                 SpecialRewards576.no(var1);
                              }
                           });
                           return true;
                        } else {
                           return true;
                        }
                     } else {
                        return true;
                     }
                  } else {
                     return false;
                  }
               } else {
                  var0.setCancelled(true);
                  int var6 = var4 + (var5 == 53 ? 1 : -1);
                  if (var6 < 1 || var6 > pages(var3)) {
                     SpecialRewards576.no(var1);
                     return true;
                  }

                  if (!SpecialSystems573.catalogPermission(var1, "")) {
                     return true;
                  }

                  var1.playSound(var1.getLocation(), "ui.button.click", 0.6F, 1.0F);
                  SpecialRewards576.later(() -> Vote552.call(Vote552.call(SpecialRewards576.plugin, "si573_getItemMenu"), "openMenu", var1, var3, var6));
                  return true;
               }
            } catch (Exception var8) {
               if (plugin != null) {
                  plugin.getLogger().log(Level.WARNING, "Spezialitem-Menü", var8);
               }

               var0.setCancelled(true);
               return true;
            }
         } else {
            return false;
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() != null
         && var1.getView().getTopInventory().getHolder().getClass().getName().endsWith("SpecialMenuHolder")) {
         var1.setCancelled(true);
      }
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      plugin = null;
   }

   static {
      ArrayList var0 = new ArrayList<>(BeginnerSystems577.CATALOG);
      var0.add("diamond_digger");
      var0.add("diamond_cap");
      BEGINNER = clean(var0);
      LinkedHashSet var1 = new LinkedHashSet<>(BEGINNER);
      var1.addAll(EXPERT);
      var1.addAll(LUXUS);
      IDS = List.copyOf(var1);
   }
}
