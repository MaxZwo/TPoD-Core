package de.maxzwo.tpodcore;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SignColor418 {
   private static final Pattern TOKEN = Pattern.compile("(?i)(&#[0-9a-f]{6}|&x(?:&[0-9a-f]){6}|&[0-9a-fk-orghijpqs])");
   private static final String CODES = "ghijpqs";
   private static final String[] HEX = new String[]{"0088FF", "85D344", "5A0CEC", "E8CE9B", "712E36", "FC5E1F", "6340A3"};

   public static String render(String var0) {
      if (var0 == null) {
         return "";
      }

      Matcher var1 = TOKEN.matcher(var0);
      StringBuilder var2 = new StringBuilder();
      int var3 = 0;
      boolean var4 = false;

      while (var1.find()) {
         var2.append(var0, var3, var1.start());
         String var5 = var1.group();
         char var6 = Character.toLowerCase(var5.charAt(1));
         if (var5.startsWith("&#")) {
            var2.append(hex(var5.substring(2)));
            var2.append("§o");
            var4 = true;
         } else if (var6 == 'x' && var5.length() == 14) {
            StringBuilder var7 = new StringBuilder();

            for (byte var8 = 3; var8 < 14; var8 += 2) {
               var7.append(var5.charAt(var8));
            }

            var2.append(hex(var7.toString())).append("§o");
            var4 = true;
         } else if ("ghijpqs".indexOf(var6) >= 0) {
            var2.append(hex(HEX["ghijpqs".indexOf(var6)])).append("§o");
            var4 = true;
         } else if ("0123456789abcdef".indexOf(var6) >= 0) {
            var2.append('§').append(var6).append("§o");
            var4 = true;
         } else if (var6 == 'r') {
            var2.append("§r§f§o");
            var4 = true;
         } else {
            var2.append('§').append(var6);
            if (var6 == 'o') {
               var4 = true;
            }
         }

         var3 = var1.end();
      }

      var2.append(var0, var3, var0.length());
      String var15 = var2.toString();
      return "§f§o" + var15;
   }

   private static String hex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");

      for (char var5 : var0.toCharArray()) {
         var1.append('§').append(var5);
      }

      return var1.toString();
   }
}
