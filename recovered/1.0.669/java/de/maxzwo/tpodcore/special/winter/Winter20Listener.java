package de.maxzwo.tpodcore.special.winter;

import de.maxzwo.tpodcore.TPoDCore419;
import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Input;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.PolarBear;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowman;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

public class Winter20Listener implements Listener {
   private final TPoDCore419 plugin;
   private final NamespacedKey winterArrowKey;
   private final NamespacedKey snowmanKey;
   private final NamespacedKey snowmanOwnerKey;
   private final Map<UUID, UUID> activeSnowmen = new HashMap<>();
   private final Map<UUID, Boolean> spawning = new HashMap<>();
   private final Map<UUID, Input> playerInputs = new HashMap<>();

   public Winter20Listener(TPoDCore419 plugin) {
      this.plugin = plugin;
      this.winterArrowKey = new NamespacedKey("specialitems", "winter20_arrow");
      this.snowmanKey = new NamespacedKey("specialitems", "winter20_snowman");
      this.snowmanOwnerKey = new NamespacedKey("specialitems", "winter20_snowman_owner");
      Bukkit.getScheduler().runTask(plugin, this::removeAllSnowmen);
      Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
   }

   private void tick() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         this.checkExistingSnowman(player);
         this.tickNikolausParticles(player);
         this.controlSnowman(player);
      }

      this.tickWinterArrows();
   }

   private boolean hasFullWinterSet(Player player) {
      Winter20ItemFactory factory = this.plugin.si573_getWinter20ItemFactory();
      return factory.isArmorPiece(player.getInventory().getHelmet(), "head")
         && factory.isArmorPiece(player.getInventory().getChestplate(), "coat")
         && factory.isArmorPiece(player.getInventory().getLeggings(), "leggings")
         && factory.isArmorPiece(player.getInventory().getBoots(), "boots");
   }

   @EventHandler
   public void onSneak(PlayerToggleSneakEvent event) {
      Player player = event.getPlayer();
      UUID uuid = player.getUniqueId();
      if (!event.isSneaking()) {
         if (this.spawning.getOrDefault(uuid, false)) {
            this.spawning.remove(uuid);
            player.clearTitle();
            player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation().clone().add(0.0, 1.0, 0.0), 8, 0.35, 0.5, 0.35, 0.01);
         }
      } else if (!(player.getVehicle() instanceof Snowman)) {
         if (this.hasFullWinterSet(player)) {
            if (this.getActiveSnowman(player) == null) {
               if (!this.spawning.getOrDefault(uuid, false)) {
                  this.startSnowmanSequence(player);
               }
            }
         }
      }
   }

   private void startSnowmanSequence(Player player) {
      UUID uuid = player.getUniqueId();
      this.spawning.put(uuid, true);
      this.showSpawnProgress(player, 0);
      player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0F, 1.7F);

      for (int stage = 0; stage < 5; stage++) {
         int finalStage = stage;
         long delay = stage * 8L;
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (this.spawning.getOrDefault(uuid, false)) {
               if (!player.isOnline()) {
                  this.spawning.remove(uuid);
               } else if (!player.isSneaking()) {
                  this.spawning.remove(uuid);
                  player.clearTitle();
               } else if (!this.hasFullWinterSet(player)) {
                  this.spawning.remove(uuid);
                  player.clearTitle();
               } else {
                  this.showSpawnProgress(player, finalStage);
                  this.spawnCreationParticles(player.getLocation(), finalStage);
               }
            }
         }, delay);
      }

      Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         if (this.spawning.getOrDefault(uuid, false)) {
            this.spawning.remove(uuid);
            if (player.isOnline()) {
               if (!player.isSneaking()) {
                  player.clearTitle();
               } else if (!this.hasFullWinterSet(player)) {
                  player.clearTitle();
               } else if (this.getActiveSnowman(player) == null) {
                  this.spawnSnowman(player);
               }
            }
         }
      }, 40L);
   }

   private void showSpawnProgress(Player player, int stage) {
      Component title = ((TextComponent)((TextComponent)((TextComponent)Component.text("Schneemann").color(NamedTextColor.RED))
               .decoration(TextDecoration.BOLD, false))
            .append(((TextComponent)Component.text(" spawnt...").color(NamedTextColor.GRAY)).decoration(TextDecoration.BOLD, false)))
         .decoration(TextDecoration.ITALIC, false);
      Component progress = Component.empty();

      for (int i = 0; i < 5; i++) {
         boolean finished = i <= stage;
         Component square = ((TextComponent)Component.text("■").color(finished ? NamedTextColor.GOLD : NamedTextColor.RED)).decorate(TextDecoration.BOLD);
         progress = progress.append(square);
         if (i < 4) {
            progress = progress.append(Component.text(" "));
         }
      }

      player.showTitle(Title.title(title, progress, Times.times(Duration.ZERO, Duration.ofMillis(700L), Duration.ofMillis(100L))));
   }

   private void spawnCreationParticles(Location location, int stage) {
      World world = location.getWorld();
      if (world != null) {
         Location center = location.clone().add(0.0, 1.0, 0.0);
         int amount = 15 + stage * 8;
         world.spawnParticle(Particle.SNOWFLAKE, center, amount, 0.9, 1.3, 0.9, 0.035);
         world.spawnParticle(Particle.CLOUD, center, 5 + stage * 2, 0.65, 0.9, 0.65, 0.02);

         for (int i = 0; i < 10 + stage * 2; i++) {
            DustOptions dust = new DustOptions(this.randomChristmasColor(), 1.5F);
            world.spawnParticle(Particle.DUST, center, 1, 0.9, 1.15, 0.9, 0.0, dust);
         }
      }
   }

   private void spawnSnowman(Player player) {
      Location location = player.getLocation().clone();
      Vector forward = location.getDirection().clone();
      forward.setY(0);
      if (forward.lengthSquared() > 0.001) {
         forward.normalize();
         forward.multiply(1.3);
         location.add(forward);
      }

      Snowman snowman = (Snowman)player.getWorld().spawn(location, Snowman.class, entity -> {
         entity.setGlowing(true);
         entity.setInvulnerable(true);
         entity.setAI(true);
         entity.setTarget(null);
         entity.setGravity(true);
         entity.setPersistent(true);
         entity.setRemoveWhenFarAway(false);
         entity.getPersistentDataContainer().set(this.snowmanKey, PersistentDataType.BYTE, (byte)1);
         entity.getPersistentDataContainer().set(this.snowmanOwnerKey, PersistentDataType.STRING, player.getUniqueId().toString());
      });
      AttributeInstance maxHealth = snowman.getAttribute(Attribute.MAX_HEALTH);
      if (maxHealth != null) {
         maxHealth.setBaseValue(2.0);
      }

      snowman.setHealth(2.0);
      this.activeSnowmen.put(player.getUniqueId(), snowman.getUniqueId());
      Component spawnedTitle = ((TextComponent)((TextComponent)((TextComponent)Component.text("Schneemann").color(NamedTextColor.RED))
               .append(Component.text(" gespawnt...").color(NamedTextColor.GRAY)))
            .decoration(TextDecoration.BOLD, false))
         .decoration(TextDecoration.ITALIC, false);
      player.showTitle(Title.title(spawnedTitle, Component.empty(), Times.times(Duration.ofMillis(50L), Duration.ofMillis(1200L), Duration.ofMillis(250L))));
      this.playIceNote(location, 1.0F);
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.playIceNote(location, 1.25F), 5L);
      Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.playIceNote(location, 1.5F), 10L);
      this.startSnowmanParticles(snowman);
   }

   @EventHandler
   public void onPlayerInput(PlayerInputEvent event) {
      this.playerInputs.put(event.getPlayer().getUniqueId(), event.getInput());
   }

   private void controlSnowman(Player player) {
      if (player.getVehicle() instanceof Snowman snowman) {
         if (this.isOurSnowman(snowman)) {
            if (this.isOwner(snowman, player)) {
               snowman.setTarget(null);
               Input input = this.playerInputs.get(player.getUniqueId());
               if (input == null) {
                  input = player.getCurrentInput();
               }

               Vector forward = player.getLocation().getDirection().clone();
               forward.setY(0);
               if (!(forward.lengthSquared() < 1.0E-4)) {
                  forward.normalize();
                  Vector right = new Vector(-forward.getZ(), 0.0, forward.getX());
                  Vector movement = new Vector(0, 0, 0);
                  if (input.isForward()) {
                     movement.add(forward);
                  }

                  if (input.isBackward()) {
                     movement.subtract(forward);
                  }

                  if (input.isLeft()) {
                     movement.subtract(right);
                  }

                  if (input.isRight()) {
                     movement.add(right);
                  }

                  Vector oldVelocity = snowman.getVelocity();
                  if (movement.lengthSquared() > 1.0E-4) {
                     movement.normalize();
                     double speed = input.isSprint() ? 0.52 : 0.36;
                     movement.multiply(speed);
                     movement.setY(oldVelocity.getY());
                     snowman.setRotation(player.getLocation().getYaw(), 0.0F);
                     snowman.setVelocity(movement);
                  } else {
                     snowman.setVelocity(new Vector(0.0, oldVelocity.getY(), 0.0));
                  }

                  if (input.isJump() && snowman.isOnGround()) {
                     Vector jump = snowman.getVelocity();
                     jump.setY(0.48);
                     snowman.setVelocity(jump);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onSnowmanClick(PlayerInteractEntityEvent event) {
      if (event.getRightClicked() instanceof Snowman snowman) {
         if (this.isOurSnowman(snowman)) {
            Player player = event.getPlayer();
            if (this.isOwner(snowman, player)) {
               event.setCancelled(true);
               snowman.eject();
               snowman.addPassenger(player);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onSnowmanDamage(EntityDamageEvent event) {
      if (event.getEntity() instanceof Snowman snowman) {
         if (this.isOurSnowman(snowman)) {
            event.setCancelled(true);
            event.setDamage(0.0);
            if (snowman.isValid() && !snowman.isDead()) {
               snowman.setHealth(2.0);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onSnowmanCreateSnow(EntityBlockFormEvent event) {
      if (event.getEntity() instanceof Snowman snowman) {
         if (this.isOurSnowman(snowman)) {
            event.setCancelled(true);
         }
      }
   }

   private void checkExistingSnowman(Player player) {
      Snowman snowman = this.getActiveSnowman(player);
      if (snowman != null) {
         if (!this.hasFullWinterSet(player)) {
            this.despawnSnowmanForArmorChange(player, snowman);
         }
      }
   }

   private void despawnSnowmanForArmorChange(Player player, Snowman snowman) {
      if (player.getVehicle() != null) {
         player.leaveVehicle();
      }

      Location location = snowman.getLocation().clone().add(0.0, 1.0, 0.0);
      World world = location.getWorld();
      if (world != null) {
         world.spawnParticle(Particle.SNOWFLAKE, location, 35, 0.8, 1.2, 0.8, 0.05);
         world.spawnParticle(Particle.CLOUD, location, 15, 0.7, 0.9, 0.7, 0.03);
      }

      snowman.remove();
      this.activeSnowmen.remove(player.getUniqueId());
      player.sendMessage(
         ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("Dein Schneemann wurde despawnt!").color(NamedTextColor.RED)))
            .decoration(TextDecoration.ITALIC, false)
      );
      player.sendMessage(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("» ").color(NamedTextColor.DARK_GRAY))
                  .append(Component.text("Grund: ").color(NamedTextColor.RED)))
               .append(Component.text("Rüstungswechsel").color(NamedTextColor.YELLOW)))
            .decoration(TextDecoration.ITALIC, false)
      );
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      Player player = event.getPlayer();
      this.removeSnowman(player);
      this.spawning.remove(player.getUniqueId());
      this.playerInputs.remove(player.getUniqueId());
   }

   @EventHandler
   public void onWorldChange(PlayerChangedWorldEvent event) {
      Player player = event.getPlayer();
      this.removeSnowman(player);
      this.spawning.remove(player.getUniqueId());
      this.playerInputs.remove(player.getUniqueId());
      player.clearTitle();
   }

   private void removeSnowman(Player player) {
      Snowman snowman = this.getActiveSnowman(player);
      if (snowman != null) {
         if (player.getVehicle() == snowman) {
            player.leaveVehicle();
         }

         snowman.eject();
         snowman.remove();
      }

      this.activeSnowmen.remove(player.getUniqueId());
   }

   public void removeAllSnowmen() {
      for (World world : Bukkit.getWorlds()) {
         for (Snowman snowman : world.getEntitiesByClass(Snowman.class)) {
            if (this.isOurSnowman(snowman)) {
               snowman.eject();
               snowman.remove();
            }
         }
      }

      this.activeSnowmen.clear();
      this.spawning.clear();
      this.playerInputs.clear();
   }

   private Snowman getActiveSnowman(Player player) {
      UUID snowmanUuid = this.activeSnowmen.get(player.getUniqueId());
      if (snowmanUuid == null) {
         return null;
      }

      if (Bukkit.getEntity(snowmanUuid) instanceof Snowman snowman) {
         if (!snowman.isDead() && snowman.isValid()) {
            return snowman;
         }

         this.activeSnowmen.remove(player.getUniqueId());
         return null;
      } else {
         this.activeSnowmen.remove(player.getUniqueId());
         return null;
      }
   }

   private boolean isOurSnowman(Snowman snowman) {
      return snowman.getPersistentDataContainer().has(this.snowmanKey, PersistentDataType.BYTE);
   }

   private boolean isOwner(Snowman snowman, Player player) {
      String owner = (String)snowman.getPersistentDataContainer().get(this.snowmanOwnerKey, PersistentDataType.STRING);
      return owner != null && owner.equals(player.getUniqueId().toString());
   }

   private void playIceNote(Location location, float pitch) {
      World world = location.getWorld();
      if (world != null) {
         world.playSound(location, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.15F, pitch);
      }
   }

   private void startSnowmanParticles(Snowman snowman) {
      for (int i = 0; i < 28; i++) {
         int step = i;
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (!snowman.isDead() && snowman.isValid()) {
               this.spawnSnowmanParticleWave(snowman.getLocation().clone().add(0.0, 1.0, 0.0), step);
            }
         }, i * 2L);
      }
   }

   private void spawnSnowmanParticleWave(Location center, int step) {
      World world = center.getWorld();
      if (world != null) {
         for (int i = 0; i < 30; i++) {
            double angle = ThreadLocalRandom.current().nextDouble(0.0, Math.PI * 2);
            double radius = ThreadLocalRandom.current().nextDouble(0.25, 2.8);
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            double y = ThreadLocalRandom.current().nextDouble(-0.7, 3.0);
            Location particleLocation = center.clone().add(x, y, z);
            DustOptions dust = new DustOptions(this.randomChristmasColor(), ThreadLocalRandom.current().nextBoolean() ? 2.5F : 4.0F);
            world.spawnParticle(Particle.DUST, particleLocation, 1, 0.0, 0.0, 0.0, 0.0, dust);
         }

         world.spawnParticle(Particle.SNOWFLAKE, center, 15, 2.0, 2.5, 2.0, 0.04);
         if (step % 4 == 0) {
            world.spawnParticle(Particle.CLOUD, center, 10, 1.5, 1.5, 1.5, 0.035);
         }
      }
   }

   private Color randomChristmasColor() {
      return switch (ThreadLocalRandom.current().nextInt(7)) {
         case 0 -> Color.fromRGB(255, 25, 25);
         case 1 -> Color.fromRGB(180, 0, 0);
         case 2 -> Color.fromRGB(0, 160, 20);
         case 3 -> Color.fromRGB(0, 90, 10);
         case 4 -> Color.fromRGB(255, 230, 0);
         case 5 -> Color.fromRGB(250, 250, 250);
         default -> Color.fromRGB(205, 220, 215);
      };
   }

   private void tickNikolausParticles(Player player) {
      ItemStack helmet = player.getInventory().getHelmet();
      if (this.plugin.si573_getWinter20ItemFactory().isNikolausHead(helmet)) {
         Location location = player.getLocation().clone().add(0.0, 1.1, 0.0);
         player.getWorld().spawnParticle(Particle.SNOWFLAKE, location, 4, 0.45, 0.9, 0.45, 0.01);
         if (ThreadLocalRandom.current().nextInt(3) == 0) {
            DustOptions white = new DustOptions(Color.WHITE, 1.4F);
            player.getWorld().spawnParticle(Particle.DUST, location, 2, 0.5, 0.8, 0.5, 0.0, white);
         }
      }
   }

   @EventHandler
   public void onBowShoot(EntityShootBowEvent event) {
      if (event.getEntity() instanceof Player) {
         if (this.plugin.si573_getWinter20ItemFactory().isXmasBow(event.getBow())) {
            event.getProjectile().getPersistentDataContainer().set(this.winterArrowKey, PersistentDataType.BYTE, (byte)1);
         }
      }
   }

   private void tickWinterArrows() {
      for (World world : Bukkit.getWorlds()) {
         for (Arrow arrow : world.getEntitiesByClass(Arrow.class)) {
            if (arrow.getPersistentDataContainer().has(this.winterArrowKey, PersistentDataType.BYTE) && !arrow.isDead() && !arrow.isInBlock()) {
               Location location = arrow.getLocation();
               this.spawnArrowParticle(location, Color.RED);
               this.spawnArrowParticle(location, Color.GREEN);
               this.spawnArrowParticle(location, Color.YELLOW);
               this.spawnArrowParticle(location, Color.WHITE);
            }
         }
      }
   }

   private void spawnArrowParticle(Location location, Color color) {
      World world = location.getWorld();
      if (world != null) {
         DustOptions dust = new DustOptions(color, 1.2F);
         world.spawnParticle(Particle.DUST, location, 1, 0.08, 0.08, 0.08, 0.0, dust);
      }
   }

   @EventHandler
   public void onWinterArrowHit(ProjectileHitEvent event) {
      Projectile projectile = event.getEntity();
      if (projectile.getPersistentDataContainer().has(this.winterArrowKey, PersistentDataType.BYTE)) {
         Location location = projectile.getLocation();
         World world = location.getWorld();
         if (world != null) {
            for (int i = 0; i < 24; i++) {
               DustOptions dust = new DustOptions(this.randomChristmasColor(), 1.5F);
               world.spawnParticle(Particle.DUST, location, 1, 0.8, 0.8, 0.8, 0.0, dust);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
   public void onSnowBreak(BlockBreakEvent event) {
      Player player = event.getPlayer();
      ItemStack shovel = player.getInventory().getItemInMainHand();
      if (this.plugin.si573_getWinter20ItemFactory().isSnowShovel(shovel)) {
         Block center = event.getBlock();
         if (this.isSnow(center.getType())) {
            event.setCancelled(true);

            for (int x = -1; x <= 1; x++) {
               for (int z = -1; z <= 1; z++) {
                  Block block = center.getRelative(x, 0, z);
                  if (this.isSnow(block.getType())) {
                     this.breakSnowBlock(player, block, shovel);
                  }
               }
            }
         }
      }
   }

   private void breakSnowBlock(Player player, Block block, ItemStack shovel) {
      Collection<ItemStack> drops = block.getDrops(shovel, player);
      Location dropLocation = block.getLocation().add(0.5, 0.3, 0.5);
      block.setType(Material.AIR, false);

      for (ItemStack drop : drops) {
         if (drop != null && !drop.getType().isAir()) {
            player.getWorld().dropItemNaturally(dropLocation, drop);
         }
      }
   }

   private boolean isSnow(Material material) {
      return material == Material.SNOW || material == Material.SNOW_BLOCK || material == Material.POWDER_SNOW;
   }

   @EventHandler
   public void onLarsUse(PlayerInteractEvent event) {
      if (event.getHand() == EquipmentSlot.HAND) {
         if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            ItemStack item = player.getInventory().getItemInMainHand();
            if (this.plugin.si573_getWinter20ItemFactory().isLarsEgg(item)) {
               if (event.getClickedBlock() != null) {
                  event.setCancelled(true);
                  Location location = event.getClickedBlock().getRelative(event.getBlockFace()).getLocation().add(0.5, 0.0, 0.5);
                  PolarBear bear = (PolarBear)player.getWorld().spawn(location, PolarBear.class);
                  bear.customName(
                     ((TextComponent)((TextComponent)Component.text("Lars, der kleine Eisbär").color(NamedTextColor.AQUA))
                           .decoration(TextDecoration.BOLD, false))
                        .decoration(TextDecoration.ITALIC, false)
                  );
                  bear.setCustomNameVisible(true);
                  bear.setPersistent(true);
                  if (player.getGameMode() != GameMode.CREATIVE) {
                     item.setAmount(item.getAmount() - 1);
                  }
               }
            }
         }
      }
   }
}
