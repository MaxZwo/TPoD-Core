package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

final class MiniFrames633 {
   static boolean enabled() {
      try (InputStream var0 = PetVisual608.plugin.getResource("menus557-pack.sha1")) {
         return var0 != null
            && PetVisual608.plugin
               .getConfig()
               .getString("resource-pack.sha1", "")
               .equalsIgnoreCase(new String(var0.readAllBytes(), StandardCharsets.UTF_8).trim());
      } catch (Exception var5) {
         return false;
      }
   }

   static String pose(PetVisual608.Body var0) {
      if (var0.headPitch < -0.28) {
         var0.headFrame = 2;
      } else if (var0.headPitch > 0.28) {
         var0.headFrame = 0;
      } else if (Math.abs(var0.headPitch) < 0.12) {
         var0.headFrame = 1;
      }

      int var1 = var0.headFrame;
      if (var0.seatBlend > 0.01) {
         return "sit_" + Math.min(8, (int)Math.round(var0.seatBlend * 8.0)) + "_h" + var1;
      }

      double var2 = Math.rint(var0.walkPhase / Math.PI) * Math.PI;
      double var4 = var2 + (var0.walkPhase - var2) * Math.min(1.0, var0.walkWeight);
      int var6 = var0.walkWeight > 0.03 ? Math.floorMod((int)Math.round(var4 / (Math.PI * 2) * 16.0), 16) : 0;
      return "walk_" + var6 + "_h" + var1;
   }

   static void position(PetVisual608.Body var0) {
      String var1 = pose(var0);
      String var2 = "tpod/pet_bones/mini_me/" + (var0.skin.isEmpty() ? "steve" : var0.skin) + "/poses/" + var1;
      ItemStack var3 = var0.item.getItemStack();
      if (!var3.hasItemMeta() || !NamespacedKey.minecraft(var2).equals(var3.getItemMeta().getItemModel())) {
         ItemStack var4 = new ItemStack(Material.PAPER);
         ItemMeta var5 = var4.getItemMeta();
         var5.setItemModel(NamespacedKey.minecraft(var2));
         var5.setHideTooltip(true);
         var4.setItemMeta(var5);
         var0.item.setItemStack(var4);
      }
   }
}
