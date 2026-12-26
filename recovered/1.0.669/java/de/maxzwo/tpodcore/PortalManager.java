package de.maxzwo.tpodcore;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class PortalManager implements Listener {
   private final TPoDCore plugin;
   private final File file;
   private YamlConfiguration cfg;
   private final List<PortalManager.Portal> portals = new ArrayList<>();
   private final Map<UUID, Long> cooldown = new HashMap<>();

   public PortalManager(TPoDCore var1) {
      this.plugin = var1;
      this.file = new File(var1.getDataFolder(), "portals.yml");
      this.reload();
   }

   public void start() {
      Bukkit.getPluginManager().registerEvents(this, this.plugin);
      long var1 = Math.max(5L, this.plugin.getConfig().getLong("portals.particle-interval-ticks", 10L));
      Bukkit.getScheduler().runTaskTimer(this.plugin, this::particles, var1, var1);
   }

   public void reload() {
      this.cfg = YamlConfiguration.loadConfiguration(this.file);
      this.portals.clear();

      for (String var2 : this.cfg.getKeys(false)) {
         ConfigurationSection var3 = this.cfg.getConfigurationSection(var2);
         if (var3 != null) {
            for (String var5 : var3.getKeys(false)) {
               String var6 = var2 + "." + var5;
               String var7 = this.cfg.getString(var6 + ".Loc");
               if (var7 != null) {
                  String[] var8 = var7.split(":");
                  if (var8.length == 6) {
                     try {
                        double var9 = Double.parseDouble(var8[0]);
                        double var11 = Double.parseDouble(var8[1]);
                        double var13 = Double.parseDouble(var8[2]);
                        double var15 = Double.parseDouble(var8[3]);
                        double var17 = Double.parseDouble(var8[4]);
                        double var19 = Double.parseDouble(var8[5]);
                        String var21 = this.cfg.getString(var6 + ".color", "#FFFFFF");
                        int var22 = Integer.parseInt(var21.replace("#", ""), 16);
                        int var23 = this.cfg.getInt(var6 + ".particleAmount", 20);
                        boolean var24 = this.cfg.getBoolean(var6 + ".requiresPerm", true);
                        List var25 = this.cfg.getStringList(var6 + ".commands");
                        String var26 = this.cfg.getString(var6 + ".teleport", "");
                        this.portals
                           .add(
                              new PortalManager.Portal(
                                 var2,
                                 var5,
                                 Math.min(var9, var15),
                                 Math.max(var9, var15),
                                 Math.min(var11, var17),
                                 Math.max(var11, var17),
                                 Math.min(var13, var19),
                                 Math.max(var13, var19),
                                 var22,
                                 var23,
                                 var24,
                                 var25 == null ? List.of() : var25,
                                 var26
                              )
                           );
                     } catch (Throwable var27) {
                        this.plugin.getLogger().warning("Portal '" + var6 + "' konnte nicht geladen werden: " + var27.getMessage());
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onMove(PlayerMoveEvent var1) {
      if (this.plugin.getConfig().getBoolean("portals.enabled", true)) {
         Location var2 = var1.getTo();
         if (var2 != null && var2.getWorld() != null) {
            Player var3 = var1.getPlayer();

            for (PortalManager.Portal var5 : this.portals) {
               if (var5.world.equalsIgnoreCase(var2.getWorld().getName()) && var5.contains(var2)) {
                  long var6 = System.currentTimeMillis();
                  long var8 = this.plugin.getConfig().getLong("portals.trigger-cooldown-ms", 1200L);
                  if (var6 - this.cooldown.getOrDefault(var3.getUniqueId(), 0L) < var8) {
                     return;
                  }

                  this.cooldown.put(var3.getUniqueId(), var6);
                  if (var5.requiresPerm && !this.hasPermission(var3, var5.name)) {
                     var3.sendMessage(FriendChat482.string(var3, this.plugin.msg("portal-no-permission")));
                     return;
                  }

                  this.activate(var3, var5);
                  return;
               }
            }
         }
      }
   }

   private boolean hasPermission(Player var1, String var2) {
      String var3 = var2.toLowerCase(Locale.ROOT);
      return var1.hasPermission("tpodcore.portal." + var3) || var1.hasPermission("cmi.command.portal." + var3) || var1.hasPermission("tpodcore.portal.*");
   }

   private void activate(Player var1, PortalManager.Portal var2) {
      if (var2.teleport != null && !var2.teleport.isBlank()) {
         String[] var3 = var2.teleport.split(";");
         if (var3.length >= 6) {
            World var4 = Bukkit.getWorld(var3[0]);
            if (var4 != null) {
               try {
                  var1.teleport(
                     new Location(
                        var4,
                        Double.parseDouble(var3[1]),
                        Double.parseDouble(var3[2]),
                        Double.parseDouble(var3[3]),
                        Float.parseFloat(var3[4]),
                        Float.parseFloat(var3[5])
                     )
                  );
               } catch (NumberFormatException var6) {
               }
            }
         }
      }

      for (String var8 : var2.commands) {
         if (var8 != null && !var8.isBlank()) {
            var1.performCommand(var8.startsWith("/") ? var8.substring(1) : var8);
         }
      }
   }

   private void particles() {
      if (this.plugin.getConfig().getBoolean("portals.enabled", true)) {
         for (PortalManager.Portal var2 : this.portals) {
            World var3 = Bukkit.getWorld(var2.world);
            if (var3 != null) {
               DustOptions var4 = new DustOptions(Color.fromRGB(var2.rgb), 1.0F);
               int var5 = Math.max(4, var2.particleAmount);
               double var6 = var2.minX - 0.5;
               double var8 = var2.maxX + 0.5;
               double var10 = var2.minY - 0.5;
               double var12 = var2.maxY + 0.5;
               double var14 = var2.minZ - 0.5;
               double var16 = var2.maxZ + 0.5;

               for (int var18 = 0; var18 < var5; var18++) {
                  double var19 = var5 <= 1 ? 0.0 : (double)var18 / (var5 - 1);
                  int var21 = var18 % 4;
                  double var22;
                  double var24;
                  double var26;
                  if (var21 == 0) {
                     var22 = var6 + (var8 - var6) * var19;
                     var24 = var14;
                     var26 = var10 + (var12 - var10) * var19;
                  } else if (var21 == 1) {
                     var22 = var8;
                     var24 = var14 + (var16 - var14) * var19;
                     var26 = var10 + (var12 - var10) * (1.0 - var19);
                  } else if (var21 == 2) {
                     var22 = var8 - (var8 - var6) * var19;
                     var24 = var16;
                     var26 = var10 + (var12 - var10) * var19;
                  } else {
                     var22 = var6;
                     var24 = var16 - (var16 - var14) * var19;
                     var26 = var10 + (var12 - var10) * (1.0 - var19);
                  }

                  try {
                     var3.spawnParticle(Particle.DUST, new Location(var3, var22 + 0.5, var26 + 0.5, var24 + 0.5), 1, 0.0, 0.0, 0.0, 0.0, var4);
                  } catch (Throwable var29) {
                  }
               }
            }
         }
      }
   }

   public int count() {
      return this.portals.size();
   }

   private record Portal(
      String world,
      String name,
      double minX,
      double maxX,
      double minY,
      double maxY,
      double minZ,
      double maxZ,
      int rgb,
      int particleAmount,
      boolean requiresPerm,
      List<String> commands,
      String teleport
   ) {
      boolean contains(Location var1) {
         double var2 = var1.getX();
         double var4 = var1.getY();
         double var6 = var1.getZ();
         return var2 >= this.minX && var2 < this.maxX + 1.0 && var4 >= this.minY && var4 < this.maxY + 1.0 && var6 >= this.minZ && var6 < this.maxZ + 1.0;
      }
   }
}
