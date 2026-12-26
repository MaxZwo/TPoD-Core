package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;

public final class Feed505 {
   static long seconds(Object var0) {
      int var1 = PlayerSystems479.rank(var0);
      return Math.max(0, RankRules485.number("commands.feed.cooldowns." + PlayerSystems479.group(var0), var1 >= 12 ? 0 : 900));
   }

   public static long remaining(Object var0) {
      if (seconds(var0) == 0L) {
         return 0L;
      }

      try {
         return Math.max(0L, (Long.parseLong(Settings503.get(var0, "feed-until")) - System.currentTimeMillis() + 999L) / 1000L);
      } catch (NumberFormatException var1) {
         return 0L;
      }
   }

   public static String format(long var0) {
      long[] var2 = new long[]{var0 / 86400L, var0 % 86400L / 3600L, var0 % 3600L / 60L, var0 % 60L};
      String[] var3 = new String[]{"Tag", "Stunde", "Minute", "Sekunde"};
      String[] var4 = new String[]{"Tage", "Stunden", "Minuten", "Sekunden"};
      ArrayList var5 = new ArrayList();

      for (int var6 = 0; var6 < 4 && var5.size() < 2; var6++) {
         if (var2[var6] > 0L) {
            var5.add(var2[var6] + " " + (var2[var6] == 1L ? var3[var6] : var4[var6]));
         }
      }

      return var5.isEmpty() ? "0 Sekunden" : String.join(" & ", var5);
   }

   public static void feed(Object var0) throws Exception {
      if (PlayerSystems479.rank(var0) < 1) {
         PlayerSystems479.msg(var0, "&cDu benötigst &bHero&c, um diesen Befehl zu nutzen.");
      } else if (((Number)Settings503.call(var0, "getFoodLevel")).intValue() >= 20) {
         PlayerSystems479.msg(var0, ChatSmileysSystem170.replaceSmileys("&aDu hast keinen Hunger. :)"));
      } else {
         long var1 = remaining(var0);
         if (var1 > 0L) {
            PlayerSystems479.msg(var0, "&cDu kannst /feed erst in &e" + format(var1) + " &cwieder verwenden.");
         } else {
            long var3 = seconds(var0);
            Settings503.set(var0, "feed-until", var3 == 0L ? "0" : Long.toString(System.currentTimeMillis() + var3 * 1000L));
            Settings503.call(var0, "setFoodLevel", 20);
            Settings503.call(var0, "setSaturation", 20.0F);
            Settings503.call(var0, "setExhaustion", 0.0F);
            Settings503.call(var0, "playSound", Settings503.call(var0, "getLocation"), "minecraft:entity.player.burp", 1.0F, 1.0F);
            Settings503.call(var0, "sendTitle", "§e§oHunger aufgefüllt!", "", 5, 35, 10);
         }
      }
   }

   public static void decorate(Object var0, Object var1) {
      Cooldowns519.feed(var0, var1);
   }

   public static void install(Object var0) throws Exception {
      Object var1 = Settings503.call(var0, "getConfig");
      boolean var2 = false;

      for (String var3 : PlayerSystems479.RANKS) {
         String var5 = "rank-benefits.commands.feed.cooldowns." + var3;
         if (!Boolean.TRUE.equals(Settings503.call(var1, "isSet", var5))) {
            Settings503.call(var1, "set", var5, PlayerSystems479.RANKS.indexOf(var3) >= 12 ? 0 : 900);
            var2 = true;
         }
      }

      if (!Boolean.FALSE.equals(Settings503.call(var1, "get", "rank-benefits.commands.feed.prepared-only", true))) {
         Settings503.call(var1, "set", "rank-benefits.commands.feed.prepared-only", false);
         var2 = true;
      }

      if (var2) {
         Settings503.call(var0, "saveConfig");
      }

      Class.forName("org.bukkit.scheduler.BukkitScheduler")
         .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
         .invoke(Settings503.stat("org.bukkit.Bukkit", "getScheduler"), var0, Feed505::tick, 20L, 20L);
   }

   static void tick() {
      try {
         for (Object var0 : (Collection)Settings503.stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            String var2 = Settings503.get(var0, "feed-until");

            long var3;
            try {
               var3 = Long.parseLong(var2);
            } catch (NumberFormatException var5) {
               continue;
            }

            if (var3 > 0L && var3 <= System.currentTimeMillis()) {
               Settings503.set(var0, "feed-until", "0");
               if (seconds(var0) > 0L) {
                  PlayerSystems479.msg(var0, "&8► &6/feed &aist wieder einsatzbereit!");
                  Settings503.call(var0, "playSound", Settings503.call(var0, "getLocation"), "minecraft:block.beacon.activate", 1.0F, 1.0F);
               }
            }
         }
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }
   }
}
