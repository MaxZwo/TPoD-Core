package de.maxzwo.tpodcore;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;

public final class FriendPresentation483 {
   static final String BADGE = "§e♥§r ";
   static final String HEART = "§f\ue2f0§r ";
   static final String PLACEHOLDER = "%rel_tpod_friend%";
   private static Object owner;
   private static Object tabApi;
   private static boolean registered;
   private static Object timer;
   private static final Map<UUID, String> installed = new HashMap<>();

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   public static String badge(Object var0, Object var1) {
      try {
         UUID var2 = (UUID)call(var0, "getUniqueId");
         UUID var3 = (UUID)call(var1, "getUniqueId");
         return !var2.equals(var3) && Friends481.areFriends(var2, var3) ? (ResourcePack490.currentPack(var0) ? "§f\ue2f0§r " : "§e♥§r ") : "";
      } catch (Exception var4) {
         return "";
      }
   }

   public static void chat(Object var0, String var1, String var2) throws Exception {
      Object var3 = stat("net.kyori.adventure.text.event.ClickEvent", "suggestCommand", "/msg " + call(var0, "getName") + " ");

      for (Object var4 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
         if (!Ignore517.isIgnoring(var4, var0)) {
            Object var6 = RankCommands.component(" §8» §f" + Settings503.mention(var4, var0, var2.replace('&', '§')));
            String var7 = Settings503.rawBadge(var4, var0) + (RankBadges490.active(var4) ? RankBadges490.chatPrefix(var0, var1) : var1);
            Object var8 = RankCommands.component((RankBadges490.active(var4) ? RankBadges490.chatPrefix(var0, var1) : var1).replace('&', '§'));
            String var9 = Settings503.rawBadge(var4, var0);
            if (!var9.isEmpty()) {
               Object var10 = RankCommands.component(var9);
               if (ResourcePack490.currentPack(var4)) {
                  var10 = call(var10, "font", stat("net.kyori.adventure.key.Key", "key", "minecraft:default"));
               }

               var8 = call(var10, "append", var8);
            }

            var8 = call(var8, "clickEvent", var3);

            try {
               call(var4, "sendMessage", call(var8, "append", var6));
            } catch (Exception var12) {
               call(var4, "sendMessage", (var7 + " §8» §f" + var2).replace('&', '§'));
            }
         }
      }

      try {
         call(stat("org.bukkit.Bukkit", "getConsoleSender"), "sendMessage", (var1 + " §8» §f" + var2).replace('&', '§'));
      } catch (Exception var11) {
      }
   }

   public static void install(Object var0) {
      owner = var0;

      try {
         PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent", var0x -> {
            try {
               PlayerSystems479.later(FriendPresentation483::refresh);
            } catch (Exception var2x) {
               PlayerSystems479.error(var2x);
            }
         });
         PlayerSystems479.event("org.bukkit.event.server.PluginEnableEvent", var0x -> {
            try {
               if ("TAB".equalsIgnoreCase(String.valueOf(call(call(var0x, "getPlugin"), "getName")))) {
                  registered = false;
                  installed.clear();
                  PlayerSystems479.later(FriendPresentation483::refresh);
               }
            } catch (Exception var2x) {
               PlayerSystems479.error(var2x);
            }
         });
         Object var1 = stat("org.bukkit.Bukkit", "getScheduler");
         Class var2 = Class.forName("org.bukkit.scheduler.BukkitScheduler");
         timer = var2.getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
            .invoke(var1, var0, FriendPresentation483::refresh, 20L, 20L);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }

      refresh();
   }

   public static void refresh() {
      if (TabReady574.ready()) {
         try {
            Object var0 = call(stat("org.bukkit.Bukkit", "getPluginManager"), "getPlugin", "TAB");
            if (var0 == null || !Boolean.TRUE.equals(call(var0, "isEnabled"))) {
               return;
            }

            ClassLoader var1 = var0.getClass().getClassLoader();
            Object var2 = Class.forName("me.neznamy.tab.api.TabAPI", true, var1).getMethod("getInstance").invoke(null);
            if (var2 != tabApi) {
               tabApi = var2;
               registered = false;
               installed.clear();
            }

            if (!registered) {
               Object var3 = call(var2, "getPlaceholderManager");
               BiFunction var4 = (var0x, var1x) -> {
                  String var2x = Settings503.on(var0x, "friend-tab") ? badge(var0x, var1x) : "";
                  return var2x.isEmpty() ? "" : " " + var2x.strip() + "§r";
               };
               call(var3, "registerRelationalPlaceholder", "%rel_tpod_friend%", 500, var4);
               registered = true;
            }

            Object var16 = call(var2, "getTabListFormatManager");
            if (var16 == null) {
               return;
            }

            HashSet var17 = new HashSet();

            for (Object var5 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
               UUID var7 = (UUID)call(var5, "getUniqueId");
               var17.add(var7);
               Object var8 = call(var2, "getPlayer", var7);
               if (var8 != null) {
                  Object var9 = call(var16, "getCustomPrefix", var8);
                  if (var9 != null && var9.toString().contains("%rel_tpod_friend%")) {
                     call(var16, "setPrefix", var8, var9.toString().replace("%rel_tpod_friend%", ""));
                  }

                  Object var10 = call(var16, "getCustomSuffix", var8);
                  if (var10 == null || !var10.toString().contains("%rel_tpod_friend%")) {
                     Object var11 = var10 == null ? originalSuffix(var16, var8) : var10;
                     String var12 = var11 == null ? "" : var11.toString();
                     call(var16, "setSuffix", var8, "%rel_tpod_friend%" + var12);
                     installed.put(var7, var12);
                  }
               }
            }

            installed.keySet().retainAll(var17);
         } catch (NoSuchMethodException var13) {
            refreshLegacy();
         } catch (ClassNotFoundException var14) {
         } catch (Exception var15) {
            PlayerSystems479.error(var15);
         }
      }
   }

   private static Object originalSuffix(Object var0, Object var1) throws Exception {
      try {
         return call(var0, "getOriginalRawSuffix", var1);
      } catch (NoSuchMethodException var2) {
         return call(var0, "getOriginalSuffix", var1);
      }
   }

   private static void refreshLegacy() {
      if (TabReady574.ready()) {
         ;
      }
   }
}
