package de.maxzwo.tpodcore;

public final class AuctionSystem168 {
   private static Object plugin;

   private AuctionSystem168() {
   }

   public static synchronized void start(Object var0) {
      plugin = var0;
      AuctionRank168.setPlugin(var0);
      Auction167.start(var0);

      try {
         ChatSystem169.start(var0);
      } catch (Throwable var2) {
         CoreSystems168.log("Auction-Suchchat: " + CoreSystems168.root(var2));
      }

      CoreSystems168.log("Auction-System gestartet.");
   }

   public static synchronized void reload() {
      AuctionRank168.setPlugin(plugin);
      CoreSystems168.log("Auction-System verwendet die neu geladene config.yml.");
   }
}
