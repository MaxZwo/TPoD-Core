package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class Catalog589 {
   static final List<String> XP = List.of("xp_tiny", "xp_small", "xp_medium", "xp_large", "xp_huge");
   static final List<String> CITY = List.of(
      "beginner_crate", "expert_crate", "luxus_crate", "head_choice", "repair_stone", "own_hologram", "xp_tiny", "xp_small", "xp_medium", "xp_large", "xp_huge"
   );

   static boolean excluded(String var0) {
      return Set.of("random_pet", "booster_bomb", "luxury_trident", "xp_bottle", "tp-taler", "moebeltokens").contains(var0) || XP.contains(var0);
   }

   static String kind(ItemStack var0) {
      String var1 = BeginnerItems577.kind(var0);
      return var1.isEmpty() ? SpecialRewards576.kind(var0) : var1;
   }

   static List<Catalog589.Entry> entries(String var0, int var1) throws Exception {
      if (var0.equalsIgnoreCase("special") && var1 == 1) {
         ArrayList var10 = new ArrayList();

         for (String var12 : CITY) {
            var10.add(new Catalog589.Entry(var12, item(var12), ""));
         }

         return var10;
      } else if (var0.equalsIgnoreCase("crate") && var1 >= 1 && var1 <= 5) {
         String var2 = Crates555.TYPES[var1 - 1];
         CrateEngine556.Type var3 = CrateEngine556.type(var2);
         if (var3 == null) {
            return List.of();
         }

         ArrayList var4 = new ArrayList();
         HashSet var5 = new HashSet();

         for (CrateEngine556.Reward var7 : var3.rewards) {
            String var8 = kind(var7.display);
            if ((var1 != 1 || !Set.of("head_choice", "repair_stone", "own_hologram").contains(var8))
               && (var1 != 3 || !var8.equals("own_hologram"))
               && !var8.isEmpty()
               && !excluded(var8)
               && (Set.of("head_choice", "repair_stone", "own_hologram").contains(var8) || CrateCatalog584.IDS.contains(var8))
               && var5.add(var8)) {
               ItemStack var9 = var7.display.clone();
               var9.setAmount(1);
               var4.add(new Catalog589.Entry(var8, ItemText584.normalize(var9), var7.rarity));
            }
         }

         if (var4.size() > 27) {
            throw new IllegalStateException("Mehr als 27 Spezialitems in " + var2 + "; Katalog muss erweitert werden.");
         } else {
            return var4;
         }
      } else {
         return List.of();
      }
   }

   static ItemStack item(String var0) throws Exception {
      if (var0.endsWith("_crate")) {
         String var1 = var0.substring(0, var0.length() - 6);
         var1 = Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
         return CrateEngine556.physical(var1, 1);
      } else {
         return BeginnerItems577.create(var0);
      }
   }

   static ItemStack logo(String var0) throws Exception {
      ItemStack var1 = new ItemStack(Material.PAPER);
      ItemMeta var2 = var1.getItemMeta();
      var2.displayName(CratePreview567.crateTitle(var0).decoration(TextDecoration.ITALIC, false));
      var2.lore(
         List.of(
            SpecialRewards576.text("&8► &fDiese Kategorie zeigt die ")
               .append(CratePreview567.crateTitle(var0).decoration(TextDecoration.ITALIC, false))
               .append(SpecialRewards576.text(" &fItems."))
         )
      );
      var2.setItemModel(NamespacedKey.minecraft("tpod/vote/" + var0.toLowerCase(Locale.ROOT) + "_crate"));
      var1.setItemMeta(var2);
      return var1;
   }

   public static void fill(Inventory var0, String var1, int var2) {
      try {
         ItemStack var3 = logo("Beginner");
         ItemMeta var4 = var3.getItemMeta();
         var4.displayName(SpecialRewards576.text("&6&lCrate-Kategorie"));
         var3.setItemMeta(var4);
         var0.setItem(7, var3);
         var0.setItem(8, BeginnerItems577.named("COMMAND_BLOCK", "&6&lCityBuild"));
         if (var1.equalsIgnoreCase("crate") || var1.equalsIgnoreCase("special") && var2 == 1) {
            for (int var5 = 18; var5 < 45; var5++) {
               var0.setItem(var5, null);
            }

            if (var1.equalsIgnoreCase("crate")) {
               var0.setItem(13, logo(Crates555.TYPES[var2 - 1]));
            }

            List var8 = entries(var1, var2);

            for (int var6 = 0; var6 < var8.size(); var6++) {
               var0.setItem(18 + var6, ((Catalog589.Entry)var8.get(var6)).item.clone());
            }
         }
      } catch (Exception var7) {
         throw new IllegalStateException("Spezialitem-Katalog", var7);
      }

      ItemText584.inventory(var0);
   }

   public static Component title(Component var0, Player var1, String var2, int var3) {
      Component var4 = MenuSkin557.label(SpecialRewards576.text("&6&lSpezialitems"));
      if (MenuSkin557.active(var1) && var2.equalsIgnoreCase("crate")) {
         try {
            Component var5 = MenuSkin557.space(-8);
            List var6 = entries(var2, var3);

            for (int var7 = 0; var7 < var6.size(); var7++) {
               Catalog589.Entry var8 = (Catalog589.Entry)var6.get(var7);
               if (!var8.rarity.isBlank()) {
                  int var9 = 8 + var7 % 9 * 18;
                  int var10 = 2 + var7 / 9;
                  int var11 = RaritySurface578.color(var8.rarity);
                  var5 = var5.append(MenuSkin557.space(var9))
                     .append(Component.text(Character.toString((char)(61952 + var10 * 8 + var11)), NamedTextColor.WHITE).font(MenuSkin557.FONT))
                     .append(MenuSkin557.space(-var9 - 17));
               }
            }

            return var5.append(MenuSkin557.space(8)).append(var4);
         } catch (Exception var12) {
            return var4;
         }
      } else {
         return var4;
      }
   }

   public static void navigation(Inventory var0, int var1) throws Exception {
      int var2 = CrateCatalog584.pages(var0);

      for (boolean var4 : List.of(false, true)) {
         boolean var5 = var4 ? var1 < var2 : var1 > 1;
         ItemStack var6 = BeginnerItems577.named("PAPER", (var5 ? "&8" : "&c&m") + (var4 ? "»" : "«"));
         ItemMeta var7 = var6.getItemMeta();
         var7.setItemModel(NamespacedKey.minecraft("tpod/gui/crate_arrow_" + (var4 ? "right" : "left") + (var5 ? "" : "_disabled")));
         var7.setHideTooltip(false);
         var6.setItemMeta(var7);
         var0.setItem(var4 ? 53 : 45, var6);
      }
   }

   static boolean give(Player var0, String[] var1) throws Exception {
      if (var1.length == 0) {
         return false;
      }

      int var2 = var1[0].equalsIgnoreCase("give") ? 1 : 0;
      if (var1.length <= var2) {
         var0.sendMessage(SpecialRewards576.text("&cBenutze: /specialitem give <Item> [Anzahl]"));
         return true;
      }

      String var3 = var1[var2].toLowerCase(Locale.ROOT);
      if (!ids().contains(var3)) {
         if (var2 == 0) {
            return false;
         }

         var0.sendMessage(SpecialRewards576.text("&cDieses Spezialitem existiert nicht."));
         return true;
      } else {
         int var4 = 1;

         try {
            if (var1.length > var2 + 1) {
               var4 = Integer.parseInt(var1[var2 + 1]);
            }

            if (var4 < 1 || var4 > 64 || var1.length > var2 + 2) {
               throw new NumberFormatException();
            }
         } catch (NumberFormatException var10) {
            var0.sendMessage(SpecialRewards576.text("&cBitte gib eine Anzahl von 1 bis 64 an."));
            return true;
         }

         ItemStack var5 = item(var3);
         ArrayList var6 = new ArrayList();
         int var7 = var4;

         while (var7 > 0) {
            int var8 = Math.min(var7, var5.getMaxStackSize());
            ItemStack var9 = var5.clone();
            var9.setAmount(var8);
            var6.add(var9);
            var7 -= var8;
         }

         if (!Crates555.room(var0, var6)) {
            SpecialRewards576.no(var0);
            var0.sendMessage(SpecialRewards576.text("&cDu hast nicht genügend Platz in deinem Inventar."));
            return true;
         } else {
            var0.getInventory().addItem(var6.toArray(ItemStack[]::new));
            var0.saveData();
            return true;
         }
      }
   }

   static List<String> ids() {
      LinkedHashSet var0 = new LinkedHashSet<>(CITY);
      var0.addAll(CrateCatalog584.IDS);
      var0.addAll(List.of("head_choice", "repair_stone", "own_hologram", "portal_frame"));
      var0.removeIf(Catalog589::excluded);
      var0.addAll(XP);
      return var0.stream().sorted().toList();
   }

   static List<String> complete(CommandSender var0, String[] var1) {
      if (var0 instanceof Player var2 && SpecialSystems573.catalogPermission(var2, "")) {
         int var3 = var1.length == 2 && var1[0].equalsIgnoreCase("give") ? 1 : 0;
         if (var1.length != var3 + 1) {
            return List.of();
         }

         String var4 = var1[var3].toLowerCase(Locale.ROOT);
         ArrayList var5 = new ArrayList<>(ids());
         if (var3 == 0) {
            var5.add("give");
         }

         return var5.stream().filter(var1x -> var1x.startsWith(var4)).sorted().toList();
      } else {
         return List.of();
      }
   }

   record Entry(String id, ItemStack item, String rarity) {
   }
}
