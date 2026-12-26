package de.maxzwo.tpodcore;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class JumpPadSound456 {
   public static void play(Object var0, Object var1) {
      try {
         Object var7 = RankCommands.call(var0, "getConfig");
         if (!Boolean.TRUE.equals(RankCommands.call(var7, "getBoolean", "fahrstuhl-system.jumppads.sounds.enabled", true))) {
            return;
         }

         float var3 = ((Number)RankCommands.call(var7, "getDouble", "fahrstuhl-system.jumppads.sounds.volume", 1.0)).floatValue();
         Object var4 = RankCommands.call(var1, "getLocation");
         GuiSkin490.invoke(
            Class.forName("org.bukkit.entity.Player").getMethod("playSound", Class.forName("org.bukkit.Location"), String.class, float.class, float.class),
            var1,
            new Object[]{var4, "minecraft:entity.ender_dragon.flap", var3, 1.0F}
         );
      } catch (Exception var6) {
         Exception var2 = var6;

         try {
            ((Logger)RankCommands.call(var0, "getLogger")).log(Level.WARNING, "JumpPad-Sound konnte nicht abgespielt werden", var2);
         } catch (Exception var5) {
         }
      }
   }
}
