package de.maxzwo.tpodcore;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

final class LuxuryCatalog582 {
   static final Map<String, CrateEngine556.Reward> legacy = new HashMap<>();
   static YamlConfiguration cfg;
   static final List<String> order = new ArrayList<>();

   static void reward(String var0, String var1, ItemStack var2, List<ItemStack> var3, double var4, String var6, int var7, String var8) {
      String var9 = "l582_" + var0;
      String var10 = "rewards." + var9 + ".";
      order.add(var9);
      cfg.set("items." + var9, var2);
      cfg.set(var10 + "display", Map.of("material", "custom:" + var9, "amount", var2.getAmount()));
      cfg.set(var10 + "rarity", var1);
      YamlConfiguration var10000 = cfg;
      String var10001 = var10 + "weight";

      var10000.set(var10001, switch (var1) {
         case "SELTEN" -> 40;
         case "EPISCH" -> 14;
         case "LEGENDAER" -> 8;
         case "MYSTISCH" -> 3;
         case "GOETTLICH" -> 1;
         default -> 60;
      });
      ArrayList var15 = new ArrayList();

      for (ItemStack var13 : var3) {
         String var14 = var9 + "_" + var15.size();
         cfg.set("items." + var14, var13);
         var15.add(Map.of("material", "custom:" + var14, "amount", var13.getAmount()));
      }

      cfg.set(var10 + "items", var15);
      if (var4 > 0.0) {
         cfg.set(var10 + "coins", var4);
      }

      if (var6 != null) {
         cfg.set(var10 + "keys." + var6, var7);
         if (var7 > 1) {
            cfg.set(var10 + "allow-multiple-keys", true);
         }
      }

      if (var8 != null) {
         cfg.set(var10 + "commands", List.of(var8));
      }
   }

   static void vanilla(String var0, String var1, String var2, int var3, String var4) {
      ItemStack var5 = BeginnerItems577.named(var2, var4);
      var5.setAmount(var3);
      reward(var0, var1, var5, List.of(var5), 0.0, null, 0, null);
   }

   static void special(String var0, String var1, int var2) throws Exception {
      ItemStack var3 = BeginnerItems577.create(var0);
      var3.setAmount(var2);
      reward(var0, var1, var3, List.of(var3), 0.0, null, 0, null);
   }

   static void coins(int var0, String var1) {
      reward("coins_" + var0, var1, BeginnerItems577.named("GOLD_INGOT", "&e" + CratePreview567.money(var0) + " ⛂"), List.of(), var0, null, 0, null);
   }

   static void currency(String var0, int var1, String var2) throws Exception {
      reward(var0 + "_" + var1, var2, BeginnerItems577.currency(var0, var1), List.of(), 0.0, null, 0, "@currency " + var0 + " " + var1);
   }

   static void install(JavaPlugin var0) throws Exception {
      Path var1 = var0.getDataFolder().toPath().resolve("crates/Luxus.yml");
      Path var2 = var0.getDataFolder().toPath().resolve("crate-migration-backup/luxury585/Luxus.yml");
      if (Files.exists(var2)) {
         CrateEngine556.Type var3 = new CrateEngine556.Type("Luxus", YamlConfiguration.loadConfiguration(var2.toFile()));

         for (CrateEngine556.Reward var5 : var3.rewards) {
            legacy.put(var5.id, var5);
         }
      }

      Path var12 = var0.getDataFolder().toPath().resolve("crate-migration-backup/brush585/Luxus.yml");
      if (Files.exists(var12)) {
         CrateEngine556.Type var13 = new CrateEngine556.Type("Luxus", YamlConfiguration.loadConfiguration(var12.toFile()));

         for (CrateEngine556.Reward var6 : var13.rewards) {
            legacy.put(var6.id, var6);
         }
      }

      CrateEngine556.Type var14 = CrateEngine556.type("Luxus");
      if (var14 == null) {
         throw new IllegalStateException("Luxus-Crate fehlt");
      }

      if (!var14.cfg.getBoolean("luxury-catalog585", false)) {
         if (var14.cfg.getBoolean("luxury-catalog582", false)) {
            LuxuryMigration585.apply(var0, var14);
         } else {
            cfg = new YamlConfiguration();
            order.clear();
            cfg.set("name", var14.name);
            cfg.set("enabled", var14.enabled);
            cfg.set("permission", var14.permission);
            cfg.set("cooldown-seconds", var14.cooldown);
            cfg.set("luxury-catalog585", true);
            String var16 = "SELTEN";
            special("campfire_box", var16, 1);
            special("bella", var16, 1);
            vanilla("ominous_key", var16, "OMINOUS_TRIAL_KEY", 1, "&fUnheilvoller Prüfungsschlüssel");
            vanilla("shell", var16, "SHULKER_SHELL", 2, "&5Shulkerschale");
            vanilla("crying_obsidian", var16, "CRYING_OBSIDIAN", 8, "&fWeinender Obsidian");
            vanilla("gold_block", var16, "GOLD_BLOCK", 2, "&eGoldblock");
            vanilla("netherite", var16, "NETHERITE_INGOT", 2, "&fNetheritbarren");
            special("own_hologram", var16, 1);
            special("xp_small", var16, 1);
            special("water_sponge", var16, 2);
            coins(25000, var16);
            var16 = "EPISCH";

            for (String var7 : List.of("kupernicus", "luxury_trident", "obsidian_shears", "baby_milk", "trial_box", "display_case")) {
               special(var7, var16, 1);
            }

            coins(70000, var16);
            var16 = "LEGENDAER";
            special("xp_huge", var16, 1);

            for (String var25 : List.of("emerald_rod", "emerald_hoe", "emerald_axe", "emerald_pickaxe", "emerald_crossbow", "emerald_bow", "emerald_sword")) {
               special(var25, var16, 1);
            }

            special("curse_remover", var16, 1);
            reward("booster_bomb", var16, BeginnerItems577.create("booster_bomb"), List.of(), 0.0, null, 0, "@luxury booster");
            currency("moebeltokens", 200, var16);
            coins(150000, var16);
            var16 = "MYSTISCH";

            for (String var26 : List.of("soulbound_book", "light_dust", "barrier_glass", "frame_wand", "disco_chestplate", "wind_boots")) {
               special(var26, var16, 1);
            }

            currency("tp-taler", 250, var16);
            reward("plot_key", var16, CrateEngine556.physical("Plot", 1), List.of(), 0.0, "Plot", 1, null);
            coins(350000, var16);
            var16 = "GOETTLICH";
            special("soul_totem", var16, 1);
            special("mining_drill", var16, 1);
            currency("tp-taler", 750, var16);
            reward("random_pet", var16, BeginnerItems577.create("random_pet"), List.of(), 0.0, null, 0, "@luxury pet");
            reward("prestige_key", var16, CrateEngine556.physical("Prestige", 1), List.of(), 0.0, "Prestige", 1, null);
            YamlConfiguration var24 = new YamlConfiguration();

            for (String var8 : cfg.getKeys(false)) {
               if (!var8.equals("rewards")) {
                  var24.set(var8, cfg.get(var8));
               }
            }

            ArrayList var28 = new ArrayList<>(order);
            Collections.reverse(var28);

            for (String var9 : var28) {
               var24.set("rewards." + var9, cfg.get("rewards." + var9));
            }

            CrateEngine556.Type var30 = new CrateEngine556.Type("Luxus", var24);
            if (var30.rewards.size() != 44) {
               throw new IllegalStateException("Luxus-Katalog unvollständig: " + var30.rewards.size());
            }

            for (CrateEngine556.Reward var10 : var30.rewards) {
               if (!CrateEngine556.canAward(var10)) {
                  throw new IllegalStateException("Luxus-Gewinn nicht ausgebbar: " + var10.id);
               }
            }

            Files.createDirectories(var2.getParent());
            if (!Files.exists(var2)) {
               Files.copy(var1, var2);
            }

            for (CrateEngine556.Reward var34 : var14.rewards) {
               legacy.put(var34.id, var34);
            }

            Path var33 = var1.resolveSibling("Luxus.yml.tmp");
            var24.options()
               .setHeader(
                  List.of(
                     "TPoD Luxus-Crate: beginnt bei Selten; vorhandene Schlüssel bleiben erhalten.",
                     "Gewinngewichte sind relative Werte und unter rewards.<id>.weight einstellbar."
                  )
               );
            var24.save(var33.toFile());

            try {
               Files.move(var33, var1, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException var11) {
               Files.move(var33, var1, StandardCopyOption.REPLACE_EXISTING);
            }

            CrateEngine556.types.put("Luxus", var30);
            var0.getLogger().info("Luxus-Crate: 44 Gewinne geladen.");
         }
      }
   }

   static Object historical(CrateEngine556.Type var0, String var1) {
      return var0.id.equals("Luxus") ? legacy.get(var1) : null;
   }
}
