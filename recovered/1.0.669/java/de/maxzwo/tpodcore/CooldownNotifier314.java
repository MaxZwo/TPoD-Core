package de.maxzwo.tpodcore;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class CooldownNotifier314 {
   private static final ConcurrentHashMap<String, BukkitTask> TASKS = new ConcurrentHashMap<>();

   private CooldownNotifier314() {
   }

   private static String key(UUID var0, String var1) {
      return var0.toString() + "|" + var1.toLowerCase(Locale.ROOT);
   }

   public static void schedule(Object var0, Object var1, String var2, long var3) {
      if (!PlayerSystems479.isPay(var2)) {
         if (var0 instanceof Plugin && var1 instanceof Player && var3 > 0L) {
            Plugin var5 = (Plugin)var0;
            Player var6 = (Player)var1;
            String var7 = key(var6.getUniqueId(), var2);
            BukkitTask var8 = TASKS.remove(var7);
            if (var8 != null) {
               try {
                  var8.cancel();
               } catch (Throwable var11) {
               }
            }

            BukkitTask[] var9 = new BukkitTask[1];
            BukkitTask var10 = Bukkit.getScheduler().runTaskLater(var5, () -> {
               BukkitTask var4 = TASKS.get(var7);
               if (var4 == var9[0]) {
                  TASKS.remove(var7, var4);

                  try {
                     var6.sendMessage(FriendChat482.string(var6, "§8► §6/" + var2 + " §aist wieder einsatzbereit!"));
                     var6.playSound(var6.getLocation(), "minecraft:block.beacon.activate", 1.0F, 1.0F);
                  } catch (Throwable var6x) {
                  }
               }
            }, var3 * 20L);
            var9[0] = var10;
            TASKS.put(var7, var10);
         }
      }
   }

   public static void invalidate(UUID var0, String var1) {
      if (var0 != null && var1 != null) {
         String var2 = var1.toLowerCase(Locale.ROOT);
         if (var2.equals("all")) {
            for (String var6 : new String[]{"sign", "flower", "signflower", "sign_flower", "kopf", "skull", "kopfvalue", "skullvalue", "headvalue"}) {
               cancel(var0, var6);
            }
         } else {
            cancel(var0, var2);
            if (var2.equals("kopf")) {
               cancel(var0, "skull");
            }

            if (var2.equals("flower")) {
               cancel(var0, "signflower");
               cancel(var0, "sign_flower");
            }

            if (var2.equals("kopfvalue")) {
               cancel(var0, "skullvalue");
               cancel(var0, "headvalue");
            }
         }
      }
   }

   private static void cancel(UUID var0, String var1) {
      BukkitTask var2 = TASKS.remove(key(var0, var1));
      if (var2 != null) {
         try {
            var2.cancel();
         } catch (Throwable var4) {
         }
      }
   }

   public static void scheduleNextMonday(Object var0, Object var1, String var2) {
   }
}
