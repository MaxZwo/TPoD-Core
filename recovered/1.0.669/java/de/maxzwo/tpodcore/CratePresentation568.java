package de.maxzwo.tpodcore;

import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextDecoration.State;
import org.bukkit.inventory.ItemStack;

final class CratePresentation568 {
   static Component name(CrateEngine556.Reward var0) throws Exception {
      if (BeginnerItems577.kind(var0.display).equals("soulbound_book")) {
         return Crates555.text("&eVerzaubertes Buch &8[&eSeelengebunden&8]");
      }

      Component var1;
      if (!var0.items.isEmpty()) {
         ItemStack var2 = var0.items.get(0);
         var1 = var2.getItemMeta().displayName();
         if (var1 == null) {
            var1 = Crates555.text("&f" + GermanItems563.name(var2)).decoration(TextDecoration.BOLD, false);
         }

         if (var2.getAmount() > 1) {
            var1 = var1.append(
               SpecialRewards576.text(" &8[&7" + var2.getAmount() + "x&8]").decoration(TextDecoration.BOLD, false).decoration(TextDecoration.OBFUSCATED, false)
            );
         }
      } else if (var0.coins > 0.0) {
         var1 = Crates555.text("&e" + CratePreview567.money(var0.coins) + " ⛂");
      } else if (!var0.keys.isEmpty()) {
         Entry var3 = var0.keys.entrySet().iterator().next();
         var1 = CratePreview567.crateTitle((String)var3.getKey());
         if ((Integer)var3.getValue() > 1) {
            var1 = var1.append(
               SpecialRewards576.text(" &8[&7" + var3.getValue() + "x&8]").decoration(TextDecoration.BOLD, false).decoration(TextDecoration.OBFUSCATED, false)
            );
         }
      } else {
         var1 = var0.display.getItemMeta().displayName();
         if (var1 == null) {
            var1 = SpecialRewards576.text("&f" + GermanItems563.name(var0.display));
         }
      }

      if (var1.decoration(TextDecoration.BOLD) == State.NOT_SET) {
         var1 = var1.decoration(TextDecoration.BOLD, false);
      }

      return var1.decoration(TextDecoration.ITALIC, false);
   }

   static Component heading(CrateEngine556.Reward var0) {
      String var1;
      int var2;
      int var3;
      switch (var0.rarity) {
         case "SELTEN":
            var1 = "SELTENER";
            var2 = 1324196;
            var3 = 4286945;
            break;
         case "EPISCH":
            var1 = "EPISCHER";
            var2 = 8388736;
            var3 = 14315734;
            break;
         case "LEGENDAER":
            var1 = "LEGENDÄRER";
            var2 = 16736021;
            var3 = 16753920;
            break;
         case "MYSTISCH":
            var1 = "MYSTISCHER";
            var2 = 4286945;
            var3 = 11393254;
            break;
         case "GOETTLICH":
            var1 = "GÖTTLICHER";
            var2 = 16777200;
            var3 = 13606911;
            break;
         default:
            var1 = "GEWÖHNLICHER";
            var2 = 2263842;
            var3 = 9498256;
      }

      return CratePreview567.gradient(var1 + " GEWINN!", var2, var3).decorate(TextDecoration.BOLD);
   }
}
