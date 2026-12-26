package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

public final class RtpReady505 {
   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object plugin(Object var0) throws Exception {
      Field var1 = var0.getClass().getDeclaredField("plugin");
      var1.setAccessible(true);
      return var1.get(var0);
   }

   static int radius(Object var0, Object var1) throws Exception {
      int var2;
      try {
         var2 = ((Number)call(var1, "getSendViewDistance")).intValue();
      } catch (Exception var5) {
         var2 = ((Number)call(var1, "getViewDistance")).intValue();
      }

      if (var2 < 1) {
         var2 = ((Number)call(var1, "getViewDistance")).intValue();
      }

      Object var3 = call(var0, "getConfig");
      int var4 = ((Number)call(var3, "getInt", "rtp.preload-radius-chunks", -1)).intValue();
      return Math.max(3, Math.min(12, var4 < 0 ? var2 : var4));
   }

   static void main(Object var0, Runnable var1) {
      try {
         Settings503.call(Settings503.stat("org.bukkit.Bukkit", "getScheduler"), "runTask", var0, var1);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   public static void preload(Object var0, Object var1, Consumer<List<Object>> var2) {
      try {
         Object var3 = call(var1, "getWorld");
         int var4 = ((Number)call(var1, "getBlockX")).intValue() >> 4;
         int var5 = ((Number)call(var1, "getBlockZ")).intValue() >> 4;
         int var6 = radius(var0, var3);
         ArrayList var7 = new ArrayList();

         for (int var8 = 0; var8 <= var6; var8++) {
            for (int var9 = -var8; var9 <= var8; var9++) {
               for (int var10 = -var8; var10 <= var8; var10++) {
                  if (Math.max(Math.abs(var9), Math.abs(var10)) == var8) {
                     var7.add(new int[]{var4 + var9, var5 + var10});
                  }
               }
            }
         }

         batch(var0, var3, var7, 0, new ArrayList<>(), var2);
      } catch (Exception var11) {
         PlayerSystems479.error(var11);
         var2.accept(List.of());
      }
   }

   static void batch(Object var0, Object var1, List<int[]> var2, int var3, List<Object> var4, Consumer<List<Object>> var5) {
      try {
         ArrayList var6 = new ArrayList();
         int var7 = Math.min(var2.size(), var3 + 8);

         for (int var8 = var3; var8 < var7; var8++) {
            int[] var9 = (int[])var2.get(var8);
            var6.add((CompletableFuture)call(var1, "getChunkAtAsync", var9[0], var9[1], true));
         }

         CompletableFuture.allOf(var6.toArray(new CompletableFuture[0])).whenComplete((var7x, var8x) -> main(var0, () -> {
            try {
               if (var8x != null) {
                  throw new CompletionException(var8x);
               }

               for (CompletableFuture var8xx : var6) {
                  Object var10x = var8xx.join();
                  call(var10x, "addPluginChunkTicket", var0);
                  var4.add(var10x);
               }

               if (var7 < var2.size()) {
                  batch(var0, var1, var2, var7, var4, var5);
               } else {
                  var5.accept(var4);
               }
            } catch (Exception var11) {
               release(var0, var4);
               PlayerSystems479.error(var11);
               var5.accept(List.of());
            }
         }));
      } catch (Exception var10) {
         release(var0, var4);
         PlayerSystems479.error(var10);
         var5.accept(List.of());
      }
   }

   static void release(Object var0, List<Object> var1) {
      for (Object var2 : var1) {
         try {
            call(var2, "removePluginChunkTicket", var0);
         } catch (Exception var5) {
            PlayerSystems479.error(var5);
         }
      }
   }

   public static void complete(Object var0, Object var1, Object var2, Object var3, double var4) {
      try {
         Object var6 = plugin(var0);
         if (!Boolean.TRUE.equals(call(var1, "isOnline"))) {
            cancel(var0, var1);
            return;
         }

         Object var7 = call(var2, "getWorld");
         int var8 = ((Number)call(var2, "getBlockX")).intValue() >> 4;
         int var9 = ((Number)call(var2, "getBlockZ")).intValue() >> 4;
         int var10 = radius(var6, var7);
         boolean var11 = true;

         for (int var12 = -var10; var12 <= var10 && var11; var12++) {
            for (int var13 = -var10; var13 <= var10; var13++) {
               if (!Boolean.TRUE.equals(call(var7, "isChunkLoaded", var8 + var12, var9 + var13))) {
                  var11 = false;
                  break;
               }
            }
         }

         if (var11) {
            finish(var0, var1, var2, var3, var4);
            return;
         }

         preload(
            var6,
            var2,
            var7x -> {
               try {
                  if (!var7x.isEmpty() && Boolean.TRUE.equals(call(var1, "isOnline"))) {
                     finish(var0, var1, var2, var3, var4);
                     return;
                  }

                  cancel(var0, var1);
                  if (var7x.isEmpty()) {
                     PlayerSystems479.msg(var1, "&cDas Ziel konnte nicht vollständig vorbereitet werden. Bitte versuche es erneut.");
                  }
               } catch (Exception var17) {
                  cancel(var0, var1);
                  PlayerSystems479.error(var17);
                  return;
               } finally {
                  try {
                     Class.forName("org.bukkit.scheduler.BukkitScheduler")
                        .getMethod("runTaskLater", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class)
                        .invoke(Settings503.stat("org.bukkit.Bukkit", "getScheduler"), var6, (Runnable)() -> release(var6, var7x), 100L);
                  } catch (Exception var16) {
                     release(var6, var7x);
                  }
               }
            }
         );
      } catch (Exception var14) {
         cancel(var0, var1);
         PlayerSystems479.error(var14);
      }
   }

   static void finish(Object var0, Object var1, Object var2, Object var3, double var4) throws Exception {
      Method[] var9;
      int var8 = (var9 = var0.getClass().getDeclaredMethods()).length;

      for (int var7 = 0; var7 < var8; var7++) {
         Method var6 = var9[var7];
         if (var6.getName().equals("completeTeleportReady505")) {
            var6.setAccessible(true);
            var6.invoke(var0, var1, var2, var3, var4);
            return;
         }
      }

      throw new NoSuchMethodException("completeTeleportReady505");
   }

   static void cancel(Object var0, Object var1) {
      try {
         Field var2 = var0.getClass().getDeclaredField("teleporting");
         var2.setAccessible(true);
         ((Set)var2.get(var0)).remove(call(var1, "getUniqueId"));
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   public static int cacheCount(int var0) {
      return Math.min(2, Math.max(1, var0));
   }
}
