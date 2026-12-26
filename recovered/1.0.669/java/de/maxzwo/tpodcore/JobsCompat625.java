package de.maxzwo.tpodcore;

import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

final class JobsCompat625 implements Listener {
   static JavaPlugin plugin;
   static boolean hooked;

   static void install(JavaPlugin var0) {
      plugin = var0;
      Bukkit.getPluginManager().registerEvents(new JobsCompat625(), var0);
      hook();
   }

   @EventHandler
   public void enabled(PluginEnableEvent var1) {
      if (var1.getPlugin().getName().equals("Jobs") || var1.getPlugin().getName().equals("JobsReborn")) {
         hook();
      }
   }

   static void hook() {
      if (!hooked) {
         Plugin var0 = Bukkit.getPluginManager().getPlugin("Jobs");
         if (var0 == null) {
            var0 = Bukkit.getPluginManager().getPlugin("JobsReborn");
         }

         if (var0 != null && var0.isEnabled()) {
            try {
               Class var1 = Class.forName("com.gamingmesh.jobs.api.JobsLevelUpEvent", true, var0.getClass().getClassLoader());
               Bukkit.getPluginManager().registerEvent(var1, new JobsCompat625(), EventPriority.MONITOR, (var0x, var1x) -> {
                  try {
                     Object var2x = Settings503.call(var1x, "getPlayer");
                     if (!(Settings503.call(var2x, "getPlayer") instanceof Player var4 && var4.isOnline())) {
                        return;
                     }

                     if (Bukkit.isPrimaryThread()) {
                        Convenience624.noteJob(var4);
                     } else {
                        Bukkit.getScheduler().runTask(plugin, () -> Convenience624.noteJob(var4));
                     }
                  } catch (Exception var5) {
                     plugin.getLogger().log(Level.WARNING, "Jobs-Level für /gg", var5);
                  }
               }, plugin, true);
               hooked = true;
               plugin.getLogger().info("Jobs-Level für /gg verknüpft.");
            } catch (ClassNotFoundException var2) {
               plugin.getLogger().warning("Jobs-Plugin ohne unterstützte JobsLevelUpEvent-API: /gg bleibt für Crates aktiv.");
            }
         }
      }
   }
}
