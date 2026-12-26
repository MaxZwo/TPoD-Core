package de.maxzwo.tpodcore;

import java.util.Locale;

public final class RankGuard442 {
   private RankGuard442() {
   }

   public static boolean isProtectedSelection(String[] var0) {
      if (var0 != null && var0.length == 2 && var0[1] != null) {
         String var1 = var0[1].toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
         return var1.contains("inhaber") || var1.contains("owner");
      } else {
         return false;
      }
   }
}
