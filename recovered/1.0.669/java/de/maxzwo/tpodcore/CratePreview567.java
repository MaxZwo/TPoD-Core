package de.maxzwo.tpodcore;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class CratePreview567 {
   static String plain(Component var0) {
      return var0 == null ? "" : PlainTextComponentSerializer.plainText().serialize(var0);
   }

   static Component gradient(String var0, int var1, int var2) {
      Object var3 = Component.empty();

      for (int var4 = 0; var4 < var0.length(); var4++) {
         double var5 = (double)var4 / Math.max(1, var0.length() - 1);
         int var7 = (int)Math.round((var1 >> 16 & 0xFF) * (1.0 - var5) + (var2 >> 16 & 0xFF) * var5);
         int var8 = (int)Math.round((var1 >> 8 & 0xFF) * (1.0 - var5) + (var2 >> 8 & 0xFF) * var5);
         int var9 = (int)Math.round((var1 & 0xFF) * (1.0 - var5) + (var2 & 0xFF) * var5);
         var3 = var3.append(Component.text(var0.substring(var4, var4 + 1), TextColor.color(var7, var8, var9)));
      }

      return (Component)var3;
   }

   static Component rarity(String var0) {
      String var1 = var0.toUpperCase(Locale.ROOT).replace("Ö", "OE").replace("Ä", "AE");

      return switch (var1) {
         case "SELTEN" -> gradient("Selten", 1324196, 4286945);
         case "EPISCH" -> gradient("Episch", 8388736, 14315734);
         case "LEGENDAER" -> gradient("Legendär", 16736021, 16753920);
         case "MYSTISCH" -> gradient("Mystisch", 4286945, 11393254);
         case "GOETTLICH" -> gradient("Göttlich", 16777200, 13606911);
         default -> gradient("Gewöhnlich", 2263842, 9498256);
      };
   }

   static Component crateTitle(String var0) {
      return crateTitle(var0, false);
   }

   static Component crateTitle(String var0, boolean var1) {
      String var2 = var0 + " Crate";
      if (var1) {
         var2 = var2.toUpperCase(Locale.ROOT);
      }

      return title(var0, var2);
   }

   static Component title(String var0, String var1) {
      return (Component)(switch (var0.toLowerCase(Locale.ROOT).replace("_crate", "")) {
         case "beginner" -> (TextComponent)((TextComponent)Component.text(var1, TextColor.color(7317214)).decoration(TextDecoration.BOLD, false))
            .decoration(TextDecoration.ITALIC, false);
         case "expert" -> (TextComponent)((TextComponent)Component.text(var1, TextColor.color(10360105)).decoration(TextDecoration.BOLD, false))
            .decoration(TextDecoration.ITALIC, false);
         case "luxus" -> (TextComponent)((TextComponent)Component.text(var1, TextColor.color(9438205)).decoration(TextDecoration.BOLD, false))
            .decoration(TextDecoration.ITALIC, false);
         case "plot" -> (TextComponent)((TextComponent)Component.text(var1, TextColor.color(32768)).decoration(TextDecoration.BOLD, false))
            .decoration(TextDecoration.ITALIC, false);
         case "prestige" -> gradient(var1, 16717312, 16760868).decoration(TextDecoration.BOLD, false).decoration(TextDecoration.ITALIC, false);
         default -> Component.text(var1);
      });
   }

   static String legacyGradient(String var0, int var1, int var2) {
      return LegacyComponentSerializer.builder().character('&').hexColors().build().serialize(gradient(var0, var1, var2));
   }

   static List<String> overviewLore(String var0, int var1) {
      ArrayList var2 = new ArrayList<>(
         List.of(
            " &8• &fSchlüssel im Besitz: " + (var1 == 0 ? "&c" : "&a") + "&o" + var1 + " Stück",
            "",
            " &8• &7&o*Rechtsklick* zur &eGewinnübersicht",
            "",
            " &8[&bⓘ&8] &7&oSchlüssel sind erhältlich durch:",
            "   &8• &bVoteshop &8(&7/voteshop&8)"
         )
      );
      if (!var0.equals("Plot")) {
         var2.add("   &8• &6Questshop &8(&7/questshop&8)");
      }

      if (!var0.equals("Prestige")) {
         var2.add("   &8• " + legacyGradient("Talershop", 14720525, 14921794) + " &8(&7/shop&8)");
      }

      return var2;
   }

   static boolean separator(Component var0) {
      String var1 = plain(var0).strip();
      return !var1.isEmpty() && var1.matches("[-_─━—–]+") || var1.isEmpty() && var0.hasDecoration(TextDecoration.STRIKETHROUGH);
   }

   static List<Component> description(ItemMeta var0) {
      ArrayList var1 = new ArrayList(var0.lore() == null ? List.of() : var0.lore());

      for (int var2 = var1.size() - 1; var2 >= 0; var2--) {
         String var3 = plain((Component)var1.get(var2)).strip();
         if (var3.matches("[⭐⭐]?\\s*Seltenheit:.*")) {
            var1.remove(var2);
            if (var2 > 0 && separator((Component)var1.get(var2 - 1))) {
               var1.remove(var2 - 1);
            }
         }
      }

      while (!var1.isEmpty() && plain((Component)var1.get(var1.size() - 1)).isBlank()) {
         var1.remove(var1.size() - 1);
      }

      return var1;
   }

   static void amountName(ItemMeta var0, Component var1, int var2) {
      if (var2 > 1 && !plain(var1).matches("(?is).*\\[" + var2 + "\\s*x\\]$")) {
         var1 = var1.append(
            ((TextComponent)((TextComponent)((TextComponent)Component.text(" [", NamedTextColor.DARK_GRAY)
                        .append(Component.text(var2 + "x", NamedTextColor.GRAY)))
                     .append(Component.text("]", NamedTextColor.DARK_GRAY)))
                  .decoration(TextDecoration.BOLD, false))
               .decoration(TextDecoration.OBFUSCATED, false)
         );
      }

      var0.displayName(var1.decoration(TextDecoration.ITALIC, false));
   }

   static String money(double var0) {
      NumberFormat var2 = NumberFormat.getNumberInstance(Locale.GERMANY);
      var2.setMaximumFractionDigits(2);
      return var2.format(var0);
   }

   public static ItemStack item(Player var0, CrateEngine556.Reward var1) throws Exception {
      boolean var2 = !var1.keys.isEmpty() && var1.items.isEmpty() && var1.coins == 0.0;
      boolean var3 = var1.coins > 0.0 && var1.items.isEmpty() && var1.keys.isEmpty();
      List var5 = new ArrayList();
      ItemStack var4;
      if (var2) {
         Entry var6 = var1.keys.entrySet().iterator().next();
         String var7 = (String)var6.getKey();
         int var8 = (Integer)var6.getValue();
         var4 = Crates555.crateItem(var0, var7, Crates555.color(var7) + var7 + " Crate", List.of());
         var4.setAmount(Math.max(1, Math.min(64, var8)));
         ItemMeta var9 = var4.getItemMeta();
         amountName(var9, crateTitle(var7), var8);
         var4.setItemMeta(var9);
         var5.add(Crates555.text(var8 == 1 ? " &8[&bⓘ&8] &7Die Crate wird sofort auf dein" : " &8[&bⓘ&8] &7Die Crates werden sofort auf dein"));
         var5.add(Crates555.text("    &b/crate &7Konto gutgeschrieben."));
         if (var1.keys.size() > 1) {
            for (Entry var11 : var1.keys.entrySet()) {
               var5.add(Crates555.text("    " + Crates555.color((String)var11.getKey()) + var11.getValue() + "x " + (String)var11.getKey() + " Crate"));
            }
         }
      } else if (var3) {
         var4 = Crates555.item(MenuSkin557.active(var0) ? "PAPER" : "GOLD_INGOT", "&e" + money(var1.coins) + " ⛂", List.of());
         ItemMeta var12 = var4.getItemMeta();
         var12.displayName(Crates555.text("&e" + money(var1.coins) + " ⛂"));
         if (MenuSkin557.active(var0)) {
            String var15 = var1.coins < 10000.0 ? "small" : (var1.coins < 100000.0 ? "medium" : "large");
            var12.setItemModel(NamespacedKey.minecraft("tpod/crate/" + var15 + "_coins"));
         }

         var4.setItemMeta(var12);
         var5.add(Crates555.text(" &bⓘ &7Die &e⛂ &7werden sofort auf dein"));
         var5.add(Crates555.text("     &b/money &7Konto gutgeschrieben."));
      } else {
         var4 = var1.display.clone();
         ItemMeta var13 = var4.getItemMeta();
         var5 = description(var13);
         Component var16 = var13.displayName() == null ? Crates555.text("&f" + GermanItems563.name(var4)) : var13.displayName();
         amountName(var13, var16, var4.getAmount());
         var4.setItemMeta(var13);
      }

      var5.add(
         ((TextComponent)Component.text("                     ", NamedTextColor.DARK_GRAY).decorate(TextDecoration.STRIKETHROUGH))
            .decoration(TextDecoration.ITALIC, false)
      );
      var5.add(Crates555.text(" &e⭐ &fSeltenheit: ").append(rarity(var1.rarity)).decoration(TextDecoration.ITALIC, false));
      ItemMeta var14 = var4.getItemMeta();
      var14.lore(var5);
      String var17 = BeginnerItems577.kind(var4);
      String var18 = (String)var14.getPersistentDataContainer().getOrDefault(new NamespacedKey("specialitems", "utility_type"), PersistentDataType.STRING, "");
      if (var17.equals("soulbound_book")
         || var14.getPersistentDataContainer().has(new NamespacedKey("specialitems", "soulbound_book"), PersistentDataType.BYTE)) {
         var14.displayName(Crates555.text("&eVerzaubertes Buch &8[&eSeelengebunden&8]"));
      }

      if (var17.equals("crate_magnet") || Set.of("barrier", "frame", "light").contains(var18)) {
         var14.setEnchantmentGlintOverride(true);
      }

      var4.setItemMeta(var14);
      return var4;
   }
}
