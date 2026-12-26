package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.special.crate.CrateItemFactory;
import java.util.ArrayList;
import java.util.Set;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.ShulkerBox;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

final class ExpertItems580 {
   static final Set<String> IDS = Set.of(
      "crate_magnet",
      "bumblebee",
      "story_box",
      "hoppel",
      "poseidon_crown",
      "lava_sponge",
      "wild_horse_armor",
      "flying_carpet",
      "aether_platform",
      "high_heels",
      "shadow_lance",
      "disco_leggings",
      "greed_hammer",
      "nano_smelter"
   );

   static ItemStack create(String var0) throws Exception {
      ItemStack var1;
      switch (var0) {
         case "crate_magnet":
            var1 = BeginnerItems577.named(
               "IRON_INGOT",
               "&b&kG&r &#8AC4D9&lMagnetisches &#C4CBD2&lEisen &r&b&kG&r &r&8[&c•&8]",
               "",
               "&7▪ &a&o1, 2, 3 - Item komm herbei!",
               "",
               "&8► &fDieser Magnet zieht sämtliche Items",
               "  &fin einem &e5-Block Radius &fan,",
               "  &fwährend er gehalten wird!"
            );
            ItemMeta var4 = var1.getItemMeta();
            var4.getPersistentDataContainer().set(new NamespacedKey("specialitems", "soulbound_item"), PersistentDataType.BYTE, (byte)1);
            ArrayList var5 = new ArrayList(var4.lore());
            var5.add(0, SpecialRewards576.text("&eSeelengebunden"));
            var4.lore(var5);
            var1.setItemMeta(var4);
            BeginnerItems577.enchant(var1, Enchantment.UNBREAKING, 1);
            var4 = var1.getItemMeta();
            var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
            var4.setEnchantmentGlintOverride(true);
            var1.setItemMeta(var4);
            break;
         case "bumblebee":
            var1 = BeginnerItems577.named("BEE_SPAWN_EGG", BeginnerItems577.gradient("Bumblebee", 16763904, 7823360));
            break;
         case "hoppel":
            var1 = BeginnerItems577.named("RABBIT_SPAWN_EGG", BeginnerItems577.gradient("Hoppel", 16300249, 10648649));
            break;
         case "story_box":
            var1 = BeginnerItems577.named("BLACK_SHULKER_BOX", BeginnerItems577.gradient("Box der alten Geschichten", 2630449, 9058024));
            BlockStateMeta var6 = (BlockStateMeta)var1.getItemMeta();
            ShulkerBox var7 = (ShulkerBox)var6.getBlockState();

            for (int var11 : new int[]{3, 5, 21, 23}) {
               var7.getInventory().setItem(var11, new ItemStack(Material.EXPERIENCE_BOTTLE, 32));
            }

            for (int var19 : new int[]{4, 22}) {
               var7.getInventory().setItem(var19, new ItemStack(Material.WRITABLE_BOOK));
            }

            var7.getInventory().setItem(12, new ItemStack(Material.PAPER, 64));
            var7.getInventory().setItem(13, BeginnerItems577.create("xp_tiny"));
            var7.getInventory().setItem(14, new ItemStack(Material.BOOK, 64));
            var6.setBlockState(var7);
            var1.setItemMeta(var6);
            break;
         case "poseidon_crown":
            var1 = BeginnerItems577.named(
               "CHAINMAIL_HELMET", BeginnerItems577.gradient("Poseidons", 55671, 51387) + " " + BeginnerItems577.gradient("Krone", 14001664, 13420032)
            );
            BeginnerItems577.enchant(var1, Enchantment.RESPIRATION, 5);
            BeginnerItems577.enchant(var1, Enchantment.AQUA_AFFINITY, 5);
            break;
         case "lava_sponge":
            var1 = BeginnerItems577.named(
               "SPONGE",
               BeginnerItems577.gradient("XXL", 13701410, 10878976)
                  + " "
                  + BeginnerItems577.gradient("Lava", 16734976, 16747008)
                  + " "
                  + BeginnerItems577.gradient("Schwamm", 15262544, 9075762),
               "&8▸ &fKann platziert werden und",
               "  &fentfernt in einem &9großen",
               "  &9Umkreis &fsämtliche &6Lava&f.",
               "",
               "&8▸ &fKurz danach &edespawnt &fer."
            );
            break;
         case "wild_horse_armor":
            var1 = BeginnerItems577.named("NETHERITE_HORSE_ARMOR", BeginnerItems577.gradient("Rüstung der Wilden Jagd", 6762892, 9922740, 2992541));
            ItemMeta var8 = var1.getItemMeta();
            var8.setEnchantmentGlintOverride(true);
            var1.setItemMeta(var8);
            break;
         case "flying_carpet":
            var1 = BeginnerItems577.named(
               "RED_CARPET",
               BeginnerItems577.gradient("Fliegender Teppich", 10366793, 14221363),
               "&8▸ &fBei Verwendung erhältst du für",
               "  &e30 Sekunden &fden &bSchwebekraft",
               "  &bEffekt&f.",
               "",
               "&b&lⓘ&r &fWenn das Item erneut benutzt",
               "    &fwird, kann man den &bEffekt",
               "    &fvorzeitig beenden.",
               "",
               "&8• &7Abklingzeit: &e&o60 Sekunden"
            );
            ItemMeta var9 = var1.getItemMeta();
            var9.setMaxStackSize(64);
            var1.setItemMeta(var9);
            break;
         case "aether_platform":
            var1 = BeginnerItems577.named(
               "BLUE_STAINED_GLASS",
               BeginnerItems577.gradient("Aetherplattform", 9164773, 11958076, 11813888),
               "&8▸ &fBei Nutzung lässt sich eine",
               "  &bZahl &fangeben. Danach wird",
               "  &fman um diese &bAnzahl &fBlöcke in",
               "  &fdie Luft auf einen einzelnen",
               "  &bGlasblock &fteleportiert!",
               "",
               "&8▸ &fHat nach jeder Benutzung",
               "  &e15 Sekunden &fAbklingzeit und",
               "  &fkann nur in der &aPlotwelt",
               "  &fverwendet werden!"
            );
            break;
         case "high_heels":
            var1 = new CrateItemFactory((TPoDCore419)SpecialRewards576.plugin).createHighHeels();
            break;
         case "shadow_lance":
            var1 = BeginnerItems577.named("NETHERITE_SPEAR", "&6&kG &r" + BeginnerItems577.gradient("Schattenlanze", 2695723, 5387333) + " &6&kG");
            BeginnerItems577.enchant(var1, Enchantment.SHARPNESS, 6);
            BeginnerItems577.enchant(var1, Enchantment.UNBREAKING, 4);
            break;
         case "disco_leggings":
            var1 = BeginnerItems577.named(
               "LEATHER_LEGGINGS",
               "&f&kG &r&6&l[&b&lD&d&li&c&ls&e&lc&a&lo&6&l] &1&lHose &r&f&kG",
               "",
               "&8▸ &fDiese Rüstung wechselt",
               "  &fstetig ihre &dF&ba&cr&eb&ae&f!"
            );
            BeginnerItems577.enchant(var1, Enchantment.UNBREAKING, 5);
            break;
         case "greed_hammer":
            var1 = BeginnerItems577.named(
               "MACE",
               BeginnerItems577.gradient("Hammer", 12374228, 11112076)
                  + " "
                  + BeginnerItems577.gradient("der", 10253917, 10840611)
                  + " "
                  + BeginnerItems577.gradient("Gier", 12820480, 16770560),
               "",
               "&8▸ &fWenn dieser spezielle Hammer",
               "  &9naturell gespawnte Mobs &fbesiegt,",
               "  &fbesteht eine Chance, dass",
               "  &bDiamanten &fgedroppt werden."
            );
            BeginnerItems577.enchant(var1, Enchantment.SMITE, 6);
            BeginnerItems577.enchant(var1, Enchantment.DENSITY, 6);
            BeginnerItems577.model(var1, "greed_hammer");
            break;
         case "nano_smelter":
            var1 = BeginnerItems577.named(
               "PAPER",
               BeginnerItems577.gradient("Nano", 16736000, 16758016) + " " + BeginnerItems577.gradient("Schmelze", 11295287, 16755356, 7821656),
               "&8▸ &fDieser &6infernale &fOfen kann",
               "  &fplatziert werden und brennt",
               "  &esuper duper &fschnell!"
            );
            BeginnerItems577.model(var1, "nano_smelter");
            break;
         default:
            throw new IllegalArgumentException(var0);
      }

      if (!Set.of("bumblebee", "flying_carpet", "crate_magnet").contains(var0)) {
         ItemMeta var12 = var1.getItemMeta();
         var12.displayName(var12.displayName().decorate(TextDecoration.BOLD));
         var1.setItemMeta(var12);
      }

      return ItemText584.normalize(BeginnerItems577.tag(var1, var0));
   }
}
