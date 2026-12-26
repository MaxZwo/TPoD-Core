package de.maxzwo.tpodcore;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CommandCatalog507 {
   static final Map<String, CommandCatalog507.Item> entries = new LinkedHashMap<>();
   static final Map<String, CommandCatalog507.Item> names = new HashMap<>();
   static Object plugin;

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static {
      try {
         Throwable var0 = null;
         Object var1 = null;

         try {
            InputStream var2 = CommandCatalog507.class.getResourceAsStream("/command-catalog507.tsv");

            try {
               if (var2 != null) {
                  Throwable var3 = null;
                  Object var4 = null;

                  try {
                     BufferedReader var5 = new BufferedReader(new InputStreamReader(var2, StandardCharsets.UTF_8));

                     String var6;
                     try {
                        while ((var6 = var5.readLine()) != null) {
                           String[] var7 = var6.split("\t", -1);
                           if (var7.length != 5) {
                              throw new IOException("Ungültiger Katalogeintrag");
                           }

                           CommandCatalog507.Item var8 = new CommandCatalog507.Item(
                              var7[0], var7[1], var7[2].isEmpty() ? List.of() : List.of(var7[2].split(",")), var7[3], var7[4]
                           );
                           entries.put(var8.name, var8);
                           names.put(var8.name, var8);

                           for (String var9 : var8.aliases) {
                              names.putIfAbsent(var9, var8);
                           }
                        }
                     } finally {
                        if (var5 != null) {
                           var5.close();
                        }
                     }
                  } catch (Throwable var32) {
                     if (var3 == null) {
                        var3 = var32;
                     } else if (var3 != var32) {
                        var3.addSuppressed(var32);
                     }

                     throw var3;
                  }
               }
            } finally {
               if (var2 != null) {
                  var2.close();
               }
            }
         } catch (Throwable var34) {
            if (var0 == null) {
               var0 = var34;
            } else if (var0 != var34) {
               var0.addSuppressed(var34);
            }

            throw var0;
         }
      } catch (Exception var35) {
         PlayerSystems479.error(var35);
      }
   }

   static CommandCatalog507.Item item(String var0) {
      return names.get(var0.toLowerCase(Locale.ROOT));
   }

   public static int minimum(String var0) {
      if (!var0.equalsIgnoreCase("admincooldowns") && !var0.equalsIgnoreCase("admincooldown")) {
         CommandCatalog507.Item var1 = item(var0);
         if (var1 == null) {
            return -1;
         }

         String var2 = RankRules485.text("commands." + var1.name + ".minimum-rank", var1.rank);
         int var3 = PlayerSystems479.RANKS.indexOf(PlayerSystems479.normalize(var2));
         return var3 < 0 ? PlayerSystems479.RANKS.indexOf(var1.rank) : var3;
      } else {
         return 13;
      }
   }

   static Object existing(CommandCatalog507.Item var0) {
      if (var0 == null) {
         return null;
      }

      for (String var1 : combine(var0)) {
         try {
            Object var3 = Settings503.stat("org.bukkit.Bukkit", "getPluginCommand", var1);
            if (var3 != null) {
               return var3;
            }
         } catch (Exception var6) {
         }
      }

      for (String var7 : combine(var0)) {
         try {
            Object var11 = Settings503.call(Settings503.stat("org.bukkit.Bukkit", "getCommandMap"), "getCommand", var7);
            if (var11 != null) {
               return var11;
            }
         } catch (Exception var5) {
         }
      }

      if (plugin != null) {
         for (String var8 : combine(var0)) {
            try {
               Object var12 = Settings503.call(plugin, "getCommand", var8);
               if (var12 != null) {
                  return var12;
               }
            } catch (Exception var4) {
            }
         }
      }

      return null;
   }

   static List<String> combine(CommandCatalog507.Item var0) {
      ArrayList var1 = new ArrayList<>(var0.aliases);
      var1.add(0, var0.name);
      return var1;
   }

   public static boolean planned(String var0) {
      CommandCatalog507.Item var1 = item(var0);
      return var1 != null && var1.state.equals("vorbereitet") && existing(var1) == null;
   }

   public static void append(Object var0, List<CommandBook481.Entry> var1) throws Exception {
      HashSet var2 = new HashSet();

      for (CommandBook481.Entry var3 : var1) {
         CommandCatalog507.Item var5 = item(var3.command());
         var2.add(var5 == null ? var3.command() : var5.name);
      }

      for (CommandCatalog507.Item var6 : entries.values()) {
         if (var6.state.equals("vorbereitet") && !var2.contains(var6.name) && existing(var6) == null && PlayerSystems479.rank(var0) >= minimum(var6.name)) {
            String var8 = CommandBook481.aliasNames(var6.name, var6.name, var6.aliases);
            var1.add(new CommandBook481.Entry(var6.name, var6.name, var8, RankRules485.arrow(minimum(var6.name))));
            var2.add(var6.name);
         }
      }
   }

   public static String hover(String var0) {
      return !planned(var0) ? "" : "&eIn Vorbereitung\n&7Klicke für den vorgesehenen Rang und Status.";
   }

   public static void info(Object var0, String var1) {
      CommandCatalog507.Item var2 = item(var1);
      if (var2 == null) {
         PlayerSystems479.msg(var0, "&cDieser Befehl steht nicht im TPoD-Befehlsplan.");
      } else {
         int var3 = minimum(var1);
         if (PlayerSystems479.rank(var0) < var3) {
            PlayerSystems479.msg(var0, "&cDu benötigst mindestens " + RankRules485.arrow(var3) + RankCommands.display(PlayerSystems479.RANKS.get(var3)) + "&c.");
         } else {
            boolean var4 = planned(var1);
            PlayerSystems479.msg(
               var0,
               "\n&8► &6/"
                  + var2.name
                  + " &8» "
                  + (var4 ? "&eIn Vorbereitung" : "&aVorhandener Befehl")
                  + "\n &7Vorgesehen ab "
                  + RankRules485.arrow(var3)
                  + RankCommands.display(PlayerSystems479.RANKS.get(var3))
                  + "&7."
                  + (var4 ? "\n &7Dieses System setzen wir Schritt für Schritt um." : "")
                  + (var2.note.isBlank() ? "" : "\n &7" + var2.note)
                  + "\n"
            );
         }
      }
   }

   public static void install(Object var0) throws Exception {
      plugin = var0;
      Object var1 = Settings503.call(var0, "getConfig");
      boolean var3 = !(Settings503.call(var1, "get", "command-catalog.revision", 0) instanceof Number var4 && var4.intValue() >= 507);
      boolean var5 = false;

      for (CommandCatalog507.Item var6 : entries.values()) {
         if (!var6.state.equals("ausgeblendet")) {
            String var8 = "rank-benefits.commands." + var6.name;
            String var9 = var8 + ".minimum-rank";
            if (var3 || !Boolean.TRUE.equals(Settings503.call(var1, "isSet", var9))) {
               Settings503.call(var1, "set", var9, var6.rank);
               var5 = true;
            }

            String var10 = var8 + ".prepared-only";
            if (!Boolean.TRUE.equals(Settings503.call(var1, "isSet", var10))) {
               Settings503.call(var1, "set", var10, var6.state.equals("vorbereitet"));
               var5 = true;
            }
         }
      }

      if (var3) {
         Settings503.call(var1, "set", "command-catalog.revision", 507);
         var5 = true;
      }

      if (var5) {
         Settings503.call(var0, "saveConfig");
      }
   }

   record Item(String name, String rank, List<String> aliases, String state, String note) {
   }
}
