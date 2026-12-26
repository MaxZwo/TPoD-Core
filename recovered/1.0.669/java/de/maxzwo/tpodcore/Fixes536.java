package de.maxzwo.tpodcore;

import java.util.Collection;
import java.util.Locale;
import java.util.Set;

public final class Fixes536 {
   static boolean installed;

   public static boolean adminName(String var0) {
      var0 = var0.toLowerCase(Locale.ROOT);
      if (var0.contains(":")) {
         var0 = var0.substring(var0.indexOf(58) + 1);
      }

      return Set.of("admincooldown", "admincooldowns", "adminresourcepack", "adminressourcenpack").contains(var0);
   }

   public static void unknown(Object var0) throws Exception {
      Format532.msg(var0, "&cDieser Befehl existiert nicht!\n&8• &7Alle für dich ausführbaren Befehle: &e/befehle");
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         Signals536.install();
         PlayerSystems479.event("org.bukkit.event.entity.EntityPickupItemEvent", var0x -> {
            try {
               if (Staff523.active(Settings503.call(var0x, "getEntity"))) {
                  Settings503.call(var0x, "setCancelled", true);
               }
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerCommandSendEvent", var0x -> {
            try {
               Object var1 = Settings503.call(var0x, "getPlayer");
               if (PlayerSystems479.rank(var1) < 13) {
                  ((Collection)Settings503.call(var0x, "getCommands")).removeIf(var0xx -> adminName(var0xx.toString()));
               }
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });
         PlayerSystems479.event("org.bukkit.event.server.TabCompleteEvent", var0x -> {
            try {
               Object var1 = Settings503.call(var0x, "getSender");
               if (PlayerSystems479.rank(var1) < 13) {
                  ((Collection)Settings503.call(var0x, "getCompletions")).removeIf(var0xx -> adminName(var0xx.toString().replaceFirst("^/", "")));
               }
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerCommandPreprocessEvent", var0x -> {
            try {
               Object var1 = Settings503.call(var0x, "getPlayer");
               String var2 = Settings503.call(var0x, "getMessage").toString().substring(1).split("\\s+", 2)[0];
               if (PlayerSystems479.rank(var1) < 13 && adminName(var2)) {
                  Settings503.call(var0x, "setCancelled", true);
                  unknown(var1);
               }
            } catch (Exception var3) {
               PlayerSystems479.error(var3);
            }
         });
         installed = true;
      }
   }
}
