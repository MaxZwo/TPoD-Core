package de.maxzwo.tpodcore;

public final class RuntimeFix105 {
   private RuntimeFix105() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var1.getClass().getMethod("info", String.class), var1, new Object[]{"[Fix142] Alter Fix105-Auction-Scheduler deaktiviert."});
      } catch (Throwable var2) {
      }
   }
}
