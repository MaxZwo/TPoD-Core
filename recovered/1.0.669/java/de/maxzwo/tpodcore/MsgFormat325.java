package de.maxzwo.tpodcore;

public final class MsgFormat325 {
   private MsgFormat325() {
   }

   public static void deliverPair(Object var0, Object var1, String var2) {
      ChatPolish504.messagePair(var0, var1, var2);
   }

   private static boolean isAfk(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getWorld");
         Object var2 = Reflect168.call(var1, "getName");
         return var2 != null && "afk".equalsIgnoreCase(String.valueOf(var2));
      } catch (Throwable var3) {
         return false;
      }
   }

   private static String safe(String var0) {
      return var0 == null ? "" : var0;
   }
}
