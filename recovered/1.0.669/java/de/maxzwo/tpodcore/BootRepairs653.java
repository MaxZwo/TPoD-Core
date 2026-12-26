package de.maxzwo.tpodcore;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

final class BootRepairs653 {
   static boolean done;

   static String line(String var0, Pattern var1) {
      Matcher var2 = var1.matcher(var0);
      StringBuffer var3 = new StringBuffer();

      while (var2.find()) {
         int var4 = var0.indexOf(var2.group(1), var2.end());
         boolean var5 = var4 >= 0 && var0.substring(var4 + 1).stripLeading().startsWith(":");
         var2.appendReplacement(var3, Matcher.quoteReplacement(var5 ? var2.group(1) + ".*" : var2.group()));
      }

      var2.appendTail(var3);
      return var3.toString();
   }

   static String fixed(String var0) {
      StringBuilder var1 = new StringBuilder();
      boolean var2 = false;
      Pattern var3 = Pattern.compile(
         "([\"'])\\*(?=(?:\\(\\?i\\)async chat thread|There are |Online players |(?:\\\\){1,2}\\*(?:\\\\){1,2}\\*No online players))"
      );

      for (String var7 : var0.split("(?<=\\n)", -1)) {
         String var8 = var7.stripLeading();
         if (var7.startsWith("DiscordConsoleChannelFilters:")) {
            var2 = true;
         } else if (var2 && !var7.isBlank() && !Character.isWhitespace(var7.charAt(0)) && !var8.startsWith("#")) {
            var2 = false;
         }

         var1.append(var2 ? line(var7, var3) : var7);
      }

      return var1.toString();
   }

   static boolean repair(Path var0) throws Exception {
      String var1 = Files.readString(var0, StandardCharsets.UTF_8);
      String var2 = fixed(var1);
      if (var1.equals(var2)) {
         return false;
      }

      YamlConfiguration var3 = new YamlConfiguration();
      YamlConfiguration var4 = new YamlConfiguration();
      var3.options().pathSeparator('\u0001');
      var4.options().pathSeparator('\u0001');
      var3.loadFromString(var1);
      var4.loadFromString(var2);
      ConfigurationSection var5 = var3.getConfigurationSection("DiscordConsoleChannelFilters");
      ConfigurationSection var6 = var4.getConfigurationSection("DiscordConsoleChannelFilters");
      if (var5 != null && var6 != null && var5.getKeys(false).size() == var6.getKeys(false).size()) {
         Path var7 = var0.resolveSibling(var0.getFileName() + ".tpod-before653.bak");
         if (!Files.exists(var7)) {
            Files.copy(var0, var7);
         }

         Path var8 = Files.createTempFile(var0.getParent(), "tpod-filter653-", ".tmp");

         try {
            Files.writeString(var8, var2, StandardCharsets.UTF_8);

            try {
               Files.move(var8, var0, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException var13) {
               Files.move(var8, var0, StandardCopyOption.REPLACE_EXISTING);
            }
         } finally {
            Files.deleteIfExists(var8);
         }

         return true;
      } else {
         throw new IllegalStateException("Filter-Schlüssel kollidieren; Datei bleibt unverändert");
      }
   }

   static void refresh() {
      if (!done) {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("DiscordSRV");
         if (var0 != null && var0.isEnabled()) {
            try {
               Path var1 = ((File)Leaderboard651.call(var0, "getConfigFile")).toPath();
               if (!Files.isRegularFile(var1)) {
                  return;
               }

               if (repair(var1)) {
                  Leaderboard651.call(var0, "reloadConfig");
                  Leaderboard651.call(var0, "reloadRegexes");
                  var0.getLogger()
                     .info(
                        "TPoD: Fehlerhafte führende * in den vier bekannten Konsolenfiltern korrigiert; Original in config.yml.tpod-before653.bak gesichert."
                     );
               }

               done = true;
            } catch (Exception var2) {
               done = true;
               var0.getLogger().warning("TPoD: Konsolenfilter konnten nicht repariert werden (" + var2.getClass().getSimpleName() + ").");
            }
         }
      }
   }
}
