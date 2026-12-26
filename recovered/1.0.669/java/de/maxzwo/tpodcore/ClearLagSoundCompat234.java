package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Locale;

public final class ClearLagSoundCompat234 {
   private ClearLagSoundCompat234() {
   }

   public static void play(Object var0, String var1, float var2, float var3) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         try {
            ClassLoader var4 = var0.getClass().getClassLoader();
            Class var5 = Class.forName("org.bukkit.Bukkit", true, var4);
            if (!(GuiSkin490.invoke(var5.getMethod("getOnlinePlayers"), null, new Object[0]) instanceof Collection var7)) {
               return;
            }

            String var8 = toNamespaced(var1);

            for (Object var9 : var7) {
               try {
                  Object var11 = GuiSkin490.invoke(var9.getClass().getMethod("getWorld"), var9, new Object[0]);
                  if (isAllowedWorld(var11) && Sounds505.clearLag(var9)) {
                     Object var12 = GuiSkin490.invoke(var9.getClass().getMethod("getLocation"), var9, new Object[0]);
                     Method var13 = findStringPlaySound(var9.getClass(), var12);
                     if (var13 != null) {
                        GuiSkin490.invoke(var13, var9, new Object[]{var12, var8, var2, var3});
                     }
                  }
               } catch (Throwable var14) {
               }
            }
         } catch (Throwable var15) {
            LogBridge380.ERR.println("[TPoD-Core]: [ClearLag] Fehler bei sound: " + var15.getClass().getSimpleName() + ": " + var15.getMessage());
         }
      }
   }

   private static Method findStringPlaySound(Class<?> var0, Object var1) {
      Method[] var5;
      int var4 = (var5 = var0.getMethods()).length;

      for (int var3 = 0; var3 < var4; var3++) {
         Method var2 = var5[var3];
         if (var2.getName().equals("playSound") && var2.getParameterCount() == 4) {
            Class[] var6 = var2.getParameterTypes();
            if ((var1 == null || var6[0].isAssignableFrom(var1.getClass()))
               && var6[1] == String.class
               && (var6[2] == float.class || var6[2] == Float.class)
               && (var6[3] == float.class || var6[3] == Float.class)) {
               return var2;
            }
         }
      }

      return null;
   }

   private static boolean isAllowedWorld(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         Method var1 = ClearLagModule.class.getDeclaredMethod("isWorldAllowed", Object.class);
         var1.setAccessible(true);
         Object var2 = GuiSkin490.invoke(var1, null, new Object[]{var0});
         return Boolean.TRUE.equals(var2);
      } catch (Throwable var3) {
         return true;
      }
   }

   private static String toNamespaced(String var0) {
      String var1 = var0.trim();
      if (var1.indexOf(58) >= 0) {
         return var1.toLowerCase(Locale.ROOT);
      } else {
         String var2 = var1.toUpperCase(Locale.ROOT);
         if (var2.startsWith("BLOCK_NOTE_BLOCK_")) {
            return "minecraft:block.note_block." + var2.substring("BLOCK_NOTE_BLOCK_".length()).toLowerCase(Locale.ROOT);
         } else if (var2.startsWith("BLOCK_NOTE_")) {
            return "minecraft:block.note_block." + var2.substring("BLOCK_NOTE_".length()).toLowerCase(Locale.ROOT);
         } else {
            return var1.indexOf(46) >= 0 ? "minecraft:" + var1.toLowerCase(Locale.ROOT) : "minecraft:" + var1.toLowerCase(Locale.ROOT).replace('_', '.');
         }
      }
   }
}
