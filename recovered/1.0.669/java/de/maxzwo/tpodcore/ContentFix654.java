package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

final class ContentFix654 implements Listener {
   static ContentFix654 listener;
   static JavaPlugin plugin;

   static ItemStack glow(ItemStack var0) {
      if (var0 != null
         && var0.getType() == Material.SPONGE
         && var0.hasItemMeta()
         && Set.of("lava_sponge", "water_sponge").contains(BeginnerItems577.kind(var0))) {
         ItemMeta var1 = var0.getItemMeta();
         if (!var1.hasEnchantmentGlintOverride() || !Boolean.TRUE.equals(var1.getEnchantmentGlintOverride())) {
            var1.setEnchantmentGlintOverride(true);
            var0.setItemMeta(var1);
         }

         return var0;
      } else {
         return var0;
      }
   }

   static boolean counts(YamlConfiguration var0) {
      boolean var1 = false;

      for (String var3 : List.of("e580_wither_skull", "e580_netherite")) {
         String var4 = "rewards." + var3 + ".";
         if (var0.isConfigurationSection("rewards." + var3)) {
            Material var5 = var3.endsWith("wither_skull") ? Material.WITHER_SKELETON_SKULL : Material.NETHERITE_INGOT;
            if (var0.getInt(var4 + "display.amount", 1) != 2) {
               var0.set(var4 + "display.amount", 2);
               var1 = true;
            }

            ConfigurationSection var6 = var0.getConfigurationSection("items");
            if (var6 != null) {
               for (String var9 : var6.getKeys(false)) {
                  if ((var9.equals(var3) || var9.startsWith(var3 + "_"))
                     && var6.get(var9) instanceof ItemStack var7
                     && var7.getType() == var5
                     && var7.getAmount() != 2) {
                     ItemStack var17 = var7.clone();
                     var17.setAmount(2);
                     var6.set(var9, var17);
                     var1 = true;
                  }
               }
            }

            ArrayList var14 = new ArrayList();
            boolean var15 = false;

            for (Map var18 : var0.getMapList(var4 + "items")) {
               LinkedHashMap var11 = new LinkedHashMap();
               var18.forEach((var1x, var2) -> var11.put(var1x.toString(), var2));
               if (!(var11.get("amount") instanceof Number var12 && var12.intValue() == 2)) {
                  var11.put("amount", 2);
                  var15 = true;
               }

               var14.add(var11);
            }

            if (var15) {
               var0.set(var4 + "items", var14);
               var1 = true;
            }
         }
      }

      return var1;
   }

   static void migrate(JavaPlugin var0) throws Exception {
      for (CrateEngine556.Type var2 : new ArrayList<>(CrateEngine556.types.values())) {
         YamlConfiguration var3 = new YamlConfiguration();
         var3.loadFromString(var2.cfg.saveToString());
         boolean var4 = var2.id.equals("Expert") && counts(var3);
         ConfigurationSection var5 = var3.getConfigurationSection("items");
         if (var5 != null) {
            for (String var8 : var5.getKeys(false)) {
               if (var5.get(var8) instanceof ItemStack var6) {
                  ItemStack var15 = glow(var6.clone());
                  if (!var15.equals(var6)) {
                     var5.set(var8, var15);
                     var4 = true;
                  }
               }
            }
         }

         if (var4) {
            CrateEngine556.Type var10 = new CrateEngine556.Type(var2.id, var3);
            if (var2.rewards.size() != var10.rewards.size()) {
               throw new IllegalStateException("Gewinnanzahl verändert: " + var2.id);
            }

            for (CrateEngine556.Reward var13 : var10.rewards) {
               if (!CrateEngine556.canAward(var13)) {
                  throw new IllegalStateException("Gewinn nicht ausgebbar: " + var13.id);
               }
            }

            Path var12 = var0.getDataFolder().toPath().resolve("crates/" + var2.id + ".yml");
            Path var14 = var0.getDataFolder().toPath().resolve("crate-migration-backup/content654/" + var2.id + ".yml");
            Files.createDirectories(var14.getParent());
            if (Files.exists(var12) && !Files.exists(var14)) {
               Files.copy(var12, var14);
            }

            LuxuryAccounts582.atomic(var3, var12);
            CrateEngine556.types.put(var2.id, var10);
            var0.getLogger().info("Crate " + var2.id + ": Mengen/Schwamm-Glanz aktualisiert; Schlüssel bleiben erhalten.");
         }
      }
   }

   static void inventory(Inventory var0) {
      for (int var1 = 0; var1 < var0.getSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         if (var2 != null) {
            ItemStack var3 = glow(var2.clone());
            if (!var3.equals(var2)) {
               var0.setItem(var1, var3);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void opened(InventoryOpenEvent var1) {
      inventory(var1.getInventory());
      inventory(var1.getPlayer().getInventory());
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void joined(PlayerJoinEvent var1) {
      Bukkit.getScheduler().runTask(plugin, () -> inventory(var1.getPlayer().getInventory()));
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      listener = new ContentFix654();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      Bukkit.getScheduler().runTaskLater(var0, () -> {
         try {
            migrate(var0);

            for (Player var2 : Bukkit.getOnlinePlayers()) {
               inventory(var2.getInventory());
            }
         } catch (Exception var3) {
            var0.getLogger().log(Level.SEVERE, "Crate-Korrektur konnte nicht gespeichert werden", var3);
         }
      }, 1L);
   }

   static void close() {
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      plugin = null;
   }
}
