package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Staff529 {
   static final Map<UUID, Object> pending = new HashMap<>();

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static boolean colorReady(Object var0) throws Exception {
      Object var1 = Staff524.api;
      if (var1 == null) {
         return true;
      } else {
         Object var2 = c(var1, "getPlayer", Staff523.id(var0));
         Object var3 = c(var1, "getNameTagManager");
         if (var2 != null && var3 != null) {
            String var4 = RankBadges490.badge(var0) + " " + Settings503.tagColor(var0);
            c(var3, "setPrefix", var2, var4 + "§r" + Settings503.tagColor(var0));
            c(var3, "setPrefix", var2, var4);
            return true;
         } else {
            return false;
         }
      }
   }

   public static void cancel(Object var0) {
      pending.remove(Staff523.id(var0));
   }

   public static void queue(Object var0) throws Exception {
      if (!PvpCombat598.powerOverride(var0, "glow")) {
         UUID var1 = Staff523.id(var0);
         if (!pending.containsKey(var1)) {
            Object var2 = new Object();
            pending.put(var1, var2);
            Runnable var3 = () -> {
               try {
                  if (pending.get(var1) != var2) {
                     return;
                  }

                  pending.remove(var1);
                  if (!Boolean.TRUE.equals(c(var0, "isOnline")) || Staff523.active(var0) || !Settings503.on(var0, "glow") || PlayerSystems479.rank(var0) < 2) {
                     return;
                  }

                  RankBadges490.refresh();
                  Staff528.prepare(var0);
                  if (colorReady(var0)) {
                     c(var0, "setGlowing", true);
                  }
               } catch (Exception var4x) {
                  PlayerSystems479.error(var4x);
               }
            };

            try {
               Object var4 = Settings503.stat("org.bukkit.Bukkit", "getScheduler");
               Class.forName("org.bukkit.scheduler.BukkitScheduler")
                  .getMethod("runTaskLater", Class.forName("org.bukkit.plugin.Plugin"), Runnable.class, long.class)
                  .invoke(var4, Staff523.plugin, var3, 2L);
            } catch (Exception var5) {
               pending.remove(var1);
               throw var5;
            }
         }
      }
   }
}
