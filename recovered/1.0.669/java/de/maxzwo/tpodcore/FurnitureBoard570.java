package de.maxzwo.tpodcore;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class FurnitureBoard570 {
   static final String TOKEN = "%tpod_furniture_line%";
   static Object api;
   static final Set<Object> boards = Collections.newSetFromMap(new IdentityHashMap<>());
   static boolean warned;

   static String line(Object var0) {
      try {
         UUID var1 = (UUID)Vote552.call(var0, "getUniqueId");
         Player var2 = Bukkit.getPlayer(var1);
         if (var2 != null && var2.getWorld().getName().equalsIgnoreCase("Ikea")) {
            Object var3 = Vote552.call(Crates555.plugin, "economy");
            double var4 = ((Number)Vote552.call(var3, "balance", var1, var2.getName(), "moebeltokens")).doubleValue();
            return (
                  Pack550.currentPack(var2)
                     ? "&f\ue302&#5645BC"
                     : "&#5645BC" + Vote552.call(Vote552.call(var3, "currency", "moebeltokens"), "symbol").toString()
               )
               + " "
               + CratePreview567.money(var4);
         } else {
            return "";
         }
      } catch (Exception var6) {
         return "";
      }
   }

   static List<String> merge(List<String> var0, boolean var1) {
      ArrayList var2 = new ArrayList(var0);
      if (!var1 && var2.stream().anyMatch(Pvp543::statisticLine)) {
         var2.removeIf(var0x -> var0x.contains("%tpod_furniture_line%"));
         return PvpLayout574.spacer(var2);
      }

      if (var2.stream().anyMatch(var0x -> var0x.contains("%tpod_furniture_line%") || var0x.toLowerCase(Locale.ROOT).contains("moebeltoken"))) {
         return var2;
      }

      for (int var3 = 0; var3 < var2.size(); var3++) {
         if (((String)var2.get(var3)).toLowerCase(Locale.ROOT).matches(".*%[^%]*(muenzen|münzen|coins|money)[^%]*%.*")
            && !((String)var2.get(var3)).toLowerCase(Locale.ROOT).contains("votecoin")) {
            if (var3 + 1 < var2.size() && ((String)var2.get(var3 + 1)).replaceAll("(?i)[&§][0-9a-fk-or]", "").isBlank()) {
               var2.set(var3 + 1, "%tpod_furniture_line%");
            } else {
               var2.add(var3 + 1, "%tpod_furniture_line%");
            }

            return var2;
         }
      }

      return var2;
   }

   static void refresh() {
      try {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("TAB");
         if (var0 == null || !var0.isEnabled()) {
            return;
         }

         Object var1 = Class.forName("me.neznamy.tab.api.TabAPI", true, var0.getClass().getClassLoader()).getMethod("getInstance").invoke(null);
         if (var1 != api) {
            api = var1;
            boards.clear();
            Object var2 = Vote552.call(api, "getPlaceholderManager");
            Vote552.call(var2, "registerPlayerPlaceholder", "%tpod_furniture_line%", 500, FurnitureBoard570::line);
         }

         Object var14 = Vote552.call(api, "getScoreboardManager");
         if (var14 == null) {
            return;
         }

         YamlConfiguration var3 = YamlConfiguration.loadConfiguration(new File(var0.getDataFolder(), "config.yml"));

         for (Object var5 : ((Map)Vote552.call(var14, "getRegisteredScoreboards")).values()) {
            String var6 = Vote552.call(var5, "getName").toString();
            String var7 = var3.getString("scoreboard.scoreboards." + var6 + ".display-condition", "");
            boolean var8 = (var6 + " " + var7).toLowerCase(Locale.ROOT).matches(".*(ikea|möbel|moebel|furniture).*");
            ArrayList var9 = new ArrayList();

            for (Object var11 : (Collection)Vote552.call(var5, "getLines")) {
               var9.add(Vote552.call(var11, "getText").toString());
            }

            List var15 = merge(var9, var8);

            while (var15.size() > 15) {
               int var16 = -1;

               for (int var12 = var15.size() - 1; var12 >= 0; var12--) {
                  if (((String)var15.get(var12)).replaceAll("(?i)[&§][0-9a-fk-or]", "").isBlank()) {
                     var16 = var12;
                     break;
                  }
               }

               if (var16 < 0) {
                  break;
               }

               var15.remove(var16);
            }

            if (var15.size() > 15) {
               if (!warned) {
                  warned = true;
                  Crates555.plugin.getLogger().warning("Möbeltoken-Zeile benötigt Platz im TAB-Scoreboard " + var6 + " (maximal 15 Zeilen).");
               }
            } else {
               if (!var15.equals(var9)) {
                  for (int var17 = var9.size() - 1; var17 >= 0; var17--) {
                     Vote552.call(var5, "removeLine", var17);
                  }

                  for (String var19 : var15) {
                     Vote552.call(var5, "addLine", var19);
                  }
               }

               boards.add(var5);
            }
         }
      } catch (Exception var13) {
         if (!warned && Crates555.plugin != null) {
            warned = true;
            Crates555.plugin.getLogger().log(Level.WARNING, "Möbeltokens im TAB-Scoreboard konnten nicht ergänzt werden", var13);
         }
      }
   }

   static void clear() {
      api = null;
      boards.clear();
      warned = false;
   }
}
