package de.maxzwo.tpodcore;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public final class RankBadges490 {
   private static Object plugin;
   private static Object api;
   private static boolean placeholder;
   private static final Map<UUID, String> tags = new HashMap<>();
   private static final Map<UUID, String> tabs = new HashMap<>();
   private static final Map<UUID, String> names = new HashMap<>();
   static final List<String> GROUPS = List.of(
      "spieler",
      "hero",
      "legend",
      "platin",
      "streamer",
      "youtuber",
      "builder",
      "jrsupporter",
      "supporter",
      "supporter+",
      "moderator",
      "moderator+",
      "developer",
      "admin",
      "inhaber"
   );

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   public static void install(Object var0) {
      plugin = var0;
   }

   public static boolean active(Object var0) {
      try {
         return ResourcePack490.enabled()
            && Boolean.TRUE.equals(ResourcePack490.value("rank-badges", true))
            && ResourcePack490.loaded.contains(call(var0, "getUniqueId"));
      } catch (Exception var1) {
         return false;
      }
   }

   public static String glyph(String var0) {
      int var1 = GROUPS.indexOf(PlayerSystems479.normalize(var0));
      return Character.toString((char)(57856 + Math.max(0, var1)));
   }

   public static String badge(Object var0) {
      return "§f" + glyph(PlayerSystems479.group(var0)) + "§r";
   }

   public static String logo(Object var0) {
      return ResourcePack490.currentPack(var0) && Boolean.TRUE.equals(ResourcePack490.value("tab-logo", true))
         ? "§f\ue2f1\ue2f5\ue2f3§r"
         : "§e§lT§b§lP§e§lo§b§lD§r";
   }

   public static String chatPrefix(Object var0, String var1) {
      if (!active(var0)) {
         return Stream532.chatName(var1, var0);
      }

      String var10000;
      try {
         var10000 = badge(var0) + " §f" + call(var0, "getName");
      } catch (Exception var2) {
         return Stream532.chatName(var1, var0);
      }

      return Stream532.chatName(var10000, var0);
   }

   public static void refresh() {
      if (plugin != null) {
         try {
            BoosterDisplay496.refresh();
            CoinDisplay498.refresh();
            Object var0 = call(RankCommands.stat("org.bukkit.Bukkit", "getPluginManager"), "getPlugin", "TAB");
            if (var0 == null || !Boolean.TRUE.equals(call(var0, "isEnabled"))) {
               return;
            }

            Object var1 = Class.forName("me.neznamy.tab.api.TabAPI", true, var0.getClass().getClassLoader()).getMethod("getInstance").invoke(null);
            if (var1 != api) {
               api = var1;
               tags.clear();
               tabs.clear();
               names.clear();
               placeholder = false;
            }

            if (!placeholder) {
               Object var2 = call(api, "getPlaceholderManager");
               Function var3 = RankBadges490::logo;
               call(var2, "registerPlayerPlaceholder", "%tpod_logo%", 500, var3);
               call(var2, "registerPlayerPlaceholder", "%tpod_boosters%", 500, BoosterDisplay496::icons);
               call(var2, "registerPlayerPlaceholder", "%tpod_booster_state%", 500, BoosterDisplay496::state);
               call(var2, "registerPlayerPlaceholder", "%tpod_booster_label%", 500, BoosterDisplay496::label);
               call(var2, "registerPlayerPlaceholder", "%tpod_coin_icon%", 500, CoinDisplay498::icon);
               placeholder = true;
            }

            Object var14 = call(api, "getNameTagManager");
            Object var15 = call(api, "getTabListFormatManager");
            HashSet var4 = new HashSet();

            for (Object var5 : (Collection)RankCommands.stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
               UUID var7 = (UUID)call(var5, "getUniqueId");
               var4.add(var7);
               Object var8 = call(api, "getPlayer", var7);
               if (var8 != null) {
                  if (Staff528.badgesReady(var5)) {
                     String var9 = badge(var5) + " §f";
                     String var10 = badge(var5) + " " + Settings503.tagColor(var5);
                     String var11 = "§f" + call(var5, "getName");
                     if (var14 != null && !var10.equals(tags.get(var7))) {
                        call(var14, "setPrefix", var8, var10);
                        tags.put(var7, var10);
                     }

                     if (var15 != null) {
                        if (!var9.equals(tabs.get(var7))) {
                           call(var15, "setPrefix", var8, var9);
                           tabs.put(var7, var9);
                        }

                        if (!var11.equals(names.get(var7))) {
                           call(var15, "setName", var8, var11);
                           names.put(var7, var11);
                        }
                     }
                  } else {
                     if (var14 != null && tags.remove(var7) != null) {
                        call(var14, "setPrefix", var8, null);
                     }

                     if (var15 != null) {
                        if (tabs.remove(var7) != null) {
                           call(var15, "setPrefix", var8, null);
                        }

                        if (names.remove(var7) != null) {
                           call(var15, "setName", var8, null);
                        }
                     }
                  }
               }
            }

            tags.keySet().retainAll(var4);
            tabs.keySet().retainAll(var4);
            names.keySet().retainAll(var4);
         } catch (ClassNotFoundException var12) {
         } catch (Exception var13) {
            ResourcePack490.warnOnce("TAB", var13);
         }
      }
   }
}
