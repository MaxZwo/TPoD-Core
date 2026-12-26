package de.maxzwo.tpodcore;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

final class BeginnerUpdate578 {
   static ItemStack prototype(ItemStack var0) throws Exception {
      String var1 = SpecialRewards576.kind(var0);
      if (Set.of("head_choice", "own_hologram", "repair_stone").contains(var1)) {
         return SpecialRewards576.create(var1, var1.equals("repair_stone") ? SpecialRewards576.charges(var0) : 3);
      }

      String var2 = BeginnerItems577.kind(var0);
      if (var2.isEmpty() || var2.equals("luxury_brush")) {
         return null;
      }

      if (var2.equals("mining_drill")) {
         return LuxuryItems582.drill(LuxurySystems582.charges(var0));
      }

      if (var2.equals("xp_bottle")) {
         int var3 = (Integer)var0.getItemMeta().getPersistentDataContainer().getOrDefault(BeginnerItems577.XP, PersistentDataType.INTEGER, 0);

         String var4 = switch (var3) {
            case 250 -> "xp_tiny";
            case 750 -> "xp_small";
            case 1500 -> "xp_medium";
            case 3000 -> "xp_large";
            case 6000 -> "xp_huge";
            default -> null;
         };
         return var4 == null ? null : BeginnerItems577.create(var4);
      } else {
         return BeginnerItems577.create(var2);
      }
   }

   static ItemStack restyle(ItemStack var0, boolean var1) {
      if (var0 != null && var0.hasItemMeta()) {
         if (!var1 && (Integer)var0.getItemMeta().getPersistentDataContainer().getOrDefault(BeginnerItems577.STYLE, PersistentDataType.INTEGER, 0) >= 589) {
            return var0;
         }

         try {
            ItemStack var2 = prototype(var0);
            if (var2 == null) {
               return var0;
            }

            ItemStack var3 = var0.clone();
            if (BeginnerItems577.kind(var0).equals("measure")) {
               var3.setType(Material.PAPER);
            }

            ItemMeta var4 = var3.getItemMeta();
            ItemMeta var5 = var2.getItemMeta();
            if (BeginnerItems577.kind(var0).equals("luxury_trident")) {
               var4.getPersistentDataContainer().remove(new NamespacedKey("specialitems", "crate_item"));
            }

            var4.displayName(
               BeginnerItems577.kind(var0).equals("crate_magnet") ? ExpertSystems580.magnetName(ExpertSystems580.magnetActive(var0)) : var5.displayName()
            );
            var4.lore(var5.lore());
            if (var5.hasItemModel()) {
               var4.setItemModel(var5.getItemModel());
            }

            if (var5.hasEnchantmentGlintOverride()) {
               var4.setEnchantmentGlintOverride(var5.getEnchantmentGlintOverride());
            }

            if (var5.hasMaxStackSize()) {
               var4.setMaxStackSize(var5.getMaxStackSize());
            }

            var4.getPersistentDataContainer().set(BeginnerItems577.STYLE, PersistentDataType.INTEGER, 589);
            var3.setItemMeta(var4);
            return var3;
         } catch (Exception var6) {
            throw new IllegalStateException("Spezialitem konnte nicht aktualisiert werden", var6);
         }
      } else {
         return var0;
      }
   }

   static void apply(JavaPlugin var0, CrateEngine556.Type var1) throws Exception {
      if (!var1.cfg.getBoolean("beginner-presentation589", false)) {
         Path var2 = var0.getDataFolder().toPath().resolve("crates/Beginner.yml");
         Path var3 = var0.getDataFolder().toPath().resolve("crate-migration-backup/beginner589/Beginner.yml");
         YamlConfiguration var4 = new YamlConfiguration();
         var4.loadFromString(var1.cfg.saveToString());
         ConfigurationSection var5 = var4.getConfigurationSection("items");
         if (var5 != null) {
            for (String var7 : new ArrayList(var5.getKeys(false))) {
               if (var7.startsWith("b577_") && var5.get(var7) instanceof ItemStack var9) {
                  var5.set(
                     var7,
                     var7.equals("b577_moebeltokens")
                        ? BeginnerItems577.currency("moebeltokens", 75)
                        : (var7.equals("b577_tp-taler") ? BeginnerItems577.currency("tp-taler", 150) : restyle(var9, true))
                  );
               }
            }
         }

         ConfigurationSection var17 = var4.getConfigurationSection("rewards");
         if (var17 != null) {
            for (String var20 : var17.getKeys(false)) {
               String var23 = var20 + ".";
               if (var20.equals("b577_coins_700") && var17.getDouble(var23 + "coins") == 700.0) {
                  var17.set(var23 + "coins", 7000);
                  if (var4.get("items.b577_coins_700") instanceof ItemStack var11) {
                     ItemStack var12 = var11.clone();
                     ItemMeta var13 = var12.getItemMeta();
                     var13.displayName(Crates555.text("&e7.000 ⛂"));
                     var12.setItemMeta(var13);
                     var4.set("items.b577_coins_700", var12);
                  }
               }

               ConfigurationSection var25 = var17.getConfigurationSection(var23 + "keys");
               if (var25 != null && !var25.getKeys(false).isEmpty()) {
                  String var26 = (String)var25.getKeys(false).iterator().next();
                  Object var27 = var17.get(var23 + "display");
                  String var28 = null;
                  if (var27 instanceof ConfigurationSection var14) {
                     var28 = var14.getString("material", "").replace("custom:", "");
                  } else if (var27 instanceof Map var15) {
                     var28 = String.valueOf(var15.get("material")).replace("custom:", "");
                  }

                  if (var28 != null && var4.get("items." + var28) instanceof ItemStack var29) {
                     ItemMeta var31 = var29.getItemMeta();
                     var31.displayName(CratePreview567.crateTitle(var26));
                     var29.setItemMeta(var31);
                     var4.set("items." + var28, var29);
                  }
               }
            }
         }

         var4.set("beginner-presentation589", true);
         CrateEngine556.Type var19 = new CrateEngine556.Type("Beginner", var4);
         if (var19.rewards.size() != var1.rewards.size()) {
            throw new IllegalStateException("Gewinnanzahl änderte sich beim Aktualisieren");
         }

         for (CrateEngine556.Reward var24 : var19.rewards) {
            if (!CrateEngine556.canAward(var24)) {
               throw new IllegalStateException("Gewinn kann nicht ausgegeben werden: " + var24.id);
            }
         }

         Files.createDirectories(var3.getParent());
         if (!Files.exists(var3)) {
            Files.copy(var2, var3);
         }

         Path var22 = var2.resolveSibling("Beginner.yml.tmp");
         var4.save(var22.toFile());

         try {
            Files.move(var22, var2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var16) {
            Files.move(var22, var2, StandardCopyOption.REPLACE_EXISTING);
         }

         CrateEngine556.types.put("Beginner", var19);
         var0.getLogger().info("Beginner-Gewinne aktualisiert: Darstellung, stapelbare Hologramme und 7.000 Münzen. Gewinngewichte bleiben erhalten.");
      }
   }
}
