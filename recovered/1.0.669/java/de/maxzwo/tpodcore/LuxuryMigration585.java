package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

final class LuxuryMigration585 {
   static void apply(JavaPlugin var0, CrateEngine556.Type var1) throws Exception {
      YamlConfiguration var2 = new YamlConfiguration();
      var2.loadFromString(var1.cfg.saveToString());
      var2.set("rewards.l582_luxury_brush", null);
      var2.set("items.l582_luxury_brush", null);
      var2.set("items.l582_luxury_brush_0", null);
      var2.set("luxury-catalog585", true);
      CrateEngine556.Type var3 = new CrateEngine556.Type("Luxus", var2);
      if (var3.rewards.size() != var1.rewards.size() - 1) {
         throw new IllegalStateException("Luxus-Pinsel konnte nicht eindeutig entfernt werden");
      }

      Path var4 = var0.getDataFolder().toPath().resolve("crates/Luxus.yml");
      Path var5 = var0.getDataFolder().toPath().resolve("crate-migration-backup/brush585/Luxus.yml");
      Files.createDirectories(var5.getParent());
      if (!Files.exists(var5)) {
         Files.copy(var4, var5);
      }

      LuxuryAccounts582.atomic(var2, var4);
      LuxuryCatalog582.legacy.put("l582_luxury_brush", var1.rewards.stream().filter(var0x -> var0x.id.equals("l582_luxury_brush")).findFirst().orElseThrow());
      CrateEngine556.types.put("Luxus", var3);
   }
}
