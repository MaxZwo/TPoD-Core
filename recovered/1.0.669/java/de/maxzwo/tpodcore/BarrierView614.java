package de.maxzwo.tpodcore;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

final class BarrierView614 {
   static boolean tool(ItemStack var0) {
      return var0 != null
         && var0.hasItemMeta()
         && "barrier".equals(var0.getItemMeta().getPersistentDataContainer().get(new NamespacedKey("specialitems", "utility_type"), PersistentDataType.STRING));
   }

   static void tick() {
      for (Player var1 : Bukkit.getOnlinePlayers()) {
         boolean var2 = false;

         for (ItemStack var6 : var1.getInventory().getContents()) {
            if (tool(var6)) {
               if (var6.getType() != Material.RED_STAINED_GLASS) {
                  var6.setType(Material.RED_STAINED_GLASS);
               }

               ItemMeta var7 = var6.getItemMeta();
               var7.setItemModel(NamespacedKey.minecraft("red_stained_glass"));
               var6.setItemMeta(var7);
            }
         }

         var2 = tool(var1.getInventory().getItemInMainHand()) || tool(var1.getInventory().getItemInOffHand());
         if (var2) {
            Location var12 = var1.getEyeLocation();
            int var13 = var12.getBlockX();
            int var14 = var12.getBlockY();
            int var15 = var12.getBlockZ();

            for (int var16 = -6; var16 <= 6; var16++) {
               for (int var8 = -4; var8 <= 4; var8++) {
                  for (int var9 = -6; var9 <= 6; var9++) {
                     if (var16 * var16 + var8 * var8 + var9 * var9 <= 49) {
                        int var10 = var14 + var8;
                        if (var10 >= var1.getWorld().getMinHeight()
                           && var10 < var1.getWorld().getMaxHeight()
                           && var1.getWorld().isChunkLoaded(var13 + var16 >> 4, var15 + var9 >> 4)
                           && var1.getWorld().getBlockAt(var13 + var16, var10, var15 + var9).getType() == Material.BARRIER) {
                           var1.spawnParticle(
                              Particle.BLOCK_MARKER,
                              var13 + var16 + 0.5,
                              var10 + 0.5,
                              var15 + var9 + 0.5,
                              1,
                              0.0,
                              0.0,
                              0.0,
                              0.0,
                              Material.BARRIER.createBlockData()
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
