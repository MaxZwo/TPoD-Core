package de.maxzwo.tpodcore;

import org.bukkit.event.player.PlayerDropItemEvent;

public final class Presentation606 {
   public static boolean directDrop(PlayerDropItemEvent var0) {
      return false;
   }

   public static String worldName(String var0) {
      return var0 != null && var0.equalsIgnoreCase("PVP") ? "PvP" : var0;
   }
}
