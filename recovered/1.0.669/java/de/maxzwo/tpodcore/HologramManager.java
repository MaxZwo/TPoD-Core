package de.maxzwo.tpodcore;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.world.WorldLoadEvent;

public final class HologramManager implements Listener {
   private final TPoDCore plugin;
   private final File file;
   private YamlConfiguration cfg;
   private final Map<String, HologramManager.Holo> holos = new LinkedHashMap<>();
   private final Map<String, List<TextDisplay>> spawned = new HashMap<>();
   private final Map<String, Integer> pages = new HashMap<>();
   private long ticks;

   public HologramManager(TPoDCore var1) {
      this.plugin = var1;
      this.file = new File(var1.getDataFolder(), "holograms.yml");
      this.reloadConfigOnly();
   }

   public void start() {
      Bukkit.getPluginManager().registerEvents(this, this.plugin);
      long var1 = this.plugin.getConfig().getLong("holograms.initial-spawn-delay-ticks", 80L);
      long var3 = Math.max(20L, this.plugin.getConfig().getLong("holograms.retry-missing-worlds-ticks", 100L));
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.safeSpawnAll(), var1);
      Bukkit.getScheduler().runTaskTimer(this.plugin, () -> this.safeSpawnMissing(), var1 + 20L, var3);
      Bukkit.getScheduler().runTaskTimer(this.plugin, () -> this.safeUpdateDynamic(), var1 + 20L, 20L);
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent var1) {
      this.scheduleWorld(var1.getWorld().getName(), 20L);
   }

   @EventHandler
   public void onServerLoad(ServerLoadEvent var1) {
      Bukkit.getScheduler().runTaskLater(this.plugin, this::safeSpawnAll, 20L);
   }

   @EventHandler
   public void onPlayerChangedWorld(PlayerChangedWorldEvent var1) {
      String var2 = var1.getPlayer().getWorld().getName();
      this.scheduleWorld(var2, 1L);
      this.scheduleWorld(var2, 20L);
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent var1) {
      this.scheduleWorld(var1.getPlayer().getWorld().getName(), 20L);
   }

   private void scheduleWorld(String var1, long var2) {
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         try {
            this.spawnForWorld(var1);
         } catch (Throwable var3) {
            this.plugin.getLogger().warning("Hologramme fuer Welt '" + var1 + "' konnten nicht nachgeladen werden: " + var3.getMessage());
         }
      }, var2);
   }

   private void safeSpawnAll() {
      try {
         this.spawnAllAvailable();
      } catch (Throwable var2) {
         this.plugin.getLogger().warning("Hologramm-Start fehlgeschlagen: " + var2.getMessage());
      }
   }

   private void safeSpawnMissing() {
      try {
         this.spawnMissingOnly();
      } catch (Throwable var2) {
         this.plugin.getLogger().warning("Hologramm-Nachladen fehlgeschlagen: " + var2.getMessage());
      }
   }

   private void safeUpdateDynamic() {
      try {
         this.updateDynamic();
      } catch (Throwable var2) {
         this.plugin.getLogger().warning("Hologramm-Update fehlgeschlagen: " + var2.getMessage());
      }
   }

   public void reload() {
      this.removeAll();
      this.reloadConfigOnly();
      this.spawnAllAvailable();
   }

   private void reloadConfigOnly() {
      this.cfg = YamlConfiguration.loadConfiguration(this.file);
      this.holos.clear();
      this.pages.clear();

      for (String var2 : Crates555.hologramKeys(this.cfg.getKeys(false))) {
         String var3 = this.cfg.getString(var2 + ".Loc");
         List var4 = this.cfg.getStringList(var2 + ".Lines");
         if (var3 != null && var4 != null && !var4.isEmpty()) {
            String[] var5 = var3.split(";");
            if (var5.length >= 4) {
               try {
                  HologramManager.Holo var6 = new HologramManager.Holo(
                     var2, var5[0], Double.parseDouble(var5[1]), Double.parseDouble(var5[2]), Double.parseDouble(var5[3]), this.splitPages(var4)
                  );
                  this.holos.put(var2, var6);
                  this.pages.put(var2, 0);
               } catch (NumberFormatException var7) {
               }
            }
         }
      }
   }

   private List<List<String>> splitPages(List<String> var1) {
      ArrayList var2 = new ArrayList();
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         if ("!nextpage!".equalsIgnoreCase(var5)) {
            var2.add(var3);
            var3 = new ArrayList();
         } else {
            var3.add("_".equals(var5) ? "" : var5);
         }
      }

      var2.add(var3);
      return var2;
   }

   public int configuredCount() {
      return this.holos.size();
   }

   public int spawnedCount() {
      return this.spawned.size();
   }

   public int textLineCount() {
      int var1 = 0;

      for (List var3 : this.spawned.values()) {
         var1 += var3.size();
      }

      return var1;
   }

   public void spawnAllAvailable() {
      if (this.plugin.getConfig().getBoolean("holograms.enabled", true)) {
         for (HologramManager.Holo var2 : this.holos.values()) {
            this.spawnIfPossible(var2);
         }
      }
   }

   private void spawnMissingOnly() {
      if (this.plugin.getConfig().getBoolean("holograms.enabled", true)) {
         for (HologramManager.Holo var2 : this.holos.values()) {
            if (!this.spawned.containsKey(var2.name)) {
               this.spawnIfPossible(var2);
            }
         }
      }
   }

   private void spawnForWorld(String var1) {
      if (this.plugin.getConfig().getBoolean("holograms.enabled", true)) {
         for (HologramManager.Holo var3 : this.holos.values()) {
            if (var3.world.equalsIgnoreCase(var1) && !this.spawned.containsKey(var3.name)) {
               this.spawnIfPossible(var3);
            }
         }
      }
   }

   private void spawnIfPossible(HologramManager.Holo var1) {
      World var2 = Bukkit.getWorld(var1.world);
      if (var2 != null && !this.spawned.containsKey(var1.name)) {
         int var3 = this.pages.getOrDefault(var1.name, 0) % var1.pages.size();
         List var4 = var1.pages.get(var3);
         ArrayList var5 = new ArrayList();
         double var6 = this.plugin.getConfig().getDouble("holograms.line-spacing", 0.27);
         double var8 = this.defaultOffset(var1.name);
         double var10 = this.plugin.getConfig().getDouble("holograms.y-offsets." + var1.name, var8);

         for (int var12 = 0; var12 < var4.size(); var12++) {
            double var13 = var1.y + var10 + (var4.size() - 1 - var12) * var6;
            TextDisplay var15 = (TextDisplay)var2.spawn(new Location(var2, var1.x, var13, var1.z), TextDisplay.class);
            SharedChests592.lowerHolo(var1.name, var15);
            var15.setText(this.render((String)var4.get(var12)));
            var15.setBillboard(Billboard.VERTICAL);
            var15.setSeeThrough(this.plugin.getConfig().getBoolean("holograms.see-through", false));
            var15.setShadowed(this.plugin.getConfig().getBoolean("holograms.shadowed", true));
            var15.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            var15.setViewRange((float)this.plugin.getConfig().getDouble("holograms.view-range", 64.0));
            var15.setPersistent(false);
            var5.add(var15);
         }

         this.spawned.put(var1.name, var5);
      }
   }

   private double defaultOffset(String var1) {
      return !"Community_Chest".equals(var1)
            && !"Community_Chest_name".equals(var1)
            && !"portal_farmwelt_Klein".equals(var1)
            && !"portal_farmwelt_Groß".equals(var1)
         ? 0.0
         : -0.25;
   }

   private String render(String var1) {
      var1 = PvpRanks661.render(var1);
      String var2 = var1;

      try {
         var2 = PlaceholderAPI.setPlaceholders(null, var2);
      } catch (Throwable var4) {
      }

      return Settings503.hologram(TPoDCore.color(var2));
   }

   private void updateDynamic() {
      this.ticks += 20L;
      long var1 = this.plugin.getConfig().getLong("holograms.page-change-ticks", 200L);
      long var3 = this.plugin.getConfig().getLong("holograms.update-ticks", 100L);
      boolean var5 = var1 > 0L && this.ticks % var1 == 0L;
      boolean var6 = var3 > 0L && this.ticks % var3 == 0L;
      if (var5 || var6) {
         for (HologramManager.Holo var8 : this.holos.values()) {
            List var9 = this.spawned.get(var8.name);
            if (var9 != null) {
               if (var5 && var8.pages.size() > 1) {
                  int var13 = (this.pages.getOrDefault(var8.name, 0) + 1) % var8.pages.size();
                  this.pages.put(var8.name, var13);
                  this.removeOne(var8.name);
                  this.spawnIfPossible(var8);
               } else if (var6) {
                  int var10 = this.pages.getOrDefault(var8.name, 0) % var8.pages.size();
                  List var11 = var8.pages.get(var10);
                  if (var11.size() != var9.size()) {
                     this.removeOne(var8.name);
                     this.spawnIfPossible(var8);
                  } else {
                     for (int var12 = 0; var12 < var9.size(); var12++) {
                        ((TextDisplay)var9.get(var12)).setText(this.render((String)var11.get(var12)));
                     }
                  }
               }
            }
         }
      }
   }

   private void removeOne(String var1) {
      List var2 = this.spawned.remove(var1);
      if (var2 != null) {
         for (TextDisplay var4 : var2) {
            try {
               var4.remove();
            } catch (Throwable var6) {
            }
         }
      }
   }

   public void removeAll() {
      for (String var2 : new ArrayList<>(this.spawned.keySet())) {
         this.removeOne(var2);
      }
   }

   private static final class Holo {
      final String name;
      final String world;
      final double x;
      final double y;
      final double z;
      final List<List<String>> pages;

      Holo(String var1, String var2, double var3, double var5, double var7, List<List<String>> var9) {
         this.name = var1;
         this.world = var2;
         this.x = var3;
         this.y = var5;
         this.z = var7;
         this.pages = var9;
      }
   }
}
