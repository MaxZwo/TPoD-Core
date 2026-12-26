package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.Set;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class AuctionFurniture621 {
   static boolean furniture(Object var0) {
      return var0 instanceof ItemStack var1 && Furniture611.catalog.containsKey(Furniture611.kind(var1));
   }

   public static String category(Object var0) {
      if (furniture(var0)) {
         return "furniture";
      }

      if (var0 instanceof ItemStack var1) {
         String var2 = var1.getType().name();
         if (var2.endsWith("SHULKER_BOX")) {
            return "blocks";
         }

         if (!var2.equals("END_PORTAL_FRAME")
            && !var2.equals("DRAGON_EGG")
            && (!var1.hasItemMeta() || !Features607.colored(var1.getItemMeta().displayName()) && !Features607.colored(var1.getItemMeta().itemName()))) {
            if (var1.getType().isBlock()) {
               return "blocks";
            } else if (var1.getType().isEdible()) {
               return "food";
            } else if (var2.equals("ENCHANTED_BOOK")) {
               return "books";
            } else {
               return !var2.matches(".*_(SWORD|PICKAXE|AXE|SHOVEL|HOE|HELMET|CHESTPLATE|LEGGINGS|BOOTS)$")
                     && !Set.of("ELYTRA", "SHIELD", "BOW", "CROSSBOW", "TRIDENT", "MACE", "FISHING_ROD", "SHEARS", "FLINT_AND_STEEL").contains(var2)
                  ? "unsorted"
                  : "equipment";
            }
         } else {
            return "special";
         }
      } else {
         return "unsorted";
      }
   }

   public static void normalize(Object var0) {
      if (var0 != null) {
         try {
            Field var1 = var0.getClass().getDeclaredField("item");
            var1.setAccessible(true);
            Field var2 = var0.getClass().getDeclaredField("category");
            var2.setAccessible(true);
            Object var3 = var1.get(var0);
            if (furniture(var3)) {
               var2.set(var0, "furniture");
            } else if ("furniture".equals(var2.get(var0))) {
               var2.set(var0, category(var3));
            }
         } catch (Exception var4) {
            throw new IllegalStateException("Möbelauktion zuordnen", var4);
         }
      }
   }

   public static Object decorate(Object var0, int var1) {
      ItemStack var2 = (ItemStack)var0;
      if (var1 >= 1 && var1 <= 8 && var2 != null && var2.hasItemMeta()) {
         String var3 = ChatColor.stripColor(var2.getItemMeta().getDisplayName());
         if (var3 != null && var3.contains("Möbel")) {
            var2 = var2.clone();
            var2.setType(Material.PAPER);
            ItemMeta var4 = var2.getItemMeta();
            var4.setItemModel(NamespacedKey.minecraft("tpod/gui/furniture_normal"));
            boolean var5 = var3.matches(".*\\b0\\s+Auktionen.*");
            var4.displayName(
               SpecialRewards576.text((var5 ? "&c" : "&#5645BC") + var3)
                  .decoration(TextDecoration.STRIKETHROUGH, var5)
                  .decoration(TextDecoration.ITALIC, false)
            );
            var2.setItemMeta(var4);
         }
      }

      return var2;
   }
}
