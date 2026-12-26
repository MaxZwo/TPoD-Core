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

final class ExpertCatalog580 {
   static final Map<String, CrateEngine556.Reward> legacy = new HashMap<>();
   static YamlConfiguration cfg;
   static final List<String> order = new ArrayList<>();

   static void reward(String var0, String var1, ItemStack var2, List<ItemStack> var3, double var4, String var6, int var7, String var8) {
      String var9 = "e580_" + var0;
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
      reward(var0, var2, BeginnerItems577.currency(var0, var1), List.of(), 0.0, null, 0, "@currency " + var0 + " " + var1);
   }

   static void install(JavaPlugin var0) throws Exception {
      Path var1 = var0.getDataFolder().toPath().resolve("crates/Expert.yml");
      Path var2 = var0.getDataFolder().toPath().resolve("crate-migration-backup/expert580/Expert.yml");
      if (Files.exists(var2)) {
         CrateEngine556.Type var3 = new CrateEngine556.Type("Expert", YamlConfiguration.loadConfiguration(var2.toFile()));

         for (CrateEngine556.Reward var5 : var3.rewards) {
            legacy.put(var5.id, var5);
         }
      }

      CrateEngine556.Type var11 = CrateEngine556.type("Expert");
      if (var11 == null) {
         throw new IllegalStateException("Expert-Crate nicht geladen");
      }

      if (var11.cfg.getBoolean("expert-catalog580", false)) {
         ExpertUpdate581.apply(var0, var11);
      } else {
         cfg = new YamlConfiguration();
         order.clear();
         cfg.set("name", var11.name);
         cfg.set("enabled", var11.enabled);
         cfg.set("permission", var11.permission);
         cfg.set("cooldown-seconds", var11.cooldown);
         cfg.set("expert-catalog580", true);
         cfg.set("expert-presentation581", true);
         String var12 = "GEWOEHNLICH";
         vanilla("name_tag", var12, "NAME_TAG", 1, "&fNamensschild");
         vanilla("phantom", var12, "PHANTOM_MEMBRANE", 2, "&fPhantomhaut");
         vanilla("obsidian", var12, "OBSIDIAN", 12, "&fObsidian");
         vanilla("shell", var12, "SHULKER_SHELL", 1, "&5Shulkerschale");
         vanilla("diamond_block", var12, "DIAMOND_BLOCK", 1, "&bDiamantblock");
         vanilla("emerald", var12, "EMERALD", 3, "&aSmaragd");
         vanilla("slime", var12, "SLIME_BALL", 4, "&aSchleimball");
         coins(6000, var12);
         var12 = "SELTEN";
         special("bumblebee", var12, 1);
         vanilla("crying_obsidian", var12, "CRYING_OBSIDIAN", 1, "&fWeinender Obsidian");
         vanilla("amethyst", var12, "AMETHYST_CLUSTER", 4, "&dAmethysthaufen");
         vanilla("wither_skull", var12, "WITHER_SKELETON_SKULL", 6, "&8Witherskelettschädel");
         vanilla("ghast_tear", var12, "GHAST_TEAR", 2, "&fGhastträne");
         special("xp_medium", var12, 1);
         coins(14000, var12);
         var12 = "EPISCH";
         vanilla("netherite", var12, "NETHERITE_INGOT", 3, "&fNetheritbarren");
         special("story_box", var12, 1);
         vanilla("totem", var12, "TOTEM_OF_UNDYING", 1, "&eTotem der Unsterblichkeit");
         special("hoppel", var12, 1);
         special("poseidon_crown", var12, 1);
         special("lava_sponge", var12, 2);
         currency("moebeltokens", 50, var12);
         reward("luxus_keys", var12, CrateEngine556.physical("Luxus", 2), List.of(), 0.0, "Luxus", 2, null);
         coins(30000, var12);
         var12 = "LEGENDAER";
         special("wild_horse_armor", var12, 1);
         vanilla("portal_frame", var12, "END_PORTAL_FRAME", 1, "&5Endportalrahmen");
         special("flying_carpet", var12, 1);
         special("aether_platform", var12, 1);
         coins(80000, var12);
         var12 = "MYSTISCH";

         for (String var6 : List.of("high_heels", "shadow_lance", "disco_leggings", "greed_hammer")) {
            special(var6, var12, 1);
         }

         coins(20000, var12);
         var12 = "GOETTLICH";
         special("nano_smelter", var12, 1);
         currency("tp-taler", 250, var12);
         special("crate_magnet", var12, 1);
         YamlConfiguration var19 = new YamlConfiguration();

         for (String var7 : cfg.getKeys(false)) {
            if (!var7.equals("rewards")) {
               var19.set(var7, cfg.get(var7));
            }
         }

         ArrayList var21 = new ArrayList<>(order);
         Collections.reverse(var21);
         var21.remove("e580_crate_magnet");
         var21.add(var21.indexOf("e580_nano_smelter"), "e580_crate_magnet");

         for (String var8 : var21) {
            var19.set("rewards." + var8, cfg.get("rewards." + var8));
         }

         CrateEngine556.Type var23 = new CrateEngine556.Type("Expert", var19);
         if (var23.rewards.size() != 37) {
            throw new IllegalStateException("Expert-Katalog unvollständig: " + var23.rewards.size());
         }

         for (CrateEngine556.Reward var9 : var23.rewards) {
            if (!CrateEngine556.canAward(var9)) {
               throw new IllegalStateException("Expert-Gewinn nicht ausgebbar: " + var9.id);
            }
         }

         Files.createDirectories(var2.getParent());
         if (!Files.exists(var2)) {
            Files.copy(var1, var2);
         }

         for (CrateEngine556.Reward var27 : var11.rewards) {
            legacy.put(var27.id, var27);
         }

         Path var26 = var1.resolveSibling("Expert.yml.tmp");
         var19.options()
            .setHeader(
               List.of(
                  "TPoD Expert-Crate: 37 Gewinne. Relative Gewinngewichte unter rewards.<id>.weight.",
                  "Zwei Luxus-Crates sind nur für den ausdrücklich markierten Gewinn freigegeben."
               )
            );
         var19.save(var26.toFile());

         try {
            Files.move(var26, var1, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var10) {
            Files.move(var26, var1, StandardCopyOption.REPLACE_EXISTING);
         }

         CrateEngine556.types.put("Expert", var23);
         var0.getLogger().info("Expert-Crate: 37 neue Gewinne geladen; bestehende Schlüssel bleiben erhalten.");
      }
   }

   static Object historical(CrateEngine556.Type var0, String var1) {
      return var0.id.equals("Expert") ? legacy.get(var1) : null;
   }
}
