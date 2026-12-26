package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Method;

public final class Patch288 {
   private Patch288() {
   }

   public static void apply(Object var0) {
      try {
         File var1 = (File)GuiSkin490.invoke(var0.getClass().getMethod("getDataFolder"), var0, new Object[0]);
         File var2 = new File(var1, "messages.yml");
         if (!var2.exists()) {
            return;
         }

         Class var3 = Class.forName("org.bukkit.configuration.file.YamlConfiguration");
         Object var4 = GuiSkin490.invoke(var3.getMethod("loadConfiguration", File.class), null, new Object[]{var2});
         Method var5 = var4.getClass().getMethod("set", String.class, Object.class);
         GuiSkin490.invoke(var5, var4, new Object[]{"pay-minimum", "&cEs müssen mindestes &e5 Münzen &csein!"});
         GuiSkin490.invoke(var4.getClass().getMethod("save", File.class), var4, new Object[]{var2});
      } catch (Throwable var6) {
      }
   }
}
