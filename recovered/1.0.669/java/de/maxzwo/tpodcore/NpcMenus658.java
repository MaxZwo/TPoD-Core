package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;

final class NpcMenus658 {
   static final Set<String> RETIRED = Set.of("repariernachricht", "smaragdgrünumwandler", "smaragdgruenumwandler");
   static final String HINT = "&7&o*RECHTSKLICK*";

   static Component hint() {
      return Component.text("*RECHTSKLICK*", NamedTextColor.GRAY).decorate(TextDecoration.ITALIC);
   }

   static String root(String var0) {
      String var1 = var0.trim().replaceFirst("^/", "").split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
      return var1.substring(var1.lastIndexOf(58) + 1);
   }

   static String menuCommand(String var0) {
      return switch (root(var0)) {
         case "repariernachricht" -> "repair";
         case "smaragdgrünumwandler", "smaragdgruenumwandler" -> "emerald";
         default -> "";
      };
   }

   static String namedMenu(String var0) {
      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "smaggi", "smaragdgrün", "smaragdgruen", "smaragdgrünumwandler", "smaragdgruenumwandler" -> "emerald";
         case "reparieren", "item reparieren" -> "repair";
         default -> "";
      };
   }

   static boolean shop(ConfigurationSection var0) {
      return Set.of("onlineshop", "talershop", "tp-talershop", "tp-taler shop").contains(var0.getString("name", "").toLowerCase(Locale.ROOT));
   }

   static Component shopName(long var0) {
      String var2 = "TP-TALER SHOP";
      Object var3 = Component.text("\ue301 ", NamedTextColor.YELLOW);
      int[] var4 = var2.codePoints().toArray();

      for (int var5 = 0; var5 < var4.length; var5++) {
         double var6 = (1.0 + Math.sin((var5 - var0 * 0.6) * Math.PI / 6.0)) / 2.0;
         int var8 = (int)Math.round(170.0 + 85.0 * var6);
         var3 = var3.append(Component.text(new String(Character.toChars(var4[var5])), TextColor.color(255, var8, 0)).decorate(TextDecoration.BOLD));
      }

      return var3.append(Component.text(" \ue301", NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC, false);
   }

   static Component name(ConfigurationSection var0, String var1, long var2) {
      return shop(var0) ? shopName(var2) : NpcMannequins654.text(var0.getString("displayName", var0.getString("name", var1)), null);
   }

   static boolean migrate(YamlConfiguration var0) {
      if (var0.getInt("npc-ui-version", 0) >= 658) {
         return false;
      }

      ConfigurationSection var1 = var0.getConfigurationSection("npcs");
      if (var1 != null) {
         for (String var3 : var1.getKeys(false)) {
            ConfigurationSection var4 = var1.getConfigurationSection(var3);
            String var5 = var4.getString("name", var3);
            if (var5.equalsIgnoreCase("Auktionen") || var5.equalsIgnoreCase("Auktion")) {
               var4.set("displayName", "&6&lAuktionen");
            }

            if (shop(var4)) {
               var4.set("displayName", "&e\ue301 &6&lTP-TALER SHOP &e\ue301");
            }

            String var6 = namedMenu(var5);
            boolean var7 = false;
            ConfigurationSection var8 = var4.getConfigurationSection("actions");
            if (var8 != null) {
               for (String var10 : var8.getKeys(false)) {
                  ConfigurationSection var11 = var8.getConfigurationSection(var10);
                  if (var11 != null) {
                     boolean var12 = false;

                     for (String var14 : var11.getKeys(false)) {
                        ConfigurationSection var15 = var11.getConfigurationSection(var14);
                        if (var15 != null) {
                           String var16 = var15.getString("action", "");
                           String var17 = var16.equals("player_command") ? menuCommand(var15.getString("value", "")) : "";
                           if (var17.isEmpty()
                              && var16.equals("player_command")
                              && var6.equals("repair")
                              && Set.of("repair", "fix").contains(root(var15.getString("value", "")))) {
                              var17 = "repair";
                           }

                           if (!var17.isEmpty()) {
                              var15.set("action", "open_menu");
                              var15.set("value", var17);
                              var12 = true;
                              var7 = true;
                           }

                           if (var16.equals("open_menu")) {
                              var12 = true;
                              var7 = true;
                           }
                        }
                     }

                     if (var12) {
                        for (String var22 : var11.getKeys(false)) {
                           if (var11.getString(var22 + ".action", "").equals("wait")) {
                              var11.set(var22 + ".value", "0");
                           }
                        }
                     }
                  }
               }
            }

            if (!var6.isEmpty() && !var7) {
               String var18 = "actions.RIGHT_CLICK.";
               ConfigurationSection var19 = var4.getConfigurationSection("actions.RIGHT_CLICK");
               int var20 = var19 == null ? 1 : var19.getKeys(false).stream().mapToInt(Integer::parseInt).max().orElse(0) + 1;
               var4.set(var18 + var20 + ".action", "open_menu");
               var4.set(var18 + var20 + ".value", var6);
            }
         }
      }

      var0.set("npc-ui-version", 658);
      return true;
   }

   static void migrateFile(JavaPlugin var0, Path var1, YamlConfiguration var2) throws Exception {
      if (var2.getInt("npc-ui-version", 0) < 658) {
         YamlConfiguration var3 = new YamlConfiguration();
         var3.loadFromString(var2.saveToString());
         migrate(var3);
         NpcMannequins654.validate(var3);
         if (Files.isRegularFile(var1)) {
            Path var4 = var1.resolveSibling("mannequins.yml.tpod-before658.bak");
            if (!Files.exists(var4)) {
               Files.copy(var1, var4);
            }
         }

         LuxuryAccounts582.atomic(var3, var1);
         var2.loadFromString(var3.saveToString());
      }
   }

   static boolean open(Player var0, String var1) throws Exception {
      if (!var0.isOnline()) {
         return false;
      }

      switch (var1) {
         case "spawn":
            if (Navigation627.blocked(var0)) {
               return false;
            }

            playerCommand(var0, "tpod-core:spawn");
            return true;
         case "repair":
            Repair517.command(var0, new String[0]);
            return true;
         case "emerald":
            if (!SpecialSystems573.enabled("emerald")) {
               var0.sendMessage(Pets608.text("&cDieses System ist derzeit deaktiviert."));
               return false;
            }

            Object var4 = Leaderboard651.call(NpcMannequins654.plugin, "si573_getEmeraldConverterMenu");
            Leaderboard651.call(var4, "open", var0);
            return true;
         default:
            throw new IllegalArgumentException("Unbekanntes NPC-Menü: " + var1);
      }
   }

   static void playerCommand(Player var0, String var1) {
      String var2 = "/" + var1.replaceFirst("^/", "");
      PlayerCommandPreprocessEvent var3 = new PlayerCommandPreprocessEvent(var0, var2);
      Bukkit.getPluginManager().callEvent(var3);
      if (!var3.isCancelled()) {
         String var4 = var3.getMessage();
         if (var4.startsWith("/") && var4.length() >= 2 && var4.indexOf(10) < 0 && var4.indexOf(13) < 0 && var4.indexOf(0) < 0) {
            Bukkit.dispatchCommand(var0, var4.substring(1));
         }
      }
   }

   static void retire(JavaPlugin var0) {
      Map var1 = Bukkit.getCommandMap().getKnownCommands();
      Set var2 = Collections.newSetFromMap(new IdentityHashMap());

      for (Entry var4 : new ArrayList(var1.entrySet())) {
         Command var5 = (Command)var4.getValue();
         if (RETIRED.contains(root((String)var4.getKey()))
            && (
               var5 instanceof PluginIdentifiableCommand var6 && var6.getPlugin() == var0
                  || var5.getClass().getClassLoader() == var0.getClass().getClassLoader()
            )) {
            var2.add(var5);
         }
      }

      for (Entry var9 : new ArrayList(var1.entrySet())) {
         if (var2.contains(var9.getValue()) && var1.get(var9.getKey()) == var9.getValue()) {
            var1.remove(var9.getKey());
         }
      }

      for (String var10 : RETIRED) {
         var0.getConfig().set("rank-benefits.commands." + var10 + ".prepared-only", true);
      }
   }
}
