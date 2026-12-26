package de.maxzwo.tpodcore;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

final class FurnitureSeats613 implements Listener {
   static final Map<UUID, ArmorStand> seats = new HashMap<>();
   static FurnitureSeats613 listener;
   static final Map<UUID, UUID> parents = new HashMap<>();

   static boolean seatType(String var0) {
      return var0.contains("chair")
         || var0.contains("bench")
         || var0.contains("sofa")
         || var0.contains("stool")
         || var0.contains("toilet") && !var0.contains("paper");
   }

   static double seatHeight(String var0) {
      return var0.equals("gaming/gaming_chair")
         ? 0.83125
         : (var0.contains("toilet") ? 0.5 : (var0.contains("sofa") ? 0.45 : (var0.contains("bench") ? 0.5 : 0.55)));
   }

   static boolean binType(String var0) {
      return var0.contains("dustbin") || var0.contains("waste_bin") || var0.contains("trash_can");
   }

   static UUID seatKey(UUID var0, int var1) {
      return var1 == 0 ? var0 : UUID.nameUUIDFromBytes((var0 + "#seat" + var1).getBytes(StandardCharsets.UTF_8));
   }

   static Location seatPoint(Furniture611.Placed var0, int var1) {
      double var2 = Furniture611.scale(Furniture611.catalog.get(var0.type));
      Location var4 = var0.at().clone().add(0.0, seatHeight(var0.type) * var2 + 0.05, 0.0);
      if (var0.type.equals("summer/red_sofa")) {
         double var5 = var1 == 0 ? -1.0 : 0.0;
         double var7 = Math.toRadians(var0.yaw + 180.0F);
         var4.add(var5 * Math.cos(var7) * var2, 0.0, var5 * Math.sin(var7) * var2);
      }

      return var4;
   }

   static boolean use(Player var0, Furniture611.Placed var1) {
      return use(var0, var1, var0.getLocation());
   }

   static boolean use(Player var0, Furniture611.Placed var1, Location var2) {
      if (binType(var1.type)) {
         Features607.open(var0);
         var0.playSound(var0.getLocation(), "block.iron_trapdoor.open", 1.0F, 1.0F);
         return true;
      }

      if (!seatType(var1.type)) {
         return false;
      }

      if (var0.isInsideVehicle()) {
         return true;
      }

      int var3 = var1.type.equals("summer/red_sofa") && seatPoint(var1, 1).distanceSquared(var2) < seatPoint(var1, 0).distanceSquared(var2) ? 1 : 0;
      UUID var4 = seatKey(var1.id, var3);
      ArmorStand var5 = seats.get(var4);
      if (var5 != null && var5.isValid() && !var5.getPassengers().isEmpty()) {
         occupied(var0, (Entity)var5.getPassengers().get(0));
         return true;
      }

      removeSeat(var4);
      Location var6 = seatPoint(var1, var3);
      var5 = (ArmorStand)var6.getWorld().spawn(var6, ArmorStand.class, var0x -> {
         var0x.setVisible(false);
         var0x.setMarker(true);
         var0x.setGravity(false);
         var0x.setInvulnerable(true);
         var0x.setPersistent(false);
         var0x.setSmall(true);
         var0x.addScoreboardTag("tpod_furniture611");
      });
      seats.put(var4, var5);
      parents.put(var4, var1.id);
      if (!var5.addPassenger(var0)) {
         removeSeat(var4);
      }

      return true;
   }

   static void occupied(Player var0, Entity var1) {
      String var2 = var1 instanceof Player var3 ? RankColor446.color(RankResolver314.resolve(var3)) + var3.getName() : "&7" + var1.getName();
      var0.sendActionBar(Pets608.text("&cAuf diesem Stuhl sitzt " + var2 + " &cbereits."));
      SpecialRewards576.no(var0);
   }

   static void removeSeat(UUID var0) {
      parents.remove(var0);
      ArmorStand var1 = seats.remove(var0);
      if (var1 != null) {
         var1.eject();
         var1.remove();
      }
   }

   static void remove(UUID var0) {
      for (UUID var2 : new HashSet<>(seats.keySet())) {
         if (var2.equals(var0) || var0.equals(parents.get(var2))) {
            removeSeat(var2);
         }
      }
   }

   @EventHandler
   public void dismount(EntityDismountEvent var1) {
      if (var1.getDismounted() instanceof ArmorStand var2 && seats.containsValue(var2)) {
         if (Furniture611.plugin != null && Furniture611.plugin.isEnabled()) {
            Bukkit.getScheduler().runTask(Furniture611.plugin, () -> {
               if (var2.getPassengers().isEmpty()) {
                  for (Entry var2x : new ArrayList<>(seats.entrySet())) {
                     if (((ArmorStand)var2x.getValue()).equals(var2)) {
                        removeSeat((UUID)var2x.getKey());
                     }
                  }
               }
            });
         }
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      for (Entry var3 : new ArrayList<>(seats.entrySet())) {
         if (((ArmorStand)var3.getValue()).getPassengers().contains(var1.getPlayer())) {
            removeSeat((UUID)var3.getKey());
         }
      }
   }

   static void install(JavaPlugin var0) {
      listener = new FurnitureSeats613();
      Bukkit.getPluginManager().registerEvents(listener, var0);
   }

   static void close() {
      for (UUID var1 : new HashSet<>(seats.keySet())) {
         removeSeat(var1);
      }

      parents.clear();
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
   }
}
