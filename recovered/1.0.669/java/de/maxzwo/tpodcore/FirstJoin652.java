package de.maxzwo.tpodcore;

import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class FirstJoin652 implements Listener {
   static JavaPlugin plugin;
   static FirstJoin652 listener;
   static BukkitTask timer;
   static volatile Location spawn;

   static void snapshot() {
      World var0 = Navigation627.world("Lobby");
      if (var0 == null) {
         spawn = null;
      } else {
         FileConfiguration var1 = plugin.getConfig();
         Location var2 = new Location(
            var0,
            var1.getDouble("spawn.x", 0.5),
            var1.getDouble("spawn.y", 64.0),
            var1.getDouble("spawn.z", 0.5),
            (float)var1.getDouble("spawn.yaw", 0.0),
            (float)var1.getDouble("spawn.pitch", 0.0)
         );
         spawn = finite(var2) ? var2 : null;
      }
   }

   static boolean finite(Location var0) {
      return Double.isFinite(var0.getX())
         && Double.isFinite(var0.getY())
         && Double.isFinite(var0.getZ())
         && Float.isFinite(var0.getYaw())
         && Float.isFinite(var0.getPitch());
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void initial(AsyncPlayerSpawnLocationEvent var1) {
      if (var1.isNewPlayer()) {
         Location var2 = spawn;
         if (var2 != null) {
            var1.setSpawnLocation(var2.clone());
         } else {
            var1.getConnection().disconnect(Pets608.text("&cDer Lobby-Spawn ist gerade nicht verfügbar. Bitte versuche es gleich erneut."));
            plugin.getLogger().warning("Erstbeitritt angehalten: Lobby ist nicht geladen oder Spawn-Koordinaten ungültig.");
         }
      }
   }

   @EventHandler
   public void load(WorldLoadEvent var1) {
      snapshot();
   }

   @EventHandler
   public void unload(WorldUnloadEvent var1) {
      if (spawn != null && spawn.getWorld() == var1.getWorld()) {
         spawn = null;
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      snapshot();
      listener = new FirstJoin652();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      timer = Bukkit.getScheduler().runTaskTimer(var0, FirstJoin652::snapshot, 20L, 20L);
   }

   static void close() {
      if (timer != null) {
         timer.cancel();
      }

      timer = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      spawn = null;
      plugin = null;
   }
}
