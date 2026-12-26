package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class RuntimeFix226 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private RuntimeFix226() {
   }

   public static synchronized void start(Object var0) {
      if (var0 != null && plugin == null) {
         plugin = var0;

         try {
            Class var1 = Class.forName("de.maxzwo.tpodcore.RuntimeFix218", true, var0.getClass().getClassLoader());
            Method var2 = var1.getDeclaredMethod("start", Object.class);
            var2.setAccessible(true);
            GuiSkin490.invoke(var2, null, new Object[]{var0});
         } catch (Throwable var5) {
            log("delegate-218", var5);
         }

         try {
            scheduleTimer(20L, 1L, RuntimeFix226::tickCommunityAnimation);
         } catch (Throwable var4) {
            log("community-animation", var4);
         }

         try {
            scheduleLater(40L, RuntimeFix226::repairRtpPlaceholders);
         } catch (Throwable var3) {
            log("rtp-placeholders-schedule", var3);
         }

         info("[226] Community-Kisten-Animation dauerhaft aktiv; RTP-Placeholder werden neu registriert.");
      }
   }

   private static void tickCommunityAnimation() {
      try {
         Class var0 = Class.forName("de.maxzwo.tpodcore.HologramLayout211", true, plugin.getClass().getClassLoader());
         Method var1 = var0.getDeclaredMethod("animateCommunity", Object.class);
         var1.setAccessible(true);
         GuiSkin490.invoke(var1, null, new Object[]{plugin});
      } catch (Throwable var2) {
      }
   }

   private static void repairRtpPlaceholders() {
      try {
         RtpEmbeddedBootstrap.start(plugin);
      } catch (Throwable var0) {
      }
   }

   private static Method findNoArg(Class<?> var0, String var1) throws Exception {
      for (Class var2 = var0; var2 != null; var2 = var2.getSuperclass()) {
         try {
            Method var3 = var2.getDeclaredMethod(var1);
            var3.setAccessible(true);
            return var3;
         } catch (NoSuchMethodException var4) {
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static void scheduleLater(long var0, Runnable var2) throws Exception {
      SchedulerCompat.runTaskLater(plugin, var2, var0);
   }

   private static void scheduleTimer(long var0, long var2, Runnable var4) throws Exception {
      SchedulerCompat.runTaskTimer(plugin, var4, var0, var2);
   }

   private static void info(String var0) {
      try {
         Object var1 = GuiSkin490.invoke(plugin.getClass().getMethod("getLogger"), plugin, new Object[0]);
         GuiSkin490.invoke(var1.getClass().getMethod("info", String.class), var1, new Object[]{var0});
      } catch (Throwable var2) {
      }
   }

   private static void log(String var0, Throwable var1) {
      Throwable var2 = var1;

      while (var2 instanceof InvocationTargetException && ((InvocationTargetException)var2).getCause() != null) {
         var2 = ((InvocationTargetException)var2).getCause();
      }

      info("[226] " + var0 + ": " + var2.getClass().getSimpleName() + ": " + var2.getMessage());
   }
}
