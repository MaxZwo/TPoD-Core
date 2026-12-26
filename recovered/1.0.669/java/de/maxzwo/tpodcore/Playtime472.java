package de.maxzwo.tpodcore;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.LongSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Playtime472 {
   private static Object plugin;
   private static Path directory;
   private static final Map<UUID, Playtime472.Data> data = new HashMap<>();
   private static final Map<UUID, Playtime472.Live> live = new HashMap<>();
   static LongSupplier nanoClock = System::nanoTime;
   static LongSupplier milliClock = System::currentTimeMillis;
   private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'").withZone(ZoneId.of("Europe/Berlin"));
   static final List<String> ORDER = List.of("citybuild", "pvp", "event");

   private Playtime472() {
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return RankCommands.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   private static UUID id(Object var0) throws Exception {
      return (UUID)call(var0, "getUniqueId");
   }

   private static void log(Throwable var0) {
      try {
         ((Logger)call(plugin, "getLogger")).log(Level.WARNING, "Spielzeit konnte nicht verarbeitet werden", var0);
      } catch (Exception var1) {
      }
   }

   public static void install(Object var0) {
      plugin = var0;

      try {
         directory = ((File)call(var0, "getDataFolder")).toPath().resolve("profiles-playtime");
         Files.createDirectories(directory);
         Object var1 = call(var0, "getCommand", "spielzeit");
         call(
            var1,
            "setExecutor",
            proxy(
               "org.bukkit.command.CommandExecutor",
               (var0x, var1x, var2x) -> var1x.getName().equals("onCommand") ? command(var2x[0], (String[])var2x[3]) : objectMethod(var0x, var1x, var2x)
            )
         );
         call(
            var1,
            "setTabCompleter",
            proxy(
               "org.bukkit.command.TabCompleter",
               (var0x, var1x, var2x) -> var1x.getName().equals("onTabComplete") ? List.of() : objectMethod(var0x, var1x, var2x)
            )
         );
         register("org.bukkit.event.player.PlayerJoinEvent", var0x -> begin(var0x));
         register("org.bukkit.event.player.PlayerChangedWorldEvent", var0x -> settle(var0x));
         register("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
            settle(var0x);
            Playtime472.Live var1x = live.remove(id(var0x));
            if (var1x != null) {
               save(var1x.data);
            }
         });

         for (Object var2 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            begin(var2);
         }

         GuiSkin490.invoke(
            Class.forName("org.bukkit.scheduler.BukkitScheduler")
               .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class),
            stat("org.bukkit.Bukkit", "getScheduler"),
            new Object[]{var0, Playtime472::checkpoint, 1200L, 1200L}
         );
      } catch (Exception var4) {
         log(var4);
      }
   }

   private static Object proxy(String var0, InvocationHandler var1) throws Exception {
      return ProxyGuard497.create(Playtime472.class.getClassLoader(), new Class[]{Class.forName(var0)}, var1);
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      String var3;
      switch ((var3 = var1.getName()).hashCode()) {
         case -1776922004:
            if (var3.equals("toString")) {
               return "TPoD playtime handler";
            }
            break;
         case -1295482945:
            if (var3.equals("equals")) {
               return var0 == var2[0];
            }
            break;
         case 147696667:
            if (var3.equals("hashCode")) {
               return System.identityHashCode(var0);
            }
      }

      return null;
   }

   private static void register(String var0, Playtime472.PlayerTask var1) throws Exception {
      Object var2 = proxy("org.bukkit.event.Listener", Playtime472::objectMethod);
      Object var3 = proxy("org.bukkit.plugin.EventExecutor", (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            try {
               var1.run(call(var3x[1], "getPlayer"));
            } catch (Exception var5) {
               log(var5);
            }

            return null;
         } else {
            return objectMethod(var1x, var2x, var3x);
         }
      });
      Enum var4 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.EventPriority"), "MONITOR");
      call(stat("org.bukkit.Bukkit", "getPluginManager"), "registerEvent", Class.forName(var0), var2, var4, var3, plugin, false);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static Playtime472.Data load(Object var0) throws Exception {
      UUID var1 = id(var0);
      Playtime472.Data var2 = data.get(var1);
      if (var2 != null) {
         return var2;
      }

      var2 = new Playtime472.Data(var1);
      Path var3 = directory.resolve(var1 + ".properties");
      if (Files.isRegularFile(var3)) {
         Properties var4 = new Properties();
         Throwable var5 = null;
         Object var6 = null;

         try {
            InputStream var7 = Files.newInputStream(var3);

            try {
               var4.load(var7);
            } finally {
               if (var7 != null) {
                  var7.close();
               }
            }
         } catch (Throwable var17) {
            if (var5 == null) {
               var5 = var17;
            } else if (var5 != var17) {
               var5.addSuppressed(var17);
            }

            throw var5;
         }

         var2.total = number(var4.getProperty("total-ms", "0"));
         var2.first = number(var4.getProperty("first-played", "0"));

         for (String var20 : var4.stringPropertyNames()) {
            if (var20.startsWith("area.")) {
               var2.areas.put(var20.substring(5), number(var4.getProperty(var20)));
            }
         }
      }

      long var19 = 0L;

      for (Entry var22 : var2.areas.entrySet()) {
         if (!((String)var22.getKey()).equals("pvp") && !((String)var22.getKey()).equals("event")) {
            var19 += var22.getValue();
         }
      }

      long var23 = var2.areas.getOrDefault("pvp", 0L);
      long var8 = var2.areas.getOrDefault("event", 0L);
      var2.areas.clear();
      var2.areas.put("citybuild", var19);
      var2.areas.put("pvp", var23);
      var2.areas.put("event", var8);
      long var10 = ((Number)call(var0, "getFirstPlayed")).longValue();
      if (var10 > 0L && (var2.first <= 0L || var10 < var2.first)) {
         var2.first = var10;
      }

      var2.total = areaTotal(var2);
      data.put(var1, var2);
      var2.dirty = true;
      return var2;
   }

   private static long number(String var0) {
      long var1 = Long.parseLong(var0);
      if (var1 < 0L) {
         throw new IllegalArgumentException("Negative Spielzeit");
      } else {
         return var1;
      }
   }

   private static void begin(Object var0) throws Exception {
      UUID var1 = id(var0);
      if (!live.containsKey(var1)) {
         Playtime472.Data var2 = load(var0);
         long var3 = milliClock.getAsLong();
         long var5 = var3;

         try {
            long var7 = ((Number)call(var0, "getLastLogin")).longValue();
            if (var7 > 0L && var7 <= var3) {
               var5 = var7;
            }
         } catch (NoSuchMethodException var9) {
         }

         live.put(var1, new Playtime472.Live(var0, var2, nanoClock.getAsLong(), var5, currentArea(var0)));
      }
   }

   private static void settle(Object var0) throws Exception {
      Playtime472.Live var1 = live.get(id(var0));
      if (var1 == null) {
         if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
            begin(var0);
         }
      } else {
         long var2 = nanoClock.getAsLong();
         long var4 = Math.max(0L, (var2 - var1.last) / 1000000L);
         if (var4 > 0L) {
            var1.data.total += var4;
            var1.data.areas.merge(var1.area, var4, Long::sum);
            var1.data.dirty = true;
            var1.last += var4 * 1000000L;
         }

         var1.area = currentArea(var0);
      }
   }

   private static String currentArea(Object var0) throws Exception {
      return areaKey(String.valueOf(call(call(var0, "getWorld"), "getName")));
   }

   static String areaKey(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      return var1.equals("pvp") ? "pvp" : "citybuild";
   }

   static String areaLabel(String var0) {
      switch (var0) {
         case "pvp":
            return "&cPVP";
         case "event":
            return "&bEvent";
      }

      return "&2CityBuild";
   }

   private static long areaTotal(Playtime472.Data var0) {
      return var0.areas.getOrDefault("citybuild", 0L) + var0.areas.getOrDefault("pvp", 0L) + var0.areas.getOrDefault("event", 0L);
   }

   static Playtime472.Snapshot snapshot(Object var0) throws Exception {
      if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
         begin(var0);
         settle(var0);
      }

      Playtime472.Data var1 = load(var0);
      long var2 = areaTotal(var1);
      if (var2 != var1.total) {
         var1.total = var2;
         var1.dirty = true;
      }

      Playtime472.Live var4 = live.get(id(var0));
      LinkedHashMap var5 = new LinkedHashMap();

      for (String var6 : ORDER) {
         var5.put(var6, var1.areas.getOrDefault(var6, 0L));
      }

      return new Playtime472.Snapshot(var2, var4 == null ? 0L : Math.max(0L, milliClock.getAsLong() - var4.sessionStart), var1.first, var5);
   }

   static String date(long var0) {
      return var0 > 0L ? DATE.format(Instant.ofEpochMilli(var0)) : "Unbekannt";
   }

   static String duration(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      long[] var4 = new long[]{31536000L, 2592000L, 86400L, 3600L, 60L, 1L};
      String[] var5 = new String[]{"Jahr", "Monat", "Tag", "Stunde", "Minute", "Sekunde"};
      String[] var6 = new String[]{"Jahre", "Monate", "Tage", "Stunden", "Minuten", "Sekunden"};
      ArrayList var7 = new ArrayList();

      for (int var8 = 0; var8 < var4.length && var7.size() < 2; var8++) {
         long var9 = var2 / var4[var8];
         var2 %= var4[var8];
         if (var9 > 0L) {
            var7.add(var9 + " " + (var9 == 1L ? var5[var8] : var6[var8]));
         }
      }

      return var7.isEmpty() ? "-/-" : String.join(" & ", var7);
   }

   private static boolean command(Object var0, String[] var1) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            message(var0, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         if (var1.length != 0) {
            message(var0, "&cBenutze &7'/spielzeit'");
            return true;
         }

         Playtime472.Snapshot var2 = snapshot(var0);
         ArrayList var3 = new ArrayList();
         var3.add(" ");
         var3.add("&8► &eDeine Spielzeit &8<&b&o" + date(milliClock.getAsLong()) + "&8>");

         for (Entry var4 : var2.areas.entrySet()) {
            var3.add("  &8• " + areaLabel((String)var4.getKey()) + " &8» " + (var4.getValue() < 1000L ? "&7&o" : "&7") + duration((Long)var4.getValue()));
         }

         var3.add(" ");
         var3.add("&a• &fGlobale Spielzeit: &7&o" + duration(var2.total));
         var3.add(" &e► &fAktuelle Session: &7&o" + duration(var2.session));
         var3.add(" ");
         message(var0, String.join("\n", var3));
      } catch (Exception var6) {
         log(var6);
         message(var0, "&cDie Spielzeit konnte nicht geladen werden.");
      }

      return true;
   }

   private static void message(Object var0, String var1) {
      try {
         call(var0, "sendMessage", ProfileInfo472.render(var1));
      } catch (Exception var3) {
         log(var3);
      }
   }

   private static void checkpoint() {
      for (Playtime472.Live var0 : new ArrayList<>(live.values())) {
         try {
            settle(var0.player);
         } catch (Exception var4) {
            log(var4);
         }
      }

      for (Playtime472.Data var5 : data.values()) {
         try {
            save(var5);
         } catch (Exception var3) {
            log(var3);
         }
      }
   }

   public static void shutdown() {
      checkpoint();
      live.clear();
      data.clear();
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void save(Playtime472.Data var0) throws Exception {
      if (var0.dirty) {
         Properties var1 = new Properties();
         var1.setProperty("total-ms", Long.toString(var0.total));
         var1.setProperty("first-played", Long.toString(var0.first));

         for (Entry var2 : var0.areas.entrySet()) {
            var1.setProperty("area." + (String)var2.getKey(), Long.toString((Long)var2.getValue()));
         }

         Path var16 = directory.resolve(var0.id + ".properties");
         Path var17 = directory.resolve(var0.id + ".properties.tmp");
         Throwable var4 = null;
         Object var5 = null;

         try {
            OutputStream var6 = Files.newOutputStream(var17);

            try {
               var1.store(var6, "TPoD Spielzeit");
            } finally {
               if (var6 != null) {
                  var6.close();
               }
            }
         } catch (Throwable var15) {
            if (var4 == null) {
               var4 = var15;
            } else if (var4 != var15) {
               var4.addSuppressed(var15);
            }

            throw var4;
         }

         try {
            Files.move(var17, var16, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var13) {
            Files.move(var17, var16, StandardCopyOption.REPLACE_EXISTING);
         }

         var0.dirty = false;
      }
   }

   private static final class Data {
      final UUID id;
      long total;
      long first;
      boolean dirty;
      final Map<String, Long> areas = new LinkedHashMap<>();

      Data(UUID var1) {
         this.id = var1;
      }
   }

   private static final class Live {
      final Object player;
      final Playtime472.Data data;
      final long sessionStart;
      long last;
      String area;

      Live(Object var1, Playtime472.Data var2, long var3, long var5, String var7) {
         this.player = var1;
         this.data = var2;
         this.last = var3;
         this.sessionStart = var5;
         this.area = var7;
      }
   }

   @FunctionalInterface
   private interface PlayerTask {
      void run(Object var1) throws Exception;
   }

   static final class Snapshot {
      final long total;
      final long session;
      final long first;
      final Map<String, Long> areas;

      Snapshot(long var1, long var3, long var5, Map<String, Long> var7) {
         this.total = var1;
         this.session = var3;
         this.first = var5;
         this.areas = var7;
      }
   }
}
