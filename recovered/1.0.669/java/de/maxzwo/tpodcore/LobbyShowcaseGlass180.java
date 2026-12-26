package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public final class LobbyShowcaseGlass180 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final double[][] LOCS = new double[][]{
      {52.5, 63.0, 24.5},
      {52.5, 63.0, 28.5},
      {48.5, 63.0, 28.5},
      {48.5, 63.0, 24.5},
      {44.5, 63.0, 28.5},
      {44.5, 63.0, 24.5},
      {39.5, 63.0, 28.5},
      {39.5, 63.0, 24.5},
      {35.5, 63.0, 28.5},
      {35.5, 63.0, 24.5},
      {35.5, 63.0, 32.5},
      {35.5, 63.0, 36.5},
      {35.5, 63.0, 40.5}
   };

   private LobbyShowcaseGlass180() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      schedule(5L);
      schedule(40L);
      schedule(120L);
      schedule(300L);
      startRepeatingCleanup();
   }

   private static void schedule(long var0) throws Exception {
      Object var2 = scheduler();
      Runnable var3 = LobbyShowcaseGlass180::safeCleanup;
      Object var4 = Reflect168.call(var2, "runTaskLater", plugin, var3, var0);
      KEEP.add(var3);
      KEEP.add(var4);
   }

   private static void startRepeatingCleanup() throws Exception {
      Object var0 = scheduler();
      Runnable var1 = LobbyShowcaseGlass180::safeCleanup;
      Object var2 = Reflect168.call(var0, "runTaskTimer", plugin, var1, 400L, 100L);
      KEEP.add(var1);
      KEEP.add(var2);
   }

   private static Object scheduler() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.Bukkit", true, var0);
      return Reflect168.callStatic(var1, "getScheduler");
   }

   private static void safeCleanup() {
      try {
         cleanupOnly();
      } catch (Throwable var1) {
      }
   }

   private static void cleanupOnly() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.Bukkit", true, var0);
      String var2 = Reflect168.cfg(plugin, "lobby-showcases.world", "Lobby");
      Object var3 = Reflect168.callStatic(var1, "getWorld", var2);
      if (var3 != null) {
         Object var4 = Reflect168.call(var3, "getEntities");
         if (var4 instanceof Iterable) {
            HashMap var5 = new HashMap();

            for (Object var7 : (Iterable)var4) {
               try {
                  int var8 = nearIndex(var7);
                  if (var8 >= 0) {
                     String var9 = String.valueOf(Reflect168.call(var7, "getType"));
                     if (!var9.equals("BLOCK_DISPLAY") && !var9.equals("ITEM_DISPLAY")) {
                        if (var9.equals("ARMOR_STAND")) {
                           Object var10 = Reflect168.call(var7, "getEquipment");
                           Object var11 = var10 == null ? null : Reflect168.call(var10, "getHelmet");
                           if (var11 != null) {
                              String var12 = String.valueOf(Reflect168.call(var11, "getType"));
                              if (var12.contains("CONCRETE") || var12.contains("TERRACOTTA") || var12.equals("PURPLE_WOOL")) {
                                 Reflect168.call(var7, "remove");
                              } else if (var12.equals("BEACON") || var12.equals("PURPLE_STAINED_GLASS")) {
                                 String var13 = var8 + ":" + var12;
                                 if (!var5.containsKey(var13)) {
                                    var5.put(var13, var7);
                                 } else {
                                    Reflect168.call(var7, "remove");
                                 }
                              }
                           }
                        }
                     } else {
                        Reflect168.call(var7, "remove");
                     }
                  }
               } catch (Throwable var14) {
               }
            }
         }
      }
   }

   private static int nearIndex(Object var0) throws Exception {
      Object var1 = Reflect168.call(var0, "getLocation");
      double var2 = ((Number)Reflect168.call(var1, "getX")).doubleValue();
      double var4 = ((Number)Reflect168.call(var1, "getY")).doubleValue();
      double var6 = ((Number)Reflect168.call(var1, "getZ")).doubleValue();
      if (!(var4 < 59.0) && !(var4 > 70.0)) {
         for (int var8 = 0; var8 < LOCS.length; var8++) {
            if (Math.abs(var2 - LOCS[var8][0]) <= 0.75 && Math.abs(var6 - LOCS[var8][2]) <= 0.75) {
               return var8;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }
}
