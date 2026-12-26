package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

final class CatalogStyle583 {
   static void apply(JavaPlugin var0) throws Exception {
      for (String var2 : List.of("Beginner", "Expert", "Luxus")) {
         CrateEngine556.Type var3 = CrateEngine556.type(var2);
         if (var3 != null && !var3.cfg.getBoolean("item-presentation589", false)) {
            YamlConfiguration var4 = new YamlConfiguration();
            var4.loadFromString(var3.cfg.saveToString());
            ConfigurationSection var5 = var4.getConfigurationSection("items");
            if (var5 != null) {
               for (String var8 : var5.getKeys(false)) {
                  if (var5.get(var8) instanceof ItemStack var6) {
                     var5.set(var8, ItemText584.normalize(BeginnerUpdate578.restyle(var6, true)));
                  }
               }
            }

            if (var2.equals("Luxus") && var4.get("items.l582_soulbound_book") instanceof ItemStack var12) {
               ItemStack var14 = var12.clone();
               ItemMeta var16 = var14.getItemMeta();
               var16.displayName(SpecialRewards576.text("&eVerzaubertes Buch &8[&eSeelengebunden&8]"));
               var14.setItemMeta(var16);
               var4.set("items.l582_soulbound_book", var14);
            }

            var4.set("item-presentation589", true);
            CrateEngine556.Type var11 = new CrateEngine556.Type(var2, var4);
            if (var11.rewards.size() != var3.rewards.size()) {
               throw new IllegalStateException("Gewinnanzahl verändert: " + var2);
            }

            Path var13 = var0.getDataFolder().toPath().resolve("crates/" + var2 + ".yml");
            Path var15 = var0.getDataFolder().toPath().resolve("crate-migration-backup/items589/" + var2 + ".yml");
            Files.createDirectories(var15.getParent());
            if (!Files.exists(var15)) {
               Files.copy(var13, var15);
            }

            LuxuryAccounts582.atomic(var4, var13);
            CrateEngine556.types.put(var2, var11);
         }
      }
   }
}
