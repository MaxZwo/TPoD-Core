package de.maxzwo.tpodcore;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;

public final class CommandNames499 {
   private static final Map<String, String> NAMES = Map.of("muenzen", "münzen", "adminmuenzen", "adminmünzen", "adminmoebeltokens", "adminmöbeltokens");
   private static boolean installed;

   public static String name(String var0) {
      return NAMES.getOrDefault(var0.toLowerCase(Locale.ROOT), var0);
   }

   public static boolean legacy(String var0) {
      return NAMES.containsKey(var0.toLowerCase(Locale.ROOT));
   }

   public static int removeLegacy(Map<String, Object> var0) {
      return 0;
   }

   public static void hideLegacy(Collection<String> var0) {
      var0.removeIf(var0x -> legacy(var0x.contains(":") ? var0x.substring(var0x.lastIndexOf(58) + 1) : var0x));
   }

   public static void install(Object var0) {
      if (!installed) {
         try {
            PlayerSystems479.event("org.bukkit.event.player.PlayerCommandSendEvent", var0x -> {
               try {
                  Collection var1 = (Collection)RankCommands.call(var0x, "getCommands");
                  hideLegacy(var1);
               } catch (Exception var2x) {
                  PlayerSystems479.error(var2x);
               }
            });
            installed = true;
         } catch (Exception var2) {
            PlayerSystems479.error(var2);
         }
      }
   }
}
