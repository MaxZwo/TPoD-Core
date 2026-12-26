package de.maxzwo.tpodcore;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class QuantityMenu586 {
   static final Set<InventoryClickEvent> sounded = Collections.newSetFromMap(new WeakHashMap<>());
   static final int[] SLOTS = new int[]{1, 3, 4, 5, 7};

   static boolean managed(Inventory var0) {
      if (var0 != null && var0.getHolder() != null) {
         String var1 = var0.getHolder().getClass().getName();
         return var1.endsWith("UtilityChargeMenuHolder") || var1.equals("de.maxzwo.tpodcore.DrillCharge585$Menu");
      } else {
         return false;
      }
   }

   static Component title(Player var0) {
      Component var1 = SpecialRewards576.text("&eLadungen aufladen");
      return MenuSkin557.active(var0)
         ? MenuSkin557.background(61520).append(MenuSkin557.space(37)).append(var1)
         : SpecialRewards576.text("      &eLadungen aufladen");
   }

   static Inventory create(Player var0, InventoryHolder var1) {
      return Bukkit.createInventory(var1, 9, title(var0));
   }

   public static Inventory create(InventoryHolder var0, InventoryType var1, Component var2, Player var3) {
      return managedHolder(var0) ? create(var3, var0) : Bukkit.createInventory(var0, var1, var2);
   }

   static boolean managedHolder(InventoryHolder var0) {
      return var0 != null && var0.getClass().getName().endsWith("UtilityChargeMenuHolder");
   }

   public static void click(Player var0, Location var1, Sound var2, float var3, float var4) {
      if (var2 == Sound.UI_BUTTON_CLICK) {
         var0.playSound(var1, "ui.button.click", 0.7F, 1.0F);
      } else {
         var0.playSound(var1, var2, var3, var4);
      }
   }

   public static void legacyClick(Player var0, Location var1, Sound var2, float var3, float var4) {
      if (var2 == Sound.ENTITY_EXPERIENCE_ORB_PICKUP) {
         var0.playSound(var1, "block.beacon.power_select", 1.0F, 1.0F);
      } else if (var0.getOpenInventory().getTopInventory().getHolder() == null
         || !var0.getOpenInventory().getTopInventory().getHolder().getClass().getName().endsWith("UtilityChargeMenuHolder")
         || var2 != Sound.UI_BUTTON_CLICK) {
         click(var0, var1, var2, var3, var4);
      }
   }

   public static int raw(InventoryClickEvent var0) {
      int var1 = var0.getRawSlot();
      if (managed(var0.getView().getTopInventory()) && var0.getView().getTopInventory().getSize() == 9) {
         if (var1 < 9 && var1 >= 0) {
            for (int var2 = 0; var2 < SLOTS.length; var2++) {
               if (SLOTS[var2] == var1) {
                  if ((var2 == 1 || var2 == 3) && sounded.add(var0)) {
                     ((Player)var0.getWhoClicked()).playSound(var0.getWhoClicked().getLocation(), "ui.button.click", 0.7F, 1.0F);
                  }

                  return var2;
               }
            }

            return -1;
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   static ItemStack icon(ItemStack var0, String var1) {
      ItemStack var2 = var0.clone();
      var2.setType(Material.PAPER);
      ItemMeta var3 = var2.getItemMeta();
      var3.setItemModel(NamespacedKey.minecraft("tpod/gui/" + var1));
      var3.setEnchantmentGlintOverride(false);
      var2.setItemMeta(var3);
      return var2;
   }

   public static void set(Inventory var0, int var1, ItemStack var2) {
      if (managed(var0) && var0.getSize() == 9) {
         if (var2 != null) {
            var2 = switch (var1) {
               case 0 -> icon(var2, "decline_flat");
               case 1 -> icon(var2, "decrease_button");
               default -> var2;
               case 3 -> icon(var2, "plus_button");
               case 4 -> icon(var2, "confirm_flat");
            };
         }

         var0.setItem(SLOTS[var1], var2);
      } else {
         var0.setItem(var1, var2);
      }
   }
}
