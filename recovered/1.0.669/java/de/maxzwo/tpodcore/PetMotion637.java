package de.maxzwo.tpodcore;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

final class PetMotion637 {
   static void configure(Mob var0) {
      AttributeInstance var1 = var0.getAttribute(Attribute.MOVEMENT_SPEED);
      if (var1 != null) {
         var1.setBaseValue(0.2);
      }

      AttributeInstance var2 = var0.getAttribute(Attribute.FLYING_SPEED);
      if (var2 != null) {
         var2.setBaseValue(0.1);
      }

      if (var0 instanceof Chicken var3) {
         var3.setAdult();
         var3.setAgeLock(true);
         var3.setEggLayTime(Integer.MAX_VALUE);
      }
   }

   static float turn(float var0, float var1) {
      float var2 = (float)Math.IEEEremainder(var1 - var0, 360.0);
      return Math.abs(var2) < 0.6 ? var0 : var0 + Math.max(-6.0F, Math.min(6.0F, var2));
   }

   static boolean outside(Location var0, Location var1, double var2) {
      return var0.getWorld() != var1.getWorld()
         || Math.abs(var0.getX() - var1.getX()) > var2
         || Math.abs(var0.getY() - var1.getY()) > var2
         || Math.abs(var0.getZ() - var1.getZ()) > var2;
   }

   static Location flightPoint(Player var0) {
      return flightPoint(var0, var0.getLocation().clone().add(0.0, 0.8, 0.0));
   }

   static Location flightPoint(Player var0, Location var1) {
      for (int var2 = 0; var2 < 20; var2++) {
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         double var4 = var3.nextDouble(Math.PI * 2);
         double var6 = var3.nextDouble(1.0, 2.5);
         Location var8 = var1.clone().add(Math.cos(var4) * var6, var3.nextDouble(-0.45, 0.45), Math.sin(var4) * var6);
         if (!outside(var8, var0.getLocation(), 6.0)
            && !(var8.getY() < var8.getWorld().getMinHeight() + 1)
            && !(var8.getY() > var8.getWorld().getMaxHeight() - 2)
            && var8.getWorld().isChunkLoaded(var8.getBlockX() >> 4, var8.getBlockZ() >> 4)
            && var8.getBlock().isPassable()
            && var8.clone().add(0.0, 0.8, 0.0).getBlock().isPassable()) {
            return var8;
         }
      }

      return var1.clone();
   }

   static Location groundPoint(Player var0, Location var1) {
      for (int var2 = 0; var2 < 12; var2++) {
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         double var4 = var3.nextDouble(Math.PI * 2);
         double var6 = var3.nextDouble(1.0, 2.5);
         Location var8 = var1.clone().add(Math.cos(var4) * var6, 0.0, Math.sin(var4) * var6);
         if (var8.getWorld().isChunkLoaded(var8.getBlockX() >> 4, var8.getBlockZ() >> 4)) {
            var8 = PetVisual608.ground(var0, var8);
            if (!(var8.distanceSquared(var0.getLocation()) > 36.0)
               && !(Math.abs(var8.getY() - var1.getY()) > 1.1)
               && PetVisual608.hasFloor(var8)
               && var8.getBlock().isPassable()
               && var8.clone().add(0.0, 0.8, 0.0).getBlock().isPassable()) {
               return var8;
            }
         }
      }

      return var1.clone();
   }

   static void hold(PetVisual608.Body var0) {
      if (var0.navigator != null) {
         var0.navigator.setAI(var0.navigator.hasGravity());
         var0.navigator.getPathfinder().stopPathfinding();
         Vector var1 = var0.navigator.getVelocity();
         var1.setX(0).setZ(0);
         if (!var0.navigator.hasGravity()) {
            var1.setY(0);
         }

         var0.navigator.setVelocity(var1);
      }
   }

   static boolean followState(boolean var0, double var1) {
      return var0 ? var1 > 9.0 : var1 > 36.0;
   }

   static boolean refreshFollow(PetVisual608.Body var0, Location var1, long var2) {
      return var0.anchor == null
         || var2 >= var0.nextThink
            && (var0.followOwner == null || var0.followOwner.getWorld() != var1.getWorld() || var0.followOwner.distanceSquared(var1) > 0.64);
   }

   static void rest(PetVisual608.Body var0, int var1, int var2) {
      long var3 = PetVisual608.time;
      var0.pausedUntil = var3 + ThreadLocalRandom.current().nextInt(var1, var2 + 1);
      var0.nextThink = var0.pausedUntil;
      var0.walkUntil = 0L;
      var0.anchor = null;
      var0.followOwner = null;
      var0.following = false;
      var0.stalledSince = 0L;
      var0.nextLook = var3 + 30L + ThreadLocalRandom.current().nextInt(50);
      var0.lookYaw = PetView651.logicalYaw(var0);
      hold(var0);
   }

   static Location look(PetVisual608.Body var0, Location var1) {
      if (PetVisual608.time >= var0.nextLook) {
         var0.lookYaw = PetView651.logicalYaw(var0) + ThreadLocalRandom.current().nextFloat(-35.0F, 35.0F);
         var0.nextLook = PetVisual608.time + 60L + ThreadLocalRandom.current().nextInt(80);
      }

      var1.setYaw(var0.lookYaw);
      return var1;
   }

   static Location wander(Player var0, PetVisual608.Body var1) {
      if (var1.navigator != null && var1.navigator.isValid()) {
         Location var2 = var1.navigator.getLocation();
         if (!var1.navigator.getPassengers().isEmpty()) {
            var1.navigator.setAI(true);
            return var2;
         }

         boolean var3 = Pets608.pets.get(var1.id).flying();
         long var4 = PetVisual608.time;
         double var6 = var2.distanceSquared(var0.getLocation());
         if (var6 > 196.0) {
            Location var10 = var3 ? var0.getLocation().clone().add(0.0, PetVisual608.hover(var1.id), 0.0) : PetVisual608.followPoint(var0, false);
            var10.setYaw(PetView651.logicalYaw(var1));
            if (var3 || PetVisual608.hasFloor(var10)) {
               var1.navigator.teleport(var10);
            }

            rest(var1, 80, 140);
            return var1.navigator.getLocation();
         } else {
            if (var4 < var1.retryUntil) {
               hold(var1);
               return look(var1, var2);
            }

            boolean var8 = followState(var1.following, var6);
            if (var1.following && !var8) {
               rest(var1, 80, 160);
               return look(var1, var2);
            }

            if (var8 && !var1.following) {
               var1.anchor = null;
               var1.pausedUntil = 0L;
               var1.nextThink = var4;
               var1.stalledSince = 0L;
            }

            var1.following = var8;
            if (var4 < var1.pausedUntil && !var8) {
               hold(var1);
               return look(var1, var2);
            }

            if (var8 && var4 < var1.pausedUntil) {
               var1.pausedUntil = 0L;
               var1.anchor = null;
            }

            if (var8 || var1.anchor == null || !(var2.distanceSquared(var1.anchor) < 0.16) && (var1.walkUntil <= 0L || var4 < var1.walkUntil)) {
               var1.navigator.setAI(true);
               if (var8 ? refreshFollow(var1, var0.getLocation(), var4) : var1.anchor == null) {
                  var1.anchor = var8
                     ? (var3 ? var0.getLocation().clone().add(0.0, PetVisual608.hover(var1.id), 0.0) : PetVisual608.followPoint(var0, false))
                     : (var3 ? flightPoint(var0, var2) : groundPoint(var0, var2));
                  var1.followOwner = var8 ? var0.getLocation().clone() : null;
                  var1.walkUntil = var8 ? 0L : var4 + 30L + ThreadLocalRandom.current().nextInt(36);
                  var1.nextThink = var4 + 12L;
                  if (var2.distanceSquared(var1.anchor) < 0.25 || !var1.navigator.getPathfinder().moveTo(var1.anchor, 0.65)) {
                     rest(var1, 80, 160);
                     var1.retryUntil = var4 + 40L;
                     return look(var1, var2);
                  }
               }

               if (!var1.navigator.getPathfinder().hasPath()) {
                  rest(var1, 80, 160);
                  var1.retryUntil = var4 + 40L;
                  return look(var1, var2);
               }

               if (var1.previous != null && var1.previous.getWorld() == var2.getWorld()) {
                  Vector var9 = var2.toVector().subtract(var1.previous.toVector());
                  if (var9.getX() * var9.getX() + var9.getZ() * var9.getZ() > 1.0E-4) {
                     var2.setYaw((float)Math.toDegrees(Math.atan2(-var9.getX(), var9.getZ())));
                     var1.stalledSince = 0L;
                  } else if (var1.stalledSince == 0L) {
                     var1.stalledSince = var4;
                  } else {
                     if (var4 - var1.stalledSince > 40L) {
                        rest(var1, 80, 160);
                        return look(var1, var2);
                     }

                     var2.setYaw(PetView651.logicalYaw(var1));
                  }
               }

               return var2;
            } else {
               rest(var1, 80, 180);
               return look(var1, var2);
            }
         }
      } else {
         return PetVisual608.fallback(var0, var1, var1.item.getLocation());
      }
   }

   static double gain(PetVisual608.Body var0, int var1) {
      if (var0.id.equals("mini_monty") && var1 >= 2) {
         double var2 = (PetVisual608.time - var0.started) / 20.0 % 12.0;
         return var2 < 2.5 ? Math.sin(Math.PI * var2 / 2.5) : 0.0;
      } else {
         return 1.0;
      }
   }

   static void tracks(PetVisual608.Body var0) {
      if (var0.id.equals("robo_mixel")) {
         int var1 = var0.walkWeight > 0.15 ? Math.floorMod((int)Math.floor(var0.walkPhase * 2.0), 8) : 0;
         String var2 = "tpod/pet_tracks/robo_mixel/" + var1;
         ItemStack var3 = var0.item.getItemStack();
         if (!var3.hasItemMeta() || !NamespacedKey.minecraft(var2).equals(var3.getItemMeta().getItemModel())) {
            ItemMeta var4 = var3.getItemMeta();
            var4.setItemModel(NamespacedKey.minecraft(var2));
            var3.setItemMeta(var4);
            var0.item.setItemStack(var3);
         }
      }
   }
}
