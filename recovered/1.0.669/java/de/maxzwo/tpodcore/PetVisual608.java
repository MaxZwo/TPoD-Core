package de.maxzwo.tpodcore;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.Pair;
import com.comphenix.protocol.wrappers.EnumWrappers.ItemSlot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.Allay;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class PetVisual608 implements Listener {
   static JavaPlugin plugin;
   static PetVisual608 listener;
   static PacketAdapter equipment;
   static long time;
   static final Map<UUID, PetVisual608.Body> followers = new HashMap<>();
   static final Map<UUID, PetVisual608.Body> previews = new HashMap<>();
   static final Map<UUID, PetVisual608.Morph> morphs = new ConcurrentHashMap<>();
   static final Map<Integer, UUID> hiddenEquipment = new ConcurrentHashMap<>();

   static void install(JavaPlugin var0) {
      plugin = var0;
      listener = new PetVisual608();
      Bukkit.getPluginManager().registerEvents(listener, var0);
      if (Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
         equipment = new PacketAdapter(var0, ListenerPriority.HIGHEST, Server.ENTITY_EQUIPMENT) {
            public void onPacketSending(PacketEvent var1) {
               Integer var2 = (Integer)var1.getPacket().getIntegers().readSafely(0);
               if (var2 != null && PetVisual608.hiddenEquipment.containsKey(var2)) {
                  try {
                     List var3 = (List)var1.getPacket().getSlotStackPairLists().readSafely(0);
                     if (var3 == null) {
                        return;
                     }

                     PacketContainer var4 = var1.getPacket().shallowClone();
                     ArrayList var5 = new ArrayList();

                     for (Pair var7 : var3) {
                        var5.add(new Pair((ItemSlot)var7.getFirst(), new ItemStack(Material.AIR)));
                     }

                     var4.getSlotStackPairLists().write(0, var5);
                     var1.setPacket(var4);
                  } catch (Exception var8) {
                     this.plugin.getLogger().warning("Haustier-Verwandlung: Ausrüstungspaket konnte nicht angepasst werden.");
                  }
               }
            }
         };
         ProtocolLibrary.getProtocolManager().addPacketListener(equipment);
      }

      for (Player var2 : Bukkit.getOnlinePlayers()) {
         recoverMarker(var2);
      }
   }

   static float defaultHeight(String var0) {
      return switch (var0) {
         case "mini_me" -> 0.85F;
         case "mini_monty" -> 0.85F;
         case "dr_eye" -> 0.9F;
         case "professor_nose" -> 1.05F;
         case "pixi" -> 0.85F;
         case "mr_blop" -> 0.65F;
         case "olaf" -> 1.1F;
         case "flying_jack" -> 1.2F;
         case "robo_mixel" -> 0.7F;
         case "easter_rabbit" -> 1.0F;
         case "sarina", "bellatrix" -> 1.0F;
         case "baron_break_wood" -> 1.55F;
         case "rudolf" -> 2.25F;
         case "tico" -> 0.45F;
         case "diego" -> 0.32F;
         case "honey" -> 0.7F;
         case "big_foot" -> 1.5F;
         case "krampus" -> 1.6F;
         case "spooky" -> 0.7F;
         case "grinchy" -> 1.0F;
         case "sky" -> 1.15F;
         case "dragon" -> 1.7F;
         case "cake" -> 0.85F;
         case "swan" -> 1.05F;
         case "ignar" -> 3.1F;
         case "pinata" -> 1.2F;
         case "lion" -> 1.5F;
         case "crab", "crab_scifi" -> 0.32F;
         case "lich_king" -> 3.0F;
         case "cassandra" -> 0.6F;
         case "ginger_bread" -> 0.85F;
         case "calestia" -> 1.85F;
         case "loot_goblin" -> 1.2F;
         case "t_rex" -> 1.2F;
         default -> 1.0F;
      };
   }

   static float previousHeight(String var0) {
      return switch (var0) {
         case "mini_me" -> 0.85F;
         case "mini_monty" -> 0.85F;
         case "ignar" -> 2.6F;
         case "krampus", "lich_king" -> 2.1F;
         case "dragon" -> 1.5F;
         case "rudolf" -> 1.6F;
         case "diego", "honey" -> 0.55F;
         case "crab", "crab_scifi" -> 0.38F;
         case "dr_eye", "pixi", "flying_jack", "spooky", "cassandra" -> 0.7F;
         default -> 1.05F;
      };
   }

   static void migrateProfiles() {
      if (!Pets608.cfg.getBoolean("profiles637", false)) {
         for (Entry var1 : Map.of(
               "big_foot",
               new double[]{3.0, 1.5},
               "krampus",
               new double[]{3.1, 1.6},
               "diego",
               new double[]{0.4, 0.32},
               "cake",
               new double[]{0.7, 0.85},
               "lion",
               new double[]{1.8, 1.5},
               "sky",
               new double[]{1.5, 1.15}
            )
            .entrySet()) {
            String var2 = "models." + (String)var1.getKey() + ".height";
            if (!Pets608.cfg.contains(var2) || Math.abs(Pets608.cfg.getDouble(var2) - ((double[])var1.getValue())[0]) < 0.001) {
               Pets608.cfg.set(var2, ((double[])var1.getValue())[1]);
            }
         }

         Pets608.cfg.set("profiles637", true);
      }

      if (!Pets608.cfg.getBoolean("mr-blop-scale-626", false)) {
         if (Math.abs(Pets608.cfg.getDouble("models.mr_blop.height", 0.55) - 0.55) < 0.001) {
            Pets608.cfg.set("models.mr_blop.height", 0.65);
         }

         Pets608.cfg.set("mr-blop-scale-626", true);
      }

      if (Pets608.cfg.getInt("motion-profile-version", 0) < 626) {
         if (Math.abs(Pets608.cfg.getDouble("models.calestia.height", 2.1) - 2.1) < 0.001) {
            Pets608.cfg.set("models.calestia.height", 1.85);
         }

         Pets608.cfg.set("motion-profile-version", 626);
      }

      if (Pets608.cfg.getInt("reference-profile-version", 0) < 621) {
         String var5 = "models.loot_goblin.height";
         if (Math.abs(Pets608.cfg.getDouble(var5, 1.85) - 1.85) < 0.001) {
            Pets608.cfg.set(var5, 1.2);
         }
      }

      if (Pets608.cfg.getInt("reference-profile-version", 0) < 620) {
         double var6 = Pets608.cfg.getDouble("models.mini_me.height", 1.05);
         if (Math.abs(var6 - 1.05) < 0.001) {
            Pets608.cfg.set("models.mini_me.height", 0.85);
         }
      }

      if (Pets608.cfg.getInt("reference-profile-version", 0) >= 620) {
         Pets608.cfg.set("reference-profile-version", 621);
      } else {
         for (Pets608.Pet var8 : Pets608.pets.values()) {
            String var9 = "models." + var8.id() + ".height";
            double var3 = Pets608.cfg.getDouble(var9, previousHeight(var8.id()));
            if (!Pets608.cfg.contains(var9)
               || Math.abs(var3 - previousHeight(var8.id())) < 0.001
               || var8.id().equals("mini_monty") && Math.abs(var3 - 1.35) < 0.001) {
               Pets608.cfg.set(var9, (double)defaultHeight(var8.id()));
            }
         }

         Pets608.cfg.set("reference-profile-version", 621);
      }
   }

   static float scale(Pets608.Pet var0, boolean var1) {
      float var2 = var1 ? (var0.id().equals("ignar") ? 1.3F : (var0.flying() ? 0.65F : 1.0F)) : defaultHeight(var0.id());
      var2 = (float)Math.max(0.15, Math.min(5.0, Pets608.cfg.getDouble("models." + var0.id() + "." + (var1 ? "morph-height" : "height"), var2)));
      return var2 * 16.0F / var0.height();
   }

   static float hover(String var0) {
      return switch (var0) {
         case "baron_break_wood" -> 1.4F;
         case "tico" -> 1.0F;
         case "sarina", "bellatrix" -> 0.65F;
         case "dr_eye", "flying_jack", "spooky", "dragon", "cassandra" -> 0.8F;
         default -> 0.7F;
      };
   }

   static PetVisual608.Body create(Player var0, String var1, Location var2, boolean var3, boolean var4) {
      return create(var0, var1, var2, var3, var4, "");
   }

   static PetVisual608.Body create(Player var0, String var1, Location var2, boolean var3, boolean var4, String var5) {
      Pets608.Pet var6 = PetSkins609.spec(var0.getUniqueId(), var1, var5);
      PetVisual608.Body var7 = new PetVisual608.Body();
      var7.id = var1;
      var7.started = time;
      var7.nextThink = time + 36L;
      var7.skin = PetSkins609.variant(var0.getUniqueId(), var1, var5);
      var7.anchor = var2.clone();
      var7.morph = var3;
      var7.preview = var4;
      float var8 = scale(var6, var3);
      var7.item = (ItemDisplay)var2.getWorld()
         .spawn(
            var2,
            ItemDisplay.class,
            var5x -> {
               var5x.setPersistent(false);
               var5x.setInvulnerable(true);
               var5x.setGravity(false);
               var5x.setItemStack(PetSkins609.item(var0.getUniqueId(), var1, var5));
               var5x.setItemDisplayTransform(ItemDisplayTransform.NONE);
               var5x.setTransformation(
                  new Transformation(
                     new Vector3f((var6.cx() - 8.0F) / 16.0F * var8, (8.0F - var6.minY()) / 16.0F * var8, (var6.cz() - 8.0F) / 16.0F * var8),
                     new Quaternionf(),
                     new Vector3f(var8),
                     new Quaternionf()
                  )
               );
               var5x.setTeleportDuration(2);
               var5x.setViewRange(1.0F);
               var5x.addScoreboardTag("tpod_pet608");
            }
         );
      var7.item.setRotation(var2.getYaw() + PetView651.offset(var1), var2.getPitch());
      var7.hit = (Interaction)var2.getWorld().spawn(var2, Interaction.class, var2x -> {
         var2x.setPersistent(false);
         var2x.setInvulnerable(true);
         var2x.setGravity(false);
         var2x.setInteractionWidth(var3 ? 0.01F : 0.65F);
         var2x.setInteractionHeight(var3 ? 0.01F : 1.1F);
         var2x.setResponsive(true);
         var2x.getPersistentDataContainer().set(new NamespacedKey(plugin, "pet-owner"), PersistentDataType.STRING, var0.getUniqueId().toString());
         var2x.addScoreboardTag("tpod_pet608");
      });
      if (!var3 && !var4 && (!var1.equals("mini_me") || !var0.isFlying() && !var0.isGliding())) {
         if (var1.equals("rudolf")) {
            Horse var9 = (Horse)var2.getWorld().spawn(var2, Horse.class);
            var9.setTamed(true);
            var9.setOwner(var0);
            var9.getInventory().setSaddle(new ItemStack(Material.SADDLE));
            var7.navigator = var9;
         } else {
            var7.navigator = var6.flying()
               ? (Mob)var2.getWorld().spawn(var2, Allay.class, PetVisual608::tagNavigator)
               : (Mob)var2.getWorld().spawn(var2, Chicken.class, PetVisual608::tagNavigator);
         }

         Mob var13 = var7.navigator;
         var13.setPersistent(false);
         var13.setSilent(true);
         var13.setInvulnerable(true);
         var13.setInvisible(true);
         var13.setCollidable(false);
         var13.setRemoveWhenFarAway(false);
         var13.setCustomNameVisible(false);
         var13.addScoreboardTag("tpod_pet608");
         var13.getPersistentDataContainer().set(new NamespacedKey(plugin, "pet-owner"), PersistentDataType.STRING, var0.getUniqueId().toString());
         var13.setAI(true);
         var13.setGravity(!var6.flying());
         Bukkit.getMobGoals().removeAllGoals(var7.navigator);
         PetMotion637.configure(var13);
         PetMotion637.rest(var7, 60, 120);
      }

      if (!var4 || var6.flying() || var1.equals("swan")) {
         Location var14 = var2.clone();
         var14.setYaw(var2.getYaw() + PetView651.offset(var1));
         PetBones613.create(var0, var7, var14);
      }

      if (var4) {
         for (Player var10 : Bukkit.getOnlinePlayers()) {
            if (!var10.getUniqueId().equals(var0.getUniqueId())) {
               for (Entity var12 : var7.entities()) {
                  if (var12 != null) {
                     var10.hideEntity(plugin, var12);
                  }
               }
            }
         }
      }

      return var7;
   }

   static void tagNavigator(Mob var0) {
      var0.addScoreboardTag("tpod_pet608");
      var0.setPersistent(false);
      var0.setSilent(true);
      var0.setInvulnerable(true);
      var0.setInvisible(true);
      var0.setCollidable(false);
      var0.setRemoveWhenFarAway(false);
   }

   static boolean seated(Player var0) {
      Entity var1 = var0.getVehicle();
      return var1 != null
            && (var1 instanceof ArmorStand || var1.getScoreboardTags().contains("tpod_sit614") || var1.getScoreboardTags().contains("tpod_furniture611"))
         || Sit614.seats.containsKey(var0.getUniqueId());
   }

   static Location miniPoint(Player var0) {
      boolean var1 = seated(var0);
      Vector var2 = flat(var0).multiply(var1 ? 1.8 : -1.15);
      Location var3 = var0.getLocation().clone().add(0.0, 0.4, 0.0);
      RayTraceResult var4 = var0.getWorld().rayTraceBlocks(var3, var2.clone().normalize(), var2.length() + 0.2, FluidCollisionMode.NEVER, true);
      if (var4 != null) {
         var2.normalize().multiply(Math.max(0.0, var4.getHitPosition().distance(var3.toVector()) - 0.3));
      }

      Location var5 = var0.getLocation().clone().add(var2);
      if (var1 || !var0.isFlying() && !var0.isGliding()) {
         var5 = ground(var0, var5);
      }

      var5.setYaw(var0.getLocation().getYaw() + (var1 ? 180 : 0));
      return var5;
   }

   static void miniNavigator(PetVisual608.Body var0, Location var1) {
      if (var0.navigator == null || !var0.navigator.isValid()) {
         var0.navigator = (Mob)var1.getWorld().spawn(var1, Chicken.class, PetVisual608::tagNavigator);
         var0.navigator.setCustomNameVisible(false);
         Bukkit.getMobGoals().removeAllGoals(var0.navigator);
         var0.navigator.setAI(true);
         var0.navigator.setGravity(true);
         PetMotion637.configure(var0.navigator);
      }
   }

   static Location miniFollow(Player var0, PetVisual608.Body var1) {
      boolean var2 = seated(var0);
      Location var3 = var1.item.getLocation().add(0.0, 0.26 * var1.seatBlend, 0.0);
      if ((var0.isFlying() || var0.isGliding()) && !var2) {
         var1.sitting = false;
         var1.wasSeated = false;
         var1.sitAnchor = null;
         var1.wasFlying = true;
         if (var1.navigator != null) {
            var1.navigator.remove();
            var1.navigator = null;
         }

         return miniPoint(var0);
      } else if (!var2 && var1.wasFlying) {
         var1.wasFlying = false;
         Location var8 = miniPoint(var0);
         if (!hasFloor(var8)) {
            var8 = ground(var0, var0.getLocation().clone());
         }

         miniNavigator(var1, var8);
         var1.navigator.teleport(var8);
         PetMotion637.rest(var1, 60, 100);
         return var8;
      } else {
         miniNavigator(var1, var3);
         var3 = var1.navigator.getLocation();
         if (var2) {
            var1.wasFlying = false;
            if (!var1.wasSeated) {
               var1.wasSeated = true;
               var1.seatReady = time + 12L;
               var1.sitAnchor = seatPoint(var0);
               var1.anchor = null;
               var1.navigator.getPathfinder().stopPathfinding();
            }

            if (time < var1.seatReady) {
               var1.sitting = false;
               return var3;
            }

            Location var4 = var1.sitAnchor;
            if (var4 == null) {
               var1.sitAnchor = seatPoint(var0);
               var4 = var1.sitAnchor;
               if (var4 == null) {
                  var1.sitting = false;
                  return var3;
               }
            }

            double var5 = var3.distanceSquared(var4);
            if (var5 > 100.0) {
               var1.navigator.teleport(var4);
               var3 = var4.clone();
               var5 = 0.0;
            }

            var1.sitting = var5 < 0.09;
            if (var1.sitting) {
               var1.navigator.getPathfinder().stopPathfinding();
               var1.navigator.setVelocity(new Vector());
               PetMotion637.hold(var1);
               var3.setYaw(var4.getYaw());
            } else {
               var1.navigator.setAI(true);
               if (!var1.navigator.getPathfinder().hasPath() || time % 20L == 0L) {
                  var1.navigator.getPathfinder().moveTo(var4, 0.65);
               }
            }

            return var3;
         } else {
            if (var1.wasSeated) {
               var1.navigator.setAI(true);
               PetMotion637.rest(var1, 40, 80);
            }

            var1.wasSeated = false;
            var1.sitting = false;
            var1.sitAnchor = null;
            return PetMotion637.wander(var0, var1);
         }
      }
   }

   static void miniLook(PetVisual608.Body var0, Player var1, Location var2) {
      if (time >= var0.gazeUntil) {
         var0.watching = !var0.watching;
         var0.gazeUntil = time + ThreadLocalRandom.current().nextInt(var0.watching ? 40 : 60, var0.watching ? 101 : 141);
      }

      double var3 = 0.0;
      boolean var5 = var0.sitting
         || var0.previous == null
         || var0.previous.getWorld() != var2.getWorld()
         || var0.previous.toVector().setY(0).distanceSquared(var2.toVector().setY(0)) < 9.0E-4;
      if (var0.watching && var5) {
         String var6 = switch (var0.skin) {
            case "bella1904" -> "Bella1904";
            case "jotebu" -> "Jotebu";
            case "maxzwo" -> "MaxZwo";
            default -> "";
         };
         Player var9 = var6.isEmpty() ? null : Bukkit.getPlayerExact(var6);
         if (var9 == null || var9 == var1 || !var1.canSee(var9) || var9.getWorld() != var2.getWorld() || var9.getLocation().distanceSquared(var2) > 36.0) {
            var9 = var1;
         }

         if (var9.getWorld() == var2.getWorld() && var9.getLocation().distanceSquared(var2) < 36.0 && var1.canSee(var9)) {
            Vector var10 = var9.getEyeLocation().toVector().subtract(var2.toVector().add(new Vector(0.0, 0.72, 0.0)));
            if (var10.lengthSquared() > 0.01) {
               var2.setYaw((float)Math.toDegrees(Math.atan2(-var10.getX(), var10.getZ())));
               var3 = Math.max(-0.65, Math.min(0.65, -Math.atan2(var10.getY(), Math.hypot(var10.getX(), var10.getZ()))));
            }
         }
      } else if (var5 && var0.sitting) {
         var2.setYaw(PetMotion637.look(var0, var2.clone()).getYaw());
      }

      var0.headPitch = var0.headPitch + Math.max(-0.04, Math.min(0.04, var3 - var0.headPitch));
   }

   static Location seatPoint(Player var0) {
      Vector var1 = flat(var0);

      for (double var5 : new double[]{0.0, 45.0, -45.0, 90.0, -90.0}) {
         double var7 = Math.toRadians(var5);
         Vector var9 = new Vector(var1.getX() * Math.cos(var7) - var1.getZ() * Math.sin(var7), 0.0, var1.getX() * Math.sin(var7) + var1.getZ() * Math.cos(var7));
         Location var10 = var0.getLocation().clone().add(0.0, 1.2, 0.0);
         if (var0.getWorld().rayTraceBlocks(var10, var9, 2.0, FluidCollisionMode.NEVER, true) == null) {
            Location var11 = ground(var0, var0.getLocation().clone().add(var9.multiply(1.8)));
            if (hasFloor(var11) && var11.getBlock().isPassable() && var11.clone().add(0.0, 0.8, 0.0).getBlock().isPassable()) {
               var11.setYaw((float)Math.toDegrees(Math.atan2(var11.getX() - var0.getLocation().getX(), var0.getLocation().getZ() - var11.getZ())));
               return var11;
            }
         }
      }

      return null;
   }

   static Location roamPoint(Player var0, double var1) {
      for (int var3 = 0; var3 < 8; var3++) {
         double var4 = Math.random() * Math.PI * 2.0;
         double var6 = 0.9 + Math.random() * (var1 - 0.9);
         Location var8 = ground(var0, var0.getLocation().clone().add(Math.cos(var4) * var6, 0.0, Math.sin(var4) * var6));
         if (hasFloor(var8)
            && Math.abs(var8.getY() - var0.getLocation().getY()) < 2.0
            && var8.getBlock().isPassable()
            && var8.clone().add(0.0, 0.7, 0.0).getBlock().isPassable()) {
            return var8;
         }
      }

      return followPoint(var0, false);
   }

   static Location stepTo(Location var0, Location var1, double var2, boolean var4) {
      Vector var5 = var1.toVector().subtract(var0.toVector());
      if (!var4) {
         var5.setY(0);
      }

      if (var5.lengthSquared() < 0.03) {
         return var0;
      }

      if (var5.length() > var2) {
         var5.normalize().multiply(var2);
      }

      Location var6 = var0.clone().add(var5);
      if (!var4) {
         RayTraceResult var7 = var0.getWorld().rayTraceBlocks(var6.clone().add(0.0, 0.55, 0.0), new Vector(0, -1, 0), 1.1, FluidCollisionMode.NEVER, true);
         if (var7 == null) {
            return var0;
         }

         var6.setY(var7.getHitPosition().getY() + 0.025);
         if (Math.abs(var6.getY() - var0.getY()) > 0.55) {
            return var0;
         }
      }

      if (!clearFlight(var0, var5)) {
         return var0;
      }

      var6.setYaw((float)Math.toDegrees(Math.atan2(-var5.getX(), var5.getZ())));
      return var6;
   }

   static Location ground(Player var0, Location var1) {
      if (!var1.getWorld().isChunkLoaded(var1.getBlockX() >> 4, var1.getBlockZ() >> 4)) {
         return var1;
      }

      RayTraceResult var2 = var1.getWorld().rayTraceBlocks(var1.clone().add(0.0, 1.5, 0.0), new Vector(0, -1, 0), 32.0, FluidCollisionMode.NEVER, true);
      if (var2 != null) {
         var1.setY(var2.getHitPosition().getY() + 0.025);
      }

      return var1;
   }

   static Vector flat(Player var0) {
      double var1 = Math.toRadians(var0.getLocation().getYaw());
      return new Vector(-Math.sin(var1), 0.0, Math.cos(var1));
   }

   static Location followPoint(Player var0, boolean var1) {
      if (var1) {
         return var0.getLocation().clone();
      }

      Vector var2 = flat(var0);
      Vector var3 = new Vector(-var2.getZ(), 0.0, var2.getX()).multiply(0.7);
      return ground(var0, var0.getLocation().clone().subtract(var2.multiply(Pets608.cfg.getDouble("follow-distance", 1.6))).add(var3));
   }

   static void preview(Player var0, String var1) {
      preview(var0, var1, "");
   }

   static void preview(Player var0, String var1, String var2) {
      if (Pets608.pets.containsKey(var1) && !Pets608.unlocked(var0.getUniqueId(), var1)) {
         if (!MenuSkin557.active(var0)) {
            var0.sendMessage(Pets608.text("&cBitte lade zuerst das Ressourcenpaket für die Haustier-Vorschau."));
         } else if (previews.containsKey(var0.getUniqueId())) {
            Pets608.no(var0);
         } else {
            Location var3 = var0.getLocation().clone().add(flat(var0).multiply(2.5)).add(0.0, 0.8, 0.0);
            var3.setYaw(var0.getLocation().getYaw() + 180.0F);
            Pets608.Pet var4 = Pets608.pets.get(var1);
            PetVisual608.Body var5 = create(var0, var1, var3, false, true, var2);
            var5.until = System.currentTimeMillis() + Math.max(3, Math.min(8, Pets608.cfg.getInt("preview-seconds", 8))) * 1000L;
            previews.put(var0.getUniqueId(), var5);
            var0.closeInventory();
            PetAudio611.play(var0, var1, "spawn", var2);
         }
      }
   }

   static NamespacedKey marker() {
      return new NamespacedKey(plugin, "pet-morph-restore");
   }

   static void recoverMarker(Player var0) {
      String var1 = (String)var0.getPersistentDataContainer().get(marker(), PersistentDataType.STRING);
      if (var1 != null) {
         try {
            String[] var2 = var1.split(";");
            PotionEffect var3 = var0.getPotionEffect(PotionEffectType.INVISIBILITY);
            if (var3 != null && var3.isInfinite() && !var3.hasParticles() && !var3.hasIcon()) {
               var0.removePotionEffect(PotionEffectType.INVISIBILITY);
               if (var2.length == 7 && !var2[1].equals("none")) {
                  int var4 = Integer.parseInt(var2[1]);
                  if (var4 != -1) {
                     var4 -= (int)((System.currentTimeMillis() - Long.parseLong(var2[0])) / 50L);
                  }

                  if (var4 > 0 || var4 == -1) {
                     var0.addPotionEffect(
                        new PotionEffect(
                           PotionEffectType.INVISIBILITY,
                           var4,
                           Integer.parseInt(var2[2]),
                           Boolean.parseBoolean(var2[3]),
                           Boolean.parseBoolean(var2[4]),
                           Boolean.parseBoolean(var2[5])
                        )
                     );
                  }
               }
            }
         } catch (Exception var8) {
            plugin.getLogger().warning("Unterbrochene Haustier-Verwandlung wird bereinigt.");
         } finally {
            var0.getPersistentDataContainer().remove(marker());
            var0.saveData();
         }
      }
   }

   static void beginMorph(Player var0) {
      if (!morphs.containsKey(var0.getUniqueId())) {
         recoverMarker(var0);
         PotionEffect var1 = var0.getPotionEffect(PotionEffectType.INVISIBILITY);
         var0.getPersistentDataContainer()
            .set(
               marker(),
               PersistentDataType.STRING,
               System.currentTimeMillis()
                  + ";"
                  + (
                     var1 == null
                        ? "none"
                        : var1.getDuration() + ";" + var1.getAmplifier() + ";" + var1.isAmbient() + ";" + var1.hasParticles() + ";" + var1.hasIcon() + ";v1"
                  )
            );
         morphs.put(var0.getUniqueId(), new PetVisual608.Morph(var0, var1, System.currentTimeMillis()));
         hiddenEquipment.put(var0.getEntityId(), var0.getUniqueId());
         var0.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, -1, 0, false, false, false));
         var0.saveData();
         var0.setGlowing(false);
         sendEquipment(var0, true);
      }
   }

   static void endMorph(UUID var0) {
      PetVisual608.Morph var1 = morphs.remove(var0);
      if (var1 != null) {
         Player var2 = var1.player;
         var2.getPersistentDataContainer().remove(marker());
         hiddenEquipment.remove(var2.getEntityId());
         PotionEffect var3 = var2.getPotionEffect(PotionEffectType.INVISIBILITY);
         if (var3 != null && var3.isInfinite() && !var3.hasParticles() && !var3.hasIcon()) {
            var2.removePotionEffect(PotionEffectType.INVISIBILITY);
            if (var1.previous != null) {
               int var4 = var1.previous.isInfinite() ? -1 : var1.previous.getDuration() - (int)((System.currentTimeMillis() - var1.started) / 50L);
               if (var4 != 0 && var4 > 0 || var4 == -1) {
                  var2.addPotionEffect(
                     new PotionEffect(
                        var1.previous.getType(),
                        var4,
                        var1.previous.getAmplifier(),
                        var1.previous.isAmbient(),
                        var1.previous.hasParticles(),
                        var1.previous.hasIcon()
                     )
                  );
               }
            }
         }

         if (var2.isOnline()) {
            var2.saveData();
         }

         try {
            PlayerEffects503.power(var2, "glow", false);
         } catch (Exception var5) {
         }

         sendEquipment(var2, false);
      }
   }

   static void sendEquipment(Player var0, boolean var1) {
      if (equipment != null && var0.isOnline()) {
         try {
            PacketContainer var2 = ProtocolLibrary.getProtocolManager().createPacket(Server.ENTITY_EQUIPMENT);
            var2.getIntegers().write(0, var0.getEntityId());
            ArrayList var3 = new ArrayList();
            PlayerInventory var4 = var0.getInventory();
            var3.add(new Pair(ItemSlot.HEAD, var1 ? new ItemStack(Material.AIR) : orAir(var4.getHelmet())));
            var3.add(new Pair(ItemSlot.CHEST, var1 ? new ItemStack(Material.AIR) : orAir(var4.getChestplate())));
            var3.add(new Pair(ItemSlot.LEGS, var1 ? new ItemStack(Material.AIR) : orAir(var4.getLeggings())));
            var3.add(new Pair(ItemSlot.FEET, var1 ? new ItemStack(Material.AIR) : orAir(var4.getBoots())));
            var3.add(new Pair(ItemSlot.MAINHAND, var1 ? new ItemStack(Material.AIR) : orAir(var4.getItemInMainHand())));
            var3.add(new Pair(ItemSlot.OFFHAND, var1 ? new ItemStack(Material.AIR) : orAir(var4.getItemInOffHand())));
            var2.getSlotStackPairLists().write(0, var3);

            for (Player var6 : Bukkit.getOnlinePlayers()) {
               if (var6.getWorld().equals(var0.getWorld())) {
                  ProtocolLibrary.getProtocolManager().sendServerPacket(var6, var2, false);
               }
            }
         } catch (Exception var7) {
            plugin.getLogger().warning("Haustier-Ausrüstungsansicht konnte nicht aktualisiert werden: " + var7.getClass().getSimpleName());
         }
      }
   }

   static ItemStack orAir(ItemStack var0) {
      return var0 == null ? new ItemStack(Material.AIR) : var0;
   }

   static boolean hasFloor(Location var0) {
      RayTraceResult var1 = var0.getWorld().rayTraceBlocks(var0.clone().add(0.0, 0.15, 0.0), new Vector(0, -1, 0), 0.4, FluidCollisionMode.NEVER, true);
      return var1 != null;
   }

   static void position(PetVisual608.Body var0, Location var1, Player var2) {
      var1.setPitch(0.0F);
      if (var0.id.equals("mini_me") && !var0.preview) {
         miniLook(var0, var2, var1);
      } else {
         var0.headPitch = 0.0;
      }

      var1.setYaw(var0.morph ? stableYaw(PetView651.logicalYaw(var0), var1.getYaw()) : PetMotion637.turn(PetView651.logicalYaw(var0), var1.getYaw()));
      Location var3 = var1.clone();
      if (var0.previous != null && var0.previous.getWorld() == var1.getWorld()) {
         Math.sqrt(var0.previous.distanceSquared(var1));
      } else {
         double var10000 = 0.0;
      }

      boolean var6 = Pets608.pets.get(var0.id).flying();
      double var7 = var0.previous != null && var0.previous.getWorld() == var1.getWorld()
         ? Math.hypot(var1.getX() - var0.previous.getX(), var1.getZ() - var0.previous.getZ())
         : 0.0;
      double var9 = var7 > 0.008 && var7 < 0.8 ? Math.min(1.0, var7 / 0.08) : 0.0;
      if (var0.sitting) {
         var0.walkWeight = 0.0;
      } else {
         var0.walkWeight = var0.walkWeight + (var9 - var0.walkWeight) * 0.18;
      }

      if (var7 < 0.8 && !var0.sitting) {
         var0.walkPhase += var7 * 4.5;
      }

      var0.previous = var3;
      if (var0.id.equals("flying_jack")) {
         var1 = var1.clone().add(0.0, Math.sin((time - var0.started) / 20.0 * 5.0) * 0.02, 0.0);
         var1.setPitch(12.0F);
      }

      if (var0.id.equals("mini_me")) {
         var0.seatBlend = var0.seatBlend + Math.max(-0.07, Math.min(0.07, (var0.sitting ? 1 : 0) - var0.seatBlend));
         var1 = var1.clone().subtract(0.0, 0.26 * var0.seatBlend, 0.0);
      }

      var1.setYaw(var1.getYaw() + PetView651.offset(var0.id));
      PetBones613.position(var0, var1);
      PetMotion637.tracks(var0);
      var0.item.teleport(var1);
      var0.hit.teleport(var3);
   }

   static float stableYaw(float var0, float var1) {
      float var2 = (float)Math.IEEEremainder(var1 - var0, 360.0);
      return Math.abs(var2) < 1.5 ? var0 : var0 + Math.max(-12.0F, Math.min(12.0F, var2));
   }

   static boolean clearFlight(Location var0, Vector var1) {
      double var2 = var1.length();
      if (var2 < 0.001) {
         return true;
      }

      for (double var7 : new double[]{-0.3, 0.0, 0.3}) {
         for (double var12 : new double[]{0.15, 0.65}) {
            Location var14 = var0.clone().add(var7, var12, var7);
            if (var0.getWorld().rayTraceBlocks(var14, var1.clone().normalize(), var2 + 0.35, FluidCollisionMode.NEVER, true) != null) {
               return false;
            }
         }
      }

      return true;
   }

   static Location fallback(Player var0, PetVisual608.Body var1, Location var2) {
      boolean var3 = Pets608.pets.get(var1.id).flying();
      if (var1.anchor == null
         || var1.anchor.getWorld() != var0.getWorld()
         || time >= var1.nextThink
         || var1.anchor.distanceSquared(var0.getLocation()) > 144.0
         || var1.anchor.distanceSquared(var2) < 0.16) {
         var1.anchor = roamPoint(var0, 2.5);
         if (var3) {
            var1.anchor.add(0.0, hover(var1.id), 0.0);
         }

         var1.nextThink = time + 40L + ThreadLocalRandom.current().nextInt(40);
      }

      return var2.distanceSquared(var0.getLocation()) > 144.0 ? var1.anchor.clone() : stepTo(var2, var1.anchor, var3 ? 0.07 : 0.06, var3);
   }

   static Location wander(Player var0, PetVisual608.Body var1) {
      return PetMotion637.wander(var0, var1);
   }

   static Location legacyWander(Player var0, PetVisual608.Body var1) {
      if (var1.navigator != null && var1.navigator.isValid()) {
         Location var2 = var1.navigator.getLocation();
         if (!var1.navigator.getPassengers().isEmpty()) {
            return var2;
         }

         boolean var3 = Pets608.pets.get(var1.id).flying();
         double var4 = var2.distanceSquared(var0.getLocation());
         if (!var3 && var1.previous != null && var1.previous.getWorld() == var2.getWorld() && var1.previous.distanceSquared(var2) < 4.0E-4 && var4 > 9.0) {
            if (var1.stalledSince == 0L) {
               var1.stalledSince = time;
            }

            if (time - var1.stalledSince > 30L) {
               Location var13 = fallback(var0, var1, var2);
               var1.navigator.teleport(var13);
               return var13;
            }
         } else {
            var1.stalledSince = 0L;
         }

         if (var4 > 144.0) {
            Location var12 = followPoint(var0, false);
            if (var3 || hasFloor(var12)) {
               var1.navigator.teleport(var12);
            }

            return var1.navigator.getLocation();
         } else {
            if (time >= var1.nextThink) {
               var1.nextThink = time + (var4 > 16.0 ? 12 : 40 + ThreadLocalRandom.current().nextInt(50));
               var1.anchor = roamPoint(var0, 10.0);
               if (var3) {
                  var1.anchor.add(0.0, hover(var1.id) + Math.sin(time * 0.02) * 0.08, 0.0);
               }
            }

            if (!var3
               && var1.anchor != null
               && time - var1.started >= 36L
               && var2.distanceSquared(var1.anchor) > 0.36
               && (!var1.navigator.getPathfinder().hasPath() || time % 10L == 0L)) {
               var1.navigator.getPathfinder().moveTo(var1.anchor, var4 > 36.0 ? 1.45 : 1.0);
            }

            if (var3 && var1.anchor != null) {
               Vector var6 = var1.anchor.toVector().subtract(var2.toVector());
               if (var6.lengthSquared() > 0.04) {
                  var6.multiply(0.12);
                  double var7 = var4 > 36.0 ? 0.32 : 0.16;
                  if (var6.length() > var7) {
                     var6.normalize().multiply(var7);
                  }

                  RayTraceResult var9 = var2.getWorld()
                     .rayTraceBlocks(var2.clone().add(0.0, 0.3, 0.0), var6.clone().normalize(), var6.length() + 0.25, FluidCollisionMode.NEVER, true);
                  if (var9 == null && clearFlight(var2, var6)) {
                     Location var10 = var2.clone().add(var6);
                     var10.setYaw(var2.getYaw());
                     var1.navigator.teleport(var10);
                  } else {
                     var1.anchor = null;
                     var1.nextThink = time;
                  }

                  float var14 = (float)Math.toDegrees(Math.atan2(-var6.getX(), var6.getZ()));
                  float var11 = (var14 - var2.getYaw() + 540.0F) % 360.0F - 180.0F;
                  var2.setYaw(var2.getYaw() + Math.max(-35.0F, Math.min(35.0F, var11)));
                  var1.navigator.setRotation(var2.getYaw(), 0.0F);
               } else {
                  var1.navigator.setVelocity(new Vector());
               }
            }

            return var1.navigator.getLocation();
         }
      } else {
         return fallback(var0, var1, var1.item.getLocation());
      }
   }

   static void tick() {
      time += 2L;
      long var0 = System.currentTimeMillis();

      for (Entry var3 : new ArrayList<>(previews.entrySet())) {
         Player var4 = Bukkit.getPlayer((UUID)var3.getKey());
         PetVisual608.Body var5 = (PetVisual608.Body)var3.getValue();
         if (var4 != null
            && var4.isOnline()
            && var0 <= var5.until
            && var4.getWorld() == var5.anchor.getWorld()
            && !(var4.getLocation().distanceSquared(var5.anchor) > 1600.0)) {
            Location var6 = var5.anchor.clone();
            Pets608.Pet var7 = Pets608.pets.get(var5.id);
            var6.add(0.0, var7.flying() ? Math.sin(time * 0.035) * 0.025 : 0.0, 0.0);
            if (time - var5.started < 36L) {
               var6.setYaw(var5.anchor.getYaw());
            }

            position(var5, var6, var4);
            PetAmbient610.play(var4, var5.id, time);
         } else {
            if (var5.item != null && var5.item.isValid() && var4 != null && var4.isOnline()) {
               var4.spawnParticle(Particle.FLAME, var5.item.getLocation().add(0.0, 0.4, 0.0), 10, 0.2, 0.3, 0.2, 0.008);
               var4.spawnParticle(Particle.SMOKE, var5.item.getLocation().add(0.0, 0.4, 0.0), 8, 0.2, 0.3, 0.2, 0.01);
            }

            var5.remove();
            previews.remove(var3.getKey());
         }
      }

      for (Player var13 : Bukkit.getOnlinePlayers()) {
         UUID var14 = var13.getUniqueId();
         String var15 = Pets608.morph(var14);
         String var16 = Pets608.selected(var14);
         boolean var17 = Pets608.unlocked(var14, var15) && Pets608.pets.containsKey(var15);
         String var8 = var17 ? var15 : var16;
         if (Pets608.eligible(var13)
            && Pets608.pets.containsKey(var8)
            && Pets608.unlocked(var14, var8)
            && (!var13.isInvisible() || morphs.containsKey(var14))
            && MenuSkin557.active(var13)) {
            if (var17) {
               beginMorph(var13);
            } else {
               endMorph(var14);
            }

            PetVisual608.Body var9 = followers.get(var14);
            Location var10 = var8.equals("mini_me") && !var17 ? miniPoint(var13) : followPoint(var13, var17);
            Pets608.Pet var11 = Pets608.pets.get(var8);
            if (var11.flying() && !var17) {
               var10.add(0.0, hover(var8) + Math.sin(time * 0.04) * 0.025, 0.0);
            }

            if (!var8.equals("mini_me") || var17) {
               var10.setYaw(var13.getLocation().getYaw() + 180.0F);
            }

            var10.setPitch(0.0F);
            if (var17 || var8.equals("mini_me") || var11.flying() || hasFloor(var10) || var9 != null && var9.item.getWorld() == var13.getWorld()) {
               if (var9 != null && var9.item.isValid() && var9.id.equals(var8) && var9.morph == var17 && var9.item.getWorld() == var13.getWorld()) {
                  if (!var17) {
                     var10 = var8.equals("mini_me") ? miniFollow(var13, var9) : wander(var13, var9);
                  }

                  position(var9, var10, var13);
               } else {
                  removeFollower(var14);
                  var9 = create(var13, var8, var10, var17, false);
                  followers.put(var14, var9);
               }

               PetAmbient610.play(var13, var8, time);
            }
         } else {
            removeFollower(var14);
            endMorph(var14);
         }
      }
   }

   static void removeFollower(UUID var0) {
      PetVisual608.Body var1 = followers.remove(var0);
      if (var1 != null) {
         var1.remove();
      }
   }

   static void clear(UUID var0) {
      removeFollower(var0);
      PetVisual608.Body var1 = previews.remove(var0);
      if (var1 != null) {
         var1.remove();
      }

      endMorph(var0);
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void interact(PlayerInteractEntityEvent var1) {
      String var2 = (String)var1.getRightClicked().getPersistentDataContainer().get(new NamespacedKey(plugin, "pet-owner"), PersistentDataType.STRING);
      if (previews.values().stream().anyMatch(var1x -> var1x.entities().contains(var1.getRightClicked()))) {
         var1.setCancelled(true);
      } else if (var2 != null) {
         var1.setCancelled(true);
         Player var3 = Bukkit.getPlayer(UUID.fromString(var2));
         if (var3 != null) {
            PetVisual608.Body var4 = previews.get(var3.getUniqueId());
            if (var4 == null || !var4.entities().contains(var1.getRightClicked())) {
               PetVisual608.Body var5 = followers.get(var3.getUniqueId());
               if (var5 != null && var5.entities().contains(var1.getRightClicked()) && !var5.morph && var1.getHand() == EquipmentSlot.HAND) {
                  if (!var3.equals(var1.getPlayer()) || !GrinchGift614.give(var3, var5)) {
                     if (var5.id.equals("rudolf") && var3.equals(var1.getPlayer()) && var5.navigator != null) {
                        var5.navigator.addPassenger(var3);
                     } else if (var3.equals(var1.getPlayer())) {
                        PetAudio611.play(var3, var5.id, "interact", var5.skin);
                     } else {
                        var1.getPlayer()
                           .sendMessage(
                              Pets608.text("&8► ")
                                 .append(Pets608.text(PetSkins609.label(var5)))
                                 .append(Pets608.text(" &7ist das Haustier von " + RankColor446.color(PlayerSystems479.group(var3)) + var3.getName() + "&7."))
                           );
                        PetAudio611.play(var3, var5.id, "interact", var5.skin);
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void damage(EntityDamageEvent var1) {
      if (var1.getEntity().getScoreboardTags().contains("tpod_pet608")) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void join(PlayerJoinEvent var1) {
      recoverMarker(var1.getPlayer());

      for (Entry var3 : previews.entrySet()) {
         if (!((UUID)var3.getKey()).equals(var1.getPlayer().getUniqueId())) {
            for (Entity var5 : ((PetVisual608.Body)var3.getValue()).entities()) {
               if (var5 != null) {
                  var1.getPlayer().hideEntity(plugin, var5);
               }
            }
         }
      }
   }

   static void close() {
      for (UUID var1 : new HashSet<>(followers.keySet())) {
         clear(var1);
      }

      for (UUID var4 : new HashSet<>(previews.keySet())) {
         clear(var4);
      }

      for (UUID var5 : new HashSet<>(morphs.keySet())) {
         endMorph(var5);
      }

      if (equipment != null) {
         ProtocolLibrary.getProtocolManager().removePacketListener(equipment);
      }

      equipment = null;
      hiddenEquipment.clear();
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      plugin = null;
   }

   static class Body {
      String id;
      String skin = "";
      ItemDisplay item;
      final List<ItemDisplay> bones = new ArrayList<>();
      TextDisplay name;
      Interaction hit;
      Mob navigator;
      Location anchor;
      Location previous;
      double walkPhase;
      double walkWeight;
      long retryUntil;
      long gazeUntil;
      boolean watching;
      long nextThink;
      long stalledSince;
      long seatReady;
      long pausedUntil;
      long walkUntil;
      long nextLook;
      float lookYaw;
      Location sitAnchor;
      boolean wasSeated;
      boolean wasFlying;
      double headPitch;
      double seatBlend;
      boolean following;
      Location followOwner;
      int headFrame = 1;
      boolean sitting;
      long started;
      boolean wholeMini;
      int poseFrame = -1;
      long stillSince;
      boolean morph;
      boolean preview;
      long until;

      List<Entity> entities() {
         ArrayList var1 = new ArrayList<>(Arrays.asList(this.item, this.name, this.hit, this.navigator));
         var1.addAll(this.bones);
         return var1;
      }

      void remove() {
         for (Entity var2 : this.entities()) {
            if (var2 != null) {
               var2.remove();
            }
         }
      }
   }

   record Morph(Player player, PotionEffect previous, long started) {
   }
}
