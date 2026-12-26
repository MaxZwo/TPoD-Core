package de.maxzwo.tpodcore;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected.Half;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

final class Sit614 implements Listener {
   static JavaPlugin plugin;
   static Sit614 listener;
   static final Map<UUID, ArmorStand> seats = new HashMap<>();

   static boolean allowed(Player var0) {
      return var0.hasPermission("tpod.sit") || PlayerSystems479.rank(var0) >= 1;
   }

   static boolean supported(Player var0) {
      RayTraceResult var1 = var0.getWorld()
         .rayTraceBlocks(var0.getLocation().clone().add(0.0, 0.1, 0.0), new Vector(0, -1, 0), 0.32, FluidCollisionMode.NEVER, true);
      return var1 != null && Math.abs(var0.getLocation().getY() - var1.getHitPosition().getY()) < 0.18;
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void seatSpawn(EntitySpawnEvent var1) {
      if (var1.getEntity().getScoreboardTags().contains("tpod_sit614")) {
         var1.setCancelled(false);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void seatMount(EntityMountEvent var1) {
      if (var1.getMount().getScoreboardTags().contains("tpod_sit614")
         && var1.getEntity() instanceof Player var2
         && seats.get(var2.getUniqueId()) == var1.getMount()) {
         var1.setCancelled(false);
      }
   }

   static boolean sit(Player var0, Location var1) {
      if (!var0.isInsideVehicle() && !var0.isSwimming() && !var0.isGliding()) {
         for (ArmorStand var3 : seats.values()) {
            if (var3.getWorld().equals(var1.getWorld()) && var3.getLocation().distanceSquared(var1) < 0.25) {
               return false;
            }
         }

         if (var0.isFlying()) {
            var0.setFlying(false);
         }

         clear(var0.getUniqueId());
         ArmorStand var4 = (ArmorStand)var1.getWorld().spawn(var1, ArmorStand.class, var0x -> {
            var0x.setVisible(false);
            var0x.setSmall(true);
            var0x.setMarker(true);
            var0x.setGravity(false);
            var0x.setInvulnerable(true);
            var0x.setPersistent(false);
            var0x.addScoreboardTag("tpod_sit614");
         });
         seats.put(var0.getUniqueId(), var4);
         if (var4.isValid() && var4.addPassenger(var0)) {
            return true;
         }

         seats.remove(var0.getUniqueId());
         var4.remove();
         return false;
      } else {
         return false;
      }
   }

   static Location stairSeat(Block var0, Stairs var1) {
      BlockFace var2 = var1.getFacing().getOppositeFace();
      Location var3 = var0.getLocation().add(0.5 + var2.getModX() * 0.16, 0.55, 0.5 + var2.getModZ() * 0.16);

      var3.setYaw(switch (var2) {
         case NORTH -> 180.0F;
         case SOUTH -> 0.0F;
         case EAST -> -90.0F;
         default -> 90.0F;
      });
      return var3;
   }

   static void clear(UUID var0) {
      ArmorStand var1 = seats.remove(var0);
      if (var1 != null) {
         var1.eject();
         var1.remove();
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void stairs(PlayerInteractEvent var1) {
      if (var1.getHand() == EquipmentSlot.HAND
         && var1.getAction() == Action.RIGHT_CLICK_BLOCK
         && !var1.getPlayer().isSneaking()
         && (var1.getItem() == null || var1.getItem().getType().isAir())) {
         Block var2 = var1.getClickedBlock();
         if (var2.getBlockData() instanceof Stairs var3 && var3.getHalf() == Half.BOTTOM && var2.getRelative(BlockFace.UP).isPassable()) {
            Player var6 = var1.getPlayer();
            Location var5 = stairSeat(var2, var3);
            if (!(var6.getLocation().distanceSquared(var5) > 9.0)) {
               if (sit(var6, var5)) {
                  var1.setCancelled(true);
               }
            }
         }
      }
   }

   @EventHandler
   public void dismount(EntityDismountEvent var1) {
      if (var1.getEntity() instanceof Player var2 && seats.get(var2.getUniqueId()) == var1.getDismounted()) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            if (seats.get(var2.getUniqueId()) == var1.getDismounted()) {
               clear(var2.getUniqueId());
            }
         });
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      clear(var1.getPlayer().getUniqueId());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void teleport(PlayerTeleportEvent var1) {
      clear(var1.getPlayer().getUniqueId());
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      CommandVisibility615.install(var0);
      listener = new Sit614();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      PluginCommand var1 = var0.getCommand("sit");
      var1.setExecutor((var0x, var1x, var2, var3) -> {
         if (var0x instanceof Player var4) {
            if (!allowed(var4)) {
               var4.sendMessage(SpecialRewards576.text("&cDu kannst /sit ab dem Hero-Rang benutzen."));
               SpecialRewards576.no(var4);
               return true;
            }

            if (!supported(var4)) {
               var4.sendMessage(SpecialRewards576.text("&cDu kannst dich in der Luft nicht hinsetzen!"));
               SpecialRewards576.no(var4);
               return true;
            }

            Location var5 = var4.getLocation().clone();
            if (!sit(var4, var5.add(0.0, 0.05, 0.0))) {
               var4.sendMessage(SpecialRewards576.text("&cDu kannst dich hier nicht hinsetzen!"));
               SpecialRewards576.no(var4);
            }

            return true;
         } else {
            return true;
         }
      });
      var1.setTabCompleter((var0x, var1x, var2, var3) -> List.of());
      Bukkit.getCommandMap().getKnownCommands().put("sit", var1);
      var0.getConfig().set("rank-benefits.commands.sit.minimum-rank", "hero");
      var0.getConfig().set("rank-benefits.commands.sit.command", "/sit");
      var0.getConfig().set("rank-benefits.commands.sit.description", "Setze dich auf einen festen Block.");
      var0.getConfig().set("rank-benefits.commands.sit.prepared-only", false);
      var0.saveConfig();
   }

   static void close() {
      for (UUID var1 : new HashSet<>(seats.keySet())) {
         clear(var1);
      }

      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
   }
}
