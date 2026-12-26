package de.maxzwo.tpodcore;

import java.util.Locale;

public final class Fixes537 {
   static boolean installed;

   public static void created(Object var0, String var1) {
      try {
         if (Format532.plain(var1).toLowerCase(Locale.ROOT).contains("signalschild erstellt")) {
            return;
         }

         Shop536.action(var0, var1);
      } catch (Exception var3) {
         PlayerSystems479.error(var3);
      }
   }

   public static String modify(String var0, Object var1) {
      return !var0.isEmpty() && Staff524.currentPack(var1) ? "&f\ue30b &aModify" : var0;
   }

   public static void unknown(Object var0) {
      try {
         Object var1 = Settings503.call(var0, "getSender");
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var1)) {
            return;
         }

         Settings503.call(var0, "message", Unknown539.message());
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
      }
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         Pulse537.install(var0);
         Features542.install(var0);
         Pvp543.install(var0);
         PlayerSystems479.event("org.bukkit.event.command.UnknownCommandEvent", Fixes537::unknown);
         installed = true;
      }
   }
}
