package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PvpLayout574 {
   static boolean blank(String var0) {
      return Format532.plain(var0).isBlank();
   }

   static boolean kills(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.contains("tpod_pvp_kills") || var1.contains("tpod_kills") || Format532.plain(var1).matches(".*kills\\s*[:：].*");
   }

   public static List<String> spacer(List<String> var0) {
      if (var0 == null) {
         return null;
      }

      ArrayList var1 = new ArrayList(var0);
      if (var1.stream().noneMatch(PvpLayout574::kills)) {
         return var1;
      }

      var1.removeIf(var0x -> var0x.contains("%tpod_furniture_line%"));
      int var2 = -1;

      for (int var3 = 0; var3 < var1.size(); var3++) {
         if (kills((String)var1.get(var3))) {
            var2 = var3;
            break;
         }
      }

      if (var2 <= 0) {
         return var1;
      }

      if (blank((String)var1.get(var2 - 1))) {
         while (var2 > 1 && blank((String)var1.get(var2 - 2))) {
            var1.remove(var2 - 2);
            var2--;
         }

         return var1;
      } else {
         if (var1.size() >= 15) {
            int var5 = -1;

            for (int var4 = var1.size() - 1; var4 > var2; var4--) {
               if (blank((String)var1.get(var4))) {
                  var5 = var4;
                  break;
               }
            }

            if (var5 < 0) {
               for (int var6 = 0; var6 < var2 - 1; var6++) {
                  if (blank((String)var1.get(var6))) {
                     var5 = var6;
                     break;
                  }
               }
            }

            if (var5 < 0) {
               return var1;
            }

            var1.remove(var5);
            if (var5 < var2) {
               var2--;
            }
         }

         var1.add(var2, " ");
         return var1;
      }
   }
}
