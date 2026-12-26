package de.maxzwo.tpodcore;

import java.util.Locale;

public final class ChatColorCodeFormat400 {
   private ChatColorCodeFormat400() {
   }

   public static String format(String var0) {
      if (var0 != null && var0.length() >= 2) {
         String var1 = var0.toLowerCase(Locale.ROOT);
         char var2 = 0;

         for (char var6 : new char[]{'g', 'h', 'i', 'j', 'p', 'q', 's'}) {
            if (var1.contains("&" + var6)) {
               var2 = var6;
               break;
            }
         }

         if (var2 == 0) {
            for (int var8 = 0; var8 + 1 < var1.length(); var8++) {
               if (var1.charAt(var8) == '&') {
                  char var10 = var1.charAt(var8 + 1);
                  if ("0123456789abcdef".indexOf(var10) >= 0) {
                     return "§" + var10 + "&" + var10;
                  }
               }
            }

            return "§f" + var0;
         } else {
            String var7 = switch (var2) {
               case 'g' -> "0088FF";
               case 'h' -> "85D344";
               case 'i' -> "5A0CEC";
               case 'j' -> "E8CE9B";
               default -> "FFFFFF";
               case 'p' -> "712E36";
               case 'q' -> "FC5E1F";
               case 's' -> "6340A3";
            };
            StringBuilder var9 = new StringBuilder("§x");

            for (int var11 = 0; var11 < var7.length(); var11++) {
               var9.append('§').append(var7.charAt(var11));
            }

            return var9.append('&').append(var2).toString();
         }
      } else {
         return "§f";
      }
   }
}
