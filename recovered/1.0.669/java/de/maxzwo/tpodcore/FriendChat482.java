package de.maxzwo.tpodcore;

public final class FriendChat482 {
   public static boolean isPlayerRank(String var0) {
      return var0 != null && (var0.equalsIgnoreCase("spieler") || var0.equalsIgnoreCase("default"));
   }

   public static Object[] before(Object var0, String var1, Object[] var2) {
      if ("sendMessage".equals(var1) && var2 != null && var2.length == 1) {
         Sounds485.notice(var0, var2[0]);
      }

      return var2;
   }

   public static Object decorate(Object var0, Object var1) {
      return var1;
   }

   public static String string(Object var0, String var1) {
      Sounds485.notice(var0, var1);
      return var1;
   }

   public static Object component(Object var0, Object var1) {
      Sounds485.notice(var0, var1);
      return var1;
   }
}
