package de.maxzwo.tpodcore;

import org.bukkit.entity.Player;

final class AuctionSearchRunnable implements Runnable {
   private final AuctionModule module;
   private final Player player;
   private final String query;

   public AuctionSearchRunnable(AuctionModule var1, Player var2, String var3) {
      this.module = var1;
      this.player = var2;
      this.query = var3;
   }

   @Override
   public void run() {
      if (this.query.equalsIgnoreCase("abbruch")) {
         this.module.cancelSearch(this.player);
      } else {
         this.module.openSearch(this.player, this.query);
      }
   }
}
