package de.maxzwo.tpodcore;

import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

final class DiscordRepair654 {
   static boolean done;
   static boolean reloadNeeded;

   static boolean known(String var0) {
      return var0.equals("*Online players \\(")
         || var0.equals("*\\*\\*No online players\\*\\*")
         || var0.equals(".*Online players \\(")
         || var0.equals(".*\\*\\*No online players\\*\\*");
   }

   static String corrected(String var0) {
      return var0.contains("No online players") ? ".*\\*\\*No online players\\*\\*.*" : ".*Online players \\(.*";
   }

   static String rootKey(String var0) {
      boolean var1 = false;
      boolean var2 = false;
      boolean var3 = false;

      for (int var4 = 0; var4 < var0.length(); var4++) {
         char var5 = var0.charAt(var4);
         if (var3) {
            var3 = false;
         } else if (var5 == '\\' && var2) {
            var3 = true;
         } else if (var5 == '\'' && !var2) {
            var1 = !var1;
         } else if (var5 == '"' && !var1) {
            var2 = !var2;
         } else if (var5 == ':' && !var1 && !var2) {
            try {
               YamlConfiguration var6 = new YamlConfiguration();
               var6.options().pathSeparator('\u0001');
               var6.loadFromString(var0.substring(0, var4) + ": 1");
               if (!var6.getKeys(false).isEmpty()) {
                  return (String)var6.getKeys(false).iterator().next();
               }
            } catch (Exception var7) {
            }
            break;
         }
      }

      return null;
   }

   static Map<String, Object> values(ConfigurationSection var0) {
      LinkedHashMap var1 = new LinkedHashMap();

      for (String var3 : var0.getKeys(false)) {
         Object var4 = var0.get(var3);
         var1.put(var3, var4 instanceof ConfigurationSection var5 ? values(var5) : var4);
      }

      return var1;
   }

   static Object value(YamlConfiguration var0, String var1) {
      Object var2 = var0.get(var1);
      return var2 instanceof ConfigurationSection var3 ? values(var3) : var2;
   }

   static String fixed(String var0) throws Exception {
      YamlConfiguration var1 = new YamlConfiguration();
      var1.options().pathSeparator('\u0001');
      var1.loadFromString(var0);
      HashSet var2 = new HashSet<>(List.of("DiscordConsoleChannelId", "DiscordConsoleChannelFilters"));

      for (String var4 : var1.getKeys(false)) {
         if (known(var4)) {
            var2.add(var4);
         }
      }

      LinkedHashMap var13 = new LinkedHashMap();

      for (String var5 : List.of("DiscordChatChannelDiscordFilters", "DiscordChatChannelGameFilters")) {
         ConfigurationSection var6 = var1.getConfigurationSection(var5);
         if (var6 != null) {
            Map var7 = values(var6);
            boolean var8 = false;

            for (String var10 : new ArrayList(var7.keySet())) {
               if (known(var10)) {
                  String var11 = corrected(var10);
                  Object var12 = var7.get(var10);
                  if (var7.containsKey(var11) && !Objects.equals(var7.get(var11), var12)) {
                     throw new IllegalStateException("Kollidierende Chatfilter in " + var5);
                  }

                  var7.remove(var10);
                  var7.put(var11, var12);
                  var8 = true;
               }
            }

            if (var8) {
               var2.add(var5);
               var13.put(var5, var7);
            }
         }
      }

      StringBuilder var15 = new StringBuilder();
      boolean var16 = false;

      for (String var27 : var0.split("(?<=\\n)", -1)) {
         if (!var27.isBlank() && !Character.isWhitespace(var27.charAt(0)) && !var27.startsWith("#")) {
            String var30 = rootKey(var27);
            var16 = var30 != null && var2.contains(var30);
         }

         if (!var16) {
            var15.append(var27);
         }
      }

      if (var15.length() > 0 && var15.charAt(var15.length() - 1) != '\n') {
         var15.append('\n');
      }

      for (Entry var21 : var13.entrySet()) {
         YamlConfiguration var24 = new YamlConfiguration();
         var24.options().pathSeparator('\u0001');
         var24.createSection((String)var21.getKey(), (Map)var21.getValue());
         var15.append(var24.saveToString());
      }

      var15.append("DiscordConsoleChannelId: \"\"\nDiscordConsoleChannelFilters: {}\n");
      String var19 = var15.toString();
      YamlConfiguration var22 = new YamlConfiguration();
      var22.options().pathSeparator('\u0001');
      var22.loadFromString(var19);

      for (String var28 : var1.getKeys(false)) {
         if (!var2.contains(var28) && !Objects.equals(value(var1, var28), value(var22, var28))) {
            throw new IllegalStateException("Andere Discord-Einstellung verändert: " + var28);
         }
      }

      for (Entry var29 : var13.entrySet()) {
         if (!Objects.equals(var29.getValue(), value(var22, (String)var29.getKey()))) {
            throw new IllegalStateException("Chatfilter konnten nicht unverändert übernommen werden: " + (String)var29.getKey());
         }
      }

      return var19;
   }

   static boolean repair(Path var0) throws Exception {
      String var1 = Files.readString(var0);
      String var2 = fixed(var1);
      if (var1.equals(var2)) {
         return false;
      }

      Path var3 = var0.resolveSibling(var0.getFileName() + ".tpod-before656.bak");
      if (!Files.exists(var3)) {
         Files.copy(var0, var3);
      }

      Path var4 = Files.createTempFile(var0.getParent(), "tpod-discord656-", ".tmp");

      try {
         Files.writeString(var4, var2);

         try {
            Files.move(var4, var0, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var9) {
            Files.move(var4, var0, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(var4);
      }

      return true;
   }

   static void prepare(Object var0) {
      if (var0 instanceof JavaPlugin var1) {
         try {
            Path var3 = (Bukkit.getPluginManager().getPlugin("DiscordSRV") instanceof JavaPlugin var4
                  ? var4.getDataFolder().toPath()
                  : var1.getDataFolder().toPath().getParent().resolve("DiscordSRV"))
               .resolve("config.yml");
            if (Files.isRegularFile(var3) && repair(var3)) {
               reloadNeeded = true;
               var1.getLogger()
                  .info("TPoD Discord: bekannte Chatfilter vor dem Serverstart korrigiert; Konsolenweiterleitung aus. Sicherung: config.yml.tpod-before656.bak");
            }
         } catch (Exception var5) {
            var1.getLogger().warning("TPoD Discord-Vorbereitung fehlgeschlagen: " + var5.getClass().getSimpleName());
         }
      }
   }

   static void refresh() {
      if (!done) {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("DiscordSRV");
         if (var0 != null && var0.isEnabled()) {
            try {
               if (!Boolean.TRUE.equals(var0.getClass().getField("isReady").get(null))) {
                  return;
               }

               Path var1 = ((File)Leaderboard651.call(var0, "getConfigFile")).toPath();
               if (repair(var1) || reloadNeeded) {
                  Leaderboard651.call(var0, "reloadConfig");
                  Leaderboard651.call(var0, "reloadRegexes");
                  reloadNeeded = false;
                  var0.getLogger().info("TPoD: Chatfilter korrigiert und Konsolenweiterleitung deaktiviert; Original als .tpod-before656.bak gesichert.");
               }

               done = true;
            } catch (Exception var2) {
               done = true;
               var0.getLogger().warning("TPoD Discord-Konfiguration konnte nicht bereinigt werden: " + var2.getClass().getSimpleName());
            }
         }
      }
   }
}
