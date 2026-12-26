package de.maxzwo.tpodcore;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;

public final class JumpPads571 {
   public static boolean isPad(Location var0) {
      if (var0 != null && var0.getWorld() != null) {
         String var1 = var0.getWorld().getName();
         return (var1.equalsIgnoreCase("Lobby") || var1.equalsIgnoreCase("Ikea"))
            && var0.getBlock().getType() == Material.LIGHT_WEIGHTED_PRESSURE_PLATE
            && var0.getBlock().getRelative(BlockFace.DOWN).getType() == Material.GOLD_BLOCK;
      } else {
         return false;
      }
   }
}
