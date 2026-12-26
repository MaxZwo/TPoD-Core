package de.zwoyczyk.rtpsystem.service;

import de.maxzwo.tpodcore.RtpReady505;
import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.gui.FarmweltMenu;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

public final class RtpService {
   private static final Set<Material> DANGEROUS = Set.of(
      Material.LAVA,
      Material.WATER,
      Material.MAGMA_BLOCK,
      Material.FIRE,
      Material.SOUL_FIRE,
      Material.CACTUS,
      Material.CAMPFIRE,
      Material.SOUL_CAMPFIRE,
      Material.POWDER_SNOW,
      Material.BEDROCK
   );
   private final RtpSystemPlugin plugin;
   private final DataStore dataStore;
   private final EconomyHook economy;
   private final Map<UUID, Long> damageProtection = new ConcurrentHashMap<>();
   private final Set<UUID> teleporting = ConcurrentHashMap.newKeySet();
   private final Map<RtpService.CacheKey, Deque<RtpService.CachedLocation>> caches = new ConcurrentHashMap<>();
   private final Map<RtpService.CacheKey, Integer> preparing = new ConcurrentHashMap<>();

   public RtpService(RtpSystemPlugin plugin, DataStore dataStore) {
      this.plugin = plugin;
      this.dataStore = dataStore;
      this.economy = new EconomyHook();
      this.economy.setup();
      this.warmUpCaches();
   }

   public void warmUpCaches() {
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         this.warmConfigSection("worlds.overworld");
         this.warmConfigSection("worlds.nether");
      }, 20L);
   }

   private void warmConfigSection(String path) {
      for (Map<?, ?> map : this.plugin.getConfig().getMapList(path)) {
         boolean reachable = FarmweltMenu.booleanValue(map, "reachable", true);
         if (reachable) {
            String worldName = FarmweltMenu.value(map, "world", "");
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
               this.plugin.getLogger().warning("RTP-Cache konnte nicht vorbereitet werden: Welt " + worldName + " ist nicht geladen.");
            } else {
               this.ensureCache(world, RtpService.TeleportType.FREE);
               this.ensureCache(world, RtpService.TeleportType.PAID);
            }
         }
      }
   }

   private void ensureCache(World world, RtpService.TeleportType type) {
      RtpService.CacheKey key = new RtpService.CacheKey(world.getName(), type);
      Deque<RtpService.CachedLocation> queue = this.caches.computeIfAbsent(key, ignored -> new ArrayDeque<>());
      int wanted = Math.max(1, RtpReady505.cacheCount(this.plugin.getConfig().getInt("rtp.cached-locations-per-world", 5)));
      int current;
      synchronized (queue) {
         current = queue.size();
      }

      int alreadyPreparing = this.preparing.getOrDefault(key, 0);
      int missing = wanted - current - alreadyPreparing;
      if (missing > 0) {
         this.preparing.put(key, alreadyPreparing + missing);

         for (int i = 0; i < missing; i++) {
            this.prepareOneLocation(world, type, key, queue);
         }
      }
   }

   private void prepareOneLocation(World world, RtpService.TeleportType type, RtpService.CacheKey key, Deque<RtpService.CachedLocation> queue) {
      this.findCachedLocation(
         world,
         this.minRadius(type),
         this.maxRadius(type),
         1,
         this.plugin.getConfig().getInt("rtp.max-search-attempts", 40),
         location -> {
            if (location == null) {
               this.finishPreparation(key);
               Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.ensureCache(world, type), 60L);
            } else {
               this.preloadArea(
                  location,
                  chunks -> {
                     RtpService.CachedLocation cached = new RtpService.CachedLocation(location, chunks);
                     synchronized (queue) {
                        queue.addLast(cached);
                     }

                     this.finishPreparation(key);
                     this.plugin
                        .getLogger()
                        .info(
                           "RTP-Punkt vorgeladen: "
                              + world.getName()
                              + " "
                              + type
                              + " bei "
                              + location.getBlockX()
                              + ", "
                              + location.getBlockY()
                              + ", "
                              + location.getBlockZ()
                        );
                     this.ensureCache(world, type);
                  }
               );
            }
         }
      );
   }

   private void finishPreparation(RtpService.CacheKey key) {
      this.preparing.compute(key, (ignored, amount) -> amount != null && amount > 1 ? amount - 1 : null);
   }

   private void preloadArea(Location var1, Consumer<List<Chunk>> var2) {
      RtpReady505.preload(this.plugin, var1, var2);
   }

   private RtpService.CachedLocation takeCachedLocation(World world, RtpService.TeleportType type) {
      RtpService.CacheKey key = new RtpService.CacheKey(world.getName(), type);
      Deque<RtpService.CachedLocation> queue = this.caches.get(key);
      if (queue == null) {
         return null;
      }

      synchronized (queue) {
         while (!queue.isEmpty()) {
            RtpService.CachedLocation cached = queue.pollFirst();
            if (cached != null) {
               if (this.isStillSafe(cached.location())) {
                  return cached;
               }

               this.removeTickets(cached);
            }
         }

         return null;
      }
   }

   private void removeTickets(RtpService.CachedLocation cached) {
      for (Chunk chunk : cached.ticketChunks()) {
         try {
            chunk.removePluginChunkTicket(this.plugin);
         } catch (Exception var5) {
         }
      }
   }

   public void releaseAllChunkTickets() {
      for (Deque<RtpService.CachedLocation> queue : this.caches.values()) {
         synchronized (queue) {
            while (!queue.isEmpty()) {
               RtpService.CachedLocation cached = queue.pollFirst();
               if (cached != null) {
                  this.removeTickets(cached);
               }
            }
         }
      }

      this.caches.clear();
      this.preparing.clear();
   }

   private void findCachedLocation(World world, int min, int max, int attempt, int maxAttempts, Consumer<Location> callback) {
      if (attempt > maxAttempts) {
         callback.accept(null);
      } else {
         int[] point = this.randomPoint(min, max);
         int x = point[0];
         int z = point[1];
         world.getChunkAtAsync(x >> 4, z >> 4, true).thenAccept(chunk -> Bukkit.getScheduler().runTask(this.plugin, () -> {
            chunk.load(true);
            Location location = this.findSafeLocation(world, x, z);
            if (location != null) {
               callback.accept(location);
            } else {
               this.findCachedLocation(world, min, max, attempt + 1, maxAttempts, callback);
            }
         }));
      }
   }

   public boolean isFreeCooldownActive(Player player, String worldName) {
      return this.dataStore.getCooldown(player.getUniqueId(), worldName) > System.currentTimeMillis();
   }

   public boolean startFreeTeleport(Player player, World world) {
      if (world == null) {
         this.send(player, "world-not-found");
         return false;
      } else {
         return this.isFreeCooldownActive(player, world.getName()) ? false : this.startTeleport(player, world, RtpService.TeleportType.FREE);
      }
   }

   public boolean startPaidTeleport(Player player, World world) {
      if (world == null) {
         this.send(player, "world-not-found");
         return false;
      }

      if (!this.economy.isAvailable()) {
         this.economy.setup();
      }

      if (!this.economy.isAvailable()) {
         this.send(player, "vault-missing");
         return false;
      } else {
         double price = this.plugin.getConfig().getDouble("rtp.paid.price", 1000.0);
         if (!this.economy.has(player, price)) {
            String message = this.plugin
               .getConfig()
               .getString("messages.not-enough-money", "&cDu hast nicht genug Münzen.")
               .replace("%price%", this.money(price));
            TextUtil.text("" + message);
            return false;
         } else {
            return this.startTeleport(player, world, RtpService.TeleportType.PAID);
         }
      }
   }

   private boolean startTeleport(Player player, World world, RtpService.TeleportType type) {
      if (!this.teleporting.add(player.getUniqueId())) {
         return false;
      } else {
         RtpService.CachedLocation cached = this.takeCachedLocation(world, type);
         if (cached != null) {
            double price = this.plugin.getConfig().getDouble("rtp.paid.price", 1000.0);
            RtpReady505.complete(this, player, cached.location(), type, price);
            Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.removeTickets(cached), 100L);
            this.ensureCache(world, type);
            return true;
         } else {
            this.findLocation(
               player,
               world,
               type,
               this.minRadius(type),
               this.maxRadius(type),
               1,
               this.plugin.getConfig().getInt("rtp.max-search-attempts", 40),
               this.plugin.getConfig().getDouble("rtp.paid.price", 1000.0)
            );
            return true;
         }
      }
   }

   private void findLocation(Player player, World world, RtpService.TeleportType type, int min, int max, int attempt, int maxAttempts, double price) {
      if (!player.isOnline()) {
         this.teleporting.remove(player.getUniqueId());
      } else if (attempt > maxAttempts) {
         this.teleporting.remove(player.getUniqueId());
         this.send(player, "teleport-failed");
      } else {
         int[] point = this.randomPoint(min, max);
         int x = point[0];
         int z = point[1];
         world.getChunkAtAsync(x >> 4, z >> 4, true).thenAccept(chunk -> Bukkit.getScheduler().runTask(this.plugin, () -> {
            chunk.load(true);
            Location target = this.findSafeLocation(world, x, z);
            if (target == null) {
               this.findLocation(player, world, type, min, max, attempt + 1, maxAttempts, price);
            } else {
               RtpReady505.complete(this, player, target, type, price);
               this.ensureCache(world, type);
            }
         }));
      }
   }

   private int[] randomPoint(int min, int max) {
      double angle = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2);
      double radius = Math.sqrt(ThreadLocalRandom.current().nextDouble((double)min * min, (double)max * max));
      int x = (int)Math.round(Math.cos(angle) * radius);
      int z = (int)Math.round(Math.sin(angle) * radius);
      return new int[]{x, z};
   }

   private int minRadius(RtpService.TeleportType type) {
      return this.plugin
         .getConfig()
         .getInt(type == RtpService.TeleportType.FREE ? "rtp.free.min-radius" : "rtp.paid.min-radius", type == RtpService.TeleportType.FREE ? 3000 : 6000);
   }

   private int maxRadius(RtpService.TeleportType type) {
      return this.plugin
         .getConfig()
         .getInt(type == RtpService.TeleportType.FREE ? "rtp.free.max-radius" : "rtp.paid.max-radius", type == RtpService.TeleportType.FREE ? 8000 : 11000);
   }

   private Location findSafeLocation(World world, int x, int z) {
      if (world.getEnvironment() == Environment.NETHER) {
         return this.findSafeNetherLocation(world, x, z);
      }

      int surfaceY = world.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
      Block floor = world.getBlockAt(x, surfaceY, z);
      Block feet = world.getBlockAt(x, surfaceY + 1, z);
      Block head = world.getBlockAt(x, surfaceY + 2, z);
      if (!floor.getType().isSolid()) {
         return null;
      }

      if (!floor.isLiquid() && !feet.isLiquid() && !head.isLiquid()) {
         if (DANGEROUS.contains(floor.getType())) {
            return null;
         } else if (this.isAir(feet) && this.isAir(head)) {
            Block belowFloor = world.getBlockAt(x, surfaceY - 1, z);
            return belowFloor.isLiquid() ? null : this.centered(world, x, surfaceY + 1, z);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private Location findSafeNetherLocation(World world, int x, int z) {
      int maxY = Math.min(120, world.getMaxHeight() - 3);

      for (int y = maxY; y > world.getMinHeight() + 2; y--) {
         Block floor = world.getBlockAt(x, y, z);
         Block feet = world.getBlockAt(x, y + 1, z);
         Block head = world.getBlockAt(x, y + 2, z);
         if (floor.getType().isSolid()
            && !DANGEROUS.contains(floor.getType())
            && !floor.isLiquid()
            && !feet.isLiquid()
            && !head.isLiquid()
            && this.isAir(feet)
            && this.isAir(head)) {
            return this.centered(world, x, y + 1, z);
         }
      }

      return null;
   }

   private boolean isAir(Block block) {
      return block.getType() == Material.AIR || block.getType() == Material.CAVE_AIR || block.getType() == Material.VOID_AIR;
   }

   private boolean isStillSafe(Location location) {
      World world = location.getWorld();
      if (world == null) {
         return false;
      } else {
         int x = location.getBlockX();
         int y = location.getBlockY();
         int z = location.getBlockZ();
         Block floor = world.getBlockAt(x, y - 1, z);
         Block feet = world.getBlockAt(x, y, z);
         Block head = world.getBlockAt(x, y + 1, z);
         if (!floor.getType().isSolid()) {
            return false;
         } else if (DANGEROUS.contains(floor.getType())) {
            return false;
         } else {
            return !floor.isLiquid() && !feet.isLiquid() && !head.isLiquid() ? this.isAir(feet) && this.isAir(head) : false;
         }
      }
   }

   private Location centered(World world, int x, int y, int z) {
      Location location = new Location(world, x + 0.5, y, z + 0.5);
      location.setYaw(ThreadLocalRandom.current().nextFloat() * 360.0F);
      return location;
   }

   private void completeTeleportReady505(Player player, Location target, RtpService.TeleportType type, double price) {
      if (type == RtpService.TeleportType.PAID && !this.economy.withdraw(player, price)) {
         this.teleporting.remove(player.getUniqueId());
         this.send(player, "not-enough-money");
      } else {
         player.teleport(target, TeleportCause.PLUGIN);
         this.dataStore.setLastLocation(player.getUniqueId(), target);
         if (type == RtpService.TeleportType.FREE) {
            long cooldown = this.plugin.getConfig().getLong("rtp.free.cooldown-seconds", 300L);
            this.dataStore.setCooldown(player.getUniqueId(), target.getWorld().getName(), System.currentTimeMillis() + cooldown * 1000L);
         }

         this.giveDamageProtection(player);
         RtpService.Destination destination = target.getWorld().getEnvironment() == Environment.NETHER
            ? RtpService.Destination.NETHER
            : RtpService.Destination.OVERWORLD;
         this.showTeleportFeedback(player, destination);
         this.purpleSphere(player);
         this.sendImmunityMessage(player);
         this.teleporting.remove(player.getUniqueId());
         player.closeInventory();
      }
   }

   public void teleportLastPosition(Player player, String worldName) {
      Location location = this.dataStore.getLastLocation(player.getUniqueId(), worldName);
      if (location == null) {
         this.send(player, "no-last-location");
      } else if (!this.isStillSafe(location)) {
         this.send(player, "teleport-failed");
      } else {
         player.closeInventory();
         player.teleport(location, TeleportCause.PLUGIN);
         this.giveDamageProtection(player);
         RtpService.Destination destination = location.getWorld().getEnvironment() == Environment.NETHER
            ? RtpService.Destination.NETHER
            : RtpService.Destination.OVERWORLD;
         this.showTeleportFeedback(player, destination);
         this.purpleSphere(player);
         this.sendImmunityMessage(player);
      }
   }

   public void teleportToEndPlatform(Player player, World world) {
      if (world == null) {
         this.send(player, "world-not-found");
      } else {
         double x = this.plugin.getConfig().getDouble("portal-targets.end.x", 100.5);
         double y = this.plugin.getConfig().getDouble("portal-targets.end.y", 49.0);
         double z = this.plugin.getConfig().getDouble("portal-targets.end.z", 0.5);
         Location target = new Location(world, x, y, z);
         player.closeInventory();
         world.getChunkAtAsync(target.getBlockX() >> 4, target.getBlockZ() >> 4, true).thenAccept(chunk -> Bukkit.getScheduler().runTask(this.plugin, () -> {
            chunk.load(true);
            this.ensureEndPlatform(target);
            player.teleport(target, TeleportCause.PLUGIN);
            this.giveDamageProtection(player);
            this.showTeleportFeedback(player, RtpService.Destination.END);
            this.purpleSphere(player);
            this.sendImmunityMessage(player);
         }));
      }
   }

   private void ensureEndPlatform(Location target) {
      World world = target.getWorld();
      if (world != null) {
         int centerX = target.getBlockX();
         int centerZ = target.getBlockZ();
         int floorY = target.getBlockY() - 1;

         for (int x = centerX - 2; x <= centerX + 2; x++) {
            for (int z = centerZ - 2; z <= centerZ + 2; z++) {
               world.getBlockAt(x, floorY, z).setType(Material.OBSIDIAN, false);

               for (int y = floorY + 1; y <= floorY + 3; y++) {
                  world.getBlockAt(x, y, z).setType(Material.AIR, false);
               }
            }
         }
      }
   }

   public boolean hasDamageProtection(UUID uuid) {
      Long until = this.damageProtection.get(uuid);
      if (until == null) {
         return false;
      } else if (System.currentTimeMillis() >= until) {
         this.damageProtection.remove(uuid);
         return false;
      } else {
         return true;
      }
   }

   private void giveDamageProtection(Player player) {
      long seconds = this.plugin.getConfig().getLong("rtp.damage-immunity-seconds", 10L);
      this.damageProtection.put(player.getUniqueId(), System.currentTimeMillis() + seconds * 1000L);
   }

   private void sendImmunityMessage(Player player) {
      int seconds = this.plugin.getConfig().getInt("rtp.damage-immunity-seconds", 10);
      player.sendMessage(TextUtil.text("&8► &7&oDu hast nun noch &e&o" + seconds + " Sekunden"));
      player.sendMessage(TextUtil.text("  &7&oSchadensimmunität!"));
   }

   private void showTeleportFeedback(Player player, RtpService.Destination destination) {
      String arrow;
      String text;
      switch (destination) {
         case OVERWORLD:
            arrow = "&2►";
            text = "&7&oTeleportiere in die Overworld...";
            break;
         case NETHER:
            arrow = "&c►";
            text = "&7&oTeleportiere in den Nether...";
            break;
         case END:
            arrow = "&5►";
            text = "&7&oTeleportiere ins Ende...";
            break;
         default:
            throw new IllegalStateException();
      }

      player.showTitle(
         Title.title(TextUtil.text(arrow), TextUtil.text(text), Times.times(Duration.ofMillis(100L), Duration.ofMillis(1500L), Duration.ofMillis(200L)))
      );
      player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.9F, 1.0F);
   }

   private void purpleSphere(Player player) {
      DustOptions purple = new DustOptions(Color.fromRGB(180, 40, 255), 1.2F);
      int[] ticks = new int[]{0};
      int[] taskId = new int[1];
      taskId[0] = Bukkit.getScheduler().scheduleSyncRepeatingTask(this.plugin, () -> {
         if (player.isOnline() && ticks[0] < 10) {
            Location center = player.getLocation().clone().add(0.0, 1.0, 0.0);
            double radius = 1.35;

            for (double theta = 0.0; theta <= Math.PI; theta += Math.PI / 8) {
               for (double phi = 0.0; phi < Math.PI * 2; phi += Math.PI / 8) {
                  double x = radius * Math.sin(theta) * Math.cos(phi);
                  double y = radius * Math.cos(theta);
                  double z = radius * Math.sin(theta) * Math.sin(phi);
                  player.getWorld().spawnParticle(Particle.DUST, center.clone().add(x, y, z), 1, 0.0, 0.0, 0.0, 0.0, purple);
               }
            }

            ticks[0]++;
         } else {
            Bukkit.getScheduler().cancelTask(taskId[0]);
         }
      }, 0L, 1L);
   }

   private void send(Player player, String key) {
      player.sendMessage(TextUtil.text(this.prefix() + this.plugin.getConfig().getString("messages." + key, "")));
   }

   private String prefix() {
      return this.plugin.getConfig().getString("messages.prefix", "");
   }

   private String money(double amount) {
      return String.format(Locale.GERMANY, "%,.0f", amount);
   }

   private record CacheKey(String worldName, RtpService.TeleportType type) {
   }

   private static final class CachedLocation {
      private final Location location;
      private final List<Chunk> ticketChunks;

      private CachedLocation(Location location, List<Chunk> ticketChunks) {
         this.location = location;
         this.ticketChunks = ticketChunks;
      }

      public Location location() {
         return this.location;
      }

      public List<Chunk> ticketChunks() {
         return this.ticketChunks;
      }
   }

   private enum Destination {
      OVERWORLD,
      NETHER,
      END;
   }

   public enum TeleportType {
      FREE,
      PAID;
   }
}
