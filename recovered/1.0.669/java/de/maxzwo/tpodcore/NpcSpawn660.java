package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

final class NpcSpawn660 {
   static World lobby(String var0) {
      return Navigation627.world("Lobby");
   }

   static boolean named(ConfigurationSection var0) {
      return spawnName(var0.getString("name", "")) || spawnName(var0.getString("displayName", ""));
   }

   static boolean spawnName(String var0) {
      return Set.of("spawn", "spawnnpc", "lobbyspawn").contains(Format532.plain(var0).toLowerCase(Locale.ROOT).replaceAll("[ _-]", ""));
   }

   static boolean ensureAction(ConfigurationSection var0) {
      if (var0 != null && named(var0)) {
         for (String var2 : List.of("RIGHT_CLICK", "ANY_CLICK")) {
            for (Map var4 : NpcMannequins654.actions(var0, var2)) {
               if (!Set.of("need_permission", "wait", "block_until_done", "play_sound", "message").contains(var4.get("action"))) {
                  return false;
               }
            }
         }

         ConfigurationSection var5 = var0.getConfigurationSection("actions.RIGHT_CLICK");
         int var6 = var5 == null ? 1 : var5.getKeys(false).stream().mapToInt(Integer::parseInt).max().orElse(0) + 1;
         var0.set("actions.RIGHT_CLICK." + var6 + ".action", "open_menu");
         var0.set("actions.RIGHT_CLICK." + var6 + ".value", "spawn");
         return true;
      } else {
         return false;
      }
   }

   static void repairMissing(Path var0, YamlConfiguration var1) throws Exception {
      YamlConfiguration var2 = new YamlConfiguration();
      var2.loadFromString(var1.saveToString());
      boolean var3 = false;
      ConfigurationSection var4 = var2.getConfigurationSection("npcs");
      if (var4 != null) {
         for (String var6 : var4.getKeys(false)) {
            var3 |= ensureAction(var4.getConfigurationSection(var6));
         }
      }

      if (var3) {
         NpcMannequins654.validate(var2);
         Path var7 = var0.resolveSibling("mannequins.yml.tpod-before661.bak");
         if (Files.isRegularFile(var0) && !Files.exists(var7)) {
            Files.copy(var0, var7);
         }

         LuxuryAccounts582.atomic(var2, var0);
         var1.loadFromString(var2.saveToString());
      }
   }

   static boolean command(String var0) {
      String[] var1 = var0.trim().replaceFirst("^/", "").split("\\s+");
      String var2 = NpcMenus658.root(var1[0]);
      return var1.length == 1 && var2.equals("spawn")
         || var1.length == 2 && Set.of("warp", "warps", "warplist").contains(var2) && var1[1].equalsIgnoreCase("spawn");
   }

   static boolean change(YamlConfiguration var0) {
      if (var0.getInt("npc-spawn-action-version", 0) >= 660) {
         return false;
      }

      ConfigurationSection var1 = var0.getConfigurationSection("npcs");
      if (var1 != null) {
         for (String var3 : var1.getKeys(false)) {
            ConfigurationSection var4 = var1.getConfigurationSection(var3);
            boolean var5 = named(var4);
            boolean var6 = false;
            ConfigurationSection var7 = var4.getConfigurationSection("actions");
            if (var7 != null) {
               for (String var9 : var7.getKeys(false)) {
                  ConfigurationSection var10 = var7.getConfigurationSection(var9);
                  if (var10 != null) {
                     for (String var12 : var10.getKeys(false)) {
                        ConfigurationSection var13 = var10.getConfigurationSection(var12);
                        if (var13 != null) {
                           String var14 = var13.getString("action", "");
                           String var15 = var13.getString("value", "");
                           if ((!var14.equals("player_command") || !command(var15))
                              && (
                                 !var5
                                    || !var14.equals("console_command")
                                    || !command(var15) && !var15.trim().matches("(?i)^/?(?:tpod-core:)?spawn\\s+\\{player}$")
                              )) {
                              if (var14.equals("open_menu") && var15.equals("spawn")) {
                                 var6 = true;
                              }
                           } else {
                              var13.set("action", "open_menu");
                              var13.set("value", "spawn");
                              var6 = true;
                           }
                        }
                     }
                  }
               }
            }

            if (var5 && !var6) {
               ConfigurationSection var16 = var4.getConfigurationSection("actions.RIGHT_CLICK");
               int var17 = var16 == null ? 1 : var16.getKeys(false).stream().mapToInt(Integer::parseInt).max().orElse(0) + 1;
               var4.set("actions.RIGHT_CLICK." + var17 + ".action", "open_menu");
               var4.set("actions.RIGHT_CLICK." + var17 + ".value", "spawn");
            }
         }
      }

      var0.set("npc-spawn-action-version", 660);
      return true;
   }

   static void migrate(Path var0, YamlConfiguration var1) throws Exception {
      if (var1.getInt("npc-spawn-action-version", 0) < 660) {
         YamlConfiguration var2 = new YamlConfiguration();
         var2.loadFromString(var1.saveToString());
         change(var2);
         NpcMannequins654.validate(var2);
         Path var3 = var0.resolveSibling("mannequins.yml.tpod-before660.bak");
         if (Files.isRegularFile(var0) && !Files.exists(var3)) {
            Files.copy(var0, var3);
         }

         LuxuryAccounts582.atomic(var2, var0);
         var1.loadFromString(var2.saveToString());
      }
   }
}
