package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Vote552 {
   static Object owner;
   static Object config;
   static Object voting;
   static Object bound;
   static Object maintenanceTask;
   static Object menuTask;
   static final ZoneId ZONE = ZoneId.of("Europe/Berlin");
   static boolean migrationReady;
   static VoteStore552 store;
   static boolean installed;
   static boolean operational;
   static final Set<String> SERVICES = Set.of("minecraft-server.eu", "minecraft-serverlist.net");
   static final Map<UUID, VoteMenus552.Session> sessions = new HashMap<>();
   static final Set<UUID> busy = new HashSet<>();

   static Class<?> box(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else {
         return var0 == int.class
            ? Integer.class
            : (
               var0 == boolean.class
                  ? Boolean.class
                  : (
                     var0 == long.class
                        ? Long.class
                        : (
                           var0 == float.class
                              ? Float.class
                              : (
                                 var0 == double.class
                                    ? Double.class
                                    : (var0 == short.class ? Short.class : (var0 == byte.class ? Byte.class : Character.class))
                              )
                        )
                  )
            );
      }
   }

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      if (var0 == null) {
         throw new IllegalStateException("Objekt fehlt: " + var1);
      }

      Class var3 = var0 instanceof Class var4 ? var4 : var0.getClass();

      for (Class var16 = var3; var16 != null; var16 = var16.getSuperclass()) {
         for (Method var8 : var16.getDeclaredMethods()) {
            if (var8.getName().equals(var1) && var8.getParameterCount() == var2.length && (!(var0 instanceof Class) || Modifier.isStatic(var8.getModifiers()))) {
               Class[] var9 = var8.getParameterTypes();
               boolean var10 = true;

               for (int var11 = 0; var11 < var9.length; var11++) {
                  if (var2[var11] != null && !box(var9[var11]).isInstance(var2[var11])) {
                     var10 = false;
                  }
               }

               if (var10) {
                  var8.setAccessible(true);

                  try {
                     return var8.invoke(var0 instanceof Class ? null : var0, var2);
                  } catch (InvocationTargetException var15) {
                     if (var15.getCause() instanceof Exception var12) {
                        throw var12;
                     }

                     throw var15;
                  }
               }
            }
         }
      }

      for (Method var20 : var3.getMethods()) {
         if (var20.getName().equals(var1) && var20.getParameterCount() == var2.length) {
            boolean var21 = true;
            Class[] var22 = var20.getParameterTypes();

            for (int var23 = 0; var23 < var22.length; var23++) {
               if (var2[var23] != null && !box(var22[var23]).isInstance(var2[var23])) {
                  var21 = false;
               }
            }

            if (var21) {
               var20.setAccessible(true);

               try {
                  return var20.invoke(var0 instanceof Class ? null : var0, var2);
               } catch (InvocationTargetException var14) {
                  if (var14.getCause() instanceof Exception var24) {
                     throw var24;
                  }

                  throw var14;
               }
            }
         }
      }

      throw new NoSuchMethodException(var3.getName() + "." + var1);
   }

   static Class<?> cls(String var0) throws Exception {
      return Class.forName(var0, true, owner == null ? Vote552.class.getClassLoader() : owner.getClass().getClassLoader());
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return call(cls(var0), var1, var2);
   }

   static Object core(String var0, String var1, Object... var2) throws Exception {
      return stat("de.maxzwo.tpodcore." + var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return (UUID)call(var0, "getUniqueId");
   }

   static Object proxy(String var0, InvocationHandler var1) throws Exception {
      Class var2 = cls(var0);
      return Proxy.newProxyInstance(var2.getClassLoader(), new Class[]{var2}, (var1x, var2x, var3) -> {
         if (var2x.getDeclaringClass() == Object.class) {
            return var2x.getName().equals("equals") ? var1x == var3[0] : (var2x.getName().equals("hashCode") ? System.identityHashCode(var1x) : "TPoD Vote");
         } else {
            return var1.invoke(var1x, var2x, var3);
         }
      });
   }

   static void debug(String var0) {
      try {
         if (Boolean.TRUE.equals(cfg("debug", false))) {
            ((Logger)call(owner, "getLogger")).info("Vote-Diagnose: " + var0);
         }
      } catch (Exception var2) {
      }
   }

   static void log(Exception var0) {
      try {
         ((Logger)call(owner, "getLogger")).log(Level.WARNING, "Vote-System: " + var0.getMessage(), var0);
      } catch (Exception var2) {
      }
   }

   static void msg(Object var0, String var1) throws Exception {
      var1 = VoteReceipt601.adminFormat(var1);
      call(var0, "sendMessage", component(var1));
   }

   static Object component(String var0) throws Exception {
      return core("Format532", "component", var0);
   }

   static void no(Object var0) {
   }

   static void click(Object var0) {
   }

   static Object cfg(String var0, Object var1) throws Exception {
      return call(config, "get", var0, var1);
   }

   static int number(String var0, int var1, int var2) throws Exception {
      return Math.max(0, Math.min(var2, ((Number)cfg(var0, var1)).intValue()));
   }

   static boolean enabled() throws Exception {
      return operational && config != null && Boolean.TRUE.equals(cfg("enabled", true));
   }

   static int cap() throws Exception {
      return number("golden-coins.maximum", 5, 1000000);
   }

   static int bonus() throws Exception {
      return number("golden-coins.daily-completion-reward", 0, 1000000);
   }

   static void event(Class<?> var0, String var1, Consumer<Object> var2) throws Exception {
      Object var3 = proxy("org.bukkit.event.Listener", (var0x, var1x, var2x) -> null);
      Object var4 = proxy("org.bukkit.plugin.EventExecutor", (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            var2.accept(var3x[1]);
         }

         return null;
      });
      Enum var5 = Enum.valueOf((Class<Enum>)cls("org.bukkit.event.EventPriority"), var1);
      call(stat("org.bukkit.Bukkit", "getPluginManager"), "registerEvent", var0, var3, var5, var4, owner, false);
   }

   static void event(String var0, Consumer<Object> var1) throws Exception {
      event(cls(var0), "HIGHEST", var1);
   }

   static void later(Runnable var0) throws Exception {
      call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", owner, var0);
   }

   static void safe(Vote552.RunnableEx var0) {
      try {
         var0.run();
      } catch (Exception var2) {
         log(var2);
      }
   }

   static boolean ready(Object var0) throws Exception {
      if (!migrationReady) {
         msg(var0, "&cDie Vote-Daten konnten noch nicht vollständig übernommen werden. Bitte melde dich beim Team.");
         no(var0);
         return false;
      } else {
         store.account(id(var0), call(var0, "getName").toString());
         return true;
      }
   }

   static int points(Object var0) throws Exception {
      return store.points(id(var0));
   }

   static int normalMaximum() throws Exception {
      return number("normal-coins.maximum", 100, 100000000);
   }

   static int perVote() {
      return 2;
   }

   static int rewardToday(Object var0) throws Exception {
      return store.streak(id(var0), LocalDate.now(ZONE), true) % 7 == 0 ? 8 : 2;
   }

   static String normal(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "").trim();
   }

   static boolean canVote(Object var0, int var1) throws Exception {
      return !store.sites(id(var0), LocalDate.now(ZONE)).contains(service(var1));
   }

   static long nextVote(Object var0, int var1) throws Exception {
      return canVote(var0, var1) ? 0L : secondsToMidnight(ZonedDateTime.now(ZONE));
   }

   static long secondsToMidnight(ZonedDateTime var0) {
      return Math.max(0L, Duration.between(var0, var0.toLocalDate().plusDays(1L).atStartOfDay(ZONE)).getSeconds());
   }

   static long cooldown(int var0) {
      return 0L;
   }

   static String siteName(int var0) {
      return var0 == 0 ? "Minecraft-Server.eu" : "Minecraft-Serverlist.net";
   }

   static String service(int var0) {
      return var0 == 0 ? "minecraft-server.eu" : "minecraft-serverlist.net";
   }

   static String url(int var0) throws Exception {
      return cfg("sites." + var0 + ".url", var0 == 0 ? "https://minecraft-server.eu/vote/index/20CE5" : "https://www.minecraft-serverlist.net/vote/51950")
         .toString();
   }

   static Set<String> votes(Object var0, LocalDate var1) throws Exception {
      return store.sites(id(var0), var1);
   }

   static String personalUrl(Object var0, int var1) throws Exception {
      String var2 = url(var1);
      String var3 = URLEncoder.encode(call(var0, "getName").toString(), StandardCharsets.UTF_8);
      return var2.contains("%player%") ? var2.replace("%player%", var3) : var2.replaceAll("/+$", "") + "/" + var3;
   }

   static void link(Object var0, int var1) throws Exception {
      VoteLinks625.link(var0, var1);
   }

   static Object voteLink(Object var0, int var1) throws Exception {
      Object var2 = component(" &8• &b" + (var1 + 1) + ". *VOTELINK ÖFFNEN*");
      var2 = call(var2, "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "openUrl", personalUrl(var0, var1)));
      var2 = call(
         var2,
         "hoverEvent",
         stat(
            "net.kyori.adventure.text.event.HoverEvent", "showText", component("&7&oKlicke, um den Link von der Seite &b" + siteName(var1) + " &7&ozu öffnen.")
         )
      );
      return call(var2, "append", component(" &8<&e&oVotebar&8>"));
   }

   static void links(Object var0) throws Exception {
      VoteLinks625.links(var0);
   }

   static void receipt(Object var0, int var1) throws Exception {
      VoteReceipt601.receipt(var0, var1);
   }

   public static String streamBadge(Object var0) {
      try {
         return Boolean.TRUE.equals(core("ResourcePack490", "currentPack", var0)) ? "&f\ue327" : "&sSTREAMING";
      } catch (Exception var2) {
         return "&sSTREAMING";
      }
   }

   static void reject(Object var0) {
      safe(() -> call(var0, "playSound", call(var0, "getLocation"), "minecraft:entity.villager.no", 1.0F, 1.0F));
   }

   static void purchased(Object var0, String var1) throws Exception {
      Object var2 = stat("net.kyori.adventure.title.Title", "title", component("&eArtikel gekauft!"), component("&8► " + var1));
      call(var0, "showTitle", var2);
      msg(var0, "&8► &eArtikel im Voteshop gekauft &8» " + var1);
      core("AuctionSound168", "success", var0);
   }

   static void tick() {
      safe(() -> {
         for (UUID var1 : new ArrayList<>(sessions.keySet())) {
            VoteMenus552.Session var2 = sessions.get(var1);
            if (var2 != null && !var2.date().equals(LocalDate.now(ZONE))) {
               Object var3 = stat("org.bukkit.Bukkit", "getPlayer", var1);
               if (var3 != null) {
                  VoteMenus552.refresh(var3);
               }
            }
         }
      });
   }

   static void load() throws Exception {
      Path var0 = ((File)call(owner, "getDataFolder")).toPath().resolve("vote-system.yml");
      if (!Files.exists(var0)) {
         Files.createDirectories(var0.getParent());

         try (InputStream var1 = Vote552.class.getResourceAsStream("/vote552-defaults.yml")) {
            if (var1 == null) {
               throw new IOException("Vote-Standardkonfiguration fehlt");
            }

            Files.copy(var1, var0);
         }
      }

      config = stat("org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", var0.toFile());
      boolean var8 = !Boolean.TRUE.equals(call(config, "get", "revision550", false)) && !Boolean.TRUE.equals(call(config, "get", "revision551", false));
      Object var2 = stat(
         "org.bukkit.configuration.file.YamlConfiguration",
         "loadConfiguration",
         new InputStreamReader(Vote552.class.getResourceAsStream("/vote552-defaults.yml"), StandardCharsets.UTF_8)
      );

      for (Object var4 : (Set)call(var2, "getKeys", true)) {
         String var5 = var4.toString();
         if (!Boolean.TRUE.equals(call(var2, "isConfigurationSection", var5)) && !Boolean.TRUE.equals(call(config, "contains", var5))) {
            call(config, "set", var5, call(var2, "get", var5));
         }
      }

      if (var8) {
         String[] var9 = new String[]{"Beginner_crate", "Expert_crate", "Luxus_crate"};
         int[] var10 = new int[]{4, 12, 20};

         for (int var11 = 0; var11 < var9.length; var11++) {
            call(config, "set", "normal-shop.items." + var9[var11] + ".cost", var10[var11]);
         }

         call(config, "set", "golden-shop.items.furniture_tokens.name", "#5645BC500 Möbeltokens");
         call(config, "set", "revision551", true);
      }

      call(config, "save", var0.toFile());
   }

   static void applySites() {
   }

   static void bind() throws Exception {
      Object var0 = stat("org.bukkit.Bukkit", "getPluginManager");
      Object var1 = call(var0, "getPlugin", "VotingPlugin");
      if (enabled() && var1 != null) {
         boolean var2 = Boolean.TRUE.equals(call(var1, "isEnabled"));
         if (var2) {
            clearOldExpansion();
            call(var0, "disablePlugin", var1);
         }

         if (var2 || installed) {
            retireCommands(var1);
         }
      }

      Object var3 = call(var0, "getPlugin", "VotifierPlus");
      if (var3 != null && Boolean.TRUE.equals(call(var3, "isEnabled"))) {
         safe(Vote552::compatibility);
         if (bound != var3) {
            event(Class.forName("com.vexsoftware.votifier.model.VotifierEvent", true, var3.getClass().getClassLoader()), "MONITOR", Vote552::incoming);
            bound = var3;
         }
      }
   }

   static boolean owned(Object var0, Object var1) {
      try {
         return call(var0, "getPlugin") == var1;
      } catch (Exception var3) {
         return false;
      }
   }

   static void retireCommands(Object var0) throws Exception {
      Object var1 = call(stat("org.bukkit.Bukkit", "getServer"), "getCommandMap");
      Map var2 = (Map)call(var1, "getKnownCommands");
      Set var3 = Collections.newSetFromMap(new IdentityHashMap());
      HashSet var4 = new HashSet();

      for (Entry var6 : new ArrayList(var2.entrySet())) {
         if (owned(var6.getValue(), var0)) {
            var3.add(var6.getValue());
            var4.add((String)var6.getKey());
            var2.remove(var6.getKey(), var6.getValue());
         }
      }

      for (Object var18 : var3) {
         call(var18, "unregister", var1);
      }

      boolean var17 = !var3.isEmpty();
      Map var19 = (Map)call(call(owner, "getDescription"), "getCommands");

      for (String var8 : var19.keySet()) {
         Object var9 = call(owner, "getCommand", var8);
         if (var9 != null && owned(var9, owner)) {
            Object var10 = ((Map)var19.get(var8)).get("aliases");
            ArrayList var11 = new ArrayList();
            if (var10 instanceof Collection) {
               for (Object var15 : (Collection)var10) {
                  var11.add(var15.toString());
               }
            } else if (var10 instanceof String var13) {
               var11.add(var13);
            }

            boolean var20 = var4.contains(var8) || var11.stream().anyMatch(var4::contains);
            if (Set.of("vote", "voteshop", "adminvote").contains(var8)) {
               var20 |= var2.get(var8) != var9 || var11.stream().anyMatch(var1x -> var2.get(var1x) == null);
            }

            if (var20) {
               for (Entry var22 : new ArrayList(var2.entrySet())) {
                  if (var22.getValue() == var9) {
                     var2.remove(var22.getKey(), var9);
                  }
               }

               call(var9, "unregister", var1);
               call(var9, "setAliases", var11);
               call(var9, "setLabel", var8);
               call(var1, "register", var8, "tpod-core", var9);
               var17 = true;
            }
         }
      }

      if (var17) {
         later(() -> safe(() -> call(stat("org.bukkit.Bukkit", "getServer"), "syncCommands")));
      }
   }

   static void incoming(Object var0) {
      VoteDiagnostics653.received(var0);
      safe(() -> {
         if (enabled() && migrationReady) {
            Object var1 = call(var0, "getVote");
            String var2 = normal(call(var1, "getServiceName").toString());
            String var3 = call(var1, "getUsername").toString().trim();
            if (SERVICES.contains(var2) && var3.matches("[A-Za-z0-9_]{1,16}")) {
               String var4 = String.valueOf(call(var1, "getTimeStamp"));
               long var5 = parseTime(var4);
               String var7 = var2 + ":" + var3.toLowerCase(Locale.ROOT) + ":" + var5;
               later(() -> safe(() -> accept(var3, var2, var7, var5)));
            }
         }
      });
   }

   static long parseTime(String var0) {
      long var1 = System.currentTimeMillis();

      try {
         long var3 = Long.parseLong(var0);
         if (var3 < 100000000000L) {
            var3 *= 1000L;
         }

         return var3 > 0L && var3 <= var1 + 300000L ? var3 : var1;
      } catch (Exception var6) {
         try {
            return Math.min(var1, Instant.parse(var0).toEpochMilli());
         } catch (Exception var5) {
            return var1;
         }
      }
   }

   static void accept(String var0, String var1, String var2, long var3) throws Exception {
      UUID var5 = store.find(var0);
      Object var6 = stat("org.bukkit.Bukkit", "getPlayerExact", var0);
      if (var6 != null) {
         var5 = id(var6);
         store.account(var5, call(var6, "getName").toString());
      }

      if (var5 == null) {
         try {
            Object var7 = stat("org.bukkit.Bukkit", "getOfflinePlayerIfCached", var0);
            if (var7 != null && Boolean.TRUE.equals(call(var7, "hasPlayedBefore"))) {
               var5 = id(var7);
               store.account(var5, var0);
            }
         } catch (NoSuchMethodException var8) {
         }
      }

      if (var5 == null) {
         store.queue(var0, var1, var2, var3);
         VoteDiagnostics653.queued(var0, var1);
      } else {
         int var10000 = VoteReceipt601.receive(store, var5, var0, var1, var2, var3, normalMaximum(), bonus(), cap(), cooldown(var1.equals(service(0)) ? 0 : 1));
         VoteDiagnostics653.outcome(var10000, var0, var1);
         int var9 = var10000;
         if (var9 >= 0 && var6 != null) {
            VoteMenus552.refresh(var6);
            receipt(var6, var9);
         }
      }
   }

   static void joined(Object var0) throws Exception {
      if (migrationReady) {
         String var1 = call(var0, "getName").toString();
         store.account(id(var0), var1);

         for (Object[] var3 : store.queued(var1)) {
            accept(var1, (String)var3[1], (String)var3[0], (Long)var3[2]);
            store.dequeue((String)var3[0]);
         }
      }
   }

   static void migrate() throws Exception {
      Path var0 = ((File)call(owner, "getDataFolder")).toPath();
      Path var1 = var0.resolveSibling("VotingPlugin");
      Path var2 = var1.resolve("Users.db");
      if (!store.meta("votingplugin-import") && Files.exists(var2)) {
         Path var3 = var0.resolve("vote-migration-backup");
         Files.createDirectories(var3);

         for (String var5 : List.of("Users.db", "Users.db-wal", "Users.db-shm", "ServerData.yml", "VoteSites.yml", "Shop.yml")) {
            Path var6 = var1.resolve(var5);
            if (Files.exists(var6) && !Files.exists(var3.resolve(var5))) {
               Files.copy(var6, var3.resolve(var5));
            }
         }

         HashMap var11 = new HashMap();
         Object var12 = stat("org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", var3.resolve("VoteSites.yml").toFile());
         Object var13 = call(var12, "getConfigurationSection", "VoteSites");
         if (var13 != null) {
            for (Object var8 : (Set)call(var13, "getKeys", false)) {
               Object var9 = call(var12, "getString", "VoteSites." + var8 + ".ServiceSite", "");
               var11.put(var8.toString(), normal(var9.toString()));
            }
         }

         Object var14 = stat("org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", var3.resolve("ServerData.yml").toFile());
         long var15 = ((Number)call(var14, "get", "LastUpdated", System.currentTimeMillis())).longValue();
         int var10 = store.importUsers(var3.resolve("Users.db"), Instant.ofEpochMilli(var15).atZone(ZONE).toLocalDate(), var11);
         ((Logger)call(owner, "getLogger")).info("Vote-System: " + var10 + " Spieler aus VotingPlugin übernommen. Sicherung: vote-migration-backup");
         migrationReady = true;
      } else {
         migrationReady = true;
      }
   }

   static void clearOldExpansion() {
      safe(() -> {
         Object var0 = call(stat("me.clip.placeholderapi.PlaceholderAPIPlugin", "getInstance"), "getLocalExpansionManager");
         Object var1 = call(var0, "getExpansion", "VotingPlugin");
         if (var1 != null && var1.getClass().getName().startsWith("com.bencodez.votingplugin")) {
            call(var0, "unregister", var1);
         }
      });
   }

   static void compatibility() throws Exception {
      if (store != null) {
         Object var0 = call(stat("me.clip.placeholderapi.PlaceholderAPIPlugin", "getInstance"), "getLocalExpansionManager");
         Object var1 = call(var0, "getExpansion", "VotingPlugin");
         if (var1 == null || !var1.getClass().getName().equals("de.maxzwo.tpodcore.VoteExpansion552")) {
            if (var1 != null) {
               call(var0, "unregister", var1);
            }

            Object var2 = cls("de.maxzwo.tpodcore.VoteExpansion552").getConstructor().newInstance();
            call(var2, "register");
         }
      }
   }

   static boolean route(Object var0, String var1, String[] var2) throws Exception {
      if (!enabled()) {
         return false;
      }

      String var3 = var1.substring(var1.lastIndexOf(58) + 1).toLowerCase(Locale.ROOT);
      if (!var3.equals("voteshop") && !var3.equals("vshop")) {
         if (Set.of("votegui", "vgui", "voteurl", "vurl").contains(var3) && var2.length == 0) {
            if (ready(var0)) {
               VoteMenus552.main(var0);
            }

            return true;
         } else {
            if (!var3.equals("vote")) {
               return false;
            }

            String var4 = var2.length == 0 ? "" : var2[0].toLowerCase(Locale.ROOT);
            if (!Set.of("", "gui", "shop", "stats", "statistics", "calendar", "fortschritt", "url", "links").contains(var4)) {
               return false;
            }

            if (!ready(var0)) {
               return true;
            }

            switch (var4) {
               case "shop":
                  VoteMenus552.overview(var0);
                  break;
               case "stats":
               case "statistics":
                  VoteMenus552.statistics(var0);
                  break;
               case "links":
                  links(var0);
                  break;
               case "calendar":
               case "fortschritt":
                  VoteMenus552.calendar(var0, YearMonth.now(ZoneId.of("Europe/Berlin")));
                  break;
               default:
                  VoteMenus552.main(var0);
            }

            return true;
         }
      } else {
         if (var2.length > 0) {
            return false;
         }

         if (ready(var0)) {
            VoteMenus552.overview(var0);
         }

         return true;
      }
   }

   static boolean isAdmin(Object var0) throws Exception {
      return !cls("org.bukkit.entity.Player").isInstance(var0)
         ? Boolean.TRUE.equals(call(var0, "isOp"))
         : ((Number)core("PlayerSystems479", "rank", var0)).intValue() >= 13;
   }

   static String displayName(Object var0) throws Exception {
      return core("RankColor446", "color", core("PlayerSystems479", "group", var0)).toString() + call(var0, "getName");
   }

   static String adminKind(String var0) {
      return switch (var0.toLowerCase(Locale.ROOT)) {
         case "coins", "votecoins", "votecoin" -> "votecoins";
         case "gold", "goldcoins", "goldenevotecoins", "goldenvotecoins" -> "goldenevotecoins";
         default -> var0.toLowerCase(Locale.ROOT);
      };
   }

   static String currency(String var0, int var1) {
      return var0.equals("goldenevotecoins")
         ? "&6" + var1 + (var1 == 1 ? " goldener Votecoin" : " goldene Votecoins")
         : (var0.equals("votecoins") ? "&b" + var1 + (var1 == 1 ? " Votecoin" : " Votecoins") : "&e" + var1 + (var1 == 1 ? " Vote" : " Votes"));
   }

   static void admin(Object var0, String[] var1) throws Exception {
      if (!isAdmin(var0)) {
         msg(var0, "&cDieser Befehl existiert nicht!\n&8• &7Alle für dich ausführbaren Befehle: &e/befehle");
      } else {
         String[] var2 = var1;
         if (var2.length > 0 && Set.of("give", "take", "set", "reset").contains(var2[0].toLowerCase(Locale.ROOT))) {
            String[] var3 = new String[var2.length + 1];
            var3[0] = "votecoins";
            System.arraycopy(var2, 0, var3, 1, var2.length);
            var2 = var3;
         }

         if (var2.length == 1 && var2[0].equalsIgnoreCase("reload")) {
            load();
            msg(var0, "&8► &aDie Vote-Einstellungen wurden neu geladen.");
         } else if (var2.length < 3) {
            msg(
               var0,
               "&e/adminvote votecoins|goldenevotecoins|votes <give|take|set|reset> <Spieler> [Anzahl]\n&e/adminvote streak <reset|revive> <Spieler> [JJJJ-MM-TT]\n&e/adminvote reload"
            );
         } else {
            String var18 = adminKind(var2[0]);
            String var4 = var2[1].toLowerCase(Locale.ROOT);
            Object var5 = core("Moderation511", "known", var0, var2[2]);
            if (var5 != null) {
               UUID var6 = id(var5);
               String var7 = call(var5, "getName").toString();
               store.account(var6, var7);

               try {
                  if (var18.equals("streak")) {
                     if (var4.equals("reset")) {
                        store.resetStreak(var6, LocalDate.now(ZONE));
                     } else {
                        if (!Set.of("revive", "wiederbeleben").contains(var4)) {
                           throw new IllegalArgumentException("Benutze reset oder revive [JJJJ-MM-TT].");
                        }

                        store.revive(var6, var2.length >= 4 ? LocalDate.parse(var2[3]) : LocalDate.now(ZONE).minusDays(1L));
                     }

                     msg(
                        var0,
                        "\n&8► &7Der Vote-Fortschritt von "
                           + displayName(var5)
                           + " &7wurde aktualisiert.\n  &8• &7Aktuell: &e"
                           + store.streak(var6, LocalDate.now(ZONE), false)
                           + " Vote-Tage\n"
                     );
                     Object var19 = stat("org.bukkit.Bukkit", "getPlayer", var6);
                     if (var19 != null) {
                        VoteMenus552.refresh(var19);
                     }
                  } else {
                     int var8 = var4.equals("reset") ? 0 : (var2.length >= 4 ? Integer.parseInt(var2[3]) : -1);
                     if (var8 >= 0 && Set.of("give", "take", "set", "reset").contains(var4)) {
                        boolean var9 = Set.of("set", "reset").contains(var4);
                        int var10 = var4.equals("take") ? -var8 : var8;
                        int var11;
                        if (var18.equals("votecoins")) {
                           var11 = store.changePoints(var6, var10, var9, normalMaximum());
                        } else if (var18.equals("goldenevotecoins")) {
                           var11 = store.changeGold(var6, var10, cap(), var9);
                        } else {
                           if (!var18.equals("votes")) {
                              throw new IllegalArgumentException("Benutze votecoins, goldenevotecoins, votes oder streak.");
                           }

                           store.editVotes(var6, var10, var9);
                           var11 = store.total(var6, "all");
                        }
                        String var12 = switch (var4) {
                           case "give" -> "&7Du hast " + displayName(var5) + " " + currency(var18, var8) + " &7gegeben.";
                           case "take" -> "&7Du hast " + displayName(var5) + " " + currency(var18, var8) + " &7abgezogen.";
                           default -> "&7Du hast den Kontostand von " + displayName(var5) + " &7auf " + currency(var18, var11) + " &7gesetzt.";
                        };
                        msg(var0, "\n&8► " + var12 + "\n  &8• &7Neuer Stand: " + currency(var18, var11) + "\n");
                        Object var20 = stat("org.bukkit.Bukkit", "getPlayer", var6);
                        if (var20 != null) {
                           VoteMenus552.refresh(var20);
                           if (var20 != var0) {
                              String var21 = switch (var4) {
                                 case "give" -> "&7Du hast " + currency(var18, var8) + " &7erhalten.";
                                 case "take" -> "&7Dir wurden " + currency(var18, var8) + " &7abgezogen.";
                                 default -> "&7Dein Kontostand wurde auf " + currency(var18, var11) + " &7gesetzt.";
                              };
                              msg(var20, "\n&8► " + var21 + "\n  &8• &7Neuer Stand: " + currency(var18, var11) + "\n");
                           }
                        }
                     } else {
                        throw new IllegalArgumentException("Bitte gib eine gültige Aktion und Anzahl an.");
                     }
                  }
               } catch (Exception var17) {
                  msg(var0, "&c" + (var17.getMessage() == null ? "Ungültige Eingabe." : var17.getMessage()));
               }
            }
         }
      }
   }

   static List<String> completeRaw(Object var0, String var1, String[] var2) throws Exception {
      if (var1.equals("adminvote") && isAdmin(var0)) {
         ArrayList var3 = new ArrayList();
         if (var2.length == 1) {
            var3.addAll(List.of("votecoins", "goldenevotecoins", "votes", "streak", "reload"));
         } else if (var2.length == 2) {
            var3.addAll(var2[0].equalsIgnoreCase("streak") ? List.of("reset", "revive") : List.of("give", "take", "set", "reset"));
         } else if (var2.length == 3) {
            for (Object var5 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
               var3.add(call(var5, "getName").toString());
            }
         } else if (var2.length == 4) {
            var3.add(var2[0].equalsIgnoreCase("streak") ? LocalDate.now(ZONE).minusDays(1L).toString() : "1");
         }

         String var6 = var2.length == 0 ? "" : var2[var2.length - 1].toLowerCase(Locale.ROOT);
         return var3.stream().filter(var1x -> var1x.toLowerCase(Locale.ROOT).startsWith(var6)).sorted(String.CASE_INSENSITIVE_ORDER).toList();
      } else {
         return List.of();
      }
   }

   static List<String> complete(Object var0, String var1, String[] var2) {
      try {
         return completeRaw(var0, var1, var2);
      } catch (Exception var4) {
         log(var4);
         return List.of();
      }
   }

   static void command(Object var0, String var1, BiConsumer<Object, String[]> var2) throws Exception {
      Object var3 = call(var0, "getCommand", var1);
      if (var3 != null) {
         call(var3, "setExecutor", proxy("org.bukkit.command.CommandExecutor", (var1x, var2x, var3x) -> {
            if (var2x.getName().equals("onCommand")) {
               var2.accept(var3x[0], (String[])var3x[3]);
               return true;
            } else {
               return null;
            }
         }));
         call(
            var3,
            "setTabCompleter",
            proxy(
               "org.bukkit.command.TabCompleter",
               (var1x, var2x, var3x) -> var2x.getName().equals("onTabComplete") ? complete(var3x[0], var1, (String[])var3x[3]) : null
            )
         );
      }
   }

   public static void install(Object var0) {
      if (!installed) {
         owner = var0;
         operational = true;

         try {
            start(var0);
         } catch (Exception var2) {
            log(var2);
            close();
         }
      }
   }

   static void start(Object var0) throws Exception {
      if (!installed) {
         owner = var0;
         load();
         store = new VoteStore552(((File)call(var0, "getDataFolder")).toPath().resolve("vote-core.db"));
         store.setup552();
         if (store.pending() > 0 || store.pendingCore() > 0) {
            ((Logger)call(owner, "getLogger"))
               .warning("Es gibt ungeklärte Vote-Shop-Käufe in vote-core.db. Diese werden zum Schutz vor doppelten Belohnungen nicht automatisch wiederholt.");
         }

         bind();
         migrate();
         safe(Vote552::compatibility);
         maintenanceTask = call(stat("org.bukkit.Bukkit", "getScheduler"), "runTaskTimer", owner, (Runnable)() -> safe(Vote552::bind), 1L, 100L);
         event("org.bukkit.event.server.PluginEnableEvent", var0x -> safe(() -> {
            if (Set.of("VotingPlugin", "VotifierPlus").contains(call(call(var0x, "getPlugin"), "getName"))) {
               bind();
            }
         }));
         event("org.bukkit.event.player.PlayerCommandPreprocessEvent", var0x -> safe(() -> {
            if (!Boolean.TRUE.equals(call(var0x, "isCancelled"))) {
               String[] var1 = call(var0x, "getMessage").toString().substring(1).trim().split("\\s+");
               if (var1.length != 0) {
                  Object var2x = call(var0x, "getPlayer");
                  String var3x = var1[0];
                  String var4 = var3x.substring(var3x.lastIndexOf(58) + 1);
                  if (var4.equalsIgnoreCase("adminvotesystem") || var4.equalsIgnoreCase("adminvote")) {
                     call(var0x, "setCancelled", true);
                     admin(var2x, Arrays.copyOfRange(var1, 1, var1.length));
                  } else if (route(var2x, var3x, Arrays.copyOfRange(var1, 1, var1.length))) {
                     call(var0x, "setCancelled", true);
                  }
               }
            }
         }));
         event("org.bukkit.event.player.PlayerJoinEvent", var0x -> safe(() -> joined(call(var0x, "getPlayer"))));

         for (Object var2 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            joined(var2);
         }

         event("org.bukkit.event.inventory.InventoryOpenEvent", var0x -> safe(() -> Confirm552.style(call(var0x, "getPlayer"), call(var0x, "getInventory"))));
         event("org.bukkit.event.inventory.InventoryClickEvent", var0x -> {
            VoteMenus552.clickEvent(var0x);
            safe(() -> Confirm552.guard(var0x));
         });
         event("org.bukkit.event.inventory.InventoryDragEvent", var0x -> {
            VoteMenus552.dragEvent(var0x);
            safe(() -> Confirm552.guard(var0x));
         });
         event("org.bukkit.event.inventory.InventoryCloseEvent", VoteMenus552::closeEvent);
         event("org.bukkit.event.player.PlayerQuitEvent", var0x -> safe(() -> {
            UUID var1 = id(call(var0x, "getPlayer"));
            sessions.remove(var1);
            busy.remove(var1);
         }));
         event(
            "org.bukkit.event.player.PlayerCommandSendEvent",
            var0x -> safe(
               () -> {
                  if (!isAdmin(call(var0x, "getPlayer"))) {
                     ((Collection)call(var0x, "getCommands"))
                        .removeIf(var0xxx -> var0xxx.toString().toLowerCase(Locale.ROOT).matches("(?:.*:)?admin(?:votesystem|vote)"));
                  }
               }
            )
         );

         for (String var6 : List.of("vote", "voteshop")) {
            command(var0, var6, (var1, var2x) -> safe(() -> {
               if (cls("org.bukkit.entity.Player").isInstance(var1)) {
                  if (!route(var1, var6, var2x)) {
                     msg(var1, "&cBenutze: &7/" + var6);
                  }
               } else {
                  msg(var1, "&cDieser Befehl kann nur im Spiel verwendet werden.");
               }
            }));
         }

         command(var0, "adminvote", (var0x, var1) -> safe(() -> admin(var0x, var1)));
         Object var5 = call(owner, "getConfig");

         for (String var3 : List.of("vote", "voteshop", "adminvote", "adminvotesystem")) {
            call(var5, "set", "rank-benefits.commands." + var3 + ".prepared-only", false);
            call(var5, "set", "rank-benefits.commands." + var3 + ".minimum-rank", var3.startsWith("adminvote") ? "admin" : "spieler");
         }

         call(owner, "saveConfig");
         menuTask = call(stat("org.bukkit.Bukkit", "getScheduler"), "runTaskTimer", owner, Vote552::tick, 20L, 20L);
         installed = true;
      }
   }

   public static void close() {
      operational = false;
      safe(() -> {
         Object var0 = call(stat("me.clip.placeholderapi.PlaceholderAPIPlugin", "getInstance"), "getLocalExpansionManager");
         Object var1x = call(var0, "getExpansion", "VotingPlugin");
         if (var1x != null && var1x.getClass().getName().equals("de.maxzwo.tpodcore.VoteExpansion552")) {
            call(var0, "unregister", var1x);
         }
      });
      if (maintenanceTask != null) {
         safe(() -> call(maintenanceTask, "cancel"));
      }

      maintenanceTask = null;
      if (menuTask != null) {
         safe(() -> call(menuTask, "cancel"));
      }

      menuTask = null;

      for (UUID var1 : new ArrayList<>(sessions.keySet())) {
         safe(() -> {
            Object var1x = stat("org.bukkit.Bukkit", "getPlayer", var1);
            if (var1x != null) {
               call(var1x, "closeInventory");
            }
         });
      }

      sessions.clear();
      busy.clear();
      if (store != null) {
         safe(() -> store.close());
      }

      store = null;
      bound = null;
      voting = null;
      migrationReady = false;
      installed = false;
   }

   interface RunnableEx {
      void run() throws Exception;
   }
}
