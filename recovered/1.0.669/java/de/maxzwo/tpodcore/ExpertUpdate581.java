package de.maxzwo.tpodcore;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

final class ExpertUpdate581 {
   static void apply(JavaPlugin var0, CrateEngine556.Type var1) throws Exception {
      if (!var1.cfg.getBoolean("expert-presentation581", false)) {
         YamlConfiguration var2 = new YamlConfiguration();
         var2.loadFromString(var1.cfg.saveToString());
         ConfigurationSection var3 = var2.getConfigurationSection("items");
         if (var3 != null) {
            for (String var6 : new ArrayList(var3.getKeys(false))) {
               if (var3.get(var6) instanceof ItemStack var4) {
                  ItemStack var23 = BeginnerUpdate578.restyle(var4, true);
                  int var8 = var6.startsWith("e580_ghast_tear") ? 2 : (var6.startsWith("e580_xp_medium") ? 1 : var4.getAmount());
                  var23.setAmount(var8);
                  var3.set(var6, var23);
               }
            }
         }

         for (String var16 : List.of("ghast_tear", "xp_medium")) {
            int var19 = var16.equals("ghast_tear") ? 2 : 1;
            String var24 = "rewards.e580_" + var16 + ".";
            if (var2.contains(var24 + "display")) {
               var2.set(var24 + "display.amount", var19);
               List var29 = var2.getMapList(var24 + "items");
               ArrayList var9 = new ArrayList();

               for (Map var11 : var29) {
                  LinkedHashMap var12 = new LinkedHashMap();
                  var11.forEach((var1x, var2x) -> var12.put(var1x.toString(), var2x));
                  var12.put("amount", var19);
                  var9.add(var12);
               }

               var2.set(var24 + "items", var9);
            }
         }

         ArrayList var15 = new ArrayList(var2.getConfigurationSection("rewards").getKeys(false));
         if (var15.remove("e580_crate_magnet")) {
            int var17 = var15.indexOf("e580_nano_smelter");
            var15.add(var17 < 0 ? 0 : var17, "e580_crate_magnet");
         }

         YamlConfiguration var18 = new YamlConfiguration();

         for (String var25 : var2.getKeys(false)) {
            if (!var25.equals("rewards")) {
               var18.set(var25, var2.get(var25));
            }
         }

         for (String var26 : var15) {
            var18.set("rewards." + var26, var2.get("rewards." + var26));
         }

         var18.set("expert-presentation581", true);
         CrateEngine556.Type var22 = new CrateEngine556.Type("Expert", var18);
         if (var22.rewards.size() != var1.rewards.size()) {
            throw new IllegalStateException("Expert-Gewinnanzahl verändert");
         }

         for (CrateEngine556.Reward var30 : var22.rewards) {
            if (!CrateEngine556.canAward(var30)) {
               throw new IllegalStateException("Ungültiger Expert-Gewinn: " + var30.id);
            }
         }

         Path var28 = var0.getDataFolder().toPath().resolve("crates/Expert.yml");
         Path var31 = var0.getDataFolder().toPath().resolve("crate-migration-backup/expert581/Expert.yml");
         Files.createDirectories(var31.getParent());
         if (!Files.exists(var31)) {
            Files.copy(var28, var31);
         }

         Path var32 = var28.resolveSibling("Expert.yml.tmp");
         var18.save(var32.toFile());

         try {
            Files.move(var32, var28, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var13) {
            Files.move(var32, var28, StandardCopyOption.REPLACE_EXISTING);
         }

         CrateEngine556.types.put("Expert", var22);
      }
   }
}
