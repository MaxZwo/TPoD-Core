package de.maxzwo.tpodcore;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class BedrockBoard652 {
   static JavaPlugin plugin;
   static BukkitTask timer;
   static Object manager;
   static final Map<String, Object> boards = new HashMap<>();
   static final Set<UUID> sent = new HashSet<>();
   static final Set<String> warned = new HashSet<>();

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Leaderboard651.call(var0, var1, var2);
   }

   static List<String> lines(List<String> var0) {
      return var0.stream().map(Bedrock652::plain).limit(15L).toList();
   }

   static void refresh() {
      if (plugin.getConfig().getBoolean("bedrock.scoreboard.enabled", true)) {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("TAB");
         if (var0 != null && var0.isEnabled()) {
            try {
               Class var1 = Class.forName("me.neznamy.tab.api.TabAPI", true, var0.getClass().getClassLoader());
               Object var2 = TabReady574.instance(var1);
               if (var2 == null) {
                  return;
               }

               Object var3 = call(var2, "getScoreboardManager");
               if (var3 == null) {
                  warn("disabled", "Bedrock-Scoreboard: Scoreboard-Funktion in TAB ist ausgeschaltet.");
                  return;
               }

               if (manager != var3) {
                  manager = var3;
                  boards.clear();
                  sent.clear();
               }

               YamlConfiguration var4 = null;

               for (Player var6 : Bukkit.getOnlinePlayers()) {
                  if (Bedrock652.player(var6) && !sent.contains(var6.getUniqueId())) {
                     Object var7 = call(var2, "getPlayer", var6.getUniqueId());
                     if (var7 != null && !Boolean.TRUE.equals(call(manager, "hasCustomScoreboard", var7))) {
                        if (var4 == null) {
                           var4 = YamlConfiguration.loadConfiguration(new File(var0.getDataFolder(), "config.yml"));
                        }

                        ConfigurationSection var8 = var4.getConfigurationSection("scoreboard.scoreboards");
                        if (var8 != null && !var8.getKeys(false).isEmpty()) {
                           String var9 = plugin.getConfig().getString("bedrock.scoreboard.source", "");
                           Object var10 = call(manager, "getActiveScoreboard", var7);
                           if (var9.isBlank() && var10 != null) {
                              var9 = String.valueOf(call(var10, "getName"));
                           }

                           if (!var8.contains(var9)) {
                              var9 = var8.contains("scoreboard") ? "scoreboard" : (String)var8.getKeys(false).iterator().next();
                           }

                           String var11 = var9;
                           Object var12 = boards.get(var11);
                           if (var12 == null) {
                              String var13 = Bedrock652.plain(var8.getString(var11 + ".title", "TPoD"));
                              if (ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', var13)).isBlank()) {
                                 var13 = "&e&lTPoD";
                              }

                              var12 = call(manager, "createScoreboard", "tpod-bedrock652-" + boards.size(), var13, lines(var8.getStringList(var11 + ".lines")));
                              boards.put(var11, var12);
                           }

                           send(manager, var7, var12);
                           sent.add(var6.getUniqueId());
                        } else {
                           warn("empty", "Bedrock-Scoreboard: Keine vorhandene TAB-Vorlage gefunden.");
                        }
                     }
                  }
               }

               sent.removeIf(var0x -> Bukkit.getPlayer(var0x) == null);
            } catch (Exception var14) {
               if (!TabReady574.unavailable(var14)) {
                  warn(
                     var14.getClass().getName(),
                     "Bedrock-Scoreboard: TAB-Anbindung fehlgeschlagen (" + var14.getClass().getSimpleName() + "). TAB-Version prüfen."
                  );
               }
            }
         }
      }
   }

   static void send(Object var0, Object var1, Object var2) throws Exception {
      try {
         call(var0, "showScoreboard", var1, var2);
      } catch (NoSuchMethodException var4) {
         call(var0, "sendScoreboard", var1, var2);
      }
   }

   static void release(Player var0) {
      if (sent.remove(var0.getUniqueId()) && manager != null) {
         try {
            Plugin var1 = Bukkit.getPluginManager().getPlugin("TAB");
            if (var1 == null) {
               return;
            }

            Object var2 = TabReady574.instance(Class.forName("me.neznamy.tab.api.TabAPI", true, var1.getClass().getClassLoader()));
            Object var3 = call(var2, "getPlayer", var0.getUniqueId());
            Object var4 = call(manager, "getActiveScoreboard", var3);
            if (boards.containsValue(var4)) {
               call(manager, "resetScoreboard", var3);
            }
         } catch (Exception var5) {
            warn("reset", "Bedrock-Scoreboard konnte beim Weltwechsel nicht freigegeben werden.");
         }
      }
   }

   static void warn(String var0, String var1) {
      if (warned.add(var0)) {
         plugin.getLogger().warning(var1);
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      var0.getConfig().addDefault("bedrock.scoreboard.enabled", true);
      var0.getConfig().addDefault("bedrock.scoreboard.source", "");
      timer = Bukkit.getScheduler().runTaskTimer(var0, BedrockBoard652::refresh, 40L, 40L);
   }

   static void close() {
      if (timer != null) {
         timer.cancel();
      }

      timer = null;

      for (Object var1 : boards.values()) {
         try {
            call(var1, "unregister");
         } catch (Exception var3) {
         }
      }

      boards.clear();
      sent.clear();
      warned.clear();
      manager = null;
      plugin = null;
   }
}
