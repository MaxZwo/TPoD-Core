package de.maxzwo.fahrstuhlsystem.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public final class LocationUtil {
   private LocationUtil() {
   }

   public static String toKey(Location location) {
      return location.getWorld().getName() + ";" + location.getBlockX() + ";" + location.getBlockY() + ";" + location.getBlockZ();
   }

   public static Location fromKey(String key) {
      String[] split = key.split(";");
      if (split.length != 4) {
         return null;
      }

      World world = Bukkit.getWorld(split[0]);
      if (world == null) {
         return null;
      }

      int x = Integer.parseInt(split[1]);
      int y = Integer.parseInt(split[2]);
      int z = Integer.parseInt(split[3]);
      return new Location(world, x, y, z);
   }

   public static Location center(Location location) {
      return new Location(location.getWorld(), location.getBlockX() + 0.5, location.getBlockY(), location.getBlockZ() + 0.5);
   }
}
