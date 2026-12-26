package de.maxzwo.tpodcore;

import github.scarsz.discordsrv.DiscordSRV;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

final class DiscordSetup642 {
   static Map<String, Object> changes(String var0) {
      LinkedHashMap var1 = new LinkedHashMap();
      switch (var0) {
         case "config.yml":
            var1.put("MinecraftDiscordAccountLinkedUsePM", false);
            var1.put("MinecraftDiscordAccountLinkedRoleNameToAddUserTo", "");
            var1.put("MinecraftDiscordAccountLinkedAllowRelinkBySendingANewCode", false);
            var1.put("Channels.link", null);
            break;
         case "synchronization.yml":
            var1.put("GroupRoleSynchronizationGroupsAndRolesToSync", Map.of());
            var1.put("BanSynchronizationDiscordToMinecraft", false);
            var1.put("BanSynchronizationMinecraftToDiscord", false);
            break;
         case "linking.yml":
            var1.put("Require linked account to play.Enabled", false);
            break;
         default:
            throw new IllegalArgumentException(var0);
      }

      return var1;
   }

   static ConfigurationSection parent(YamlConfiguration var0, String var1, boolean var2) {
      String[] var3 = var1.split("\\.");
      Object var4 = var0;

      for (int var5 = 0; var5 < var3.length - 1; var5++) {
         ConfigurationSection var6 = var4.getConfigurationSection(var3[var5]);
         if (var6 == null) {
            if (!var2) {
               return null;
            }

            var6 = var4.createSection(var3[var5]);
         }

         var4 = var6;
      }

      return (ConfigurationSection)var4;
   }

   static Object value(YamlConfiguration var0, String var1) {
      ConfigurationSection var2 = parent(var0, var1, false);
      return var2 == null ? null : var2.get(var1.substring(var1.lastIndexOf(46) + 1));
   }

   static void put(YamlConfiguration var0, String var1, Object var2) {
      ConfigurationSection var3 = parent(var0, var1, var2 != null);
      if (var3 != null) {
         var3.set(var1.substring(var1.lastIndexOf(46) + 1), var2);
      }
   }

   static boolean update(YamlConfiguration var0, String var1) {
      boolean var2 = false;

      for (Entry var4 : changes(var1).entrySet()) {
         Object var5 = value(var0, (String)var4.getKey());
         boolean var6 = var4.getValue() instanceof Map var9 && var9.isEmpty()
            ? var5 instanceof ConfigurationSection var8 && var8.getKeys(false).isEmpty() || var5 instanceof Map var7 && var7.isEmpty()
            : Objects.equals(var5, var4.getValue());
         if (!var6) {
            put(var0, (String)var4.getKey(), var4.getValue());
            var2 = true;
         }
      }

      return var2;
   }

   static boolean prepare() throws Exception {
      if (!DiscordSRV.isReady) {
         return false;
      }

      DiscordSRV var0 = DiscordSRV.getPlugin();
      boolean var1 = false;

      for (File var3 : List.of(var0.getConfigFile(), var0.getSynchronizationFile(), var0.getLinkingFile())) {
         Path var4 = var3.toPath();
         if (!Files.isRegularFile(var4)) {
            throw new IllegalStateException("DiscordSRV-Datei fehlt: " + var3.getName());
         }

         YamlConfiguration var5 = new YamlConfiguration();
         var5.options().pathSeparator('\u0001');
         var5.load(var3);
         if (update(var5, var3.getName())) {
            Path var6 = var4.resolveSibling(var4.getFileName() + ".tpod-before-642.bak");
            if (!Files.exists(var6)) {
               Files.copy(var4, var6);
            }

            LuxuryAccounts582.atomic(var5, var4);
            var1 = true;
         }
      }

      if (var1) {
         var0.reloadConfig();
         var0.reloadChannels();
         Discord640.plugin
            .getLogger()
            .info(
               "DiscordSRV für TPoD-Verifizierung vorbereitet; Originaldateien als .tpod-before-642.bak gesichert. Kontoverknüpfungen und Bot-Zugangsdaten bleiben erhalten."
            );
      }

      return true;
   }
}
