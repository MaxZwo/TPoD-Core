package de.maxzwo.tpodcore;

import java.util.Locale;

public final class Unknown539 {
   public static Object message() throws Exception {
      return Format532.component("&cDieser Befehl existiert nicht!\n&8• &7Alle für dich ausführbaren Befehle: &e/befehle");
   }

   public static void preprocess(Object var0) {
      try {
         if (Boolean.TRUE.equals(Settings503.call(var0, "isCancelled"))) {
            return;
         }

         String var1 = Settings503.call(var0, "getMessage").toString().trim();
         if (!var1.startsWith("/")) {
            return;
         }

         String var2 = var1.substring(1).split("\\s+", 2)[0];
         Object var3 = Settings503.stat("org.bukkit.Bukkit", "getServer");
         Object var4 = Settings503.call(var3, "getCommandMap");
         if (!var2.isEmpty() && Settings503.call(var4, "getCommand", var2.toLowerCase(Locale.ROOT)) != null) {
            return;
         }

         Settings503.call(var0, "setCancelled", true);
         Settings503.call(Settings503.call(var0, "getPlayer"), "sendMessage", message());
      } catch (Exception var5) {
         PlayerSystems479.error(var5);
      }
   }
}
