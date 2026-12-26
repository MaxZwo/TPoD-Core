package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.Style.Merge.Strategy;
import net.kyori.adventure.text.format.TextDecoration.State;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

final class CrateNames609 {
   static final Pattern TOKEN = Pattern.compile("(?i)\\b(Beginner|Expert|Luxus|Plot|Prestige)[ _-]+Crate(?:[ _-]+Schlüssel)?\\b");

   static boolean has(Component var0) {
      return var0 != null && TOKEN.matcher(PlainTextComponentSerializer.plainText().serialize(var0)).find();
   }

   static boolean flatten(Component var0, Style var1, List<CrateNames609.Glyph> var2) {
      Style var3 = var0.style().merge(var1, Strategy.IF_ABSENT_ON_TARGET);
      if (!(var0 instanceof TextComponent var4)) {
         return false;
      } else {
         for (int var5 = 0; var5 < var4.content().length(); var5++) {
            var2.add(new CrateNames609.Glyph(var4.content().substring(var5, var5 + 1), var3));
         }

         for (Component var6 : var0.children()) {
            if (!flatten(var6, var3, var2)) {
               return false;
            }
         }

         return true;
      }
   }

   static Component rewrite(Component var0) {
      if (!has(var0)) {
         return var0;
      }

      ArrayList var1 = new ArrayList();
      if (!flatten(var0, Style.empty(), var1)) {
         return var0;
      }

      StringBuilder var2 = new StringBuilder();

      for (CrateNames609.Glyph var4 : var1) {
         var2.append(var4.letter);
      }

      Matcher var16 = TOKEN.matcher(var2);
      ArrayList var17 = new ArrayList();

      while (var16.find()) {
         var17.add(new CrateNames609.Range(var16.start(), var16.end(), var16.group(1).toLowerCase(Locale.ROOT)));
      }

      ArrayList var5 = new ArrayList();
      StringBuilder var6 = new StringBuilder();
      Style var7 = null;

      for (int var8 = 0; var8 < var1.size(); var8++) {
         CrateNames609.Glyph var9 = (CrateNames609.Glyph)var1.get(var8);
         Style var10 = var9.style
            .decoration(
               TextDecoration.ITALIC,
               var9.style.decoration(TextDecoration.ITALIC) == State.NOT_SET ? State.FALSE : var9.style.decoration(TextDecoration.ITALIC)
            )
            .decoration(
               TextDecoration.BOLD, var9.style.decoration(TextDecoration.BOLD) == State.NOT_SET ? State.FALSE : var9.style.decoration(TextDecoration.BOLD)
            )
            .decoration(
               TextDecoration.OBFUSCATED,
               var9.style.decoration(TextDecoration.OBFUSCATED) == State.NOT_SET ? State.FALSE : var9.style.decoration(TextDecoration.OBFUSCATED)
            );

         for (CrateNames609.Range var12 : var17) {
            if (var8 >= var12.from && var8 < var12.to) {
               int var13 = switch (var12.id) {
                  case "beginner" -> 7317214;
                  case "expert" -> 10360105;
                  case "luxus" -> 9438205;
                  case "plot" -> 32768;
                  default -> gradient(16717312, 16760868, (double)(var8 - var12.from) / Math.max(1, var12.to - var12.from - 1));
               };
               var10 = var10.color(TextColor.color(var13))
                  .decoration(TextDecoration.BOLD, false)
                  .decoration(TextDecoration.ITALIC, false)
                  .decoration(TextDecoration.OBFUSCATED, false);
               break;
            }
         }

         if (var7 != null && !var7.equals(var10)) {
            var5.add(Component.text(var6.toString(), var7));
            var6.setLength(0);
         }

         var7 = var10;
         var6.append(var9.letter);
      }

      if (var7 != null) {
         var5.add(Component.text(var6.toString(), var7));
      }

      return ((TextComponent)Component.empty().decoration(TextDecoration.ITALIC, false)).append((ComponentLike[])var5.toArray(Component[]::new));
   }

   static int gradient(int var0, int var1, double var2) {
      int var4 = 0;

      for (int var8 : new int[]{16, 8, 0}) {
         var4 |= (int)Math.round((var0 >> var8 & 0xFF) * (1.0 - var2) + (var1 >> var8 & 0xFF) * var2) << var8;
      }

      return var4;
   }

   record Glyph(String letter, Style style) {
   }

   record Range(int from, int to, String id) {
   }
}
