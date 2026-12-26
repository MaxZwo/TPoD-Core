package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public final class SafeAuctionStart {
   private SafeAuctionStart() {
   }

   public static void start(Object var0) {
      try {
         RuntimeFix100.start(var0);
      } catch (Throwable var8) {
         var8.printStackTrace();
      }

      try {
         ChatMenuFix.start(var0);
      } catch (Throwable var7) {
         var7.printStackTrace();
      }

      try {
         RuntimeFix103.start(var0);
      } catch (Throwable var6) {
         var6.printStackTrace();
      }

      try {
         RuntimeFix104.start(var0);
      } catch (Throwable var5) {
         var5.printStackTrace();
      }

      try {
         RuntimeFix105.start(var0);
      } catch (Throwable var4) {
         var4.printStackTrace();
      }

      try {
         RuntimeFix118.start(var0);
      } catch (Throwable var3) {
         var3.printStackTrace();
      }

      try {
         migrate156(var0);
      } catch (Throwable var2) {
      }
   }

   private static void migrate156(Object var0) throws Exception {
      Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
      Method var2 = var1.getClass().getMethod("getBoolean", String.class, boolean.class);
      boolean var3 = (Boolean)GuiSkin490.invoke(var2, var1, new Object[]{"internal.migrations.1_0_156", false});
      if (!var3) {
         Method var4 = var1.getClass().getMethod("set", String.class, Object.class);
         GuiSkin490.invoke(var4, var1, new Object[]{"auction.sounds.click.sound", "UI_BUTTON_CLICK"});
         GuiSkin490.invoke(var4, var1, new Object[]{"auction.sounds.click.volume", 0.12});
         GuiSkin490.invoke(var4, var1, new Object[]{"auction.sounds.click.pitch", 1.0});
         GuiSkin490.invoke(var4, var1, new Object[]{"internal.migrations.1_0_156", Boolean.TRUE});

         try {
            GuiSkin490.invoke(var0.getClass().getMethod("saveConfig"), var0, new Object[0]);
         } catch (Throwable var6) {
         }
      }
   }
}
