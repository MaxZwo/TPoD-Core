package de.maxzwo.tpodcore;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Format532 {
   static final Map<Character, String> CUSTOM = Map.of('g', "0088FF", 'h', "85D344", 'i', "5A0CEC", 'j', "E8CE9B", 'p', "712E36", 'q', "FC5E1F", 's', "6340A3");
   static final Pattern HEX = Pattern.compile("(?i)&?#([0-9a-f]{6})");

   static String rgb(String var0) {
      StringBuilder var1 = new StringBuilder("§x");
      char[] var5;
      int var4 = (var5 = var0.toCharArray()).length;

      for (int var3 = 0; var3 < var4; var3++) {
         char var2 = var5[var3];
         var1.append('§').append(var2);
      }

      return var1.toString();
   }

   public static String legacy(String var0) {
      Matcher var1 = HEX.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         var1.appendReplacement(var2, Matcher.quoteReplacement(rgb(var1.group(1))));
      }

      var1.appendTail(var2);
      StringBuilder var3 = new StringBuilder();

      for (int var4 = 0; var4 < var2.length(); var4++) {
         char var5 = var2.charAt(var4);
         if (var5 == '&' && var4 + 1 < var2.length()) {
            char var6 = Character.toLowerCase(var2.charAt(var4 + 1));
            if (CUSTOM.containsKey(var6)) {
               var3.append(rgb(CUSTOM.get(var6)));
               var4++;
               continue;
            }

            if ("0123456789abcdefklmnor".indexOf(var6) >= 0) {
               var3.append('§').append(var6);
               var4++;
               continue;
            }
         }

         var3.append(var5);
      }

      return var3.toString();
   }

   public static String plain(String var0) {
      return legacy(var0).replaceAll("(?i)§[0-9a-fk-orx]", "");
   }

   public static Object component(String var0) throws Exception {
      var0 = Pack550.bullets(var0);
      return RankCommands.component(legacy(var0));
   }

   public static void msg(Object var0, String var1) throws Exception {
      Settings503.call(var0, "sendMessage", component(var1));
   }

   public static boolean selector(String var0) {
      return var0.equalsIgnoreCase("rainbow") || var0.equalsIgnoreCase("<rainbow>");
   }

   public static List<String> colors() {
      return List.of("<Rainbow>");
   }

   public static String description(String var0, String var1) {
      if (!var0.equalsIgnoreCase("rainbow") && !var0.equalsIgnoreCase("<rainbow>")) {
         return legacy(var0 + var1);
      }

      int[] var2 = plain(var1).codePoints().toArray();
      int var3 = 0;
      int[] var7 = var2;
      int var6 = var2.length;

      for (int var5 = 0; var5 < var6; var5++) {
         int var4 = var7[var5];
         if (!Character.isWhitespace(var4)) {
            var3++;
         }
      }

      StringBuilder var11 = new StringBuilder();
      int var12 = 0;
      int[] var9 = var2;
      int var8 = var2.length;

      for (int var14 = 0; var14 < var8; var14++) {
         var6 = var9[var14];
         if (!Character.isWhitespace(var6)) {
            int var10 = Color.HSBtoRGB((float)(var12++) / Math.max(1, var3), 0.72F, 1.0F) & 16777215;
            var11.append(rgb(String.format("%06x", var10)));
         }

         var11.appendCodePoint(var6);
      }

      return var11.toString();
   }
}
