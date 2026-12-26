package de.maxzwo.tpodcore;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Logger;

public final class Ignore517 {
   static Object plugin;
   static Path file;
   static volatile Map<UUID, Map<UUID, Ignore517.Entry>> entries = Map.of();
   static volatile Set<UUID> team = Set.of();

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Settings503.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return Settings503.id(var0);
   }

   static boolean protectedPlayer(Object var0) {
      try {
         if (PlayerSystems479.rank(var0) >= 7) {
            return true;
         }

         try {
            Object var1 = call(call(RankCommands.lp(), "getUserManager"), "getUser", id(var0));
            if (var1 != null) {
               if (PlayerSystems479.RANKS.indexOf(PlayerSystems479.normalize(String.valueOf(call(var1, "getPrimaryGroup")))) >= 7) {
                  return true;
               }

               return false;
            }
         } catch (Exception var2) {
         }

         return team.contains(id(var0)) && !Boolean.TRUE.equals(call(var0, "isOnline"));
      } catch (Exception var3) {
         return false;
      }
   }

   static void teamRole(UUID var0, boolean var1) throws Exception {
      HashSet var2 = new HashSet<>(team);
      if (var1 ? var2.add(var0) : var2.remove(var0)) {
         save(entries, var2);
      }
   }

   static void watchRanks(Object var0) {
      try {
         Object var1 = call(RankCommands.lp(), "getEventBus");
         Consumer var2 = var0x -> {
            try {
               Object var1x = call(var0x, "getUser");
               UUID var2x = (UUID)call(var1x, "getUniqueId");
               boolean var3x = PlayerSystems479.RANKS.indexOf(PlayerSystems479.normalize(String.valueOf(call(var1x, "getPrimaryGroup")))) >= 7;
               PlayerSystems479.later(() -> {
                  try {
                     teamRole(var2x, var3x);
                  } catch (Exception var3xx) {
                     PlayerSystems479.error(var3xx);
                  }
               });
            } catch (Exception var4) {
               PlayerSystems479.error(var4);
            }
         };
         call(var1, "subscribe", var0, Class.forName("net.luckperms.api.event.user.UserDataRecalculateEvent"), var2);
      } catch (Exception var3) {
      }
   }

   public static boolean isIgnoring(Object var0, Object var1) {
      try {
         return !protectedPlayer(var1) && entries.getOrDefault(id(var0), Map.of()).containsKey(id(var1));
      } catch (Exception var2) {
         return false;
      }
   }

   public static boolean allowed(Object var0, Object var1, boolean var2) {
      if (!isIgnoring(var1, var0)) {
         return true;
      }

      if (var2) {
         PlayerSystems479.msg(var0, "&cDieser Spieler ignoriert dich!");
      }

      return false;
   }

   public static boolean allowedKind(Object var0, Object var1, String var2, boolean var3) {
      return allowed(var0, var1, var3);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static synchronized void save(Map<UUID, Map<UUID, Ignore517.Entry>> var0, Set<UUID> var1) throws Exception {
      Properties var2 = new Properties();

      for (Map.Entry var3 : var0.entrySet()) {
         for (Ignore517.Entry var5 : ((Map)var3.getValue()).values()) {
            var2.setProperty(var3.getKey() + "." + var5.target, var5.since + "\t" + var5.name);
         }
      }

      for (UUID var24 : var1) {
         var2.setProperty("team." + var24, "true");
      }

      Files.createDirectories(file.getParent());
      Path var25 = Files.createTempFile(file.getParent(), "ignore-", ".tmp");

      try {
         Throwable var27 = null;
         Object var29 = null;

         try {
            OutputStream var30 = Files.newOutputStream(var25);

            try {
               var2.store(var30, "TPoD ignore intent; team entries are suspended, not deleted");
            } finally {
               if (var30 != null) {
                  var30.close();
               }
            }
         } catch (Throwable var22) {
            if (var27 == null) {
               var27 = var22;
            } else if (var27 != var22) {
               var27.addSuppressed(var22);
            }

            throw var27;
         }

         try {
            Files.move(var25, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var20) {
            Files.move(var25, file, StandardCopyOption.REPLACE_EXISTING);
         }

         HashMap var28 = new HashMap();
         var0.forEach((var1x, var2x) -> var28.put(var1x, Map.copyOf(var2x)));
         entries = Map.copyOf(var28);
         team = Set.copyOf(var1);
      } finally {
         Files.deleteIfExists(var25);
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static void load() throws Exception {
      Properties var0 = new Properties();
      if (Files.exists(file)) {
         Throwable var1 = null;
         Object var2 = null;

         try {
            InputStream var3 = Files.newInputStream(file);

            try {
               var0.load(var3);
            } finally {
               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (Throwable var17) {
            if (var1 == null) {
               var1 = var17;
            } else if (var1 != var17) {
               var1.addSuppressed(var17);
            }

            throw var1;
         }
      }

      HashMap var18 = new HashMap();
      HashSet var19 = new HashSet();

      for (String var20 : var0.stringPropertyNames()) {
         try {
            if (var20.startsWith("team.")) {
               var19.add(UUID.fromString(var20.substring(5)));
            } else {
               String[] var5 = var20.split("\\.");
               String[] var6 = var0.getProperty(var20).split("\t", 2);
               UUID var7 = UUID.fromString(var5[0]);
               UUID var8 = UUID.fromString(var5[1]);
               var18.computeIfAbsent(var7, var0x -> new HashMap<>()).put(var8, new Ignore517.Entry(var8, var6[1], Long.parseLong(var6[0])));
            }
         } catch (Exception var15) {
            ((Logger)call(plugin, "getLogger")).warning("Ungültiger Eintrag in ignore-list.properties wurde übersprungen.");
         }
      }

      HashMap var21 = new HashMap();
      var18.forEach((var1x, var2x) -> var21.put(var1x, Map.copyOf(var2x)));
      entries = Map.copyOf(var21);
      team = Set.copyOf(var19);
   }

   static Object known(UUID var0, String var1) {
      try {
         return PlayerSystems479.known(var1);
      } catch (Exception var2) {
         return null;
      }
   }

   static List<Ignore517.Entry> active(Object var0) throws Exception {
      ArrayList var1 = new ArrayList();

      for (Ignore517.Entry var2 : entries.getOrDefault(id(var0), Map.of()).values()) {
         Object var4 = known(var2.target, var2.name);
         if (var4 != null ? !protectedPlayer(var4) : !team.contains(var2.target)) {
            var1.add(var2);
         }
      }

      var1.sort(Comparator.comparingLong(Ignore517.Entry::since).thenComparing(Ignore517.Entry::name, String.CASE_INSENSITIVE_ORDER));
      return var1;
   }

   static String colored(Ignore517.Entry var0) {
      Object var1 = known(var0.target, var0.name);
      return var1 == null ? "&f" + var0.name : PlayerSystems479.simple(var1);
   }

   static String since(long var0) {
      ZonedDateTime var2 = Instant.ofEpochMilli(var0).atZone(ZoneId.of("Europe/Berlin"));
      String var3 = var2.toLocalDate().equals(LocalDate.now(ZoneId.of("Europe/Berlin"))) ? "Heute" : var2.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
      return var3 + ", " + var2.format(DateTimeFormatter.ofPattern("HH:mm 'Uhr'"));
   }

   static Object component(String var0) throws Exception {
      return Dialogs501.c(var0);
   }

   static Object clickable(String var0, String var1, String var2) throws Exception {
      return call(
         call(component(var0), "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", component(var1))),
         "clickEvent",
         stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", var2)
      );
   }

   public static void list(Object var0) throws Exception {
      List var1 = active(var0);
      Object var2 = component("\n&8► &cDeine Ignorierliste &8<&7" + var1.size() + "&8/&7250&8>\n");

      for (int var3 = 0; var3 < var1.size(); var3++) {
         Ignore517.Entry var4 = (Ignore517.Entry)var1.get(var3);
         Object var5 = component(colored(var4) + " ");
         var5 = call(var5, "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", component("&b&oIgnoriert seit: &7" + since(var4.since))));
         Object var6 = call(
            component("&8[&bⓘ&8] "),
            "hoverEvent",
            stat("net.kyori.adventure.text.event.HoverEvent", "showText", component("&b&oIgnoriert seit: &7" + since(var4.since)))
         );
         Object var7 = clickable("&8[&c✖&8]", "&b&oKlicke hier, um den Spieler von deiner Ignorierliste zu entfernen.", "/unignore " + var4.name);
         var2 = call(var2, "append", call(call(var5, "append", var6), "append", var7));
         if (var3 + 1 < var1.size()) {
            var2 = call(var2, "append", component("\n"));
         }
      }

      if (var1.isEmpty()) {
         var2 = call(var2, "append", component(" &7Du ignorierst derzeit keinen Spieler."));
      }

      call(var0, "sendMessage", call(var2, "append", component("\n")));
   }

   public static boolean command(Object var0, String var1, String[] var2) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            return true;
         }

         if (var1.equals("ignorelist") || var1.equals("ignore") && var2.length == 0) {
            list(var0);
            return true;
         }

         if (var2.length != 1 || !var2[0].matches("[A-Za-z0-9_]{1,16}")) {
            PlayerSystems479.msg(var0, "&cBenutze: &7/" + var1 + " <Spieler>");
            return true;
         }

         Object var3 = PlayerSystems479.known(var2[0]);
         if (var3 == null) {
            PlayerSystems479.msg(var0, "&cDieser Spieler war noch nie auf unserem Netzwerk.");
            return true;
         }

         UUID var4 = id(var0);
         UUID var5 = id(var3);
         if (var4.equals(var5)) {
            PlayerSystems479.msg(var0, "&cDas ergibt doch kein Sinn!");
            return true;
         }

         HashMap var6 = new HashMap<>(entries.getOrDefault(var4, Map.of()));
         if (var1.equals("unignore")) {
            if (!isIgnoring(var0, var3)) {
               PlayerSystems479.msg(var0, "&cDu ignorierst diesen Spieler nicht!");
               return true;
            }

            var6.remove(var5);
         } else {
            if (protectedPlayer(var3)) {
               PlayerSystems479.msg(var0, "&cDu kannst keine Team-Mitglieder ignorieren!");
               return true;
            }

            if (var6.containsKey(var5)) {
               PlayerSystems479.msg(var0, "&cDu ignorierst diesen Spieler bereits!");
               return true;
            }

            if (active(var0).size() >= 250) {
               PlayerSystems479.msg(var0, "&cDeine Ignorierliste ist voll! Du kannst höchstens 250 Spieler ignorieren.");
               return true;
            }

            var6.put(var5, new Ignore517.Entry(var5, String.valueOf(call(var3, "getName")), System.currentTimeMillis()));
         }

         HashMap var7 = new HashMap<>(entries);
         var7.put(var4, var6);
         save(var7, team);
         PlayerSystems479.msg(
            var0,
            var1.equals("unignore")
               ? "&8► &6Du ignorierst " + PlayerSystems479.simple(var3) + " &6nun nicht mehr."
               : "&8► &aDu ignorierst von nun an " + PlayerSystems479.simple(var3) + "&a."
         );
      } catch (Exception var8) {
         PlayerSystems479.error(var8);
         PlayerSystems479.msg(var0, "&cDie Ignorierliste konnte nicht gespeichert werden.");
      }

      return true;
   }

   static List<String> tab(Object var0, String var1, String[] var2) throws Exception {
      if (var2.length != 1) {
         return List.of();
      }

      String var3 = var2[0].toLowerCase(Locale.ROOT);
      TreeSet var4 = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
      if (var1.equals("unignore")) {
         for (Ignore517.Entry var5 : active(var0)) {
            if (var5.name.toLowerCase(Locale.ROOT).startsWith(var3)) {
               var4.add(var5.name);
            }
         }
      } else {
         for (Object var8 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            if (!id(var0).equals(id(var8)) && !protectedPlayer(var8) && ChatCompletions514.visible(var0, var8)) {
               String var7 = String.valueOf(call(var8, "getName"));
               if (var7.toLowerCase(Locale.ROOT).startsWith(var3)) {
                  var4.add(var7);
               }
            }
         }
      }

      return List.copyOf(var4);
   }

   static void refresh() {
      try {
         HashSet var0 = new HashSet<>(team);

         for (Object var1 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            if (PlayerSystems479.rank(var1) >= 7) {
               var0.add(id(var1));
            } else {
               var0.remove(id(var1));
            }
         }

         if (!var0.equals(team)) {
            save(entries, var0);
         }
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   public static void install(Object var0) throws Exception {
      plugin = var0;
      file = ((File)call(var0, "getDataFolder")).toPath().resolve("ignore-list.properties");
      load();
      refresh();
      watchRanks(var0);

      for (String var1 : List.of("ignore", "ignorelist", "unignore")) {
         Systems517.command(var0, var1, (var1x, var2) -> command(var1x, var1, var2));
         Object var3 = call(var0, "getCommand", var1);
         if (var3 != null) {
            call(
               var3,
               "setTabCompleter",
               PlayerSystems479.proxy(
                  "org.bukkit.command.TabCompleter",
                  (var1x, var2, var3x) -> var2.getName().equals("onTabComplete")
                     ? tab(var3x[0], var1, (String[])var3x[3])
                     : PlayerSystems479.objectMethod(var1x, var2, var3x)
               )
            );
         }
      }

      PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent", var0x -> {
         try {
            PlayerSystems479.later(Ignore517::refresh);
         } catch (Exception var2) {
            PlayerSystems479.error(var2);
         }
      });
      Class.forName("org.bukkit.scheduler.BukkitScheduler")
         .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
         .invoke(stat("org.bukkit.Bukkit", "getScheduler"), var0, Ignore517::refresh, 20L, 20L);
   }

   record Entry(UUID target, String name, long since) {
   }
}
