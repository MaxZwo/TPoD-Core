package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public final class RuntimeAdjust317 {
   private RuntimeAdjust317() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
         Method var2 = var1.getClass().getMethod("set", String.class, Object.class);
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.world", "Lobby"});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.x", 0.5});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.y", 64.0});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.z", 0.5});
         GuiSkin490.invoke(var0.getClass().getMethod("saveConfig"), var0, new Object[0]);
      } catch (Throwable var3) {
      }
   }
}
