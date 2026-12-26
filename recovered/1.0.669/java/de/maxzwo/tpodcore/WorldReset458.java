package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class WorldReset458 {
   private static final List<String> WORLDS = List.of("Ikea", "Lobby", "PVP");
   private static Object plugin;

   private static Path folder(Object var0) throws Exception {
      return ((File)RankCommands.call(var0, "getDataFolder")).toPath().toAbsolutePath().normalize().resolve("world-reset");
   }

   private static Path settings(Object var0) throws Exception {
      return folder(var0).resolve("settings.properties");
   }

   private static void log(Object var0, Level var1, String var2, Throwable var3) {
      try {
         ((Logger)RankCommands.call(var0, "getLogger")).log(var1, var2, var3);
      } catch (Exception var4) {
      }
   }

   private static Properties config(Object var0) throws Exception {
      Path var1 = settings(var0);
      Properties var2 = WorldSnapshotStore458.properties(var1);

      for (String var3 : WORLDS) {
         var2.putIfAbsent(var3 + ".enabled", "true");
      }

      return var2;
   }

   private static Path resolve(Path var0, String var1) throws IOException {
      return WorldPaths574.resolve(var0, var1);
   }

   private static boolean loaded(Path var0) throws Exception {
      for (Object var1 : (Collection)RankCommands.stat("org.bukkit.Bukkit", "getWorlds")) {
         Path var3 = ((File)RankCommands.call(var1, "getWorldFolder")).toPath().toAbsolutePath().normalize();
         if (var3.equals(var0.toAbsolutePath().normalize())) {
            return true;
         }
      }

      return false;
   }

   public static void beforeWorlds(Object var0) {
      plugin = var0;

      try {
         Path var1 = ((File)RankCommands.stat("org.bukkit.Bukkit", "getWorldContainer")).toPath().toRealPath();
         Properties var2 = config(var0);
         WorldSnapshotStore458.properties(settings(var0), var2);

         for (String var3 : WORLDS) {
            Path var5 = resolve(var1, var3);
            if (var5 == null) {
               log(var0, Level.WARNING, "Welt-Reset: Welt " + var3 + " wurde nicht gefunden; es wird nichts angelegt.", null);
            } else if (loaded(var5)) {
               log(var0, Level.WARNING, "Welt-Reset: " + var5.getFileName() + " ist bereits geladen; Reset nur beim vollständigen Serverstart möglich.", null);
            } else {
               try {
                  WorldSnapshotStore458.recoverIfNeeded(var5);
                  if (Boolean.parseBoolean(var2.getProperty(var3 + ".enabled", "true")) || Boolean.parseBoolean(var2.getProperty(var3 + ".capture", "false"))) {
                     Path var6 = folder(var0).resolve("snapshots").resolve(var3);
                     SnapshotBridge574.recoverSnapshot(var6);
                     if (Files.exists(var6) && !SnapshotBridge574.exists(var6)) {
                        throw new IOException("Unvollständige Vorlage wird nicht automatisch überschrieben: " + var6);
                     }

                     boolean var10 = Boolean.parseBoolean(var2.getProperty(var3 + ".capture", "false")) || !SnapshotBridge574.exists(var6);
                     if (var10) {
                        SnapshotBridge574.capture(var5, var6);
                        var2.setProperty(var3 + ".capture", "false");
                        var2.setProperty(var3 + ".saved", Instant.now().toString());
                        WorldSnapshotStore458.properties(settings(var0), var2);
                        log(
                           var0,
                           Level.INFO,
                           "Welt-Reset: Ausgangsstand für " + var5.getFileName() + " gespeichert. Ab dem nächsten Start wird dieser Stand wiederhergestellt.",
                           null
                        );
                     } else {
                        SnapshotBridge574.restore(var5, var6);
                        log(var0, Level.INFO, "Welt-Reset: " + var5.getFileName() + " auf den gespeicherten Ausgangsstand zurückgesetzt.", null);
                     }
                  }
               } catch (Exception var8) {
                  log(var0, Level.SEVERE, "Welt-Reset für " + var3 + " fehlgeschlagen; vorhandene Sicherungen bleiben erhalten.", var8);
                  Path var7 = var5.getParent().resolve(".tpod-reset-backups").resolve(var5.getFileName()).resolve("transaction.properties");
                  if ("pending".equals(WorldSnapshotStore458.properties(var7).getProperty("state"))) {
                     log(var0, Level.SEVERE, "Welt-Reset konnte nicht vollständig zurückgerollt werden. Server wird zum Schutz der Weltdaten gestoppt.", var8);
                     RankCommands.stat("org.bukkit.Bukkit", "shutdown");
                     throw new IllegalStateException("Unvollständige Welt-Reset-Transaktion", var8);
                  }
               }
            }
         }
      } catch (Exception var9) {
         log(var0, Level.SEVERE, "Welt-Reset beim Serverstart konnte nicht abgeschlossen werden.", var9);
      }
   }

   private static void msg(Object var0, String var1) {
      RankCommands.msg(var0, var1.replace('&', '§'));
   }

   private static List<String> targets(String var0) {
      return var0.equalsIgnoreCase("alle") ? WORLDS : WORLDS.stream().filter(var1 -> var1.equalsIgnoreCase(var0)).toList();
   }

   public static boolean command(Object var0, String[] var1) {
      try {
         if (!RankCommands.allowed(var0)) {
            msg(var0, "&cDazu hast du keine Berechtigung!");
            return true;
         }

         Properties var2 = config(plugin);
         if (var1.length == 0 || var1.length == 1 && var1[0].equalsIgnoreCase("status")) {
            msg(var0, "&eWelt-Reset:");

            for (String var9 : WORLDS) {
               boolean var11 = Boolean.parseBoolean(var2.getProperty(var9 + ".enabled", "true"));
               boolean var12 = SnapshotBridge574.exists(folder(plugin).resolve("snapshots").resolve(var9));
               boolean var7 = Boolean.parseBoolean(var2.getProperty(var9 + ".capture", "false"));
               msg(
                  var0,
                  "&8► &e"
                     + var9
                     + " &8» "
                     + (var11 ? "&aAktiv" : "&cDeaktiviert")
                     + (var12 ? " &7(Vorlage vorhanden)" : " &7(Noch keine Vorlage)")
                     + (var7 ? " &6Neuer Ausgangsstand beim nächsten Start vorgemerkt" : "")
               );
            }

            msg(var0, "&7Neuen Ausgangsstand vormerken: &e/adminweltreset speichern <Welt|alle>");
            return true;
         }

         if (var1.length != 2
            || targets(var1[1]).isEmpty()
            || !List.of("speichern", "aktivieren", "deaktivieren", "abbrechen").contains(var1[0].toLowerCase(Locale.ROOT))) {
            msg(var0, "&cBenutze: &7'/adminweltreset (status|speichern|aktivieren|deaktivieren|abbrechen) (Ikea|Lobby|PVP|alle)'");
            return true;
         }

         String var3 = var1[0].toLowerCase(Locale.ROOT);

         for (String var4 : targets(var1[1])) {
            String var6 = var3;
            switch (var3.hashCode()) {
               case -1528324165:
                  if (var6.equals("speichern")) {
                     var2.setProperty(var4 + ".capture", "true");
                  }
                  break;
               case -606657687:
                  if (var6.equals("deaktivieren")) {
                     var2.setProperty(var4 + ".enabled", "false");
                  }
                  break;
               case -91603934:
                  if (var6.equals("abbrechen")) {
                     var2.setProperty(var4 + ".capture", "false");
                  }
                  break;
               case 473433128:
                  if (var6.equals("aktivieren")) {
                     var2.setProperty(var4 + ".enabled", "true");
                  }
            }
         }

         WorldSnapshotStore458.properties(settings(plugin), var2);
         if (var3.equals("speichern")) {
            msg(
               var0,
               "&8► &aNeuer Ausgangsstand für &e"
                  + String.join(", ", targets(var1[1]))
                  + " &abeim nächsten vollständigen Serverstart vorgemerkt. &7Bis dahin kannst du die Welt fertig bearbeiten. Der bisherige Ausgangsstand wird bei diesem Start ersetzt."
            );
         } else {
            msg(var0, "&8► &aWelt-Reset-Einstellung gespeichert: &e" + var3 + " &7(" + String.join(", ", targets(var1[1])) + ")");
         }
      } catch (Exception var8) {
         log(plugin, Level.WARNING, "Welt-Reset-Befehl fehlgeschlagen", var8);
         msg(var0, "&cDie Welt-Reset-Einstellung konnte nicht gespeichert werden.");
      }

      return true;
   }

   public static void install(Object var0) {
      plugin = var0;

      try {
         Object var1 = RankCommands.call(var0, "getCommand", "adminweltreset");
         if (var1 == null) {
            return;
         }

         Class var2 = Class.forName("org.bukkit.command.CommandExecutor");
         Class var3 = Class.forName("org.bukkit.command.TabCompleter");
         InvocationHandler var4 = (var0x, var1x, var2x) -> {
            if (var1x.getName().equals("onCommand")) {
               return command(var2x[0], (String[])var2x[3]);
            }

            if (var1x.getName().equals("onTabComplete")) {
               if (!RankCommands.allowed(var2x[0])) {
                  return List.of();
               }

               String[] var3x = (String[])var2x[3];
               List var4x = var3x.length == 1
                  ? List.of("status", "speichern", "aktivieren", "deaktivieren", "abbrechen")
                  : (var3x.length == 2 ? List.of("Ikea", "Lobby", "PVP", "alle") : List.of());
               String var5x = var3x.length == 0 ? "" : var3x[var3x.length - 1].toLowerCase(Locale.ROOT);
               return var4x.stream().filter(var1xx -> var1xx.toLowerCase(Locale.ROOT).startsWith(var5x)).toList();
            } else if (var1x.getName().equals("hashCode")) {
               return System.identityHashCode(var0x);
            } else if (var1x.getName().equals("equals")) {
               return var0x == var2x[0] ? true : false;
            } else {
               return var1x.getName().equals("toString") ? "TPoD Welt-Reset" : null;
            }
         };
         Object var5 = ProxyGuard497.create(var2.getClassLoader(), new Class[]{var2, var3}, var4);
         RankCommands.call(var1, "setExecutor", var5);
         RankCommands.call(var1, "setTabCompleter", var5);
      } catch (Exception var6) {
         log(var0, Level.WARNING, "/adminweltreset konnte nicht registriert werden", var6);
      }
   }
}
