package de.maxzwo.tpodcore;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.logging.Logger;

public final class Pvp543 {
   public static final String SHA = "7d80f16371b7b32bb227557503d8eb8b2c712eda";
   static final Map<UUID, Pvp543.Stats> data = new ConcurrentHashMap<>();
   static Connection db;
   static Object owner;
   static boolean installed;
   static final Set<Object> boards = Collections.newSetFromMap(new IdentityHashMap<>());
   static Object api;
   static Object placeholderOwner;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object s(String var0, String var1, Object... var2) throws Exception {
      return Settings503.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return (UUID)c(var0, "getUniqueId");
   }

   static boolean pvp(Object var0) throws Exception {
      return c(c(var0, "getWorld"), "getName").toString().equalsIgnoreCase("PVP");
   }

   static boolean pvpPack(String var0) {
      return "7d80f16371b7b32bb227557503d8eb8b2c712eda".equalsIgnoreCase(var0) || "ce735466dcdd1274d95b9cfb01389def67a36197".equalsIgnoreCase(var0);
   }

   static boolean iconPack(Object var0) {
      return Pack550.currentPack(var0);
   }

   public static boolean known(Set<?> var0, Object var1) {
      return pvpPack(String.valueOf(var1)) || var0.contains(var1);
   }

   public static String streamBadge(Object var0) {
      return Vote552.streamBadge(var0);
   }

   static String kd(long var0, long var2) {
      return new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.GERMANY)).format((double)var0 / Math.max(1L, var2));
   }

   static String count(long var0) {
      return new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.GERMANY)).format(var0);
   }

   public static String value(UUID param0, String param1) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.VarExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.VarExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.findSyntheticDupVar(SwitchHelper.java:430)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$StringSwitch.isValid(SwitchHelper.java:929)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$Merged.match(SwitchHelper.java:1111)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$StringSwitch.match(SwitchHelper.java:901)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.trySimplifyStringSwitch(SwitchHelper.java:221)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplify(SwitchHelper.java:210)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:30)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:410)
      //
      // Bytecode:
      // 00: getstatic de/maxzwo/tpodcore/Pvp543.data Ljava/util/Map;
      // 03: aload 0
      // 04: new de/maxzwo/tpodcore/Pvp543$Stats
      // 07: dup
      // 08: lconst_0
      // 09: lconst_0
      // 0a: invokespecial de/maxzwo/tpodcore/Pvp543$Stats.<init> (JJ)V
      // 0d: invokeinterface java/util/Map.getOrDefault (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 12: checkcast de/maxzwo/tpodcore/Pvp543$Stats
      // 15: astore 2
      // 16: aload 1
      // 17: getstatic java/util/Locale.ROOT Ljava/util/Locale;
      // 1a: invokevirtual java/lang/String.toLowerCase (Ljava/util/Locale;)Ljava/lang/String;
      // 1d: dup
      // 1e: astore 3
      // 1f: invokevirtual java/lang/String.hashCode ()I
      // 22: lookupswitch 124 4 -1935229056 42 -1724721103 54 -976095602 66 -66976972 78
      // 4c: aload 3
      // 4d: ldc "pvp_kills"
      // 4f: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 52: ifne 7c
      // 55: goto 9e
      // 58: aload 3
      // 59: ldc "pvp_tode"
      // 5b: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 5e: ifne 86
      // 61: goto 9e
      // 64: aload 3
      // 65: ldc "pvp_kd"
      // 67: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 6a: ifne 90
      // 6d: goto 9e
      // 70: aload 3
      // 71: ldc "pvp_deaths"
      // 73: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 76: ifne 86
      // 79: goto 9e
      // 7c: aload 2
      // 7d: getfield de/maxzwo/tpodcore/Pvp543$Stats.kills J
      // 80: invokestatic de/maxzwo/tpodcore/Pvp543.count (J)Ljava/lang/String;
      // 83: goto 9f
      // 86: aload 2
      // 87: getfield de/maxzwo/tpodcore/Pvp543$Stats.deaths J
      // 8a: invokestatic de/maxzwo/tpodcore/Pvp543.count (J)Ljava/lang/String;
      // 8d: goto 9f
      // 90: aload 2
      // 91: getfield de/maxzwo/tpodcore/Pvp543$Stats.kills J
      // 94: aload 2
      // 95: getfield de/maxzwo/tpodcore/Pvp543$Stats.deaths J
      // 98: invokestatic de/maxzwo/tpodcore/Pvp543.kd (JJ)Ljava/lang/String;
      // 9b: goto 9f
      // 9e: aconst_null
      // 9f: areturn
   }

   static String line(Object var0, String var1) {
      try {
         UUID var2 = id(var0);
         Object var3 = s("org.bukkit.Bukkit", "getPlayer", var2);
         boolean var4 = var3 != null && iconPack(var3);
         String var5 = var1.equals("kills") ? (var4 ? "\ue328" : "⚔") : (var1.equals("deaths") ? (var4 ? "\ue329" : "☠") : (var4 ? "\ue32a" : "÷"));
         String var6 = var1.equals("kd") ? "&6" : (var1.equals("kills") ? "&a" : "&4");
         return (var4 ? "&f" : var6)
            + var5
            + " "
            + var6
            + (var1.equals("kills") ? "Kills" : (var1.equals("deaths") ? "Tode" : "K/D"))
            + ": "
            + var6
            + value(var2, "pvp_" + var1);
      } catch (Exception var7) {
         PlayerSystems479.error(var7);
         return "";
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static synchronized void death(UUID var0, UUID var1) throws Exception {
      if (db != null) {
         if (var0.equals(var1)) {
            var1 = null;
         }

         db.setAutoCommit(false);

         try {
            Throwable var2 = null;
            Object var3 = null;

            try {
               PreparedStatement var4 = db.prepareStatement(
                  "INSERT INTO pvp_stats(uuid,kills,deaths) VALUES(?,0,1) ON CONFLICT(uuid) DO UPDATE SET deaths=deaths+1"
               );

               try {
                  var4.setString(1, var0.toString());
                  var4.executeUpdate();
               } finally {
                  if (var4 != null) {
                     var4.close();
                  }
               }
            } catch (Throwable var39) {
               if (var2 == null) {
                  var2 = var39;
               } else if (var2 != var39) {
                  var2.addSuppressed(var39);
               }

               throw var2;
            }

            if (var1 != null) {
               var2 = null;
               var3 = null;

               try {
                  PreparedStatement var46 = db.prepareStatement(
                     "INSERT INTO pvp_stats(uuid,kills,deaths) VALUES(?,1,0) ON CONFLICT(uuid) DO UPDATE SET kills=kills+1"
                  );

                  try {
                     var46.setString(1, var1.toString());
                     var46.executeUpdate();
                  } finally {
                     if (var46 != null) {
                        var46.close();
                     }
                  }
               } catch (Throwable var37) {
                  if (var2 == null) {
                     var2 = var37;
                  } else if (var2 != var37) {
                     var2.addSuppressed(var37);
                  }

                  throw var2;
               }
            }

            db.commit();
         } catch (Exception var40) {
            db.rollback();
            throw var40;
         } finally {
            db.setAutoCommit(true);
         }

         Pvp543.Stats var43 = data.getOrDefault(var0, new Pvp543.Stats(0L, 0L));
         data.put(var0, new Pvp543.Stats(var43.kills, var43.deaths + 1L));
         if (var1 != null) {
            Pvp543.Stats var45 = data.getOrDefault(var1, new Pvp543.Stats(0L, 0L));
            data.put(var1, new Pvp543.Stats(var45.kills + 1L, var45.deaths));
         }
      }
   }

   public static void deathEvent(Object var0) {
      try {
         Object var1 = c(var0, "getEntity");
         if (!pvp(var1)) {
            return;
         }

         Object var2 = c(var1, "getKiller");
         death(id(var1), var2 != null && pvp(var2) ? id(var2) : null);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   static boolean boardName(String var0, String var1) {
      return var0.toLowerCase(Locale.ROOT).contains("pvp")
         || var1.replaceAll("\\s+", "").toLowerCase(Locale.ROOT).matches(".*(?:world|welt)[^;]*[=]pvp(?:;.*)?");
   }

   static void tab() {
      try {
         Object var0 = c(s("org.bukkit.Bukkit", "getPluginManager"), "getPlugin", "TAB");
         if (var0 == null || !Boolean.TRUE.equals(c(var0, "isEnabled"))) {
            return;
         }

         Object var1 = Class.forName("me.neznamy.tab.api.TabAPI", true, var0.getClass().getClassLoader()).getMethod("getInstance").invoke(null);
         Object var2 = c(var1, "getPlaceholderManager");
         if (var1 != api || var2 != placeholderOwner) {
            api = var1;
            placeholderOwner = var2;
            boards.clear();

            for (String var3 : List.of("kills", "deaths", "kd")) {
               c(var2, "registerPlayerPlaceholder", "%tpod_pvp_" + var3 + "_line%", 500, (Function<Object, String>)var1x -> line(var1x, var3));
            }
         }

         Object var15 = c(api, "getScoreboardManager");
         if (var15 == null) {
            return;
         }

         Object var16 = s("org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", new File((File)c(var0, "getDataFolder"), "config.yml"));

         for (Object var5 : ((Map)c(var15, "getRegisteredScoreboards")).values()) {
            if (!boards.contains(var5)) {
               String var7 = c(var5, "getName").toString();
               String var8 = c(var16, "getString", "scoreboard.scoreboards." + var7 + ".display-condition", "").toString();
               if (boardName(var7, var8)) {
                  List var9 = (List)c(var5, "getLines");
                  ArrayList var10 = new ArrayList();

                  for (Object var11 : var9) {
                     var10.add(c(var11, "getText").toString());
                  }

                  List var17 = merge(var10);
                  if (var17 == null) {
                     ((Logger)c(owner, "getLogger"))
                        .warning("PvP-Scoreboard " + var7 + " ist voll. Für Kills, Tode und K/D werden drei freie Zeilen benötigt.");
                     boards.add(var5);
                  } else {
                     if (!var17.equals(var10)) {
                        for (int var18 = var10.size() - 1; var18 >= 0; var18--) {
                           c(var5, "removeLine", var18);
                        }

                        for (String var19 : var17) {
                           c(var5, "addLine", var19);
                        }
                     }

                     boards.add(var5);
                  }
               }
            }
         }
      } catch (Exception var14) {
         PlayerSystems479.error(var14);
      }
   }

   static boolean statisticLine(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.contains("tpod_pvp_")
         || var1.contains("pvp_kills")
         || var1.contains("pvp_deaths")
         || var1.contains("pvp_kd")
         || var1.contains("statistic_player_kills")
         || var1.contains("statistic_deaths")
         || Format532.plain(var1).matches(".*(?:kills|tode|deaths|k/d)\\s*[:：].*");
   }

   static List<String> merge573(List<String> var0) {
      ArrayList var1 = new ArrayList();

      for (int var2 = var0.size() - 1; var2 >= 0 && Format532.plain((String)var0.get(var2)).isBlank(); var2--) {
         var1.add(0, (String)var0.get(var2));
      }

      ArrayList var8 = new ArrayList(var0);

      for (int var3 = var8.size() - 2; var3 >= 0; var3--) {
         if (Format532.plain((String)var8.get(var3)).isBlank() && statisticLine((String)var8.get(var3 + 1))) {
            var8.remove(var3);
         }
      }

      var8.removeIf(Pvp543::statisticLine);

      while (!var8.isEmpty() && Format532.plain((String)var8.get(var8.size() - 1)).isBlank()) {
         var8.remove(var8.size() - 1);
      }

      int var9 = 3 + (var8.isEmpty() ? 0 : 1);

      while (var8.size() + var9 + var1.size() > 15 && !var1.isEmpty()) {
         var1.remove(var1.size() - 1);
      }

      while (var8.size() + var9 + var1.size() > 15) {
         int var4 = -1;

         for (int var5 = var8.size() - 1; var5 >= 0; var5--) {
            if (Format532.plain((String)var8.get(var5)).isBlank()) {
               var4 = var5;
               break;
            }
         }

         if (var4 < 0) {
            return null;
         }

         var8.remove(var4);
      }

      int var10 = var8.size();

      for (int var11 = 0; var11 < var8.size(); var11++) {
         String var6 = Format532.plain((String)var8.get(var11)).toLowerCase(Locale.ROOT);
         if (var6.contains("münzen") || var6.contains("muenzen") || var6.contains("money") || var6.contains("coins")) {
            var10 = var11 + 1;
         }
      }

      ArrayList var12 = new ArrayList();
      if (var10 > 0) {
         var12.add(" ");
      }

      for (String var13 : List.of("kills", "deaths", "kd")) {
         var12.add("%tpod_pvp_" + var13 + "_line%");
      }

      var8.addAll(var10, var12);
      var8.addAll(var1);
      return var8;
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void install(Object var0) throws Exception {
      if (!installed) {
         owner = var0;
         Path var1 = ((File)c(var0, "getDataFolder")).toPath();
         Files.createDirectories(var1);
         Class.forName("org.sqlite.JDBC");
         db = DriverManager.getConnection("jdbc:sqlite:" + var1.resolve("pvp-stats.db").toAbsolutePath());
         Throwable var2 = null;
         Object var3 = null;

         try {
            Statement var4 = db.createStatement();

            try {
               var4.execute("PRAGMA journal_mode=WAL");
               var4.execute("PRAGMA synchronous=FULL");
               var4.execute("CREATE TABLE IF NOT EXISTS pvp_stats(uuid TEXT PRIMARY KEY,kills INTEGER NOT NULL DEFAULT 0,deaths INTEGER NOT NULL DEFAULT 0)");
               Throwable var5 = null;
               Object var6 = null;

               try {
                  ResultSet var7 = var4.executeQuery("SELECT * FROM pvp_stats");

                  try {
                     while (var7.next()) {
                        data.put(UUID.fromString(var7.getString("uuid")), new Pvp543.Stats(var7.getLong("kills"), var7.getLong("deaths")));
                     }
                  } finally {
                     if (var7 != null) {
                        var7.close();
                     }
                  }
               } catch (Throwable var25) {
                  if (var5 == null) {
                     var5 = var25;
                  } else if (var5 != var25) {
                     var5.addSuppressed(var25);
                  }

                  throw var5;
               }
            } finally {
               if (var4 != null) {
                  var4.close();
               }
            }
         } catch (Throwable var27) {
            if (var2 == null) {
               var2 = var27;
            } else if (var2 != var27) {
               var2.addSuppressed(var27);
            }

            throw var2;
         }

         PlayerSystems479.event("org.bukkit.event.entity.PlayerDeathEvent", Pvp543::deathEvent);
         c(s("org.bukkit.Bukkit", "getScheduler"), "runTaskTimer", var0, Pvp543::tab, 40L, 100L);
         installed = true;
      }
   }

   public static void close() {
      try {
         if (db != null) {
            db.close();
            db = null;
         }
      } catch (Exception var1) {
         PlayerSystems479.error(var1);
      }
   }

   static List merge(List var0) {
      return PvpLayout574.spacer(merge573(var0));
   }

   record Stats(long kills, long deaths) {
   }
}
