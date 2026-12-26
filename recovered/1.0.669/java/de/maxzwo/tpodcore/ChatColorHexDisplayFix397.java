package de.maxzwo.tpodcore;

import java.util.Locale;

public final class ChatColorHexDisplayFix397 {
   private ChatColorHexDisplayFix397() {
   }

   public static String canonicalHex(boolean var0, String var1, String var2) {
      if (var0 && var1 != null) {
         String var3 = var1.toLowerCase(Locale.ROOT);
         if (var3.contains("&g")) {
            return "0088FF";
         } else if (var3.contains("&h")) {
            return "85D344";
         } else if (var3.contains("&i")) {
            return "5A0CEC";
         } else if (var3.contains("&j")) {
            return "E8CE9B";
         } else if (var3.contains("&p")) {
            return "712E36";
         } else if (var3.contains("&q")) {
            return "FC5E1F";
         } else {
            return var3.contains("&s") ? "6340A3" : var2;
         }
      } else {
         return var2;
      }
   }
}
