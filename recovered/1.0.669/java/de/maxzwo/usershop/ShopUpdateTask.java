package de.maxzwo.usershop;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.Sign;
import org.bukkit.scheduler.BukkitRunnable;

public class ShopUpdateTask extends BukkitRunnable {
   private final ShopManager shopManager;
   private final SignalSignManager signalSignManager;

   public ShopUpdateTask(ShopManager shopManager, SignalSignManager signalSignManager) {
      this.shopManager = shopManager;
      this.signalSignManager = signalSignManager;
   }

   public void run() {
      for (World world : Bukkit.getWorlds()) {
         for (Chunk chunk : world.getLoadedChunks()) {
            for (BlockState state : chunk.getTileEntities()) {
               if (state instanceof Sign sign) {
                  if (this.shopManager.isUserShop(sign)) {
                     this.shopManager.refreshSign(sign);
                  }

                  if (this.signalSignManager.isSignalSign(sign)) {
                     this.signalSignManager.refreshSign(sign);
                  }
               }
            }
         }
      }
   }
}
