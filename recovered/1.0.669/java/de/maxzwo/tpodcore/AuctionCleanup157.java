package de.maxzwo.tpodcore;

import java.lang.reflect.Field;

public final class AuctionCleanup157 {
   private AuctionCleanup157() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getCommand", String.class), var0, new Object[]{"auction"});
         if (var1 == null) {
            return;
         }

         Object var2 = GuiSkin490.invoke(var1.getClass().getMethod("getExecutor"), var1, new Object[0]);
         if (var2 == null || !var2.getClass().getName().equals("de.maxzwo.tpodcore.AuctionClean152")) {
            return;
         }

         Field var3 = var2.getClass().getDeclaredField("original");
         var3.setAccessible(true);
         Object var4 = var3.get(var2);
         if (var4 != null && var4.getClass().getName().equals("de.maxzwo.tpodcore.AuctionModule")) {
            Class var5 = Class.forName("org.bukkit.event.Listener");
            Class var6 = Class.forName("org.bukkit.event.HandlerList");
            GuiSkin490.invoke(var6.getMethod("unregisterAll", var5), null, new Object[]{var4});
            log(var0, "[Auction157] Alter AuctionModule-Listener deaktiviert; Executor für create bleibt erhalten.");
         }
      } catch (Throwable var7) {
         log(var0, "[Auction157] Listener-Cleanup Fehler: " + var7.getClass().getSimpleName() + ": " + var7.getMessage());
      }
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("info", String.class), var2, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }
}
