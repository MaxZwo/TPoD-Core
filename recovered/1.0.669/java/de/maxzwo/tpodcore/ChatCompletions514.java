package de.maxzwo.tpodcore;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

public final class ChatCompletions514 {
   private static final Map<UUID, Set<String>> sent = new HashMap<>();
   private static boolean installed;

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   private static UUID id(Object var0) throws Exception {
      return (UUID)call(var0, "getUniqueId");
   }

   static boolean visible(Object var0, Object var1) throws Exception {
      return Boolean.TRUE.equals(call(var1, "isOnline")) && Boolean.TRUE.equals(call(var0, "canSee", var1));
   }

   public static void refresh() {
      try {
         Collection var0 = (Collection)Settings503.stat("org.bukkit.Bukkit", "getOnlinePlayers");
         HashSet var1 = new HashSet();

         for (Object var2 : var0) {
            UUID var4 = id(var2);
            var1.add(var4);
            TreeSet var5 = new TreeSet();

            for (Object var6 : var0) {
               if (visible(var2, var6)) {
                  var5.add(String.valueOf(call(var6, "getName")));
               }
            }

            Set var10 = sent.getOrDefault(var4, Set.of());
            HashSet var11 = new HashSet(var10);
            HashSet var8 = new HashSet(var5);
            var11.removeAll(var5);
            var8.removeAll(var10);
            if (!var11.isEmpty()) {
               call(var2, "removeCustomChatCompletions", var11);
            }

            if (!var8.isEmpty()) {
               call(var2, "addCustomChatCompletions", var8);
            }

            sent.put(var4, Set.copyOf(var5));
         }

         sent.keySet().retainAll(var1);
      } catch (Exception var9) {
         PlayerSystems479.error(var9);
      }
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         for (String var1 : List.of(
            "org.bukkit.event.player.PlayerJoinEvent", "org.bukkit.event.player.PlayerQuitEvent", "org.bukkit.event.player.PlayerChangedWorldEvent"
         )) {
            PlayerSystems479.event(var1, var1x -> {
               try {
                  if (var1.endsWith("PlayerJoinEvent")) {
                     sent.remove(id(call(var1x, "getPlayer")));
                  }

                  PlayerSystems479.later(ChatCompletions514::refresh);
               } catch (Exception var3) {
                  PlayerSystems479.error(var3);
               }
            });
         }

         Class.forName("org.bukkit.scheduler.BukkitScheduler")
            .getMethod("runTaskTimer", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class, long.class)
            .invoke(Settings503.stat("org.bukkit.Bukkit", "getScheduler"), var0, ChatCompletions514::refresh, 1L, 100L);
         installed = true;
      }
   }
}
