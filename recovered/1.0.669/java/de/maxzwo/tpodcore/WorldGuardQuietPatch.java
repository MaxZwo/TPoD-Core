package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;

final class WorldGuardQuietPatch {
   private WorldGuardQuietPatch() {
   }

   static void install(Object var0) {
      try {
         registerCancelledBreakReset(var0);
      } catch (Throwable var4) {
         warn(var0, "WorldGuard-Partikel-Fix konnte nicht registriert werden: " + var4.getClass().getSimpleName() + ": " + var4.getMessage());
      }

      try {
         suppressAllRegionDenyMessages(var0);
      } catch (ClassNotFoundException var2) {
         info(var0, "WorldGuard nicht gefunden - Deny-Message-Patch uebersprungen.");
      } catch (Throwable var3) {
         warn(var0, "WorldGuard-Deny-Message-Patch konnte nicht angewendet werden: " + var3.getClass().getSimpleName() + ": " + var3.getMessage());
      }
   }

   private static void registerCancelledBreakReset(Object var0) throws Exception {
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.Bukkit", true, var1);
      Class var3 = Class.forName("org.bukkit.event.block.BlockBreakEvent", true, var1);
      Class var4 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var5 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var6 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Class var7 = Class.forName("org.bukkit.plugin.Plugin", true, var1);
      Object var8 = ProxyGuard497.create(var1, new Class[]{var4}, (var0x, var1x, var2x) -> {
         if (var1x.getDeclaringClass() == Object.class) {
            if ("toString".equals(var1x.getName())) {
               return "TPoD-Core WorldGuard Quiet Listener";
            }

            if ("hashCode".equals(var1x.getName())) {
               return System.identityHashCode(var0x);
            }

            if ("equals".equals(var1x.getName())) {
               return var0x == (var2x == null ? null : var2x[0]);
            }
         }

         return null;
      });
      InvocationHandler var9 = (var2x, var3x, var4x) -> {
         if ("execute".equals(var3x.getName()) && var4x != null && var4x.length >= 2) {
            Object var5x = var4x[1];

            try {
               if (var3.isInstance(var5x)) {
                  boolean var6x = Boolean.TRUE.equals(GuiSkin490.invoke(var5x.getClass().getMethod("isCancelled"), var5x, new Object[0]));
                  if (var6x) {
                     resetClientBlock(var0, var5x);
                  }
               }
            } catch (Throwable var7x) {
            }
         }

         return null;
      };
      Object var10 = ProxyGuard497.create(var1, new Class[]{var5}, var9);
      Object var11 = GuiSkin490.invoke(var2.getMethod("getPluginManager"), null, new Object[0]);
      Enum var12 = Enum.valueOf(var6.asSubclass(Enum.class), "MONITOR");
      Method var13 = null;

      for (Method var17 : var11.getClass().getMethods()) {
         if (var17.getName().equals("registerEvent") && var17.getParameterCount() == 6) {
            var13 = var17;
            break;
         }
      }

      if (var13 == null) {
         throw new NoSuchMethodException("PluginManager.registerEvent");
      }

      GuiSkin490.invoke(var13, var11, new Object[]{var3, var8, var12, var10, var7.cast(var0), false});
      info(var0, "WorldGuard Block-Partikel-Fix aktiv.");
   }

   private static void resetClientBlock(Object var0, Object var1) throws Exception {
      Object var2 = GuiSkin490.invoke(var1.getClass().getMethod("getBlock"), var1, new Object[0]);
      Object var3 = GuiSkin490.invoke(var1.getClass().getMethod("getPlayer"), var1, new Object[0]);
      Object var4 = GuiSkin490.invoke(var2.getClass().getMethod("getLocation"), var2, new Object[0]);
      Object var5 = GuiSkin490.invoke(var2.getClass().getMethod("getBlockData"), var2, new Object[0]);
      sendBlockChange(var3, var4, var5);

      try {
         ClassLoader var6 = var0.getClass().getClassLoader();
         Class var7 = Class.forName("org.bukkit.Bukkit", true, var6);
         Class var8 = Class.forName("org.bukkit.plugin.Plugin", true, var6);
         Object var9 = GuiSkin490.invoke(var7.getMethod("getScheduler"), null, new Object[0]);
         Method var10 = null;

         for (Method var14 : var9.getClass().getMethods()) {
            if (var14.getName().equals("runTaskLater") && var14.getParameterCount() == 3) {
               var10 = var14;
               break;
            }
         }

         if (var10 != null) {
            Runnable var16 = () -> {
               try {
                  sendBlockChange(var3, var4, var5);
               } catch (Throwable var4x) {
               }
            };
            GuiSkin490.invoke(var10, var9, new Object[]{var8.cast(var0), var16, 1L});
         }
      } catch (Throwable var15) {
      }
   }

   private static void sendBlockChange(Object var0, Object var1, Object var2) throws Exception {
      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals("sendBlockChange")
            && var7.getParameterCount() == 2
            && var7.getParameterTypes()[0].isInstance(var1)
            && var7.getParameterTypes()[1].isInstance(var2)) {
            var3 = var7;
            break;
         }
      }

      if (var3 != null) {
         GuiSkin490.invoke(var3, var0, new Object[]{var1, var2});
      }
   }

   private static void suppressAllRegionDenyMessages(Object var0) throws Exception {
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("com.sk89q.worldguard.WorldGuard", true, var1);
      Class var3 = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter", true, var1);
      Class var4 = Class.forName("com.sk89q.worldguard.protection.flags.Flags", true, var1);
      Class var5 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var6 = GuiSkin490.invoke(var2.getMethod("getInstance"), null, new Object[0]);
      Object var7 = GuiSkin490.invoke(var6.getClass().getMethod("getPlatform"), var6, new Object[0]);
      Object var8 = GuiSkin490.invoke(var7.getClass().getMethod("getRegionContainer"), var7, new Object[0]);
      Object var9 = var4.getField("DENY_MESSAGE").get(null);
      if (GuiSkin490.invoke(var5.getMethod("getWorlds"), null, new Object[0]) instanceof Iterable var11) {
         int var12 = 0;

         for (Object var14 : var11) {
            Object var15 = invokeCompatibleStatic(var3, "adapt", var14);
            if (var15 != null) {
               Object var16 = invokeCompatible(var8, "get", var15);
               if (var16 != null && GuiSkin490.invoke(var16.getClass().getMethod("getRegions"), var16, new Object[0]) instanceof Map var18) {
                  for (Object var20 : var18.values()) {
                     Method var21 = null;

                     for (Method var25 : var20.getClass().getMethods()) {
                        if (var25.getName().equals("setFlag") && var25.getParameterCount() == 2) {
                           var21 = var25;
                           break;
                        }
                     }

                     if (var21 != null) {
                        GuiSkin490.invoke(var21, var20, new Object[]{var9, ""});
                        var12++;
                     }
                  }

                  try {
                     GuiSkin490.invoke(var16.getClass().getMethod("saveChanges"), var16, new Object[0]);
                  } catch (NoSuchMethodException var26) {
                  }
               }
            }
         }

         info(var0, "WorldGuard deny-message fuer " + var12 + " Regionen deaktiviert.");
      }
   }

   private static Object invokeCompatible(Object var0, String var1, Object var2) throws Exception {
      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == 1 && var6.getParameterTypes()[0].isInstance(var2)) {
            return GuiSkin490.invoke(var6, var0, new Object[]{var2});
         }
      }

      return null;
   }

   private static Object invokeCompatibleStatic(Class<?> var0, String var1, Object var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (Modifier.isStatic(var6.getModifiers())
            && var6.getName().equals(var1)
            && var6.getParameterCount() == 1
            && var6.getParameterTypes()[0].isInstance(var2)) {
            return GuiSkin490.invoke(var6, null, new Object[]{var2});
         }
      }

      return null;
   }

   private static void info(Object var0, String var1) {
      log(var0, "info", var1);
   }

   private static void warn(Object var0, String var1) {
      log(var0, "warning", var1);
   }

   private static void log(Object var0, String var1, String var2) {
      try {
         Object var3 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var3.getClass().getMethod(var1, String.class), var3, new Object[]{var2});
      } catch (Throwable var4) {
      }
   }
}
