package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public final class Stream532 {
   public static final Set<UUID> active = ConcurrentHashMap.newKeySet();
   public static final String MARK = "%tpod_streamermode%";
   public static final String SHA = "f834c09d7866d83e6e6fde18651085a0b4253e3c";
   static final Map<UUID, String> tabNames = new HashMap<>();
   static Object api;
   static boolean registered;
   static boolean installed;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static String modifyRank(Object var0) {
      return PlayerSystems479.rank(var0) >= 11 ? "admin" : "denied";
   }

   public static boolean active(Object var0) {
      return var0 != null && active.contains(Staff523.id(var0));
   }

   public static boolean mode(Object var0) {
      return active(var0) || Staff523.active(var0);
   }

   public static String displayName(Object var0) throws Exception {
      return "&f" + (active(var0) ? "&o" : "") + PlayerSystems479.name(var0);
   }

   public static String badge(Object var0) {
      return Pvp543.streamBadge(var0);
   }

   public static String labelText(Object var0) throws Exception {
      return RankBadges490.badge(var0)
         + " &f"
         + PlayerSystems479.name(var0)
         + (Staff523.active(var0) ? "&r\n" + Staff524.label(var0) : (active(var0) ? "&r\n" + badge(var0) : ""));
   }

   public static String chatName(String var0, Object var1) {
      try {
         return active(var1) ? var0.replace("§f" + PlayerSystems479.name(var1), "§f§o" + PlayerSystems479.name(var1) + "§r") : var0;
      } catch (Exception var2) {
         return var0;
      }
   }

   public static void modeTitle(Object var0, String var1, boolean var2) throws Exception {
      String var3 = var1.equals("vanish") ? "&9Vanish" : (var1.equals("modify") ? "&aModify" : "&sStreamermode");
      c(var0, "sendTitle", Format532.legacy(var3), Format532.legacy("&8► " + (var2 ? "&a&oAktiviert" : "&c&oDeaktiviert")), 10, 45, 15);
   }

   public static void modifyTitle(Object var0, String var1) {
      try {
         modeTitle(var0, "modify", !var1.toLowerCase(Locale.ROOT).contains("deaktiviert"));
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   public static boolean blockVanish(Object var0) throws Exception {
      if (active(var0) && !Staff523.active(var0)) {
         Format532.msg(var0, "&cDu bist aktuell im &sStreamermode &cdu kannst den &9Vanish &cnicht aktivieren.");
         return true;
      } else {
         return false;
      }
   }

   public static boolean toggle(Object var0, String[] var1) {
      try {
         if (PlayerSystems479.rank(var0) < 4) {
            Format532.msg(var0, "&cDu benötigst mindestens den Rang &sStreamer&c.");
            return true;
         }

         if (var1.length != 0) {
            Format532.msg(var0, "&cVerwendung: /streamermode");
            return true;
         }

         boolean var2 = !active(var0);
         if (var2) {
            if (Staff523.active(var0)) {
               Staff523.toggle(var0, false, false);
               Staff523.notice(var0, true);
            }

            active.add(Staff523.id(var0));
         } else {
            active.remove(Staff523.id(var0));
         }

         RankBadges490.refresh();
         refresh();
         if (Staff528.useLabel(var0)) {
            Staff523.label(var0, Staff523.players());
         } else {
            Staff523.removeLabel(Staff523.id(var0));
         }

         modeTitle(var0, "stream", var2);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
         PlayerSystems479.msg(var0, "&cDer Streamermode konnte nicht umgeschaltet werden.");
      }

      return true;
   }

   public static String tabSuffix(Object var0) {
      try {
         Object var1 = Settings503.stat("org.bukkit.Bukkit", "getPlayer", c(var0, "getUniqueId"));
         return active(var1) ? " " + Format532.legacy(badge(var1)) + "§r" : "";
      } catch (Exception var2) {
         return "";
      }
   }

   public static void refresh() {
      try {
         for (Object var0 : Staff523.players()) {
            if (active(var0) && PlayerSystems479.rank(var0) < 4) {
               active.remove(Staff523.id(var0));
            }
         }

         Staff524.refresh();
         Object var11 = Staff524.api;
         if (var11 == null) {
            return;
         }

         if (api != var11) {
            api = var11;
            registered = false;
            tabNames.clear();
         }

         if (!registered) {
            c(c(api, "getPlaceholderManager"), "registerPlayerPlaceholder", "%tpod_streamermode%", 250, Stream532::tabSuffix);
            registered = true;
         }

         Object var12 = c(api, "getTabListFormatManager");
         HashSet var2 = new HashSet();

         for (Object var3 : Staff523.players()) {
            UUID var5 = Staff523.id(var3);
            var2.add(var5);
            Object var6 = c(api, "getPlayer", var5);
            if (var6 != null) {
               Object var7 = c(var12, "getCustomSuffix", var6);
               String var8 = var7 == null ? "" : var7.toString();
               if (!var8.contains("%tpod_streamermode%")) {
                  c(var12, "setSuffix", var6, var8 + "%tpod_streamermode%");
               }

               String var9 = Format532.legacy("&f" + PlayerSystems479.name(var3));
               if (active(var3) || tabNames.containsKey(var5)) {
                  if (!var9.equals(tabNames.get(var5))) {
                     c(var12, "setName", var6, var9);
                  }

                  if (active(var3)) {
                     tabNames.put(var5, var9);
                  } else {
                     tabNames.remove(var5);
                  }
               }
            }
         }

         tabNames.keySet().retainAll(var2);
      } catch (Exception var10) {
         PlayerSystems479.error(var10);
      }
   }

   public static boolean teamlist(Object var0, String[] var1) {
      try {
         if (PlayerSystems479.rank(var0) < 7) {
            Format532.msg(var0, "&cDazu hast du keine Berechtigung!");
            return true;
         }

         ArrayList var2 = new ArrayList();

         for (Object var3 : Staff523.players()) {
            if (PlayerSystems479.rank(var3) >= 7) {
               var2.add(var3);
            }
         }

         var2.sort(Comparator.comparingInt(PlayerSystems479::rank).reversed().thenComparing(var0x -> {
            try {
               return PlayerSystems479.name(var0x);
            } catch (Exception var1x) {
               return "";
            }
         }, String.CASE_INSENSITIVE_ORDER));
         StringBuilder var7 = new StringBuilder("\n&8---- &aVerfügbare Teammitglieder &7&l[&a" + var2.size() + "&7&l] &8----\n\n");

         for (Object var8 : var2) {
            var7.append("&8► ").append(RankBadges490.badge(var8)).append(' ').append(displayName(var8)).append("&r");
            if (Staff523.active(var8)) {
               var7.append(' ').append(Staff524.label(var8));
            }

            if (active(var8)) {
               var7.append(' ').append(badge(var8));
            }

            var7.append('\n');
         }

         var7.append("\n&8-----------------------------------\n\n");
         Format532.msg(var0, var7.toString());
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }

      return true;
   }

   static void command(Object var0, String var1, BiFunction<Object, String[], Boolean> var2, BiFunction<Object, String[], List<String>> var3) throws Exception {
      Systems517.command(var0, var1, var2);
      Object var4 = c(var0, "getCommand", var1);
      c(
         var4,
         "setTabCompleter",
         PlayerSystems479.proxy(
            "org.bukkit.command.TabCompleter",
            (var1x, var2x, var3x) -> var2x.getName().equals("onTabComplete")
               ? var3.apply(var3x[0], (String[])var3x[3])
               : PlayerSystems479.objectMethod(var1x, var2x, var3x)
         )
      );
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         Object var1 = c(var0, "getConfig");
         c(var1, "set", "rank-benefits.commands.modify.minimum-rank", "moderator+");
         c(var1, "set", "rank-benefits.commands.modify.prepared-only", false);
         c(var1, "set", "rank-benefits.commands.streamermodus", null);

         for (String var2 : List.of("teamlist", "streamermode", "werbung")) {
            c(var1, "set", "rank-benefits.commands." + var2 + ".minimum-rank", var2.equals("teamlist") ? "jrsupporter" : "streamer");
            c(var1, "set", "rank-benefits.commands." + var2 + ".prepared-only", false);
         }

         c(var0, "saveConfig");
         command(var0, "teamlist", Stream532::teamlist, (var0x, var1x) -> List.of());
         command(var0, "streamermode", Stream532::toggle, (var0x, var1x) -> List.of());
         command(var0, "werbung", Advert532::command, Advert532::tabs);
         PlayerSystems479.event("org.bukkit.event.player.PlayerCommandSendEvent", var0x -> {
            try {
               Object var1x = c(var0x, "getPlayer");
               int var2x = PlayerSystems479.rank(var1x);
               ((Collection)c(var0x, "getCommands")).removeIf(var1xx -> {
                  String var2xx = var1xx.toString();
                  if (var2xx.contains(":")) {
                     var2xx = var2xx.substring(var2xx.indexOf(58) + 1);
                  }

                  return var2x < 4 && Set.of("streamermode", "werbung").contains(var2xx) || var2x < 7 && var2xx.equals("teamlist");
               });
            } catch (Exception var3) {
               PlayerSystems479.error(var3);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> {
            try {
               Object var1x = c(var0x, "getPlayer");
               active.remove(Staff523.id(var1x));
               tabNames.remove(Staff523.id(var1x));
            } catch (Exception var2x) {
               PlayerSystems479.error(var2x);
            }
         });
         installed = true;
      }
   }
}
