package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public final class TooltipCompat {
   private TooltipCompat() {
   }

   public static void hideIfPane(Object var0, String var1) {
      if (var0 != null && var1 != null && var1.endsWith("_STAINED_GLASS_PANE")) {
         try {
            ClassLoader var2 = var0.getClass().getClassLoader();
            Class var3 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, var2);
            Method var4 = var3.getMethod("setHideTooltip", boolean.class);
            GuiSkin490.invoke(var4, var0, new Object[]{true});
         } catch (Throwable var5) {
         }
      }
   }
}
