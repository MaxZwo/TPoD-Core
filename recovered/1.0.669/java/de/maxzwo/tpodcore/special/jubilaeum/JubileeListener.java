package de.maxzwo.tpodcore.special.jubilaeum;

import de.maxzwo.tpodcore.TPoDCore419;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.Particle.DustOptions;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.FireworkExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class JubileeListener implements Listener {
   private static final long COOLDOWN_MILLIS = 120000L;
   private static final int SHOW_DURATION_TICKS = 300;
   private final TPoDCore419 plugin;
   private final Set<String> activeCakes = new HashSet<>();
   private final Map<UUID, JubileeListener.FireworkData> fireworks = new HashMap<>();
   private static final DustOptions RED = new DustOptions(Color.fromRGB(255, 20, 20), 3.0F);
   private static final DustOptions LIGHT_RED = new DustOptions(Color.fromRGB(255, 95, 105), 2.8F);
   private static final DustOptions YELLOW = new DustOptions(Color.fromRGB(255, 245, 25), 3.0F);
   private static final DustOptions AQUA = new DustOptions(Color.fromRGB(45, 240, 255), 3.0F);
   private static final DustOptions BLUE = new DustOptions(Color.fromRGB(20, 35, 255), 3.0F);
   private static final DustOptions WHITE = new DustOptions(Color.fromRGB(255, 255, 255), 3.0F);
   private static final String[] HEART_PATTERN = new String[]{
      "00110001100", "01111011110", "11111111111", "11111111111", "11111111111", "01111111110", "00111111100", "00011111000", "00001110000", "00000100000"
   };
   private static final String[] TWO_PATTERN = new String[]{"0111110", "1100011", "0000011", "0000110", "0001100", "0011000", "0110000", "1100000", "1111111"};
   private static final String[] TP_PATTERN = new String[]{
      "1111111..1111110",
      "0011000..1100011",
      "0011000..1100011",
      "0011000..1111110",
      "0011000..1100000",
      "0011000..1100000",
      "0011000..1100000",
      "0011000..1100000"
   };

   public JubileeListener(TPoDCore419 plugin) {
      this.plugin = plugin;
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onInteract(PlayerInteractEvent event) {
      Player player = event.getPlayer();
      if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null && this.isActiveCake(event.getClickedBlock())) {
         event.setCancelled(true);
      } else if (event.getHand() == EquipmentSlot.HAND) {
         if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            ItemStack item = player.getInventory().getItemInMainHand();
            JubileeItemFactory factory = this.plugin.si573_getJubileeItemFactory();
            if (factory.isPixelCake(item)) {
               event.setCancelled(true);
               long remaining = factory.getRemainingCooldown(item);
               if (remaining > 0L) {
                  this.sendCooldown(player, remaining);
                  player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.9F, 1.0F);
               } else {
                  Block clicked = event.getClickedBlock();
                  if (clicked != null) {
                     BlockFace face = event.getBlockFace();
                     Block target = clicked.getRelative(face);
                     if (!target.getType().isAir()) {
                        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8F, 1.0F);
                     } else {
                        Block below = target.getRelative(BlockFace.DOWN);
                        if (!below.getType().isSolid()) {
                           player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8F, 1.0F);
                        } else if (!this.hasOpenSky(target)) {
                           this.sendNoSkyMessage(player);
                           player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.9F, 1.0F);
                        } else {
                           target.setType(Material.CAKE, true);
                           this.activeCakes.add(this.blockKey(target));
                           factory.setCooldownEnd(item, System.currentTimeMillis() + 120000L);
                           player.updateInventory();
                           Location center = target.getLocation().add(0.5, 0.5, 0.5);
                           player.showTitle(
                              Title.title(
                                 Component.empty(),
                                 Component.text("Viel Spaß beim Feuerwerk!", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, true),
                                 Times.times(Duration.ofMillis(200L), Duration.ofSeconds(3L), Duration.ofMillis(650L))
                              )
                           );
                           this.startCakeFlames(target);
                           this.startFireworkShow(player, center);
                           this.removeCakeLater(target);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onCakeBreak(BlockBreakEvent event) {
      if (this.isActiveCake(event.getBlock())) {
         event.setCancelled(true);
         event.getPlayer().playSound(event.getPlayer().getLocation(), Sound.ENTITY_VILLAGER_NO, 0.55F, 1.15F);
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void onFireworkExplode(FireworkExplodeEvent event) {
      Firework firework = event.getEntity();
      JubileeListener.FireworkData data = this.fireworks.remove(firework.getUniqueId());
      if (data != null) {
         Player viewer = this.plugin.getServer().getPlayer(data.viewerId());
         if (viewer != null) {
            Location explosion = firework.getLocation().clone();
            World world = explosion.getWorld();
            if (world != null) {
               world.spawnParticle(Particle.END_ROD, explosion, 12, 0.65, 0.65, 0.65, 0.035);
            }

            switch (data.type()) {
               case HEART:
                  this.showHeart(viewer, explosion);
                  break;
               case TWO:
                  this.showPixelRing(viewer, explosion, 3.4);
                  this.showPattern(viewer, explosion, TWO_PATTERN, AQUA, 0.58);
                  break;
               case TP:
                  this.showPixelRing(viewer, explosion, 4.0);
                  this.showPattern(viewer, explosion, TP_PATTERN, YELLOW, 0.5);
            }
         }
      }
   }

   private void showHeart(Player viewer, Location center) {
      this.showPattern(viewer, center, HEART_PATTERN, RED, 0.52);
      Location highlight = center.clone().add(0.0, 0.35, 0.0);
      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         World world = highlight.getWorld();
         if (world != null) {
            world.spawnParticle(Particle.DUST, highlight, 6, 0.3, 0.18, 0.3, 0.0, LIGHT_RED);
         }
      }, 2L);
   }

   private void startCakeFlames(final Block cake) {
      (new BukkitRunnable() {
         private int tick = 0;

         public void run() {
            if (this.tick >= 300) {
               this.cancel();
            } else if (!JubileeListener.this.isActiveCake(cake)) {
               this.cancel();
            } else {
               World world = cake.getWorld();
               Location center = cake.getLocation().add(0.5, 0.62, 0.5);
               double radius = 0.27;
               int flameCount = 6;
               double rotation = this.tick * 0.045;

               for (int i = 0; i < flameCount; i++) {
                  double angle = rotation + (Math.PI * 2) * i / flameCount;
                  double x = Math.cos(angle) * radius;
                  double z = Math.sin(angle) * radius;
                  Location flame = center.clone().add(x, 0.0, z);
                  world.spawnParticle(Particle.FLAME, flame, 1, 0.01, 0.035, 0.01, 0.0);
               }

               if (this.tick % 4 == 0) {
                  world.spawnParticle(Particle.FLAME, center, 1, 0.02, 0.03, 0.02, 0.0);
               }

               this.tick += 2;
            }
         }
      }).runTaskTimer(this.plugin, 0L, 2L);
   }

   private void startFireworkShow(final Player player, final Location center) {
      (new BukkitRunnable() {
         private int elapsed = 0;
         private int launchNumber = 0;

         public void run() {
            if (this.elapsed >= 300) {
               this.cancel();
            } else {
               JubileeListener.BurstType type = switch (this.launchNumber % 7) {
                  case 0 -> JubileeListener.BurstType.TP;
                  case 1 -> JubileeListener.BurstType.HEART;
                  case 2 -> JubileeListener.BurstType.TWO;
                  case 3 -> JubileeListener.BurstType.HEART;
                  case 4 -> JubileeListener.BurstType.TP;
                  case 5 -> JubileeListener.BurstType.HEART;
                  default -> JubileeListener.BurstType.TWO;
               };
               double x = ThreadLocalRandom.current().nextDouble(-5.0, 5.0);
               double z = ThreadLocalRandom.current().nextDouble(-4.0, 4.0);
               Location launch = center.clone().add(x, 0.15, z);
               JubileeListener.this.launchRealFirework(player, launch, type);
               this.launchNumber++;
               this.elapsed += 18;
            }
         }
      }).runTaskTimer(this.plugin, 0L, 18L);
   }

   private void launchRealFirework(Player viewer, Location location, JubileeListener.BurstType type) {
      World world = location.getWorld();
      if (world != null) {
         Firework firework = (Firework)world.spawn(location, Firework.class);
         FireworkMeta meta = firework.getFireworkMeta();
         meta.setPower(1);
         meta.addEffect(
            FireworkEffect.builder().with(Type.BALL).withColor(Color.WHITE).withFade(Color.fromRGB(210, 210, 210)).trail(true).flicker(true).build()
         );
         firework.setFireworkMeta(meta);
         firework.setShotAtAngle(false);
         this.fireworks.put(firework.getUniqueId(), new JubileeListener.FireworkData(viewer.getUniqueId(), type));
      }
   }

   private void showPattern(Player viewer, final Location center, final String[] pattern, final DustOptions color, final double pixelSize) {
      Vector look = viewer.getLocation().toVector().subtract(center.toVector());
      look.setY(0);
      if (look.lengthSquared() < 0.001) {
         look = new Vector(0, 0, 1);
      }

      look.normalize();
      final Vector right = new Vector(-look.getZ(), 0.0, look.getX());
      final Vector up = new Vector(0, 1, 0);
      int height = pattern.length;
      int width = 0;

      for (String row : pattern) {
         width = Math.max(width, row.length());
      }

      final double centerX = (width - 1) / 2.0;
      final double centerY = (height - 1) / 2.0;
      (new BukkitRunnable() {
         private int repetitions = 0;

         public void run() {
            if (this.repetitions >= 10) {
               this.cancel();
            } else {
               World world = center.getWorld();
               if (world == null) {
                  this.cancel();
               } else {
                  for (int row = 0; row < pattern.length; row++) {
                     String line = pattern[row];

                     for (int column = 0; column < line.length(); column++) {
                        if (line.charAt(column) == '1') {
                           double dx = (column - centerX) * pixelSize;
                           double dy = (centerY - row) * pixelSize;
                           Location particle = center.clone().add(right.clone().multiply(dx)).add(up.clone().multiply(dy));
                           world.spawnParticle(Particle.DUST, particle, 4, 0.025, 0.025, 0.025, 0.0, color);
                        }
                     }
                  }

                  this.repetitions++;
               }
            }
         }
      }).runTaskTimer(this.plugin, 0L, 2L);
   }

   private void showPixelRing(Player viewer, final Location center, final double radius) {
      Vector look = viewer.getLocation().toVector().subtract(center.toVector());
      look.setY(0);
      if (look.lengthSquared() < 0.001) {
         look = new Vector(0, 0, 1);
      }

      look.normalize();
      final Vector right = new Vector(-look.getZ(), 0.0, look.getX());
      final Vector up = new Vector(0, 1, 0);
      (new BukkitRunnable() {
         private int repetitions = 0;

         public void run() {
            if (this.repetitions >= 10) {
               this.cancel();
            } else {
               World world = center.getWorld();
               if (world == null) {
                  this.cancel();
               } else {
                  int points = 32;

                  for (int i = 0; i < points; i++) {
                     double angle = (Math.PI * 2) * i / points;
                     double x = Math.cos(angle) * radius;
                     double y = Math.sin(angle) * radius;

                     DustOptions particleColor = switch (i % 8) {
                        case 0, 1 -> JubileeListener.BLUE;
                        case 2, 3 -> JubileeListener.WHITE;
                        case 4 -> JubileeListener.RED;
                        case 5 -> JubileeListener.YELLOW;
                        case 6 -> JubileeListener.WHITE;
                        default -> JubileeListener.BLUE;
                     };
                     Location particle = center.clone().add(right.clone().multiply(x)).add(up.clone().multiply(y));
                     world.spawnParticle(Particle.DUST, particle, 4, 0.02, 0.02, 0.02, 0.0, particleColor);
                  }

                  this.repetitions++;
               }
            }
         }
      }).runTaskTimer(this.plugin, 0L, 2L);
   }

   private void removeCakeLater(Block cake) {
      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         this.activeCakes.remove(this.blockKey(cake));
         if (cake.getType() == Material.CAKE) {
            Location center = cake.getLocation().add(0.5, 0.45, 0.5);
            cake.setType(Material.AIR, false);
            cake.getWorld().spawnParticle(Particle.SMOKE, center, 8, 0.25, 0.1, 0.25, 0.01);
            cake.getWorld().playSound(center, Sound.BLOCK_CANDLE_EXTINGUISH, 0.75F, 1.1F);
         }
      }, 300L);
   }

   private boolean isActiveCake(Block block) {
      return block != null && block.getType() == Material.CAKE ? this.activeCakes.contains(this.blockKey(block)) : false;
   }

   private String blockKey(Block block) {
      return block.getWorld().getUID() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
   }

   private boolean hasOpenSky(Block target) {
      World world = target.getWorld();

      for (int y = target.getY() + 1; y < world.getMaxHeight(); y++) {
         if (!world.getBlockAt(target.getX(), y, target.getZ()).getType().isAir()) {
            return false;
         }
      }

      return true;
   }

   private void sendNoSkyMessage(Player player) {
      player.sendMessage(Component.text("Hier kannst du keinen Kuchen platzieren. Der", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
      player.sendMessage(Component.text("Kuchen muss unter freiem Himmel gesetzt werden!", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
   }

   private void sendCooldown(Player player, long remainingMillis) {
      long totalSeconds = Math.max(1L, (remainingMillis + 999L) / 1000L);
      long minutes = totalSeconds / 60L;
      long seconds = totalSeconds % 60L;
      String timeText;
      if (minutes == 0L) {
         timeText = seconds == 1L ? "1 Sekunde" : seconds + " Sekunden";
      } else if (seconds == 0L) {
         timeText = minutes == 1L ? "1 Minute" : minutes + " Minuten";
      } else {
         String minuteText = minutes == 1L ? "1 Minute" : minutes + " Minuten";
         String secondText = seconds == 1L ? "1 Sekunde" : seconds + " Sekunden";
         timeText = minuteText + " & " + secondText;
      }

      player.sendMessage(
         ((TextComponent)((TextComponent)Component.text("Dieser Kuchen hat noch ", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false))
               .append(Component.text(timeText, NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)))
            .append(Component.text(" Abklingzeit!", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false))
      );
   }

   private enum BurstType {
      HEART,
      TWO,
      TP;
   }

   private record FireworkData(UUID viewerId, JubileeListener.BurstType type) {
   }
}
