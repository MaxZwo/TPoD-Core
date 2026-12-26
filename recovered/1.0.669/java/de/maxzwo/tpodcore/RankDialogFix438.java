package de.maxzwo.tpodcore;

public final class RankDialogFix438 {
   public static void configure(Object var0, Object var1, Object var2) {
      try {
         Object var3 = RankCommands.call(var0, "empty");
         RankCommands.call(var3, "base", var1);
         RankCommands.call(var3, "type", var2);
      } catch (Exception var4) {
         throw new RuntimeException("Unable to construct rank dialog", var4);
      }
   }
}
