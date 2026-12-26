package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class RuntimeFix100 {
   private RuntimeFix100() {
   }

   public static void start(Object var0) {
      try {
         ClassLoader var1 = var0.getClass().getClassLoader();
         Class var2 = Class.forName("de.maxzwo.tpodcore.RuntimeFixOld", true, var1);
         Field var3 = var2.getDeclaredField("plugin");
         var3.setAccessible(true);
         var3.set(null, var0);

         try {
            Field var4 = var2.getDeclaredField("KEEP");
            var4.setAccessible(true);
            List var5 = (List)var4.get(null);
            int var6 = var5.size();
            invoke(var2, "installChat");
            unregisterNewListeners(var0, var5, var6);
         } catch (Throwable var7) {
            log(var0, "[172] Legacy-Chat-Kompatibilitaet: " + root(var7));
         }

         safeInvoke(var0, var2, "installBug", "bug");
         safeInvoke(var0, var2, "installCollision", "collision");
         safeInvoke(var0, var2, "installHologramAdjustments", "holograms");
         log(var0, "[172] Legacy-Fixes aktiv; alter Chat-Listener und alte TPA deaktiviert.");
      } catch (Throwable var8) {
         log(var0, "[172] RuntimeFix100 Fehler: " + root(var8));
      }
   }

   private static void unregisterNewListeners(Object var0, List<Object> var1, int var2) throws Exception {
      ClassLoader var3 = var0.getClass().getClassLoader();
      Class var4 = Class.forName("org.bukkit.event.Listener", true, var3);
      Class var5 = Class.forName("org.bukkit.event.HandlerList", true, var3);
      Method var6 = var5.getMethod("unregisterAll", var4);

      for (Object var8 : new ArrayList(var1.subList(Math.min(var2, var1.size()), var1.size()))) {
         if (var8 != null && var4.isInstance(var8)) {
            GuiSkin490.invoke(var6, null, new Object[]{var8});
         }
      }
   }

   private static void safeInvoke(Object var0, Class<?> var1, String var2, String var3) {
      try {
         invoke(var1, var2);
      } catch (Throwable var5) {
         log(var0, "[172] Legacy-Fix " + var3 + " Fehler: " + root(var5));
      }
   }

   private static void invoke(Class<?> var0, String var1) throws Exception {
      Method var2 = var0.getDeclaredMethod(var1);
      var2.setAccessible(true);
      GuiSkin490.invoke(var2, null, new Object[0]);
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("info", String.class), var2, new Object[]{var1});
      } catch (Throwable var3) {
         LogBridge380.OUT.println("[TPoD-Core] " + var1);
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      String var2 = var1.getMessage();
      return var1.getClass().getSimpleName() + (var2 != null && !var2.isBlank() ? ": " + var2 : "");
   }
}
