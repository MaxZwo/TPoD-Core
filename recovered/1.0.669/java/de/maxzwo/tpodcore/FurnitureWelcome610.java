package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.TextDisplay.TextAlignment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

final class FurnitureWelcome610 implements Listener {
   static final Map<UUID, TextDisplay> active = new HashMap<>();
   static JavaPlugin plugin;
   static FurnitureWelcome610 listener;
   static final String TAG = "tpod_furniture_welcome610";

   static String content() {
      return "&eWillkommen im Möbelhaus\n&fHier kannst du alle &#5645BCTPoD Möbel &fim Detail\n&fanschauen und auch direkt mit\n&fnach Hause nehmen.";
   }

   static void spawn(World var0) {
      if (var0.getName().equalsIgnoreCase("Ikea")) {
         TextDisplay var1 = active.get(var0.getUID());
         if (var1 != null && var1.isValid()) {
            var1.text(SpecialRewards576.text(content()));
         } else {
            var0.getChunkAt(0, 0).load();

            for (Entity var3 : var0.getEntities()) {
               if (var3.getScoreboardTags().contains("tpod_furniture_welcome610")) {
                  var3.remove();
               }
            }

            TextDisplay var4 = (TextDisplay)var0.spawn(new Location(var0, 0.5, 65.025, 4.0), TextDisplay.class, var0x -> {
               var0x.setPersistent(false);
               var0x.setInvulnerable(true);
               var0x.setGravity(false);
               var0x.setBillboard(Billboard.CENTER);
               var0x.setDefaultBackground(false);
               UiPolish628.transparent(var0x);
               var0x.setShadowed(true);
               var0x.setLineWidth(350);
               var0x.setAlignment(TextAlignment.CENTER);
               var0x.text(SpecialRewards576.text(content()));
               var0x.addScoreboardTag("tpod_furniture_welcome610");
            });
            active.put(var0.getUID(), var4);
         }
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      listener = new FurnitureWelcome610();
      Bukkit.getPluginManager().registerEvents(listener, var0);

      for (World var2 : Bukkit.getWorlds()) {
         spawn(var2);
      }

      Bukkit.getScheduler()
         .runTaskTimer(
            var0,
            () -> {
               for (World var1 : Bukkit.getWorlds()) {
                  if (var1.getName().equalsIgnoreCase("Ikea")
                     && var1.getEntitiesByClass(TextDisplay.class).stream().noneMatch(var0x -> var0x.getScoreboardTags().contains("tpod_furniture_welcome610"))
                     )
                   {
                     spawn(var1);
                  }
               }
            },
            100L,
            100L
         );
   }

   @EventHandler
   public void load(WorldLoadEvent var1) {
      spawn(var1.getWorld());
   }

   static void close() {
      for (World var1 : Bukkit.getWorlds()) {
         for (Entity var3 : var1.getEntities()) {
            if (var3.getScoreboardTags().contains("tpod_furniture_welcome610")) {
               var3.remove();
            }
         }
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      active.clear();
      listener = null;
      plugin = null;
   }
}
