package de.maxzwo.tpodcore;

public final class AuctionSound168 {
   private AuctionSound168() {
   }

   public static void success(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getLocation");
         Class var2 = Class.forName("org.bukkit.Sound");
         Enum var3 = Enum.valueOf(var2.asSubclass(Enum.class), "ENTITY_PLAYER_LEVELUP");
         Reflect168.call(var0, "playSound", var1, var3, 0.75F, 1.0F);
      } catch (Throwable var5) {
         try {
            Reflect168.call(var0, "playSound", Reflect168.call(var0, "getLocation"), "minecraft:entity.player.levelup", 0.75F, 1.0F);
         } catch (Throwable var4) {
         }
      }
   }
}
