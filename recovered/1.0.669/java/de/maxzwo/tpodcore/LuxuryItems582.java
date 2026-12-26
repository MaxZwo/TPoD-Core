package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.special.specialitem.SpecialItemFactory;
import de.maxzwo.tpodcore.special.utility.UtilityItemFactory;
import java.util.Set;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.block.ShulkerBox;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

final class LuxuryItems582 {
   static final Set<String> IDS = Set.of(
      "campfire_box",
      "bella",
      "water_sponge",
      "kupernicus",
      "luxury_trident",
      "obsidian_shears",
      "baby_milk",
      "trial_box",
      "display_case",
      "emerald_rod",
      "emerald_hoe",
      "emerald_axe",
      "emerald_pickaxe",
      "emerald_crossbow",
      "emerald_bow",
      "emerald_sword",
      "curse_remover",
      "booster_bomb",
      "soulbound_book",
      "light_dust",
      "barrier_glass",
      "frame_wand",
      "disco_chestplate",
      "wind_boots",
      "soul_totem",
      "mining_drill",
      "random_pet"
   );

   static ItemStack create(String var0) throws Exception {
      SpecialItemFactory var1 = new SpecialItemFactory((TPoDCore419)SpecialRewards576.plugin);
      UtilityItemFactory var2 = new UtilityItemFactory((TPoDCore419)SpecialRewards576.plugin);
      ItemStack var3;
      switch (var0) {
         case "campfire_box":
            var3 = BeginnerItems577.named("RED_SHULKER_BOX", BeginnerItems577.gradient("Lagerfeuerkiste", 10902566, 15571506, 13058862));
            box(
               var3,
               new String[]{
                  "GOLDEN_APPLE",
                  "BREAD",
                  "LANTERN",
                  "WHEAT",
                  "COOKED_BEEF",
                  "WHEAT",
                  "LANTERN",
                  "COBBLESTONE_WALL",
                  "COBBLESTONE_WALL",
                  "CHARCOAL",
                  "CAKE",
                  "BARREL",
                  "BOWL",
                  "CAMPFIRE",
                  "PUMPKIN_PIE",
                  "BARREL",
                  "OAK_FENCE_GATE",
                  "COBBLESTONE_WALL",
                  "GLASS_BOTTLE",
                  "BAKED_POTATO",
                  "LANTERN",
                  "WHEAT",
                  "GOLD_INGOT",
                  "WHEAT",
                  "LANTERN",
                  "COBBLESTONE_WALL",
                  "COBBLESTONE_WALL"
               },
               new int[]{1, 5, 4, 2, 2, 2, 4, 12, 12, 1, 1, 2, 2, 2, 2, 2, 2, 12, 1, 10, 4, 2, 2, 2, 4, 12, 12}
            );
            break;
         case "bella":
            var3 = BeginnerItems577.named("HORSE_SPAWN_EGG", BeginnerItems577.gradient("Bella", 14116248, 13631685));
            break;
         case "water_sponge":
            var3 = BeginnerItems577.named(
               "SPONGE",
               BeginnerItems577.gradient("XXL", 13701410, 10878976) + " " + BeginnerItems577.gradient("Schwamm", 16251441, 8027429),
               "&8▸ &fKann platziert werden und",
               "  &fentfernt in einem &9großen",
               "  &9Umkreis &fsämtliches &1Wasser&f.",
               "",
               "&8▸ &fKurz danach &edespawnt &fer."
            );
            break;
         case "kupernicus":
            var3 = BeginnerItems577.named("COPPER_GOLEM_STATUE", BeginnerItems577.gradient("Kupernicus", 14196859, 8145446));
            break;
         case "luxury_trident":
            var3 = BeginnerItems577.named("TRIDENT", "&fDreizack");
            break;
         case "obsidian_shears":
            var3 = BeginnerItems577.named("SHEARS", "&5Obsidianschere");
            BeginnerItems577.enchant(var3, Enchantment.VANISHING_CURSE, 1);
            BeginnerItems577.enchant(var3, Enchantment.UNBREAKING, 10);
            break;
         case "baby_milk":
            var3 = BeginnerItems577.named(
               "MILK_BUCKET",
               BeginnerItems577.gradient("Baby-Milch", 15655606, 12100459),
               "&8▸ &fBei Verwendung auf ein &aTier",
               "  &fwird dieses permanent in seine",
               "  " + BeginnerItems577.gradient("Baby Form", 15655606, 12100459) + " &fverwandelt."
            );
            break;
         case "trial_box":
            var3 = BeginnerItems577.named("CYAN_SHULKER_BOX", BeginnerItems577.gradient("Box der Prüfungen", 7394995, 7589026, 14891616));
            BlockStateMeta var6 = (BlockStateMeta)var3.getItemMeta();
            ShulkerBox var7 = (ShulkerBox)var6.getBlockState();
            String[] var8 = new String[]{
               "COPPER_BLOCK",
               "CUT_COPPER_STAIRS",
               null,
               "TRIAL_KEY",
               "TRIAL_KEY",
               "TRIAL_KEY",
               null,
               "CUT_COPPER_SLAB",
               "CHISELED_COPPER",
               null,
               null,
               "WIND_CHARGE",
               "BREEZE_ROD",
               "OMINOUS_BOTTLE",
               "BREEZE_ROD",
               "WIND_CHARGE",
               null,
               null,
               "OXIDIZED_COPPER_GRATE",
               "COPPER_TRAPDOOR",
               null,
               "OMINOUS_TRIAL_KEY",
               "OMINOUS_TRIAL_KEY",
               "OMINOUS_TRIAL_KEY",
               null,
               "COPPER_INGOT",
               "CUT_COPPER"
            };

            for (int var14 = 0; var14 < 27; var14++) {
               if (var8[var14] != null) {
                  ItemStack var15 = new ItemStack(Material.valueOf(var8[var14]), Set.of(3, 4, 5, 12, 13, 14, 21, 22, 23).contains(var14) ? 1 : 16);
                  var7.getInventory().setItem(var14, var15);
               }
            }

            var6.setBlockState(var7);
            var3.setItemMeta(var6);
            break;
         case "display_case":
            var3 = BeginnerItems577.named(
               "PAPER",
               BeginnerItems577.gradient("Vitrine", 11561784, 14077878),
               "&8▸ &fDiese Vitrine lässt sich",
               "  &aplatzieren&f. Danach kann ein",
               "  &fbeliebiges Item hineingelegt",
               "  &fwerden. Andere Spieler können",
               "  &fdas Item zusammen mit der",
               "  &fLore &einspezieren&f.",
               "",
               "&8▸ &bAngezeigtes Item ändern: &e'Sneak-Linksklick'"
            );
            BeginnerItems577.model(var3, "display_case");
            break;
         case "emerald_rod":
            var3 = var1.createEmeraldFishingRod();
            break;
         case "emerald_hoe":
            var3 = var1.createEmeraldHoe();
            break;
         case "emerald_axe":
            var3 = var1.createEmeraldAxe();
            break;
         case "emerald_pickaxe":
            var3 = var1.createEmeraldPickaxe();
            break;
         case "emerald_bow":
            var3 = var1.createEmeraldBow();
            break;
         case "emerald_sword":
            var3 = var1.createEmeraldSword();
            break;
         case "emerald_crossbow":
            var3 = var1.createEmeraldBow();
            var3.setType(Material.CROSSBOW);
            ItemMeta var9 = var3.getItemMeta();
            var9.displayName(SpecialRewards576.text("&a&kGG &r&6&l[&a&lSmaragdgrün&6&l] &a&lArmbrust &r&a&kGG"));
            var9.lore(
               var9.lore()
                  .stream()
                  .map(var0x -> var0x.replaceText((TextReplacementConfig)TextReplacementConfig.builder().matchLiteral("Bogen").replacement("Armbrust").build()))
                  .toList()
            );
            var9.getPersistentDataContainer().set(new NamespacedKey("specialitems", "emerald_tool"), PersistentDataType.STRING, "bow");
            var3.setItemMeta(var9);
            var3.removeEnchantment(Enchantment.POWER);
            BeginnerItems577.enchant(var3, Enchantment.QUICK_CHARGE, 3);
            break;
         case "curse_remover":
            var3 = BeginnerItems577.named(
               "RABBIT_FOOT",
               BeginnerItems577.gradient("Fluchentferner", 9898815, 12687973),
               "&8▸ &fMit diesem Item kannst du einen",
               "  &5Fluch &feines anderen Items",
               "  &fim &eAmboss &fentfernen!"
            );
            break;
         case "booster_bomb":
            var3 = BeginnerItems577.named(
               "TNT",
               BeginnerItems577.gradient("Booster", 15955051, 13220961) + " " + BeginnerItems577.gradient("Bombe", 8177448, 4511387),
               "&bⓘ &7Die Booster-Bombe wird sofort auf",
               "    &7dein &b/booster &7Konto gutgeschrieben."
            );
            break;
         case "soulbound_book":
            var3 = var1.createSoulboundBook();
            ItemMeta var10 = var3.getItemMeta();
            var10.displayName(null);
            var3.setItemMeta(var10);
            break;
         case "light_dust":
            var3 = var2.createLightDust();
            break;
         case "barrier_glass":
            var3 = var2.createBarrierGlass();
            break;
         case "frame_wand":
            var3 = var2.createItemFrameWand();
            break;
         case "disco_chestplate":
            var3 = BeginnerItems577.named(
               "LEATHER_CHESTPLATE",
               "&f&kG &r&6&l[&b&lD&d&li&c&ls&e&lc&a&lo&6&l] &1&lHemd &r&f&kG",
               "",
               "&8▸ &fDiese Rüstung wechselt",
               "  &fstetig ihre &dF&ba&cr&eb&ae&f!"
            );
            BeginnerItems577.enchant(var3, Enchantment.UNBREAKING, 5);
            break;
         case "wind_boots":
            var3 = BeginnerItems577.named(
               "NETHERITE_BOOTS",
               BeginnerItems577.gradient("Windschuhe", 15261128, 10722196),
               "",
               "&8▸ &fMit diesen Schuhen kannst",
               "  &fdu einen &9Doppelsprung",
               "  &fausführen!",
               "",
               "&8▸ &7Abklingzeit: &e20 Sekunden"
            );
            BeginnerItems577.enchant(var3, Enchantment.FEATHER_FALLING, 5);
            ItemMeta var11 = var3.getItemMeta();
            var11.displayName(var11.displayName().decorate(TextDecoration.BOLD));
            var3.setItemMeta(var11);
            break;
         case "soul_totem":
            var3 = BeginnerItems577.named(
               "TOTEM_OF_UNDYING",
               BeginnerItems577.gradient("Seelentotem", 3205541, 15395278),
               "&8▸ &fDieses Totem funktioniert wie",
               "  &fein normales Totem, jedoch",
               "  &eaktiviert &fes sich auch, wenn",
               "  &fes sich im &6Inventar &fbefindet.",
               "",
               "&8▸ &fNach Aktivierung wird",
               "  &fdas Totem &czerstört&f."
            );
            BeginnerItems577.model(var3, "soul_totem");
            break;
         case "mining_drill":
            return drill(100);
         case "random_pet":
            var3 = BeginnerItems577.named(
               "PAPER",
               "&c1 zufälliges TPoD-Haustier",
               "&bⓘ &7Es kann &fJEDES &7TPoD-Haustier",
               "   &7aus diesem Gewinn erhalten werden.",
               "",
               "&8▸ &7Sofern du bereits alle Haustiere",
               "  &7besitzt, erhältst du &e1.000 TP-Taler&7."
            );
            BeginnerItems577.model(var3, "random_pet");
            break;
         default:
            throw new IllegalArgumentException(var0);
      }

      if (Set.of("baby_milk", "curse_remover", "booster_bomb").contains(var0)) {
         ItemMeta var12 = var3.getItemMeta();
         var12.setEnchantmentGlintOverride(true);
         var3.setItemMeta(var12);
      }

      if (Set.of("water_sponge", "campfire_box", "bella", "kupernicus", "trial_box", "display_case", "curse_remover", "soul_totem", "disco_chestplate")
         .contains(var0)) {
         ItemMeta var13 = var3.getItemMeta();
         var13.displayName(var13.displayName().decorate(TextDecoration.BOLD));
         var3.setItemMeta(var13);
      }

      return BeginnerItems577.tag(var3, var0);
   }

   static void box(ItemStack var0, String[] var1, int[] var2) {
      BlockStateMeta var3 = (BlockStateMeta)var0.getItemMeta();
      ShulkerBox var4 = (ShulkerBox)var3.getBlockState();

      for (int var5 = 0; var5 < 27; var5++) {
         var4.getInventory().setItem(var5, new ItemStack(Material.valueOf(var1[var5]), var2[var5]));
      }

      var3.setBlockState(var4);
      var0.setItemMeta(var3);
   }

   static ItemStack drill(int var0) {
      ItemStack var1 = BeginnerItems577.named(
         "NETHERITE_PICKAXE",
         BeginnerItems577.gradient("Bergbau", 14737375, 7895952) + " " + BeginnerItems577.gradient("Bohrer", 7681302, 13851449) + " &8[&e" + var0 + "&8]",
         "&cZauberabweisend",
         "",
         "&8▸ &fDieser Bohrer baut langsam",
         "  &feinen &93×3 &fBereich ab und",
         "  &feignet sich dadurch",
         "  &foptimal zum &7Bergbau&f.",
         "",
         "&8▸ &fEr ist &cunzerstörbar&f, muss",
         "  &fdafür jedoch aufgeladen",
         "  &fwerden!",
         "",
         "&8▸ &bWeitere Infos: &e'Sneak-Rechtsklick'"
      );
      ItemMeta var2 = var1.getItemMeta();
      var2.setMaxStackSize(1);
      var2.setUnbreakable(true);
      var2.getPersistentDataContainer().set(LuxurySystems582.CHARGES, PersistentDataType.INTEGER, var0);
      var2.addAttributeModifier(
         Attribute.BLOCK_BREAK_SPEED,
         new AttributeModifier(new NamespacedKey("tpodcore", "drill_speed"), -0.7, Operation.ADD_SCALAR, EquipmentSlotGroup.MAINHAND)
      );
      var2.displayName(
         SpecialRewards576.text(BeginnerItems577.gradient("Bergbau", 14737375, 7895952) + " " + BeginnerItems577.gradient("Bohrer", 7681302, 13851449))
            .decorate(TextDecoration.BOLD)
            .append(SpecialRewards576.text(" &8[&e" + var0 + "&8]").decoration(TextDecoration.BOLD, false))
      );
      var1.setItemMeta(var2);
      BeginnerItems577.model(var1, "mining_drill");
      return BeginnerItems577.tag(var1, "mining_drill");
   }
}
