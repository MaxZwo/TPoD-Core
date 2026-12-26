package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;

public final class PlayerCollision177 {
   private static Object plugin;
   private static final List<Object> keep = new ArrayList<>();

   private PlayerCollision177() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      Class var1 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
      Object var2 = Reflect168.callStatic(var1, "getScheduler");
      Runnable var3 = () -> apply();
      keep.add(var3);
      Reflect168.call(var2, "runTaskTimer", var0, var3, 1L, 20L);
      CoreSystems168.log("[177] Spieler-Kollisionen in allen Welten deaktiviert.");
   }

   private static void apply() {
      try {
         Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var1 = Reflect168.callStatic(var0, "getOnlinePlayers");
         if (var1 instanceof Iterable) {
            for (Object var4 : (Iterable)var1) {
               try {
                  Reflect168.call(var4, "setCollidable", false);
               } catch (Throwable var6) {
               }
            }
         }
      } catch (Throwable var7) {
      }
   }
}
