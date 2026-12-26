package de.maxzwo.tpodcore;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

final class SpawnUpdate627 implements Listener {
   static JavaPlugin plugin;
   static SpawnUpdate627 listener;
   static BukkitTask timer;
   static boolean loading;
   static long epoch;
   static List<CommandUpdate627.Row> rows = List.of();
   static final Map<Integer, SpawnUpdate627.Podium> podiums = new HashMap<>();
   static final Map<UUID, Long> bumps = new HashMap<>();
   static final String TAG = "tpod_cb_podium627";

   static Location point(int var0) {
      FileConfiguration var1 = plugin.getConfig();
      String var2 = "navigation.cb-podium." + var0;
      World var3 = Navigation627.world(var1.getString("navigation.cb-podium.world", "Lobby"));
      return var3 == null
         ? null
         : new Location(
            var3, var1.getDouble(var2 + ".x"), var1.getDouble(var2 + ".y"), var1.getDouble(var2 + ".z"), (float)var1.getDouble(var2 + ".yaw", 0.0), 0.0F
         );
   }

   static String hours(long var0) {
      return NumberFormat.getIntegerInstance(Locale.GERMANY).format(Math.max(0L, var0) / 3600000L) + " Stunden";
   }

   static void refresh() {
      if (!loading) {
         loading = true;
         long var0 = epoch;
         HashMap var2 = new HashMap();

         try {
            for (Player var4 : Bukkit.getOnlinePlayers()) {
               var2.put(var4.getUniqueId(), Playtime472.snapshot(var4).areas.getOrDefault("citybuild", 0L));
            }
         } catch (Exception var5) {
            loading = false;
            plugin.getLogger().log(Level.WARNING, "CB-Podest: Spielzeit", var5);
            return;
         }

         Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
               List var3 = Leaderboard651.filter(CommandUpdate627.readTimes("citybuild", var2), 100);
               if (plugin != null && plugin.isEnabled()) {
                  Bukkit.getScheduler().runTask(plugin, () -> {
                     if (epoch == var0) {
                        loading = false;
                        rows = var3;
                        render();
                     }
                  });
               }
            } catch (Exception var4x) {
               if (plugin != null && plugin.isEnabled()) {
                  Bukkit.getScheduler().runTask(plugin, () -> {
                     if (epoch == var0) {
                        loading = false;
                        plugin.getLogger().log(Level.WARNING, "CB-Podest konnte nicht aktualisiert werden", var4x);
                     }
                  });
               }
            }
         });
      }
   }

   static void render() {
      rows = rows.stream().filter(var0x -> !Leaderboard651.cachedTeam(var0x.id())).toList();

      for (int var0 = 1; var0 <= 3; var0++) {
         Location var1 = point(var0);
         SpawnUpdate627.Podium var2 = podiums.get(var0);
         if (var0 <= rows.size() && var1 != null && var1.isChunkLoaded()) {
            CommandUpdate627.Row var3 = rows.get(var0 - 1);
            if (var2 == null
               || !var2.body.isValid()
               || !var2.text.isValid()
               || !var2.player.equals(var3.id())
               || !var2.body.getWorld().equals(var1.getWorld())
               || var2.body.getLocation().distanceSquared(var1) > 0.01) {
               if (var2 != null) {
                  var2.remove();
               }

               SpawnUpdate627.Podium var4 = create(var0, var3, var1);
               podiums.put(var0, var4);
               var2 = var4;
            }

            OfflinePlayer var7 = Bukkit.getOfflinePlayer(var3.id());
            String var5 = var7.getName();
            if (var5 == null || var5.isBlank()) {
               var5 = var3.name().isBlank() ? "Unbekannter Spieler" : var3.name();
            }

            String var6 = RankColor446.color(RankResolver314.resolve(var7));
            var2.text
               .text(Pets608.text((var0 == 1 ? "&6" : (var0 == 2 ? "&f" : "&#B87333")) + var0 + ". Platz\n" + var6 + var5 + "\n&a" + hours(var3.value())));
         } else if (var2 != null) {
            var2.remove();
            podiums.remove(var0);
         }
      }
   }

   static EulerAngle armPose(int var0, boolean var1) {
      return switch (var0) {
         case 1 -> new EulerAngle(-1.25, var1 ? -0.25 : 0.25, var1 ? -0.12 : 0.12);
         case 2 -> new EulerAngle(-2.15, 0.0, var1 ? -0.65 : 0.65);
         default -> var1 ? new EulerAngle(-0.25, 0.0, -0.12) : new EulerAngle(-2.65, 0.0, 0.2);
      };
   }

   static void pose(ArmorStand var0, int var1) {
      var0.setRightArmPose(armPose(var1, true));
      var0.setLeftArmPose(armPose(var1, false));
      var0.setHeadPose(new EulerAngle(var1 == 1 ? 0.0 : 0.08, 0.0, var1 == 2 ? -0.25 : (var1 == 3 ? 0.28 : 0.0)));
      var0.setBodyPose(new EulerAngle(0.0, 0.0, var1 == 2 ? -0.06 : (var1 == 3 ? 0.08 : 0.0)));
      var0.setRightLegPose(new EulerAngle(var1 == 3 ? -0.45 : 0.0, 0.0, var1 == 2 ? 0.16 : 0.0));
      var0.setLeftLegPose(new EulerAngle(var1 == 3 ? 0.2 : 0.0, 0.0, var1 == 2 ? -0.16 : 0.0));
   }

   static SpawnUpdate627.Podium create(int var0, CommandUpdate627.Row var1, Location var2) {
      ArmorStand var3 = (ArmorStand)var2.getWorld().spawn(var2, ArmorStand.class, var1x -> {
         var1x.setPersistent(false);
         var1x.setVisible(true);
         var1x.setInvulnerable(true);
         var1x.setGravity(false);
         var1x.setBasePlate(false);
         var1x.setMarker(true);
         var1x.setArms(true);
         var1x.setSilent(true);
         var1x.setCanPickupItems(false);
         var1x.setCollidable(false);
         var1x.addScoreboardTag("tpod_cb_podium627");
         pose(var1x, var0);
      });
      String var4 = var0 == 1 ? "GOLDEN" : (var0 == 2 ? "IRON" : "COPPER");
      EntityEquipment var5 = var3.getEquipment();

      for (String var7 : List.of("CHESTPLATE", "LEGGINGS", "BOOTS")) {
         Material var8 = Material.matchMaterial(var4 + "_" + var7);
         if (var8 == null) {
            var8 = Material.LEATHER_CHESTPLATE;
         }

         ItemStack var9 = new ItemStack(var8);
         switch (var7) {
            case "CHESTPLATE":
               var5.setChestplate(var9);
               break;
            case "LEGGINGS":
               var5.setLeggings(var9);
               break;
            default:
               var5.setBoots(var9);
         }
      }

      ItemStack var13 = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta var14 = (SkullMeta)var13.getItemMeta();
      OfflinePlayer var15 = Bukkit.getOfflinePlayer(var1.id());
      var14.setOwningPlayer(var15);
      var13.setItemMeta(var14);
      var5.setHelmet(var13);
      long var16 = epoch;
      PlayerProfile var17 = Bukkit.createPlayerProfile(var1.id(), var15.getName());
      var17.update().thenAccept(var4x -> {
         if (plugin != null && plugin.isEnabled()) {
            Bukkit.getScheduler().runTask(plugin, () -> {
               if (epoch == var16 && var3.isValid()) {
                  ItemStack var5x = var13.clone();
                  SkullMeta var6 = (SkullMeta)var5x.getItemMeta();
                  var6.setOwnerProfile(var4x);
                  var5x.setItemMeta(var6);
                  var3.getEquipment().setHelmet(var5x);
               }
            });
         }
      }).exceptionally(var0x -> null);
      TextDisplay var12 = (TextDisplay)var2.getWorld().spawn(var2.clone().add(0.0, 2.35, 0.0), TextDisplay.class, var0x -> {
         var0x.setPersistent(false);
         var0x.setInvulnerable(true);
         var0x.setBillboard(Billboard.CENTER);
         var0x.setDefaultBackground(false);
         UiPolish628.transparent(var0x);
         var0x.setShadowed(true);
         var0x.setLineWidth(300);
         var0x.addScoreboardTag("tpod_cb_podium627");
      });
      return new SpawnUpdate627.Podium(var1.id(), var3, var12);
   }

   static boolean intersects(Location var0, Location var1, Location var2) {
      if (var0 != null && var2 != null && var0.getWorld().equals(var2.getWorld()) && var0.getWorld().equals(var1.getWorld())) {
         BoundingBox var3 = new BoundingBox(
            var0.getX() - 0.72, var0.getY() - 2.9075, var0.getZ() - 0.72, var0.getX() + 0.72, var0.getY() - 0.2675, var0.getZ() + 0.72
         );
         if (var3.contains(var2.toVector())) {
            return true;
         }

         Vector var4 = var2.toVector().subtract(var1.toVector());
         return var4.lengthSquared() > 1.0E-8 && var3.rayTrace(var1.toVector(), var4, var4.length()) != null;
      } else {
         return false;
      }
   }

   static Location repel(Location var0, Location var1) {
      Vector var2 = var1.toVector().subtract(var0.toVector()).setY(0);
      if (var2.lengthSquared() < 1.0E-4) {
         var2 = new Vector(0, 0, 1);
      }

      var2.normalize();
      Location var3 = var1.clone().add(var2.clone().multiply(1));
      if (Math.abs(var3.getX() - var0.getX()) < 0.9 && Math.abs(var3.getZ() - var0.getZ()) < 0.9) {
         var3.setX(var0.getX() + var2.getX() * 1.1);
         var3.setZ(var0.getZ() + var2.getZ() * 1.1);
      }

      return var3;
   }

   static boolean bumpSound(UUID var0, long var1) {
      if (var1 - bumps.getOrDefault(var0, 0L) < 200L) {
         return false;
      }

      bumps.put(var0, var1);
      return true;
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
   public void move(PlayerMoveEvent var1) {
      if (!(var1 instanceof PlayerTeleportEvent) && var1.hasChangedPosition()) {
         Location var2 = SharedChests592.location();
         if (intersects(var2, var1.getFrom(), var1.getTo())) {
            Vector var3 = var1.getFrom().toVector().subtract(var2.toVector()).setY(0);
            Vector var4 = var1.getTo().toVector().subtract(var2.toVector()).setY(0);
            if (!intersects(var2, var1.getFrom(), var1.getFrom()) || !(var4.lengthSquared() > var3.lengthSquared()) || !(var4.dot(var3) >= 0.0)) {
               Player var5 = var1.getPlayer();
               Location var6 = repel(var2, var1.getFrom());
               if (!var6.getBlock().isPassable() || !var6.clone().add(0.0, 1.0, 0.0).getBlock().isPassable()) {
                  var6 = var1.getFrom();
               }

               var1.setCancelled(true);
               Vector var7 = var1.getFrom().toVector().subtract(var2.toVector()).setY(0);
               if (var7.lengthSquared() < 1.0E-4) {
                  var7 = new Vector(0, 0, 1);
               }

               Vector var8 = var7.normalize().multiply(0.25).setY(0.18);
               Bukkit.getScheduler().runTask(plugin, () -> {
                  if (var5.isOnline() && var5.getWorld().equals(var2.getWorld())) {
                     var5.setVelocity(var8);
                  }
               });
               long var9 = System.currentTimeMillis();
               if (bumpSound(var5.getUniqueId(), var9)) {
                  JumpPadSound456.play(plugin, var5);
               }
            }
         }
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      bumps.remove(var1.getPlayer().getUniqueId());
   }

   @EventHandler
   public void load(ChunkLoadEvent var1) {
      SpawnPortals635.loaded(var1);

      for (Entity var5 : var1.getChunk().getEntities()) {
         if (var5.getScoreboardTags().contains("tpod_cb_podium627")) {
            var5.remove();
         }
      }

      if (plugin != null) {
         Bukkit.getScheduler().runTask(plugin, SpawnUpdate627::render);
      }
   }

   static void install(JavaPlugin var0) {
      plugin = var0;
      SpawnPortals635.install(var0);
      epoch++;
      FileConfiguration var1 = var0.getConfig();
      var1.addDefault("navigation.cb-podium.world", "Lobby");
      double[][] var2 = new double[][]{{-10.5, 66.0, -13.5}, {-12.5, 65.0625, -13.5}, {-8.5, 65.0625, -13.5}};

      for (int var3 = 1; var3 <= 3; var3++) {
         for (int var4 = 0; var4 < 3; var4++) {
            var1.addDefault("navigation.cb-podium." + var3 + "." + List.of("x", "y", "z").get(var4), var2[var3 - 1][var4]);
         }
      }

      var1.options().copyDefaults(true);
      var0.saveConfig();
      listener = new SpawnUpdate627();
      Bukkit.getPluginManager().registerEvents(listener, var0);

      for (World var8 : Bukkit.getWorlds()) {
         for (Entity var6 : var8.getEntities()) {
            if (var6.getScoreboardTags().contains("tpod_cb_podium627")) {
               var6.remove();
            }
         }
      }

      timer = Bukkit.getScheduler().runTaskTimer(var0, () -> {
         render();
         refresh();
      }, 60L, 600L);
   }

   static void close() {
      SpawnPortals635.close();
      epoch++;
      if (timer != null) {
         timer.cancel();
      }

      timer = null;
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      podiums.values().forEach(SpawnUpdate627.Podium::remove);
      podiums.clear();
      bumps.clear();
      rows = List.of();
      loading = false;
      plugin = null;
   }

   record Podium(UUID player, ArmorStand body, TextDisplay text) {
      void remove() {
         this.body.remove();
         this.text.remove();
      }
   }
}
