package de.maxzwo.tpodcore;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class Shutdown574 {
   public static volatile boolean stopping;

   public static void start() {
      stopping = false;
   }

   public static void begin() {
      stopping = true;
   }

   public static void finish(Plugin var0) {
      Bukkit.getScheduler().cancelTasks(var0);
      long var1 = System.nanoTime() + 2000000000L;

      while (System.nanoTime() < var1 && Bukkit.getScheduler().getActiveWorkers().stream().anyMatch(var1x -> var1x.getOwner() == var0)) {
         try {
            Thread.sleep(10L);
         } catch (InterruptedException var4) {
            Thread.currentThread().interrupt();
            break;
         }
      }
   }
}
