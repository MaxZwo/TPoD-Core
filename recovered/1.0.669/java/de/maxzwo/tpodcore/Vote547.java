package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Vote547 {
   static Object owner;
   static Object config;
   static Object voting;
   static Object bound;
   static Object maintenanceTask;
   static VoteStore547 store;
   static boolean installed;
   static boolean operational;
   static final Set<String> SERVICES = Set.of("minecraft-server.eu", "minecraft-serverlist.net");
   static final Map<UUID, VoteMenus547.Session> sessions = new HashMap<>();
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

      for (Class var15 = var3; var15 != null; var15 = var15.getSuperclass()) {
         for (Method var8 : var15.getDeclaredMethods()) {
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
                  } catch (InvocationTargetException var14) {
                     if (var14.getCause() instanceof Exception var12) {
                        throw var12;
                     }

                     throw var14;
                  }
               }
            }
         }
      }

      throw new NoSuchMethodException(var3.getName() + "." + var1);
   }

   static Class<?> cls(String var0) throws Exception {
      return Class.forName(var0, true, owner == null ? Vote547.class.getClassLoader() : owner.getClass().getClassLoader());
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

   static void log(Exception var0) {
      try {
         ((Logger)call(owner, "getLogger")).log(Level.WARNING, "Vote-System: " + var0.getMessage(), var0);
      } catch (Exception var2) {
      }
   }

   static void msg(Object var0, String var1) throws Exception {
      call(var0, "sendMessage", component(var1));
   }

   static Object component(String var0) throws Exception {
      return core("Format532", "component", var0);
   }

   static void no(Object var0) throws Exception {
      call(var0, "playSound", call(var0, "getLocation"), "minecraft:entity.villager.no", 1.0F, 1.0F);
   }

   static void click(Object var0) throws Exception {
      call(var0, "playSound", call(var0, "getLocation"), "minecraft:ui.button.click", 0.5F, 1.1F);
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

   static void safe(Vote547.RunnableEx var0) {
      try {
         var0.run();
      } catch (Exception var2) {
         log(var2);
      }
   }

   static boolean ready(Object var0) throws Exception {
      if (voting != null && Boolean.TRUE.equals(call(voting, "isEnabled"))) {
         return true;
      }

      msg(var0, "&cDas Vote-System ist gerade nicht verfügbar.");
      no(var0);
      return false;
   }

   static Object user(Object var0) throws Exception {
      return call(voting, "getUser", id(var0));
   }

   static int points(Object var0) throws Exception {
      return ((Number)call(user(var0), "getPoints")).intValue();
   }

   static Object site(String var0) throws Exception {
      if (voting == null) {
         return null;
      }

      for (Object var2 : (Collection)call(voting, "getVoteSites")) {
         if (normal(call(var2, "getServiceSite").toString()).equals(normal(var0))) {
            return var2;
         }
      }

      return null;
   }

   static String normal(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "").trim();
   }

   static int normalMaximum() throws Exception {
      return ((Number)call(call(voting, "getConfigFile"), "getLimitVotePoints")).intValue();
   }

   static int perVote() {
      return 2;
   }

   static int rewardToday(Object var0) throws Exception {
      return store.voteDay(id(var0), LocalDate.now(ZoneId.of("Europe/Berlin")), false) % 7 == 0 ? 8 : 2;
   }

   static void normalReward(UUID var0, String var1, long var2) throws Exception {
      int var4 = store.claimNormal(var0, Instant.ofEpochMilli(var2).atZone(ZoneId.of("Europe/Berlin")).toLocalDate(), var1);
      if (var4 != 0) {
         Object var5 = call(voting, "getUser", var0);
         int var6 = ((Number)call(call(voting, "getConfigFile"), "getPointsOnVote")).intValue();
         int var7 = ((Number)call(var5, "getPoints")).intValue();
         int var8 = var4 - var6;
         int var9 = normalMaximum();
         if (var9 > 0) {
            var8 = Math.min(var8, Math.max(0, var9 - var7));
         }

         if (var8 > 0) {
            call(var5, "addPoints", var8);
         } else if (var8 < 0) {
            call(var5, "removePoints", -var8);
         }
      }
   }

   static String siteName(int var0) {
      return var0 == 0 ? "Minecraft-Server.eu" : "Minecraft-Serverlist.net";
   }

   static String service(int var0) {
      return var0 == 0 ? "minecraft-server.eu" : "minecraft-serverlist.net";
   }

   static String url(int var0) throws Exception {
      Object var1 = site(service(var0));
      return var1 == null
         ? (var0 == 0 ? "https://minecraft-server.eu/vote/index/20CE5" : "https://www.minecraft-serverlist.net/vote/51950")
         : call(var1, "getVoteURL").toString();
   }

   static Set<String> votes(Object var0, LocalDate var1) throws Exception {
      Set var2 = store.sites(id(var0), var1);
      Object var3 = user(var0);

      for (String var5 : SERVICES) {
         Object var6 = site(var5);
         if (var6 != null) {
            long var7 = ((Number)call(var3, "getTime", var6)).longValue();
            if (var7 > 0L && Instant.ofEpochMilli(var7).atZone(ZoneId.of("Europe/Berlin")).toLocalDate().equals(var1)) {
               var2.add(var5);
            }
         }
      }

      return var2;
   }

   static void link(Object var0, int var1) throws Exception {
      click(var0);
      call(var0, "closeInventory");
      msg(var0, "\n&8► &b" + siteName(var1));
      Object var2 = component(" &8[&b&lVOTELINK ÖFFNEN&8]");
      var2 = call(var2, "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "openUrl", url(var1)));
      var2 = call(var2, "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", component("&bKlicke, um die Vote-Seite zu öffnen.")));
      call(var0, "sendMessage", var2);
      msg(var0, "");
   }

   static void load() throws Exception {
      Path var0 = ((File)call(owner, "getDataFolder")).toPath().resolve("vote-system.yml");
      if (!Files.exists(var0)) {
         Files.createDirectories(var0.getParent());

         try (InputStream var1 = Vote547.class.getResourceAsStream("/vote547-defaults.yml")) {
            if (var1 == null) {
               throw new IOException("Vote-Standardkonfiguration fehlt");
            }

            Files.copy(var1, var0);
         }
      }

      config = stat("org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", var0.toFile());
   }

   static void applySites() throws Exception {
      if (voting != null && enabled()) {
         for (Object var1 : (Collection)call(voting, "getVoteSites")) {
            if (!SERVICES.contains(normal(call(var1, "getServiceSite").toString()))) {
               call(var1, "setEnabled", false);
               call(var1, "setHidden", true);
            }
         }
      }
   }

   static void beforeVote(Object var0) {
      safe(() -> {
         if (enabled()) {
            if (!SERVICES.contains(normal(call(var0, "getServiceSite").toString()))) {
               call(var0, "setCancelled", true);
            }
         }
      });
   }

   static void afterVote(Object var0) {
      safe(() -> {
         if (enabled() && !Boolean.TRUE.equals(call(var0, "isCancelled")) && Boolean.TRUE.equals(call(var0, "isRealVote"))) {
            Object var1 = call(var0, "getService");
            if (var1 == null) {
               Object var2 = call(var0, "getVoteSite");
               if (var2 == null) {
                  return;
               }

               var1 = call(var2, "getServiceSite");
            }

            String var8 = normal(var1.toString());
            if (SERVICES.contains(var8)) {
               UUID var3 = (UUID)call(var0, "getUuid");
               if (var3 != null) {
                  long var4 = ((Number)call(var0, "getVoteTime")).longValue();
                  Object var6 = call(var0, "getVoteUUID");
                  String var7 = var6 == null ? var3 + ":" + var8 + ":" + var4 : var3 + ":" + var8 + ":" + var6;
                  later(() -> safe(() -> {
                     normalReward(var3, var7, var4);
                     int var5 = store.record(var3, var8, var7, var4, bonus(), cap(), SERVICES);
                     if (var5 > 0) {
                        Object var6x = stat("org.bukkit.Bukkit", "getPlayer", var3);
                        if (var6x != null) {
                           msg(var6x, "&8► &aDu hast auf beiden Seiten gevotet und &6" + var5 + " goldene Votecoins &aerhalten!");
                        }
                     }
                  }));
               }
            }
         }
      });
   }

   static void bind() throws Exception {
      if (operational) {
         Object var0 = call(stat("org.bukkit.Bukkit", "getPluginManager"), "getPlugin", "VotingPlugin");
         if (var0 != null && Boolean.TRUE.equals(call(var0, "isEnabled"))) {
            voting = var0;
            applySites();
            if (bound != var0) {
               ClassLoader var1 = var0.getClass().getClassLoader();
               event(Class.forName("com.bencodez.votingplugin.events.PlayerVoteEvent", true, var1), "HIGHEST", Vote547::beforeVote);
               event(Class.forName("com.bencodez.votingplugin.events.PlayerPostVoteEvent", true, var1), "MONITOR", Vote547::afterVote);
               bound = var0;
            }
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
               VoteMenus547.main(var0);
            }

            return true;
         } else {
            if (!var3.equals("vote")) {
               return false;
            }

            String var4 = var2.length == 0 ? "" : var2[0].toLowerCase(Locale.ROOT);
            if (!Set.of("", "gui", "shop", "stats", "statistics", "calendar", "fortschritt", "url").contains(var4)) {
               return false;
            }

            if (!ready(var0)) {
               return true;
            }

            switch (var4) {
               case "shop":
                  VoteMenus547.overview(var0);
                  break;
               case "stats":
               case "statistics":
                  VoteMenus547.statistics(var0);
                  break;
               case "calendar":
               case "fortschritt":
                  VoteMenus547.calendar(var0, YearMonth.now(ZoneId.of("Europe/Berlin")));
                  break;
               default:
                  VoteMenus547.main(var0);
            }

            return true;
         }
      } else {
         if (var2.length > 0) {
            return false;
         }

         if (ready(var0)) {
            VoteMenus547.overview(var0);
         }

         return true;
      }
   }

   static boolean isAdmin(Object var0) throws Exception {
      return !cls("org.bukkit.entity.Player").isInstance(var0)
         ? Boolean.TRUE.equals(call(var0, "isOp"))
         : ((Number)core("PlayerSystems479", "rank", var0)).intValue() >= 13;
   }

   static void admin(Object var0, String[] var1) throws Exception {
      if (!isAdmin(var0)) {
         msg(var0, "&cDieser Befehl existiert nicht!\n&8• &7Alle für dich ausführbaren Befehle: &e/befehle");
      } else if (var1.length == 1 && var1[0].equalsIgnoreCase("reload")) {
         load();
         applySites();
         msg(var0, "&8► &aDie Vote-Einstellungen wurden neu geladen.");
      } else if (var1.length == 4 && var1[0].equalsIgnoreCase("gold") && Set.of("give", "take", "set").contains(var1[1].toLowerCase(Locale.ROOT))) {
         Object var2 = core("Moderation511", "known", var0, var1[2]);
         if (var2 != null) {
            try {
               int var3 = Integer.parseInt(var1[3]);
               if (var3 < 0) {
                  throw new NumberFormatException();
               }

               int var4 = store.changeGold(id(var2), var1[1].equalsIgnoreCase("take") ? -var3 : var3, cap(), var1[1].equalsIgnoreCase("set"));
               msg(var0, "&8► &aGoldene Votecoins von &f" + call(var2, "getName") + "&a: &6" + var4);
            } catch (NumberFormatException var5) {
               msg(var0, "&cBitte gib eine gültige Anzahl an.");
            }
         }
      } else {
         msg(var0, "&e/adminvotesystem reload\n&e/adminvotesystem gold <give|take|set> <Spieler> <Anzahl>");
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
            proxy("org.bukkit.command.TabCompleter", (var0x, var1x, var2x) -> var1x.getName().equals("onTabComplete") ? List.of() : null)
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
         store = new VoteStore547(((File)call(var0, "getDataFolder")).toPath().resolve("vote-core.db"));
         if (store.pending() > 0) {
            ((Logger)call(owner, "getLogger"))
               .warning(
                  "Es gibt ungeklärte goldene Vote-Shop-Käufe in vote-core.db. Diese werden zum Schutz vor doppelten Belohnungen nicht automatisch wiederholt."
               );
         }

         bind();
         maintenanceTask = call(stat("org.bukkit.Bukkit", "getScheduler"), "runTaskTimer", owner, (Runnable)() -> safe(Vote547::bind), 100L, 100L);
         event("org.bukkit.event.server.PluginEnableEvent", var0x -> safe(() -> {
            if (call(call(var0x, "getPlugin"), "getName").equals("VotingPlugin")) {
               bind();
            }
         }));
         event("org.bukkit.event.player.PlayerCommandPreprocessEvent", var0x -> safe(() -> {
            if (!Boolean.TRUE.equals(call(var0x, "isCancelled"))) {
               String[] var1 = call(var0x, "getMessage").toString().substring(1).trim().split("\\s+");
               if (var1.length != 0) {
                  Object var2x = call(var0x, "getPlayer");
                  String var3x = var1[0];
                  String var4x = var3x.substring(var3x.lastIndexOf(58) + 1);
                  if (var4x.equalsIgnoreCase("adminvotesystem")) {
                     call(var0x, "setCancelled", true);
                     admin(var2x, Arrays.copyOfRange(var1, 1, var1.length));
                  } else if (route(var2x, var3x, Arrays.copyOfRange(var1, 1, var1.length))) {
                     call(var0x, "setCancelled", true);
                  }
               }
            }
         }));
         event("org.bukkit.event.inventory.InventoryClickEvent", VoteMenus547::clickEvent);
         event("org.bukkit.event.inventory.InventoryDragEvent", VoteMenus547::dragEvent);
         event("org.bukkit.event.inventory.InventoryCloseEvent", VoteMenus547::closeEvent);
         event("org.bukkit.event.player.PlayerQuitEvent", var0x -> safe(() -> {
            UUID var1 = id(call(var0x, "getPlayer"));
            sessions.remove(var1);
            busy.remove(var1);
         }));
         event("org.bukkit.event.player.PlayerCommandSendEvent", var0x -> safe(() -> {
            if (!isAdmin(call(var0x, "getPlayer"))) {
               ((Collection)call(var0x, "getCommands")).removeIf(var0xxx -> var0xxx.toString().toLowerCase(Locale.ROOT).endsWith("adminvotesystem"));
            }
         }));

         for (String var2 : List.of("vote", "voteshop")) {
            command(var0, var2, (var1, var2x) -> safe(() -> {
               if (cls("org.bukkit.entity.Player").isInstance(var1)) {
                  if (!route(var1, var2, var2x)) {
                     msg(var1, "&cBenutze: &7/" + var2);
                  }
               } else {
                  msg(var1, "&cDieser Befehl kann nur im Spiel verwendet werden.");
               }
            }));
         }

         command(var0, "adminvotesystem", (var0x, var1) -> safe(() -> admin(var0x, var1)));
         Object var4 = call(owner, "getConfig");

         for (String var3 : List.of("vote", "voteshop", "adminvotesystem")) {
            call(var4, "set", "rank-benefits.commands." + var3 + ".prepared-only", false);
            call(var4, "set", "rank-benefits.commands." + var3 + ".minimum-rank", var3.equals("adminvotesystem") ? "admin" : "spieler");
         }

         call(owner, "saveConfig");
         installed = true;
      }
   }

   public static void close() {
      operational = false;
      if (maintenanceTask != null) {
         safe(() -> call(maintenanceTask, "cancel"));
      }

      maintenanceTask = null;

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
      installed = false;
   }

   interface RunnableEx {
      void run() throws Exception;
   }
}
