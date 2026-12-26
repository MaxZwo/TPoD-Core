package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class PlayerCollision178 {
   private static Object plugin;
   private static final List<Object> keep = new ArrayList<>();

   private PlayerCollision178() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      apply();
      Class var1 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
      Object var2 = Reflect168.callStatic(var1, "getScheduler");
      Runnable var3 = PlayerCollision178::apply;
      Object var4 = Reflect168.call(var2, "runTaskTimer", var0, var3, 1L, 1L);
      keep.add(var3);
      keep.add(var4);
   }

   private static void apply() {
      try {
         Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var1 = Reflect168.callStatic(var0, "getOnlinePlayers");
         if (!(var1 instanceof Iterable)) {
            return;
         }

         for (Object var4 : (Iterable)var1) {
            try {
               Reflect168.call(var4, "setCollidable", false);
            } catch (Throwable var8) {
            }

            try {
               Object var5 = Reflect168.call(var4, "getCollidableExemptions");
               if (var5 instanceof Collection var6) {
                  var6.clear();
               } else {
                  Reflect168.call(var5, "clear");
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var9) {
      }
   }
}
