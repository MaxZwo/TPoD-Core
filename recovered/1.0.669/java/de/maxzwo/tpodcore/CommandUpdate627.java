package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.logging.Level;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class CommandUpdate627 implements Listener {
   static JavaPlugin plugin;
   static CommandUpdate627 listener;
   static final Map<UUID, BukkitTask> pings = new HashMap<>();
   static final Set<UUID> loading = new HashSet<>();
   static final Set<String> REMOVED = Set.of(
      "rtpodrewind",
      "tpodrewind",
      "mixelrewind",
      "rtp",
      "sommer",
      "summer",
      "teamspeak",
      "teamspeack",
      "tprevoke",
      "tparevoke",
      "champgiveaway",
      "chamogiveaway",
      "championgiveaway"
   );
   static final Set<String> BOOK_HIDDEN = new HashSet<>(REMOVED);
   static final Map<String, String> SOCIAL = Map.of(
      "youtube",
      "https://www.youtube.com/@TPoD",
      "tiktok",
      "https://www.tiktok.com/@TPoD",
      "instagram",
      "https://www.instagram.com/TPoD/",
      "whatsapp",
      "https://whatsapp.com/channel/TPoD",
      "homepage",
      "https://www.TPoD.net",
      "website",
      "https://www.TPoD.net"
   );
   static final List<String> TOP = List.of("CB-Spielzeit", "Spielzeit", "Votes", "Wiederholende Quests");

   static String root(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT);
      int var2 = var1.indexOf(58);
      return var2 < 0 ? var1 : var1.substring(var2 + 1);
   }

   public static List<?> filterBook(List<?> var0) {
      return var0.stream().filter(var0x -> {
         try {
            return !BOOK_HIDDEN.contains(root(Settings503.call(var0x, "command").toString()));
         } catch (Exception var2) {
            throw new IllegalStateException(var2);
         }
      }).toList();
   }

   static boolean speedAllowed(Player var0) {
      return PlayerSystems479.rank(var0) >= 3;
   }

   static double speedMaximum(Player var0) {
      return PlayerSystems479.rank(var0) >= 7 ? 3.0 : 2.0;
   }

   static String stage(double var0) {
      return BigDecimal.valueOf(var0).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
   }

   static boolean speed(Player var0, String[] var1) {
      if (!speedAllowed(var0)) {
         var0.sendMessage(Pets608.text("&cDafür benötigst du mindestens den Rang &bPlatin&c."));
         Pets608.no(var0);
         return true;
      }

      if (var1.length == 0) {
         var0.sendMessage(Pets608.text("&8► &7Fluggeschwindigkeit: &bStufe " + stage(var0.getFlySpeed() * 10.0)));
         return true;
      }

      try {
         double var2 = Double.parseDouble(var1[0].replace(',', '.'));
         if (var1.length != 1 || !Double.isFinite(var2) || var2 < 0.1 || var2 > speedMaximum(var0)) {
            throw new IllegalArgumentException();
         }

         var0.setFlySpeed((float)(var2 / 10.0));
         var0.sendMessage(Pets608.text("&8► &7Fluggeschwindigkeit: &bStufe " + stage(var2)));
      } catch (IllegalArgumentException var4) {
         var0.sendMessage(Pets608.text("&cBitte wähle eine Fluggeschwindigkeit von &e0.1 &cbis &e" + stage(speedMaximum(var0)) + "&c."));
         Pets608.no(var0);
      }

      return true;
   }

   static String pingColor(int var0) {
      return var0 < 80 ? "&a" : (var0 < 150 ? "&e" : "&c");
   }

   static void ping(Player var0) {
      UUID var1 = var0.getUniqueId();
      if (pings.containsKey(var1)) {
         var0.sendMessage(Pets608.text("&cEs läuft im Moment bereits ein Pingcheck!"));
      } else {
         int[] var2 = new int[5];
         int[] var3 = new int[]{0};
         BukkitTask var4 = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!var0.isOnline()) {
               cancelPing(var1);
            } else {
               if (var3[0] < 5) {
                  int var4x = Math.max(0, var0.getPing());
                  var2[var3[0]++] = var4x;
                  SpecialRewards576.title(var0, "&fDein Ping", "&8► " + pingColor(var4x) + var4x + "ms &8(&b" + var3[0] + "/5&8)");
               } else {
                  int var5 = (int)Math.round(Arrays.stream(var2).average().orElse(0.0));
                  SpecialRewards576.title(var0, "&fDein Ping", "&8► " + pingColor(var5) + var5 + "ms &8(&bDurchschnitt&8)");
                  cancelPing(var1);
               }
            }
         }, 0L, 20L);
         pings.put(var1, var4);
      }
   }

   static void cancelPing(UUID var0) {
      BukkitTask var1 = pings.remove(var0);
      if (var1 != null) {
         var1.cancel();
      }
   }

   static Component chatPreview(Player var0, String var1) throws Exception {
      String var2 = Settings503.smileys(var0, var1);

      try {
         Method var3 = ChatColors249.class.getDeclaredMethod("translateAllAllowed", String.class, Object.class);
         var3.setAccessible(true);
         var2 = (String)var3.invoke(null, var2, var0);
      } catch (ReflectiveOperationException var6) {
         throw new IllegalStateException(var6);
      }

      String var8 = RankColor446.color(RankResolver314.resolve(var0)) + var0.getName();

      try {
         Method var4 = ChatPatch.class.getDeclaredMethod("rankColoredName", Object.class);
         var4.setAccessible(true);
         var8 = (String)var4.invoke(null, var0);
      } catch (ReflectiveOperationException var5) {
      }

      String var9 = RankBadges490.active(var0) ? RankBadges490.chatPrefix(var0, var8) : var8;
      return Pets608.text(var9).clickEvent(ClickEvent.suggestCommand("/msg " + var0.getName() + " ")).append(Pets608.text(" &8» &f" + var2));
   }

   static void preview(Player var0, String[] var1) throws Exception {
      if (var1.length == 0) {
         var0.sendMessage(Pets608.text("&cBenutze: &7/testmessage <Nachricht>"));
      } else {
         var0.sendMessage(Pets608.text("&7&oSo würde die Nachricht im Chat aussehen:"));
         var0.sendMessage(Pets608.text(" &8«────"));
         var0.sendMessage(chatPreview(var0, String.join(" ", var1)));
         var0.sendMessage(Pets608.text("&8────»"));
      }
   }

   static String kind(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT).replaceAll("[ _-]", "");

      return switch (var1) {
         case "cbspielzeit", "citybuild", "cb" -> "citybuild";
         case "spielzeit", "playtime", "global" -> "all";
         case "votes", "vote" -> "votes";
         case "wiederholendequests", "wiederholbarequests", "quests" -> "quests";
         default -> "";
      };
   }

   static String duration(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      long[] var4 = new long[]{31536000L, 2592000L, 86400L, 3600L, 60L, 1L};
      String[] var5 = new String[]{"Jahr", "Monat", "Tag", "Stunde", "Minute", "Sekunde"};
      String[] var6 = new String[]{"Jahre", "Monate", "Tage", "Stunden", "Minuten", "Sekunden"};
      ArrayList var7 = new ArrayList();

      for (int var8 = 0; var8 < var4.length; var8++) {
         long var9 = var2 / var4[var8];
         var2 %= var4[var8];
         if (var9 > 0L) {
            var7.add(var9 + " " + (var9 == 1L ? var5[var8] : var6[var8]));
            if (var7.size() == 2) {
               break;
            }
         }
      }

      return var7.isEmpty() ? "-/-" : String.join(" & ", var7);
   }

   static List<CommandUpdate627.Row> readTimes(String var0, Map<UUID, Long> var1) throws Exception {
      HashMap var2 = new HashMap();
      Path var3 = plugin.getDataFolder().toPath().resolve("profiles-playtime");
      if (Files.isDirectory(var3)) {
         try (Stream var4 = Files.list(var3)) {
            Iterator var5 = var4.filter(var0x -> var0x.getFileName().toString().endsWith(".properties")).toList().iterator();

            label81:
            while (true) {
               Path var6;
               UUID var7;
               while (true) {
                  if (!var5.hasNext()) {
                     break label81;
                  }

                  var6 = (Path)var5.next();

                  try {
                     var7 = UUID.fromString(var6.getFileName().toString().replace(".properties", ""));
                     break;
                  } catch (IllegalArgumentException var20) {
                  }
               }

               Properties var8 = new Properties();

               try (InputStream var9 = Files.newInputStream(var6)) {
                  var8.load(var9);
               }

               long var22 = 0L;
               long var11 = Long.parseLong(var8.getProperty("area.pvp", "0"));
               long var13 = Long.parseLong(var8.getProperty("area.event", "0"));

               for (String var16 : var8.stringPropertyNames()) {
                  if (var16.startsWith("area.") && !var16.equals("area.pvp") && !var16.equals("area.event")) {
                     var22 += Long.parseLong(var8.getProperty(var16, "0"));
                  }
               }

               long var23 = var0.equals("citybuild") ? var22 : var22 + var11 + var13;
               var2.put(var7, Math.max(0L, var23));
            }
         }
      }

      var2.putAll(var1);
      return var2.entrySet()
         .stream()
         .filter(var0x -> (Long)var0x.getValue() > 0L)
         .map(var0x -> new CommandUpdate627.Row((UUID)var0x.getKey(), "", (Long)var0x.getValue()))
         .sorted(Comparator.comparingLong(CommandUpdate627.Row::value).reversed().thenComparing(var0x -> var0x.id.toString()))
         .toList();
   }

   static List<CommandUpdate627.Row> readVotes() throws Exception {
      VoteStore552 var0 = Vote552.store;
      if (var0 == null) {
         return List.of();
      }

      ArrayList var1 = new ArrayList();
      synchronized (var0) {
         HashMap var3 = new HashMap();

         try (
            Statement var4 = var0.db.createStatement();
            ResultSet var5 = var4.executeQuery("SELECT player,name FROM accounts");
         ) {
            while (var5.next()) {
               var3.put(UUID.fromString(var5.getString(1)), var5.getString(2));
            }
         }

         for (Entry var15 : var3.entrySet()) {
            int var6 = var0.total((UUID)var15.getKey(), "all");
            if (var6 > 0) {
               var1.add(new CommandUpdate627.Row((UUID)var15.getKey(), (String)var15.getValue(), var6));
            }
         }
      }

      var1.sort(Comparator.comparingLong(CommandUpdate627.Row::value).reversed().thenComparing(var0x -> var0x.id.toString()));
      return var1;
   }

   static void showTop(Player var0, String var1, List<CommandUpdate627.Row> var2) {
      String var3 = var1.equals("citybuild") ? "&2" : (var1.equals("votes") ? "&b" : "&e");
      String var4 = var1.equals("citybuild")
         ? "CB-Spielzeit"
         : (var1.equals("votes") ? "Votes" : (var1.equals("quests") ? "Wiederholende Quests" : "Spielzeit"));
      var0.sendMessage(Pets608.text(""));
      var0.sendMessage(Pets608.text(" &8► " + var3 + var4 + " Bestenliste"));
      int var5 = 0;

      for (CommandUpdate627.Row var7 : var2) {
         if (!Leaderboard651.cachedTeam(var7.id)) {
            OfflinePlayer var8 = Bukkit.getOfflinePlayer(var7.id);
            String var9 = var7.name.isEmpty() ? var8.getName() : var7.name;
            if (var9 != null) {
               String var10 = "&9";

               try {
                  var10 = RankColor446.color(RankResolver314.resolve(var8));
               } catch (Exception var12) {
               }

               String var11 = var1.equals("votes") ? Shop536.number(var7.value) + " ⚑" : duration(var7.value);
               var0.sendMessage(Pets608.text("  &7" + ++var5 + ". " + var10 + var9 + " &8► " + var3 + "&o" + var11));
               if (var5 == 10) {
                  break;
               }
            }
         }
      }

      if (var5 == 0) {
         var0.sendMessage(Pets608.text(" &7Noch keine Einträge vorhanden."));
      }

      var0.sendMessage(Pets608.text(""));
   }

   static void top(Player var0, String[] var1) {
      String var2 = kind(String.join(" ", var1));
      if (var2.isEmpty()) {
         var0.sendMessage(Pets608.text("&8► &eBestenlisten"));

         for (String var9 : TOP) {
            var0.sendMessage(
               Pets608.text(" &8» &b" + var9)
                  .clickEvent(ClickEvent.suggestCommand("/top " + var9))
                  .hoverEvent(HoverEvent.showText(Pets608.text("&bKlicke, um den Befehl in deinen Chat einzufügen")))
            );
         }
      } else if (var2.equals("quests")) {
         showTop(var0, var2, List.of());
      } else if (loading.add(var0.getUniqueId())) {
         HashMap var3 = new HashMap();
         if (!var2.equals("votes")) {
            try {
               for (Player var5 : Bukkit.getOnlinePlayers()) {
                  Playtime472.Snapshot var6 = Playtime472.snapshot(var5);
                  var3.put(var5.getUniqueId(), var2.equals("citybuild") ? var6.areas.getOrDefault("citybuild", 0L) : var6.total);
               }
            } catch (Exception var7) {
               loading.remove(var0.getUniqueId());
               error(var0, var7);
               return;
            }
         }

         Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
               List var3x = Leaderboard651.filter(var2.equals("votes") ? readVotes() : readTimes(var2, var3), 100);
               Bukkit.getScheduler().runTask(plugin, () -> {
                  loading.remove(var0.getUniqueId());
                  if (var0.isOnline()) {
                     showTop(var0, var2, var3x);
                  }
               });
            } catch (Exception var4) {
               Bukkit.getScheduler().runTask(plugin, () -> {
                  loading.remove(var0.getUniqueId());
                  error(var0, var4);
               });
            }
         });
      }
   }

   static void link(Player var0, String var1, String var2) {
      var0.sendMessage(
         Pets608.text("&8► &7" + var1 + ": &b" + var2)
            .clickEvent(ClickEvent.openUrl(var2))
            .hoverEvent(HoverEvent.showText(Pets608.text("&bKlicke, um den Link zu öffnen.")))
      );
   }

   static boolean run(Player var0, String var1, String[] var2) throws Exception {
      if (REMOVED.contains(var1)) {
         unknown(var0);
         return true;
      }

      if (SOCIAL.containsKey(var1)) {
         link(
            var0,
            !var1.equals("homepage") && !var1.equals("website") ? Character.toUpperCase(var1.charAt(0)) + var1.substring(1) : "TPoD Website",
            plugin.getConfig().getString("navigation.social." + var1, SOCIAL.get(var1))
         );
         return true;
      }

      switch (var1) {
         case "speed":
            speed(var0, var2);
            break;
         case "ping":
            ping(var0);
            break;
         case "top":
         case "bestenliste":
            top(var0, var2);
            break;
         case "testmessage":
            preview(var0, var2);
            break;
         case "usershop":
            if (var2.length == 0) {
               link(var0, "Usershop Wiki", plugin.getConfig().getString("navigation.usershop-wiki", "https://www.TPoD.net/wiki/usershop"));
            } else {
               unknown(var0);
            }
            break;
         case "warp":
         case "warplist":
         case "warps":
         case "citybuild":
         case "cb":
            if (var2.length == 1 && var2[0].equalsIgnoreCase("spawn")) {
               NpcMenus658.open(var0, "spawn");
            } else {
               Navigation627.open(var0);
            }
            break;
         default:
            return false;
      }

      return true;
   }

   static void unknown(Player var0) {
      var0.sendMessage(Pets608.text("&cDieser Befehl existiert nicht. Nutze /befehle."));
   }

   static void error(Player var0, Exception var1) {
      plugin.getLogger().log(Level.WARNING, "Navigation/Spielerbefehl", var1);
      if (var0.isOnline()) {
         var0.sendMessage(Pets608.text("&cDiese Funktion konnte gerade nicht geladen werden."));
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void command(PlayerCommandPreprocessEvent var1) {
      String[] var2 = var1.getMessage().substring(1).split(" +");
      String var3 = root(var2[0]);

      try {
         if (REMOVED.contains(var3)
            || SOCIAL.containsKey(var3)
            || Set.of("speed", "ping", "top", "bestenliste", "testmessage", "usershop", "warp", "warplist", "warps", "citybuild", "cb").contains(var3)) {
            var1.setCancelled(true);
            run(var1.getPlayer(), var3, Arrays.copyOfRange(var2, 1, var2.length));
         } else if (Set.of("tpod", "tpodcore").contains(var3) && var2.length == 2 && var2[1].equalsIgnoreCase("reload") && Features607.admin(var1.getPlayer())) {
            Bukkit.getScheduler().runTask(plugin, () -> {
               Navigation627.load();

               try {
                  if (UserShop535.module != null) {
                     UserShop535.command(var1.getPlayer(), new String[]{"reload"});
                  }
               } catch (Exception var2x) {
                  error(var1.getPlayer(), var2x);
               }
            });
         }
      } catch (Exception var5) {
         var1.setCancelled(true);
         error(var1.getPlayer(), var5);
      }
   }

   @EventHandler
   public void commands(PlayerCommandSendEvent var1) {
      var1.getCommands().removeIf(var1x -> REMOVED.contains(root(var1x)) || root(var1x).equals("speed") && !speedAllowed(var1.getPlayer()));
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      cancelPing(var1.getPlayer().getUniqueId());
      loading.remove(var1.getPlayer().getUniqueId());
   }

   static void bind(final String var0, final List<String> var1) {
      PluginCommand var2 = plugin.getCommand(var0);
      if (var2 == null) {
         throw new IllegalStateException("Befehl fehlt:" + var0);
      }

      var2.setPermission(null);
      var2.setExecutor((var1x, var2x, var3, var4x) -> {
         if (var1x instanceof Player var5) {
            try {
               return run(var5, var0, var4x);
            } catch (Exception var7) {
               error(var5, var7);
            }
         }

         return true;
      });
      var2.setTabCompleter(
         (var1x, var2x, var3, var4x) -> {
            if (var1x instanceof Player var5) {
               if (var0.equals("top") && var4x.length <= 2) {
                  String var6 = String.join(" ", var4x).toLowerCase(Locale.ROOT);
                  return TOP.stream()
                     .filter(var1xx -> var1xx.toLowerCase(Locale.ROOT).startsWith(var6))
                     .map(var1xx -> var4x.length == 2 ? var1xx.substring(var1xx.indexOf(32) + 1) : var1xx)
                     .toList();
               } else {
                  return var0.equals("speed") && speedAllowed(var5) && var4x.length == 1
                     ? (speedMaximum(var5) == 3.0 ? List.of("0.1", "0.5", "1", "1.5", "2", "2.5", "3") : List.of("0.1", "0.5", "1", "1.5", "2"))
                        .stream()
                        .filter(var1xx -> var1xx.startsWith(var4x[0]))
                        .toList()
                     : List.of();
               }
            } else {
               return List.of();
            }
         }
      );
      var2.setAliases(var1);

      for (String var4 : new ArrayList<String>() {
         {
            this.add(var0);
            this.addAll(var1);
         }
      }) {
         Bukkit.getCommandMap().getKnownCommands().put(var4, var2);
         Bukkit.getCommandMap().getKnownCommands().put("tpod-core:" + var4, var2);
      }

      plugin.getConfig().set("rank-benefits.commands." + var0 + ".minimum-rank", var0.equals("speed") ? "platin" : "spieler");
      plugin.getConfig().set("rank-benefits.commands." + var0 + ".prepared-only", false);
   }

   static void install(JavaPlugin var0) {
      if (listener == null) {
         plugin = var0;
         VoteDiagnostics653.install(var0);
         ContentFix654.install(var0);
         CrateExit654.install(var0);
         NpcMannequins654.install(var0);
         Bedrock652.install(var0);
         FirstJoin652.install(var0);
         Leaderboard651.install();
         PvpRanks661.install(var0);
         listener = new CommandUpdate627();
         Bukkit.getPluginManager().registerEvents(listener, var0);

         for (Entry var2 : SOCIAL.entrySet()) {
            var0.getConfig().addDefault("navigation.social." + (String)var2.getKey(), var2.getValue());
         }

         var0.getConfig().addDefault("navigation.usershop-wiki", "https://www.TPoD.net/wiki/usershop");
         var0.getConfig().options().copyDefaults(true);

         for (String var6 : List.of(
            "speed", "ping", "top", "testmessage", "usershop", "youtube", "tiktok", "instagram", "whatsapp", "homepage", "website", "warp"
         )) {
            bind(var6, var6.equals("warp") ? List.of("warplist", "warps", "citybuild", "cb") : (var6.equals("top") ? List.of("bestenliste") : List.of()));
         }

         for (String var7 : BOOK_HIDDEN) {
            var0.getConfig().set("rank-benefits.commands." + var7 + ".prepared-only", true);
         }

         var0.saveConfig();

         try {
            Discord640.install(var0);
         } catch (Exception var3) {
            var0.getLogger().log(Level.SEVERE, "Discord-Kommandos konnten nicht eingerichtet werden", var3);
         }

         Homes637.install(var0);
         Shoulder637.install(var0);
         PackJoin632.install(var0);
         Navigation627.install(var0);
         SpawnUpdate627.install(var0);
         UiPolish628.install(var0);
         Bukkit.getScheduler().runTaskLater(var0, () -> {
            if (listener != null) {
               bind("usershop", List.of());
            }
         }, 40L);
      }
   }

   static void close() {
      PvpRanks661.close();
      NpcMannequins654.close();
      CrateExit654.close();
      ContentFix654.close();
      VoteDiagnostics653.close();
      FirstJoin652.close();
      Bedrock652.close();
      Discord640.close();
      Shoulder637.close();
      Homes637.close();

      for (UUID var1 : new HashSet<>(pings.keySet())) {
         cancelPing(var1);
      }

      loading.clear();
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      PackJoin632.close();
      UiPolish628.close();
      SpawnUpdate627.close();
      Navigation627.close();
   }

   static {
      BOOK_HIDDEN.addAll(Set.of("verzauberungsmenü", "verzauberermenü", "verzauberungsmenu", "warplist", "guide"));
   }

   record Row(UUID id, String name, long value) {
   }
}
