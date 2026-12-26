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

final class BeginnerCatalog577 {
   static final Map<String, CrateEngine556.Reward> legacy = new HashMap<>();
   static YamlConfiguration cfg;
   static int index;
   static final List<String> ORDER = new ArrayList<>();

   static Object find(CrateEngine556.Type var0, String var1) {
      return var0.rewards.stream().filter(var1x -> var1x.id.equals(var1)).findFirst().orElse(var0.id.equals("Beginner") ? legacy.get(var1) : null);
   }

   static void reward(String var0, String var1, ItemStack var2, List<ItemStack> var3, double var4, String var6, String var7) throws Exception {
      String var8 = "rewards.b577_" + var0 + ".";
      ORDER.add("b577_" + var0);
      cfg.set(var8 + "rarity", var1);

      double var9 = switch (var1) {
         case "SELTEN" -> 40.0;
         case "EPISCH" -> 14.0;
         case "LEGENDAER" -> 8.0;
         case "MYSTISCH" -> 3.0;
         case "GOETTLICH" -> 1.0;
         default -> 60.0;
      };
      cfg.set(var8 + "weight", var9);
      cfg.set("items.b577_" + var0, var2.clone());
      cfg.set(var8 + "display", Map.of("material", "custom:b577_" + var0, "amount", var2.getAmount()));
      ArrayList var15 = new ArrayList();

      for (ItemStack var13 : var3) {
         String var14 = "b577_" + var0 + "_" + var15.size();
         cfg.set("items." + var14, var13.clone());
         var15.add(Map.of("material", "custom:" + var14, "amount", var13.getAmount()));
      }

      cfg.set(var8 + "items", var15);
      if (var4 > 0.0) {
         cfg.set(var8 + "coins", var4);
      }

      if (var6 != null) {
         cfg.set(var8 + "keys." + var6, 1);
      }

      if (var7 != null) {
         cfg.set(var8 + "commands", List.of(var7));
      }
   }

   static void vanilla(String var0, String var1, String var2, int var3, String var4) throws Exception {
      ItemStack var5 = BeginnerItems577.named(var2, var4);
      var5.setAmount(var3);
      reward(var0, var1, var5, List.of(var5), 0.0, null, null);
   }

   static void special(String var0, String var1) throws Exception {
      ItemStack var2 = BeginnerItems577.create(var0);
      reward(var0, var1, var2, List.of(var2), 0.0, null, null);
   }

   static void coins(int var0, String var1) throws Exception {
      reward("coins_" + var0, var1, BeginnerItems577.named("GOLD_INGOT", "&e" + CratePreview567.money(var0) + " ⛂"), List.of(), var0, null, null);
   }

   static void key(String var0, String var1) throws Exception {
      reward("key_" + var0, var1, CrateEngine556.physical(var0, 1), List.of(), 0.0, var0, null);
   }

   static void currency(String var0, int var1, String var2) throws Exception {
      reward(var0, var2, BeginnerItems577.currency(var0, var1), List.of(), 0.0, null, "@currency " + var0 + " " + var1);
   }

   static void install(JavaPlugin var0) throws Exception {
      Path var1 = var0.getDataFolder().toPath().resolve("crates/Beginner.yml");
      Path var2 = var0.getDataFolder().toPath().resolve("crate-migration-backup/beginner577/Beginner.yml");
      if (Files.exists(var2)) {
         CrateEngine556.Type var3 = new CrateEngine556.Type("Beginner", YamlConfiguration.loadConfiguration(var2.toFile()));

         for (CrateEngine556.Reward var5 : var3.rewards) {
            legacy.put(var5.id, var5);
         }
      }

      CrateEngine556.Type var11 = CrateEngine556.type("Beginner");
      if (var11 == null) {
         throw new IllegalStateException("Beginner-Crate nicht geladen");
      }

      if (var11.cfg.getBoolean("beginner-catalog577", false)) {
         BeginnerUpdate578.apply(var0, var11);
      } else {
         cfg = new YamlConfiguration();
         cfg.set("name", var11.name);
         cfg.set("enabled", var11.enabled);
         cfg.set("permission", var11.permission);
         cfg.set("cooldown-seconds", var11.cooldown);
         cfg.set("beginner-catalog577", true);
         ORDER.clear();
         String var12 = "GEWOEHNLICH";
         vanilla("copper_lantern", var12, "COPPER_LANTERN", 8, "&fKupferlaterne");
         vanilla("poplar_logs", var12, "POPLAR_LOG", 64, "&fPappelholz");
         vanilla("honeycomb", var12, "HONEYCOMB", 4, "&fHonigwabe");
         vanilla("torchflower_seeds", var12, "TORCHFLOWER_SEEDS", 2, "&6Fackelliliensamen");
         vanilla("iron", var12, "IRON_INGOT", 15, "&fEisenbarren");
         vanilla("golden_apples", var12, "GOLDEN_APPLE", 4, "&fGoldener Apfel");
         special("xp_tiny", var12);
         coins(3000, var12);
         var12 = "SELTEN";
         vanilla("shulker_shell", var12, "SHULKER_SHELL", 1, "&5Shulkerschale");
         vanilla("trial_key", var12, "TRIAL_KEY", 1, "&fPrüfungsschlüssel");
         vanilla("diamonds", var12, "DIAMOND", 3, "&bDiamant");
         vanilla("deepslate", var12, "POLISHED_DEEPSLATE", 32, "&fPolierter Tiefenschiefer");
         special("head_choice", var12);
         coins(7000, var12);
         var12 = "EPISCH";
         special("sulfur_cube", var12);
         vanilla("phantom_membrane", var12, "PHANTOM_MEMBRANE", 1, "&fPhantomhaut");
         vanilla("netherite_ingots", var12, "NETHERITE_INGOT", 2, "&fNetheritbarren");
         special("repair_stone", var12);
         special("own_hologram", var12);
         key("Expert", var12);
         coins(15000, var12);
         var12 = "LEGENDAER";

         for (String var6 : List.of("resin_box", "bob", "piglin_pants", "magnet_boots", "xp_large", "quartz_hunter", "measure")) {
            special(var6, var12);
         }

         currency("moebeltokens", 75, var12);
         key("Luxus", var12);
         coins(40000, var12);
         var12 = "MYSTISCH";

         for (String var22 : List.of(
            "diamond_digger", "diamond_cap", "glowstone_hunter", "portal_frame", "disco_boots", "disco_helmet", "infinite_milk", "night_helmet"
         )) {
            special(var22, var12);
         }

         coins(100000, var12);
         var12 = "GOETTLICH";

         for (String var23 : List.of("netherite_hunter", "photon_collector", "chainsaw")) {
            special(var23, var12);
         }

         currency("tp-taler", 150, var12);
         ArrayList var21 = new ArrayList<>(ORDER);
         Collections.reverse(var21);
         YamlConfiguration var24 = new YamlConfiguration();

         for (String var8 : cfg.getKeys(false)) {
            if (!var8.equals("rewards")) {
               var24.set(var8, cfg.get(var8));
            }
         }

         for (String var27 : var21) {
            var24.set("rewards." + var27, cfg.get("rewards." + var27));
         }

         CrateEngine556.Type var26 = new CrateEngine556.Type("Beginner", var24);
         if (var26.rewards.size() != 44) {
            throw new IllegalStateException("Beginner-Katalog unvollständig: " + var26.rewards.size());
         }

         for (CrateEngine556.Reward var9 : var26.rewards) {
            if (!CrateEngine556.canAward(var9)) {
               throw new IllegalStateException("Gewinn kann nicht ausgegeben werden: " + var9.id);
            }
         }

         Files.createDirectories(var2.getParent());
         if (!Files.exists(var2)) {
            Files.copy(var1, var2);
         }

         for (CrateEngine556.Reward var31 : var11.rewards) {
            legacy.put(var31.id, var31);
         }

         Path var30 = var1.resolveSibling("Beginner.yml.tmp");
         var24.options()
            .setHeader(
               List.of(
                  "TPoD Beginner-Katalog 577. Relative Gewinngewichte sind unter rewards.<id>.weight anpassbar.",
                  "Die bisherigen Definitionen bleiben unter crate-migration-backup/beginner577 erhalten.",
                  "Nur Beginner wurde umgestellt. Währungen und Schlüssel werden direkt gutgeschrieben."
               )
            );
         var24.save(var30.toFile());

         try {
            Files.move(var30, var1, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var10) {
            Files.move(var30, var1, StandardCopyOption.REPLACE_EXISTING);
         }

         CrateEngine556.types.put("Beginner", var26);
         BeginnerUpdate578.apply(var0, var26);
         var0.getLogger().info("Beginner-Crate: " + var26.rewards.size() + " neue Gewinne geladen; alte ausstehende Ausgaben bleiben erhalten.");
      }
   }
}
