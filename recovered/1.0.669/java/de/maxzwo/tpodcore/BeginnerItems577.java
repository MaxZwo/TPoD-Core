package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.special.crate.CrateItemFactory;
import de.maxzwo.tpodcore.special.specialitem.SpecialItemFactory;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.ShulkerBox;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class BeginnerItems577 {
   static final NamespacedKey KEY = new NamespacedKey("tpodcore", "beginner_item");
   static final NamespacedKey XP = new NamespacedKey("tpodcore", "bottle_xp");
   static final NamespacedKey STYLE = new NamespacedKey("tpodcore", "beginner_style");

   static String kind(ItemStack var0) {
      return var0 != null && var0.hasItemMeta() ? (String)var0.getItemMeta().getPersistentDataContainer().getOrDefault(KEY, PersistentDataType.STRING, "") : "";
   }

   static String gradient(String var0, int var1, int var2) {
      return CratePreview567.legacyGradient(var0, var1, var2);
   }

   static String gradient(String var0, int... var1) {
      StringBuilder var2 = new StringBuilder();

      for (int var3 = 0; var3 < var0.length(); var3++) {
         double var4 = (double)var3 / Math.max(1, var0.length() - 1) * (var1.length - 1);
         int var6 = Math.min(var1.length - 2, (int)var4);
         double var7 = var4 - var6;
         int var9 = var1[var6];
         int var10 = var1[var6 + 1];
         int var11 = (int)Math.round((var9 >> 16 & 0xFF) * (1.0 - var7) + (var10 >> 16 & 0xFF) * var7);
         int var12 = (int)Math.round((var9 >> 8 & 0xFF) * (1.0 - var7) + (var10 >> 8 & 0xFF) * var7);
         int var13 = (int)Math.round((var9 & 0xFF) * (1.0 - var7) + (var10 & 0xFF) * var7);
         var2.append(String.format("&#%02X%02X%02X", var11, var12, var13)).append(var0.charAt(var3));
      }

      return var2.toString();
   }

   static ItemStack named(String var0, String var1, String... var2) {
      Material var3 = Material.matchMaterial(var0);
      if (var3 == null) {
         throw new IllegalArgumentException("Dieses Material fehlt auf der Serverversion: " + var0);
      } else {
         return SpecialRewards576.item(var3, var1, List.of(var2));
      }
   }

   static ItemStack tag(ItemStack var0, String var1) {
      if (var0.hasItemMeta()) {
         ItemMeta var2 = var0.getItemMeta();
         ItemText584.name(var2, var2.displayName());
         var0.setItemMeta(var2);
      }

      ItemMeta var3 = var0.getItemMeta();
      var3.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, var1);
      var3.getPersistentDataContainer().set(STYLE, PersistentDataType.INTEGER, 589);
      var0.setItemMeta(var3);
      return ContentFix654.glow(var0);
   }

   static ItemStack enchant(ItemStack var0, Enchantment var1, int var2) {
      var0.addUnsafeEnchantment(var1, var2);
      return var0;
   }

   static ItemStack model(ItemStack var0, String var1) {
      ItemMeta var2 = var0.getItemMeta();
      var2.setItemModel(NamespacedKey.minecraft("tpod/special/" + var1));
      var0.setItemMeta(var2);
      return var0;
   }

   static ItemStack bottle(int var0, String var1) {
      ItemStack var2 = named(
         "HONEY_BOTTLE",
         gradient(var1 + " Flasche voller Wissen", 5581440, 13369565),
         "&8▸ &fDieser exquisite Honig",
         "  &fverleiht eine " + gradient("Menge Wissen", 5581440, 13369565) + "&f!",
         "",
         "&b&lⓘ&r &fBeim Trinken erhältst du",
         "    &e" + CratePreview567.money(var0) + " Erfahrungspunkte&f.",
         "",
         "&8• &5&oCheers!"
      );
      ItemMeta var3 = var2.getItemMeta();
      var3.setEnchantmentGlintOverride(true);
      var3.getPersistentDataContainer().set(XP, PersistentDataType.INTEGER, var0);
      var2.setItemMeta(var3);
      return tag(var2, "xp_bottle");
   }

   public static ItemStack create(String var0) throws Exception {
      if ("minime_skin_choice".equals(var0)) {
         return MiniSkin625.item();
      }

      if (LuxuryItems582.IDS.contains(var0)) {
         return LuxuryItems582.create(var0);
      }

      if (ExpertItems580.IDS.contains(var0)) {
         return ExpertItems580.create(var0);
      }

      if (Set.of("head_choice", "repair_stone", "own_hologram").contains(var0)) {
         return SpecialRewards576.create(var0);
      }

      ItemStack var1;
      switch (var0) {
         case "xp_tiny":
            return bottle(250, "Winzige");
         case "xp_small":
            return bottle(750, "Kleine");
         case "xp_medium":
            return bottle(1500, "Mittlere");
         case "xp_large":
            return bottle(3000, "Große");
         case "xp_huge":
            return bottle(6000, "Gigantische");
         case "sulfur_cube":
            var1 = named("SULFUR_CUBE_BUCKET", gradient("Schwefelix", 13029575, 12961671, 7622713));
            break;
         case "resin_box":
            var1 = named("ORANGE_SHULKER_BOX", gradient("KnarzHarzBox", 11154176, 15641109, 16767919));
            BlockStateMeta var4 = (BlockStateMeta)var1.getItemMeta();
            ShulkerBox var5 = (ShulkerBox)var4.getBlockState();
            int var6 = 0;

            for (int var13 = 0; var13 < 3; var13++) {
               var5.getInventory().setItem(var6++, new ItemStack(Material.PALE_OAK_LOG, 64));
            }

            for (String var15 : List.of(
               "RESIN_BRICKS",
               "CHISELED_RESIN_BRICKS",
               "RESIN_BLOCK",
               "RESIN_BRICK_STAIRS",
               "RESIN_BRICK_SLAB",
               "RESIN_CLUMP",
               "RESIN_BRICK_WALL",
               "RESIN_BRICK"
            )) {
               var5.getInventory().setItem(var6++, new ItemStack(Material.valueOf(var15), 16));
            }

            var5.getInventory().setItem(var6, new ItemStack(Material.CREAKING_HEART));
            var4.setBlockState(var5);
            var1.setItemMeta(var4);
            break;
         case "bob":
            var1 = named("VILLAGER_SPAWN_EGG", "&6Bob");
            break;
         case "piglin_pants":
            var1 = named("GOLDEN_LEGGINGS", "&#D64B0FPiglin &#D6BB0FCargohose");
            enchant(var1, Enchantment.PROTECTION, 5);
            enchant(var1, Enchantment.FIRE_PROTECTION, 5);
            enchant(var1, Enchantment.UNBREAKING, 7);
            break;
         case "magnet_boots":
            var1 = named(
               "IRON_BOOTS",
               gradient("Magnet", 11141120, 1638400) + gradient("schuhe", 25, 170),
               "",
               "&8▸ &4Höhenangst? &1Kein Problem!",
               "",
               "&b&lⓘ&r &fDiese Schuhe gewähren Immunität",
               "    &fgegen den &bSchwebekraft Effekt",
               "    &fvon &dShulkern&f."
            );
            enchant(var1, Enchantment.PROTECTION, 5);
            enchant(var1, Enchantment.FEATHER_FALLING, 5);
            break;
         case "quartz_hunter":
            var1 = named(
               "IRON_PICKAXE",
               "&4&kG &r&f&lQuarzHunter &4&kG",
               "",
               "&8▸ &fBeim Abbauen von &cQuarzerzen",
               "  &fdroppen &c1–7 Quarz&f.",
               "",
               "&8• &7&oFunktioniert nur im &c&oNether&7&o."
            );
            enchant(var1, Enchantment.FORTUNE, 3);
            enchant(var1, Enchantment.UNBREAKING, 3);
            break;
         case "measure":
            var1 = named(
               "PAPER",
               gradient("Maßband", 16711680, 16777215, 16777215),
               "",
               "&8▸ &fMit dem Maßband lassen sich",
               "  &fzwei &aPositionen &füber einen",
               "  &fLinks- und Rechtsklick markieren.",
               "",
               "&8▸ &fDanach zeigt das Item die &eMaße",
               "  &fan und markiert den &eMittelpunkt&f.",
               "",
               "&8• &bZurücksetzen: &e'Sneak-Rechtsklick'"
            );
            ItemMeta var7 = var1.getItemMeta();
            var7.setItemModel(NamespacedKey.minecraft("compass"));
            var7.setEnchantmentGlintOverride(true);
            var1.setItemMeta(var7);
            break;
         case "diamond_digger":
            var1 = new CrateItemFactory((TPoDCore419)SpecialRewards576.plugin).createDiamondGraeber9000();
            break;
         case "diamond_cap":
            var1 = new CrateItemFactory((TPoDCore419)SpecialRewards576.plugin).createDiamondCap();
            break;
         case "glowstone_hunter":
            var1 = named(
               "IRON_PICKAXE",
               "&4&kG &r&e&lGlowstoneHunter &4&kG",
               "",
               "&8► &fDiese Spitzhacke baut &eGlowstone",
               "  &fsofort als Block ab! &7&o(Zusätzlich",
               "  &7&olandet dieser direkt im Inventar)"
            );
            enchant(var1, Enchantment.UNBREAKING, 3);
            break;
         case "portal_frame":
            var1 = named("END_PORTAL_FRAME", "&5Endportalrahmen");
            break;
         case "disco_boots":
         case "disco_helmet":
            var1 = named(
               var0.endsWith("boots") ? "LEATHER_BOOTS" : "LEATHER_HELMET",
               "&f&kG &r&6&l[&b&lD&d&li&c&ls&e&lc&a&lo&6&l] &1&l" + (var0.endsWith("boots") ? "Schuhe" : "Hut") + " &r&f&kG",
               "",
               "&8▸ &fDiese Rüstung wechselt",
               "  &fstetig ihre &dF&ba&cr&eb&ae&f!"
            );
            enchant(var1, Enchantment.UNBREAKING, 5);
            break;
         case "infinite_milk":
            var1 = named(
               "MILK_BUCKET",
               gradient("Unendlicher Milcheimer", 16777215, 16770476),
               "&8► &fLässt sich &9unendlich &foft trinken!",
               "",
               "&8• &7Abklingzeit: &e60 Sekunden"
            );
            ItemMeta var8 = var1.getItemMeta();
            var8.setEnchantmentGlintOverride(true);
            var1.setItemMeta(var8);
            break;
         case "night_helmet":
            var1 = named(
               "NETHERITE_HELMET",
               gradient("Nachtsicht", 65280, 21760) + gradient("gerät", 4473924, 7829367),
               "",
               "&8▸ &fDieser Helm gibt permanente",
               "  &9Nachtsicht&f, während er",
               "  &fgetragen wird."
            );
            enchant(var1, Enchantment.UNBREAKING, 4);
            break;
         case "netherite_hunter":
            var1 = named("NETHERITE_PICKAXE", "&6&kG &r" + gradient("NetheriteHunter", 4206656, 8412757) + " &6&kG");
            enchant(var1, Enchantment.FORTUNE, 3);
            enchant(var1, Enchantment.EFFICIENCY, 6);
            enchant(var1, Enchantment.UNBREAKING, 4);
            enchant(var1, Enchantment.MENDING, 1);
            var1 = new SpecialItemFactory((TPoDCore419)SpecialRewards576.plugin).applySoulbound(var1);
            break;
         case "photon_collector":
         case "chainsaw":
            boolean var9 = var0.equals("photon_collector");
            var1 = named(
               "PAPER",
               var9 ? gradient("Photonensammler", 16763904, 2236962) : gradient("Kettensäge", 11781320, 16738878, 8329995),
               "",
               var9 ? "&8▸ &fMit diesem Sammler lassen" : "&8▸ &fMit dieser Kettensäge",
               var9 ? "  &fsich jegliche &bleuchtenden &fBlöcke" : "  &flässt sich jegliches &aHolz",
               "  &esofort &fabbauen! Außerdem",
               var9 ? "  &fist er &cunzerstörbar&f." : "  &fist sie &cunzerstörbar&f.",
               "  &7&o(Zusätzlich landen diese direkt",
               "  &7&oim Inventar)",
               "",
               "&8▸ &f&oNur in der &a&oPlotwelt &f&overwendbar!"
            );
            enchant(var1, Enchantment.SILK_TOUCH, 1);
            ItemMeta var10 = var1.getItemMeta();
            var10.setUnbreakable(true);
            var1.setItemMeta(var10);
            model(var1, var9 ? "photon_collector" : "chainsaw");
            break;
         default:
            throw new IllegalArgumentException("Unbekanntes Beginner-Item: " + var0);
      }

      if (Set.of(
            "piglin_pants",
            "night_helmet",
            "sulfur_cube",
            "resin_box",
            "measure",
            "magnet_boots",
            "netherite_hunter",
            "photon_collector",
            "chainsaw",
            "disco_boots",
            "disco_helmet"
         )
         .contains(var0)) {
         ItemMeta var12 = var1.getItemMeta();
         var12.displayName(var12.displayName().decorate(TextDecoration.BOLD));
         var1.setItemMeta(var12);
      }

      return tag(var1, var0);
   }

   static ItemStack currency(String var0, int var1) throws Exception {
      boolean var2 = var0.equals("moebeltokens");
      String[] var3 = var2
         ? new String[]{
            "&b&lⓘ&r &7Die Möbeltokens werden sofort auf",
            "    &7dein &b/furniture &7Konto gutgeschrieben.",
            "",
            "&8▸ &7Möbeltokens können für Möbel im",
            "  &b'/warp Möbelhaus' &7ausgegeben werden."
         }
         : new String[]{"&bⓘ &7Die TP-Taler werden sofort auf", "    &7dein &b/shop &7Konto gutgeschrieben."};
      ItemStack var4 = named("PAPER", (var2 ? "&#5645BC" : "&e") + var1 + (var2 ? " Möbeltokens" : " TP-Taler"), var3);
      ItemMeta var5 = var4.getItemMeta();
      var5.setItemModel(NamespacedKey.minecraft(var2 ? "tpod/vote/furniture_tokens" : "tpod/special/tp_taler"));
      var4.setItemMeta(var5);
      return var4;
   }
}
