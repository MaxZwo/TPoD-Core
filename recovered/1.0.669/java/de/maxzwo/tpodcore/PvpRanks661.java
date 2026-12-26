package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class PvpRanks661 {
   static final Pattern TOKEN = Pattern.compile(
      "%ajlb_lb_(statistic_player_kills|statistic_deaths)_([1-9][0-9]*)_(alltime|monthly|weekly|daily)_(prefix|name|value|suffix)%", 2
   );
   static volatile Map<PvpRanks661.Key, List<PvpRanks661.Entry>> snapshot = Map.of();
   static final Set<PvpRanks661.Key> requested = ConcurrentHashMap.newKeySet();
   static JavaPlugin plugin;
   static BukkitTask timer;
   static boolean loading;
   static long epoch;
   static long lastWarning;

   static String render(String var0) {
      Matcher var1 = TOKEN.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         PvpRanks661.Key var3 = new PvpRanks661.Key(var1.group(1).toLowerCase(Locale.ROOT), var1.group(3).toLowerCase(Locale.ROOT));
         requested.add(var3);

         int var4;
         try {
            var4 = Integer.parseInt(var1.group(2));
         } catch (NumberFormatException var11) {
            var4 = Integer.MAX_VALUE;
         }

         List var5 = snapshot.getOrDefault(var3, List.of());
         PvpRanks661.Entry var6 = var4 <= var5.size() ? (PvpRanks661.Entry)var5.get(var4 - 1) : null;
         String var7 = var1.group(4).toLowerCase(Locale.ROOT);
         String var8 = "";
         if (var6 != null && !Leaderboard651.cachedTeam(var6.id())) {
            var8 = switch (var7) {
               case "prefix" -> var6.prefix();
               case "name" -> var6.name();
               case "value" -> var6.value();
               default -> var6.suffix();
            };
         } else if (var7.equals("name") || var7.equals("value")) {
            var8 = "—";
         }

         var1.appendReplacement(var2, Matcher.quoteReplacement(var8));
      }

      var1.appendTail(var2);
      return var2.toString();
   }

   static List<PvpRanks661.Entry> read(Object var0, Object var1, PvpRanks661.Key var2) throws Exception {
      int var3 = ((Number)Leaderboard651.call(var0, "getBoardSize", var2.board())).intValue();
      ArrayList var4 = new ArrayList();
      HashSet var5 = new HashSet();

      for (int var6 = 1; var6 <= var3 && var4.size() < 100; var6++) {
         if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException();
         }

         Object var7 = Leaderboard651.call(var0, "getStat", var6, var2.board(), var1);
         if (var7 == null || !Boolean.TRUE.equals(Leaderboard651.call(var7, "hasPlayer"))) {
            break;
         }

         UUID var8 = (UUID)Leaderboard651.call(var7, "getPlayerID");
         if (var8 != null && var5.add(var8) && !Leaderboard651.offlineTeam(var8)) {
            var4.add(
               new PvpRanks661.Entry(
                  var8,
                  String.valueOf(Leaderboard651.call(var7, "getPrefix")),
                  String.valueOf(Leaderboard651.call(var7, "getPlayerName")),
                  String.valueOf(Leaderboard651.call(var7, "getScoreFormatted")),
                  String.valueOf(Leaderboard651.call(var7, "getSuffix"))
               )
            );
         }
      }

      return List.copyOf(var4);
   }

   static void refresh() {
      if (!loading && plugin != null && !requested.isEmpty()) {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("ajLeaderboards");
         if (var0 != null && var0.isEnabled()) {
            loading = true;
            long var1 = epoch;
            Set var3 = Set.copyOf(requested);
            Bukkit.getScheduler()
               .runTaskAsynchronously(
                  plugin,
                  () -> {
                     HashMap var4 = new HashMap();

                     try {
                        Object var5 = Leaderboard651.call(var0, "getCache");
                        Class var6 = Class.forName("us.ajg0702.leaderboards.boards.TimedType", true, var0.getClass().getClassLoader());

                        for (PvpRanks661.Key var8 : var3) {
                           var4.put(var8, read(var5, Enum.valueOf(var6, var8.period().toUpperCase(Locale.ROOT)), var8));
                        }
                     } catch (Exception var12) {
                        if (System.currentTimeMillis() - lastWarning > 60000L) {
                           lastWarning = System.currentTimeMillis();
                           var0.getLogger()
                              .log(Level.WARNING, "TPoD: PvP-Bestenlisten konnten nicht gefiltert werden; ungeprüfte Plätze werden nicht angezeigt.", var12);
                        }
                     } finally {
                        if (plugin != null && plugin.isEnabled()) {
                           Bukkit.getScheduler().runTask(plugin, () -> {
                              if (var1 == epoch) {
                                 snapshot = Map.copyOf(var4);
                                 loading = false;
                              }
                           });
                        }
                     }
                  }
               );
         }
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      epoch++;
      timer = Bukkit.getScheduler().runTaskTimer(var0, PvpRanks661::refresh, 40L, 100L);
   }

   static void close() {
      epoch++;
      if (timer != null) {
         timer.cancel();
      }

      timer = null;
      snapshot = Map.of();
      requested.clear();
      loading = false;
      plugin = null;
   }

   record Entry(UUID id, String prefix, String name, String value, String suffix) {
   }

   record Key(String board, String period) {
   }
}
