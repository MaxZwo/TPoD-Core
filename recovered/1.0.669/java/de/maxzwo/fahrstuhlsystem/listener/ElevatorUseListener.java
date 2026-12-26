package de.maxzwo.fahrstuhlsystem.listener;

import de.maxzwo.tpodcore.TPoDCore334;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class ElevatorUseListener implements Listener {
   private final TPoDCore334 plugin;
   private final Map<UUID, Long> localCooldown = new HashMap<>();

   public ElevatorUseListener(TPoDCore334 var1) {
      this.plugin = var1;
   }

   @EventHandler
   public void onMove(PlayerMoveEvent var1) {
      if (var1.getTo() != null && var1.getFrom() != null) {
         Player var2 = var1.getPlayer();
         if (var2.hasPermission("fahrstuhl.use") && !this.isCoolingDown(var2)) {
            Location var3 = this.getPressedPlate(var2);
            if (var3 != null) {
               if (var1.getTo().getY() > var1.getFrom().getY() + 0.01 && var2.getVelocity().getY() > 0.1) {
                  Location var4 = this.findAbove(var3);
                  if (var4 != null) {
                     this.useElevator(var2, var4, true);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onSneak(PlayerToggleSneakEvent var1) {
      if (var1.isSneaking()) {
         Player var2 = var1.getPlayer();
         if (var2.hasPermission("fahrstuhl.use") && !this.isCoolingDown(var2)) {
            Location var3 = this.getPressedPlate(var2);
            if (var3 != null) {
               Location var4 = this.findBelow(var3);
               if (var4 != null) {
                  this.useElevator(var2, var4, false);
               }
            }
         }
      }
   }

   private boolean isCoolingDown(Player var1) {
      return System.currentTimeMillis() < this.localCooldown.getOrDefault(var1.getUniqueId(), 0L);
   }

   private void startCooldown(Player var1) {
      this.localCooldown.put(var1.getUniqueId(), System.currentTimeMillis() + 180L);
   }

   private Location getPressedPlate(Player var1) {
      Location var2 = var1.getLocation();
      double[] var3 = new double[]{0.0, 0.04, 0.08, 0.12, 0.18, 0.24, 0.32, 0.42, 0.55, 0.7, 0.9, 1.05};

      for (double var7 : var3) {
         Block var9 = var2.clone().subtract(0.0, var7, 0.0).getBlock();
         if (var9.getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE && var9.getBlockPower() > 0) {
            return var9.getLocation();
         }
      }

      return null;
   }

   private Location findAbove(Location var1) {
      int var2 = this.plugin.getConfig().getInt("fahrstuhl-system.settings.max-distance", 50);

      for (int var3 = 1; var3 <= var2; var3++) {
         Location var4 = var1.clone().add(0.0, var3, 0.0);
         if (var4.getBlock().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
            return var4;
         }
      }

      return null;
   }

   private Location findBelow(Location var1) {
      int var2 = this.plugin.getConfig().getInt("fahrstuhl-system.settings.max-distance", 50);

      for (int var3 = 1; var3 <= var2; var3++) {
         Location var4 = var1.clone().add(0.0, -var3, 0.0);
         if (var4.getBlock().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
            return var4;
         }
      }

      return null;
   }

   private static String color(String var0) {
      return ChatColor.translateAlternateColorCodes('&', var0);
   }

   private void useElevator(Player var1, Location var2, boolean var3) {
      Location var4 = var2.clone().add(0.5, 0.1, 0.5);
      var4.setYaw(var1.getLocation().getYaw());
      var4.setPitch(var1.getLocation().getPitch());
      String var5 = this.plugin.getConfig().getString(var3 ? "fahrstuhl-system.titles.up" : "fahrstuhl-system.titles.down", var3 ? "&a&l▲" : "&c&l▼");
      String var6 = this.plugin.getConfig().getString("fahrstuhl-system.titles.use-subtitle", "&7&oAufzug benutzt...");
      var1.teleport(var4);
      this.startCooldown(var1);
      var1.sendTitle(color(var5), color(var6), 0, 14, 4);
      this.playElevatorSound(var1, var3);
   }

   private void playElevatorSound(Player var1, boolean var2) {
      if (this.plugin.getConfig().getBoolean("fahrstuhl-system.sounds.enabled", true)) {
         float var3 = (float)this.plugin.getConfig().getDouble("fahrstuhl-system.sounds.volume", 1.0);

         try {
            var1.playSound(var1.getLocation(), Sound.valueOf("ENTITY_BAT_TAKEOFF"), var3, 1.3F);
         } catch (Throwable var4) {
         }
      }
   }

   @EventHandler
   public void onElevatorPlateBreak(BlockBreakEvent var1) {
      Block var2 = var1.getBlock();
      if (var2.getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
         this.plugin.getElevatorManager().removeElevatorAt(var2.getLocation());
      }
   }
}
