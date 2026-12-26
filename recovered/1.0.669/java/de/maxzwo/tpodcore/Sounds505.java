package de.maxzwo.tpodcore;

import java.util.Set;

public final class Sounds505 {
   public static void notification(Object var0, String var1) throws Exception {
      if (Settings503.on(var0, var1 + "-sound")) {
         String var2 = Settings503.get(var0, var1 + "-tone");
         if (!Set.of("bass", "guitar", "bell", "chime").contains(var2)) {
            var2 = "chime";
         }

         Settings503.call(var0, "playSound", Settings503.call(var0, "getLocation"), "minecraft:block.note_block." + var2, 1.0F, 1.0F);
      }
   }

   public static boolean clearLag(Object var0) {
      return Settings503.on(var0, "clearlag-sound");
   }
}
