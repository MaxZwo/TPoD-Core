package de.maxzwo.tpodcore;

public final class CoreSystems168 {
   private static Object plugin;
   private static TpaSystem168 tpa;

   private CoreSystems168() {
   }

   public static synchronized void start(Object var0) {
      plugin = var0;

      try {
         ConfigSystem168.start(var0);
      } catch (Throwable var7) {
         log("Config-System Fehler: " + root(var7));
      }

      try {
         CoreCommandRestore167.start(var0);
      } catch (Throwable var6) {
         log("Core-Command-Restore Fehler: " + root(var6));
      }

      try {
         AuctionSystem168.start(var0);
      } catch (Throwable var5) {
         log("Auction-System Fehler: " + root(var5));
      }

      try {
         AuctionExpiryNotify176.start(var0);
      } catch (Throwable var4) {
         log("Auction-Ablaufbenachrichtigung Fehler: " + root(var4));
      }

      try {
         tpa = TpaSystem168.start(var0);
      } catch (Throwable var3) {
         log("TPA-System Fehler: " + root(var3));
      }

      try {
         ReloadSystem168.start(var0);
      } catch (Throwable var2) {
         log("Reload-System Fehler: " + root(var2));
      }

      log("System-Manager 1.0.176 aktiv (Auction/TPA/Reload getrennt).");
   }

   public static synchronized void reload() {
      try {
         ConfigSystem168.start(plugin);
      } catch (Throwable var3) {
         log("Config-Reload Fehler: " + root(var3));
      }

      try {
         if (tpa != null) {
            tpa.reload();
         }
      } catch (Throwable var2) {
         log("TPA-Reload Fehler: " + root(var2));
      }

      try {
         AuctionSystem168.reload();
      } catch (Throwable var1) {
         log("Auction-Reload Fehler: " + root(var1));
      }
   }

   static Object plugin() {
      return plugin;
   }

   static void log(String var0) {
      try {
         Object var1 = Reflect168.call(plugin, "getLogger");
         Reflect168.call(var1, "info", "[TPoD-Core] " + var0);
      } catch (Throwable var2) {
         LogBridge380.OUT.println("[TPoD-Core] " + var0);
      }
   }

   static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }
}
