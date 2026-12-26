package de.maxzwo.tpodcore;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

final class RaritySurface578 {
   static int color(String var0) {
      return switch (var0.toUpperCase(Locale.ROOT)) {
         case "SELTEN" -> 1;
         case "EPISCH" -> 2;
         case "LEGENDAER" -> 3;
         case "MYSTISCH" -> 4;
         case "GOETTLICH" -> 5;
         default -> 0;
      };
   }

   static int[] layout(Player var0, String var1, int var2) throws Exception {
      int[] var3 = new int[36];
      Arrays.fill(var3, 6);
      CrateEngine556.Type var4 = CrateEngine556.type(var1);
      if (var4 == null) {
         return var3;
      }

      List var5 = Crates555.rewards(var0, var4);

      for (int var6 = 0; var6 < 36; var6++) {
         int var7 = var2 * 36 + var6;
         if (var7 < var5.size()) {
            var3[var6] = color(((CrateEngine556.Reward)var5.get(var7)).rarity);
         }
      }

      return var3;
   }

   static Component overlay(Component var0, Player var1, String var2, int var3) throws Exception {
      int[] var4 = layout(var1, var2, var3);
      Component var5 = var0;

      for (int var6 = 0; var6 < var4.length; var6++) {
         if (var4[var6] != 6) {
            int var7 = 8 + var6 % 9 * 18;
            int var8 = 61696 + var6 / 9 * 8 + var4[var6];
            var5 = var5.append(MenuSkin557.space(var7))
               .append(Component.text(Character.toString((char)var8), NamedTextColor.WHITE).font(MenuSkin557.FONT))
               .append(MenuSkin557.space(-var7 - 17));
         }
      }

      return var5;
   }
}
