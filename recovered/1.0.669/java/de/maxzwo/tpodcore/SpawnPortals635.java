package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class SpawnPortals635 {
   static JavaPlugin plugin;
   static BukkitTask timer;
   static final String TAG = "tpod_spawn_portals635";
   static final Map<String, List<TextDisplay>> labels = new HashMap<>();
   static double fallbackY = 63.62;

   static Object field(Object var0, String var1) throws ReflectiveOperationException {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (NoSuchFieldException var4) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   static double[] heights() {
      double var0 = plugin.getConfig().getDouble("holograms.line-spacing", 0.27);

      try {
         Object var2 = field(plugin, "holograms");
         if (var2 != null
            && ((Map)field(var2, "spawned")).get("portal_citybuild_Lobby") instanceof List var4
            && var4.size() >= 2
            && var4.get(0) instanceof TextDisplay var5
            && var4.get(1) instanceof TextDisplay var6
            && var5.isValid()
            && var6.isValid()) {
            return new double[]{var5.getY(), var6.getY()};
         }
      } catch (ReflectiveOperationException var8) {
      }

      double var9 = fallbackY + plugin.getConfig().getDouble("holograms.y-offsets.portal_citybuild_Lobby", 0.0);
      return new double[]{var9 + var0, var9};
   }

   static String countText(int var0) {
      return "&e&o" + var0 + " Spieler";
   }

   static void remove(String var0) {
      List var1 = labels.remove(var0);
      if (var1 != null) {
         var1.forEach(Entity::remove);
      }
   }

   static void render() {
      if (plugin != null) {
         lowerCommunityHit();
         World var0 = Navigation627.world("Lobby");
         double[] var1 = heights();

         for (String var3 : List.of("furniture", "pvp")) {
            double var4 = -13.5;
            double var6 = var3.equals("furniture") ? 50.5 : 38.5;
            Location var8 = var0 == null ? null : new Location(var0, var4, var1[0], var6);
            if (var8 != null && var8.isChunkLoaded()) {
               List var9 = labels.get(var3);
               if (var9 == null || var9.size() != 2 || var9.stream().anyMatch(var1x -> !var1x.isValid() || var1x.getWorld() != var0)) {
                  remove(var3);
                  ArrayList var10 = new ArrayList();

                  for (int var11 = 0; var11 < 2; var11++) {
                     var10.add((TextDisplay)var0.spawn(new Location(var0, var4, var1[var11], var6), TextDisplay.class, var0x -> {
                        var0x.setPersistent(false);
                        var0x.setInvulnerable(true);
                        var0x.setBillboard(Billboard.VERTICAL);
                        var0x.setShadowed(plugin.getConfig().getBoolean("holograms.shadowed", true));
                        var0x.setSeeThrough(plugin.getConfig().getBoolean("holograms.see-through", false));
                        var0x.setLineWidth(300);
                        var0x.setViewRange(64.0F);
                        var0x.addScoreboardTag("tpod_spawn_portals635");
                        UiPolish628.transparent(var0x);
                     }));
                  }

                  labels.put(var3, var10);
                  var9 = var10;
               }

               String var15 = var3.equals("furniture") ? "Ikea" : "PVP";
               int var16 = Navigation627.count(List.of(var15));

               for (int var12 = 0; var12 < 2; var12++) {
                  TextDisplay var13 = (TextDisplay)var9.get(var12);
                  Location var14 = new Location(var0, var4, var1[var12], var6);
                  if (var13.getLocation().distanceSquared(var14) > 1.0E-8) {
                     var13.teleport(var14);
                  }

                  UiPolish628.transparent(var13);
                  var13.text(Pets608.text(var12 == 0 ? (var3.equals("furniture") ? "&7Möbelhaus" : "&7PvP") : countText(var16)));
               }
            } else {
               remove(var3);
            }
         }
      }
   }

   static Location communityHitLocation(Location var0) {
      return var0.clone().subtract(0.0, 0.7375, 0.0);
   }

   static void lowerCommunityHit() {
      Location var0 = SharedChests592.location();
      if (var0 != null) {
         for (Entity var2 : SharedChests592.model) {
            if (var2 instanceof Interaction var3 && var3.isValid() && var3.getWorld() == var0.getWorld()) {
               Location var4 = communityHitLocation(var0);
               if (var3.getLocation().distanceSquared(var4) > 1.0E-8) {
                  var3.teleport(var4);
               }
            }
         }
      }
   }

   static void loaded(ChunkLoadEvent var0) {
      for (Entity var4 : var0.getChunk().getEntities()) {
         if (var4.getScoreboardTags().contains("tpod_spawn_portals635")) {
            var4.remove();
         }
      }

      if (plugin != null) {
         Bukkit.getScheduler().runTask(plugin, SpawnPortals635::render);
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      File var1 = var0.getDataFolder().toPath().resolve("holograms.yml").toFile();
      YamlConfiguration var2 = YamlConfiguration.loadConfiguration(var1);
      String var3 = var2.getString("portal_citybuild_Lobby.Loc", "");

      try {
         String[] var4 = var3.split(";");
         if (var4.length >= 4) {
            fallbackY = Double.parseDouble(var4[2]);
         }
      } catch (NumberFormatException var8) {
      }

      for (World var5 : Bukkit.getWorlds()) {
         for (Entity var7 : var5.getEntities()) {
            if (var7.getScoreboardTags().contains("tpod_spawn_portals635")) {
               var7.remove();
            }
         }
      }

      timer = Bukkit.getScheduler().runTaskTimer(var0, SpawnPortals635::render, 60L, 20L);
   }

   static void close() {
      if (timer != null) {
         timer.cancel();
      }

      timer = null;

      for (String var1 : new ArrayList<>(labels.keySet())) {
         remove(var1);
      }

      plugin = null;
   }
}
