package de.maxzwo.tpodcore;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Pose;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

final class NpcImport654 {
   static final Set<String> callbacks = new HashSet<>();

   static Map<String, String[]> liveSkins() {
      HashMap var0 = new HashMap();
      callbacks.clear();
      Plugin var1 = Bukkit.getPluginManager().getPlugin("FancyNpcs");
      if (var1 != null && var1.isEnabled()) {
         try {
            Object var2 = Leaderboard651.call(var1, "getNpcManager");

            for (Object var4 : (Collection)Leaderboard651.call(var2, "getAllNpcs")) {
               Object var5 = Leaderboard651.call(var4, "getData");
               String var6 = Leaderboard651.call(var5, "getId").toString();
               if (Leaderboard651.call(var5, "getOnClick") != null) {
                  callbacks.add(var6);
               }

               Object var7 = Leaderboard651.call(var5, "getSkinData");
               if (var7 != null) {
                  Object var8 = Leaderboard651.call(var7, "getTextureValue");
                  Object var9 = Leaderboard651.call(var7, "getTextureSignature");
                  if (var8 != null && !var8.toString().isBlank()) {
                     var0.put(var6, new String[]{var8.toString(), var9 == null ? "" : var9.toString()});
                  }
               }
            }
         } catch (Exception var10) {
            if (CommandUpdate627.plugin != null) {
               CommandUpdate627.plugin.getLogger().warning("FancyNpcs-Skinwerte noch nicht vollständig verfügbar; gespeicherte Werte werden geprüft.");
            }
         }

         return var0;
      } else {
         return var0;
      }
   }

   static boolean identity(String var0) {
      return var0.matches("[A-Za-z0-9_]{1,16}") || var0.matches("(?i)[a-f0-9]{32}") || var0.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}");
   }

   static boolean texture(String var0) {
      try {
         JsonElement var1 = JsonParser.parseString(new String(Base64.getDecoder().decode(var0), StandardCharsets.UTF_8));
         URI var2 = new URI(var1.getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString());
         return ("http".equalsIgnoreCase(var2.getScheme()) || "https".equalsIgnoreCase(var2.getScheme()))
            && "textures.minecraft.net".equalsIgnoreCase(var2.getHost())
            && var2.getUserInfo() == null
            && var2.getPort() == -1
            && var2.getQuery() == null
            && var2.getFragment() == null
            && var2.getRawPath() != null
            && var2.getRawPath().startsWith("/texture/")
            && var2.getRawPath().length() > 9;
      } catch (Exception var3) {
         return false;
      }
   }

   static void copy(ConfigurationSection var0, ConfigurationSection var1) {
      for (String var3 : var0.getKeys(false)) {
         Object var4 = var0.get(var3);
         if (var4 instanceof ConfigurationSection var5) {
            copy(var5, var1.createSection(var3));
         } else {
            var1.set(var3, var4 instanceof ItemStack var6 ? var6.clone() : var4);
         }
      }
   }

   static NpcImport654.Plan plan(YamlConfiguration var0, Path var1, Map<String, String[]> var2) throws Exception {
      YamlConfiguration var3 = new YamlConfiguration();
      var3.set("enabled", true);
      var3.set("format", 654);
      ArrayList var4 = new ArrayList();
      ConfigurationSection var5 = var0.getConfigurationSection("npcs");
      if (var5 == null) {
         return new NpcImport654.Plan(var3, List.of("Keine NPCs in der Quelldatei gefunden."), 0);
      }

      int var6 = 0;
      HashSet var7 = new HashSet();
      YamlConfiguration var8 = YamlConfiguration.loadConfiguration(var1.resolve("config.yml").toFile());

      for (String var10 : var5.getKeys(false)) {
         ConfigurationSection var11 = var5.getConfigurationSection(var10);
         if (var11 != null) {
            var6++;
            String var12 = var11.getString("name", var10);
            ConfigurationSection var13 = var3.createSection("npcs." + var10);
            copy(var11, var13);
            if (!var7.add(var12.toLowerCase(Locale.ROOT))) {
               var4.add(var12 + ": doppelter Name");
            }

            if (!Set.of("PLAYER", "MANNEQUIN").contains(var11.getString("type", "PLAYER").toUpperCase(Locale.ROOT))) {
               var4.add(var12 + ": nur Spieler-NPCs können übernommen werden");
            }

            if (var11.getBoolean("showInTab")) {
               var4.add(var12 + ": Tablisteneintrag wird von Mannequins nicht unterstützt");
            }

            boolean var14 = var11.getBoolean("skin.mirrorSkin") || var11.getBoolean("mirrorSkin");
            var13.set("skin.mirrorSkin", var14);
            String var15 = var11.getString("visibility", "ALL");
            if (!Set.of("ALL", "PERMISSION_REQUIRED").contains(var15)) {
               var4.add(var12 + ": Sichtbarkeit wird nicht unterstützt: " + var15);
            }

            String var16 = var11.getString("displayName", var12);
            if (var16.contains("{player}") || var16.matches(".*%[^%]+%.*")) {
               var4.add(var12 + ": spielerabhängiger Anzeigename muss zuerst aufgelöst werden");
            }

            String var17 = var11.getString("location.world", "");
            if (var17.isBlank() || Bukkit.getWorld(var17) == null) {
               var4.add(var12 + ": Welt ist nicht geladen: " + var17);
            }

            for (String var19 : List.of("x", "y", "z", "yaw", "pitch")) {
               if (!Double.isFinite(var11.getDouble("location." + var19, 0.0))) {
                  var4.add(var12 + ": ungültige Koordinate " + var19);
               }
            }

            double var46 = var11.getDouble("scale", 1.0);
            double var20 = var11.getDouble("interactionCooldown", 0.0);
            double var22 = var11.getDouble("turnToPlayerDistance", -1.0);
            double var24 = var11.getDouble("visibility_distance", -1.0);
            if (var22 == -1.0) {
               var22 = var8.getDouble("turn_to_player_distance", 5.0);
            }

            if (var24 == -1.0) {
               var24 = var8.getDouble("visibility_distance", 20.0);
            }

            if (!Double.isFinite(var46)
               || var46 < 0.0625
               || var46 > 16.0
               || !Double.isFinite(var20)
               || var20 < 0.0
               || !Double.isFinite(var22)
               || var22 < 0.0
               || !Double.isFinite(var24)
               || var24 < 0.0) {
               var4.add(var12 + ": ungültige Größen-/Abstandseinstellung");
            }

            String var26 = var11.getString("attributes.pose", "STANDING").toUpperCase(Locale.ROOT);

            try {
               if (!Mannequin.validPoses().contains(Pose.valueOf(var26))) {
                  throw new IllegalArgumentException();
               }
            } catch (Exception var44) {
               var4.add(var12 + ": Pose wird nicht unterstützt: " + var26);
            }

            ConfigurationSection var27 = var11.getConfigurationSection("attributes");
            if (var27 != null) {
               for (String var29 : var27.getKeys(false)) {
                  if (!Set.of("pose", "invisible", "on_fire", "silent").contains(var29) && !Set.of("false", "").contains(String.valueOf(var27.get(var29)))) {
                     var4.add(var12 + ": unbekannte Eigenschaft: " + var29);
                  }
               }
            }

            String var47 = var11.getString("skin.value", "");
            String var48 = var11.getString("skin.signature", "");
            if (var2.containsKey(var10)) {
               var47 = ((String[])var2.get(var10))[0];
               var48 = ((String[])var2.get(var10))[1];
            }

            String var30 = var11.getString("skin.identifier", "");
            if (!var14 && !var47.isBlank()) {
               if (!texture(var47)) {
                  var4.add(var12 + ": ungültiger gespeicherter Skinwert");
               }

               var13.set("skin.value", var47);
               var13.set("skin.signature", var48);
            } else if (!var14 && !var30.isBlank() && !identity(var30)) {
               var4.add(var12 + ": benutzerdefinierter Skin ist noch nicht gespeichert; FancyNpcs vollständig laden und erneut prüfen");
            }

            if (callbacks.contains(var10)) {
               var4.add(var12 + ": externe API-Klickaktion kann nicht übernommen werden");
            }

            ConfigurationSection var31 = var11.getConfigurationSection("equipment");
            if (var31 != null) {
               for (String var33 : var31.getKeys(false)) {
                  if (!Set.of("HEAD", "CHEST", "LEGS", "FEET", "MAINHAND", "OFFHAND").contains(var33)) {
                     var4.add(var12 + ": unbekannter Ausrüstungsslot: " + var33);
                  }
               }
            }

            if (var11.contains("onClick") || var11.contains("playerCommands") || var11.contains("serverCommands")) {
               var4.add(var12 + ": alte/API-Aktionen müssen zuerst umgestellt werden");
            }

            ConfigurationSection var49 = var11.getConfigurationSection("actions");
            if (var49 != null) {
               for (String var34 : var49.getKeys(false)) {
                  if (Set.of("LEFT_CLICK", "RIGHT_CLICK", "ANY_CLICK").contains(var34)) {
                     ConfigurationSection var35 = var49.getConfigurationSection(var34);
                     if (var35 != null) {
                        for (String var37 : var35.getKeys(false)) {
                           ConfigurationSection var38 = var35.getConfigurationSection(var37);
                           if (var38 != null) {
                              try {
                                 Integer.parseInt(var37);
                              } catch (Exception var43) {
                                 var4.add(var12 + ": ungültige Aktionsreihenfolge");
                              }

                              String var39 = var38.getString("action", "");
                              String var40 = var38.getString("value", "");
                              if (!Set.of(
                                    "player_command", "console_command", "message", "play_sound", "need_permission", "wait", "block_until_done", "open_menu"
                                 )
                                 .contains(var39)) {
                                 var4.add(var12 + ": Aktion wird nicht unterstützt: " + var39);
                              }

                              if (var39.equals("open_menu") && !Set.of("repair", "emerald", "spawn").contains(var40)) {
                                 var4.add(var12 + ": unbekanntes NPC-Menü");
                              }

                              if (var40.indexOf(10) >= 0 || var40.indexOf(13) >= 0 || var40.indexOf(0) >= 0) {
                                 var4.add(var12 + ": mehrzeilige Aktion ist nicht erlaubt");
                              }

                              if (var39.equals("wait")) {
                                 try {
                                    long var41 = Long.parseLong(var40);
                                    if (var41 < 0L || var41 > 3600L) {
                                       throw new IllegalArgumentException();
                                    }
                                 } catch (Exception var45) {
                                    var4.add(var12 + ": ungültige Wartezeit");
                                 }
                              }
                           } else {
                              var4.add(var12 + ": ungültige Aktion");
                           }
                        }
                     } else {
                        var4.add(var12 + ": ungültige Aktionsliste");
                     }
                  } else {
                     var4.add(var12 + ": unbekannter Klicktyp: " + var34);
                  }
               }
            }

            var13.set("source", "FancyNpcs");
            var13.set("type", "MANNEQUIN");
            var13.set("attributes.pose", var26);
            var13.set("turnToPlayerDistance", var22);
            var13.set("visibility_distance", var24);
            var13.set("visibility", var15);
         } else {
            var4.add(var10 + ": ungültiger NPC-Eintrag");
         }
      }

      if (var6 == 0) {
         var4.add("Keine NPCs gefunden.");
      }

      return new NpcImport654.Plan(var3, var4, var6);
   }

   record Plan(YamlConfiguration config, List<String> problems, int count) {
   }
}
