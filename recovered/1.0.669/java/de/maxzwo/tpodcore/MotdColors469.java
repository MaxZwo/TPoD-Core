package de.maxzwo.tpodcore;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MotdColors469 {
   private static final String CODES = "ghijpqs";
   private static final String[] HEX = new String[]{"0088FF", "85D344", "5A0CEC", "E8CE9B", "712E36", "FC5E1F", "6340A3"};
   private static final Pattern CUSTOM = Pattern.compile("[&§]([ghijpqs])", 2);
   private static final Pattern HEX_COLOR = Pattern.compile("(?i)[&§]#([0-9a-f]{6})|#([0-9a-f]{6})");

   private MotdColors469() {
   }

   public static String render(String var0) {
      if (var0 == null) {
         return "";
      }

      Matcher var1 = CUSTOM.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         int var3 = "ghijpqs".indexOf(Character.toLowerCase(var1.group(1).charAt(0)));
         var1.appendReplacement(var2, Matcher.quoteReplacement(legacyHex(HEX[var3])));
      }

      var1.appendTail(var2);
      Matcher var5 = HEX_COLOR.matcher(var2);
      StringBuffer var4 = new StringBuffer();

      while (var5.find()) {
         var5.appendReplacement(var4, Matcher.quoteReplacement(legacyHex(var5.group(1) != null ? var5.group(1) : var5.group(2))));
      }

      var5.appendTail(var4);
      return var4.toString().replace('&', '§');
   }

   private static String legacyHex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");
      char[] var5;
      int var4 = (var5 = var0.toCharArray()).length;

      for (int var3 = 0; var3 < var4; var3++) {
         char var2 = var5[var3];
         var1.append('§').append(var2);
      }

      return var1.toString();
   }
}
