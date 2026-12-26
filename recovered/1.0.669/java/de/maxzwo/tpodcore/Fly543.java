package de.maxzwo.tpodcore;

import java.util.Locale;

public final class Fly543 {
   public static boolean track(Object var0, Object var1) {
      try {
         String var2 = Settings503.call(var1, "getMessage").toString().substring(1).split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
         var2 = var2.substring(var2.lastIndexOf(58) + 1);
         if (!var2.equals("fly")) {
            return false;
         }

         if (Boolean.TRUE.equals(Settings503.call(var1, "isCancelled"))) {
            return true;
         }

         Object var3 = Settings503.call(var1, "getPlayer");
         Object var4 = Settings503.call(var3, "getWorld");
         boolean var5 = Boolean.TRUE.equals(Settings503.call(var3, "getAllowFlight"));
         Settings503.call(Settings503.stat("org.bukkit.Bukkit", "getScheduler"), "runTaskLater", var0, (Runnable)() -> {
            try {
               if (!Boolean.TRUE.equals(Settings503.call(var3, "isOnline")) || !var4.equals(Settings503.call(var3, "getWorld"))) {
                  return;
               }

               boolean var3x = Boolean.TRUE.equals(Settings503.call(var3, "getAllowFlight"));
               if (var5 == var3x) {
                  return;
               }

               Settings503.call(var3, "sendActionBar", Format532.legacy("&eFlugmodus &8» " + (var3x ? "&a&oAktiviert" : "&c&oDeaktiviert")));
            } catch (Exception var4x) {
               PlayerSystems479.error(var4x);
            }
         }, 2L);
         return true;
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
         return true;
      }
   }
}
