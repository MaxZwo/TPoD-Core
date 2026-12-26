package de.maxzwo.tpodcore.special.utility;

import de.maxzwo.tpodcore.SpecialRewards576;
import de.maxzwo.tpodcore.SpecialSystems573;
import de.maxzwo.tpodcore.TPoDCore419;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class UtilityItemListener implements Listener {
   private final TPoDCore419 plugin;
   private final Set<String> placedBarriers = new HashSet<>();
   private final Set<String> placedLights = new HashSet<>();
   private final File blockDataFile;
   private final YamlConfiguration blockData;

   public UtilityItemListener(TPoDCore419 plugin) {
      this.plugin = plugin;
      if (!SpecialSystems573.getDataFolder(plugin).exists()) {
         SpecialSystems573.getDataFolder(plugin).mkdirs();
      }

      this.blockDataFile = new File(SpecialSystems573.getDataFolder(plugin), "utility-blocks.yml");
      this.blockData = YamlConfiguration.loadConfiguration(this.blockDataFile);
      this.loadPlacedBlocks();
      this.startVisibilityTask();
   }

   private void loadPlacedBlocks() {
      this.placedBarriers.clear();
      this.placedLights.clear();
      List<String> barrierList = this.blockData.getStringList("barriers");
      List<String> lightList = this.blockData.getStringList("lights");
      this.placedBarriers.addAll(barrierList);
      this.placedLights.addAll(lightList);
   }

   private void savePlacedBlocks() {
      this.blockData.set("barriers", this.placedBarriers.stream().sorted().toList());
      this.blockData.set("lights", this.placedLights.stream().sorted().toList());

      try {
         this.blockData.save(this.blockDataFile);
      } catch (IOException exception) {
         this.plugin.getLogger().severe("utility-blocks.yml konnte nicht gespeichert werden!");
         exception.printStackTrace();
      }
   }

   private String getBlockKey(Block block) {
      return block.getWorld().getUID().toString() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
   }

   private void registerBarrier(Block block) {
      this.placedBarriers.add(this.getBlockKey(block));
      this.savePlacedBlocks();
   }

   private void registerLight(Block block) {
      this.placedLights.add(this.getBlockKey(block));
      this.savePlacedBlocks();
   }

   private void unregisterBarrier(Block block) {
      this.placedBarriers.remove(this.getBlockKey(block));
      this.savePlacedBlocks();
   }

   private void unregisterLight(Block block) {
      this.placedLights.remove(this.getBlockKey(block));
      this.savePlacedBlocks();
   }

   private boolean isRegisteredBarrier(Block block) {
      return this.placedBarriers.contains(this.getBlockKey(block));
   }

   private boolean isRegisteredLight(Block block) {
      return this.placedLights.contains(this.getBlockKey(block));
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onInteract(PlayerInteractEvent event) {
      if (SpecialRewards576.allowUtility(event)) {
         if (event.getHand() == EquipmentSlot.HAND) {
            Player player = event.getPlayer();
            ItemStack item = player.getInventory().getItemInMainHand();
            UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
            boolean utility = factory.isBarrierGlass(item) || factory.isLightDust(item) || factory.isItemFrameWand(item);
            if (utility) {
               if (player.isSneaking() && event.getAction() == Action.RIGHT_CLICK_AIR) {
                  event.setCancelled(true);
                  this.plugin.si573_getUtilityMainMenu().open(player, item);
               } else if (factory.isBarrierGlass(item)) {
                  this.handleBarrier(event, player, item);
               } else {
                  if (factory.isLightDust(item)) {
                     this.handleLight(event, player, item);
                  }
               }
            }
         }
      }
   }

   private void handleBarrier(PlayerInteractEvent event, Player player, ItemStack item) {
      UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
      if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
         event.setCancelled(true);
         if (factory.getCharges(item) <= 0) {
            this.noCharges(player);
         } else {
            Block clicked = event.getClickedBlock();
            if (clicked != null) {
               Block target = clicked.getRelative(event.getBlockFace());
               if (!target.getType().isAir()) {
                  player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
               } else {
                  target.setType(Material.BARRIER, false);
                  this.registerBarrier(target);
                  factory.removeCharge(item);
                  player.getWorld().playSound(target.getLocation(), Sound.BLOCK_GLASS_PLACE, 1.0F, 1.0F);
               }
            }
         }
      } else {
         if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            Block block = event.getClickedBlock();
            if (block == null || block.getType() != Material.BARRIER) {
               return;
            }

            event.setCancelled(true);
            if (!this.isRegisteredBarrier(block)) {
               player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7F, 1.2F);
               return;
            }

            Location location = block.getLocation();
            this.unregisterBarrier(block);
            this.playBarrierBreakEffect(location);
            block.setType(Material.AIR, false);
            factory.addCharges(item, 1);
            player.getWorld().playSound(location, Sound.BLOCK_GLASS_BREAK, 1.0F, 1.0F);
         }
      }
   }

   private void playBarrierBreakEffect(Location blockLocation) {
      Location center = blockLocation.clone().add(0.5, 0.5, 0.5);
      DustOptions red = new DustOptions(Color.fromRGB(255, 30, 30), 1.1F);

      for (int delay = 0; delay <= 10; delay += 2) {
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            World world = center.getWorld();
            if (world != null) {
               world.spawnParticle(Particle.DUST, center, 8, 0.22, 0.22, 0.22, 0.0, red);
            }
         }, delay);
      }
   }

   private void handleLight(PlayerInteractEvent event, Player player, ItemStack item) {
      UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
      if (player.isSneaking() && event.getAction() == Action.LEFT_CLICK_BLOCK) {
         Block block = event.getClickedBlock();
         if (block != null && block.getType() == Material.LIGHT) {
            event.setCancelled(true);
            if (!this.isRegisteredLight(block)) {
               player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7F, 1.2F);
            } else if (block.getBlockData() instanceof Levelled levelled) {
               int next = levelled.getLevel() + 1;
               if (next > 15) {
                  next = 0;
               }

               levelled.setLevel(next);
               block.setBlockData(levelled, false);
               player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8F, 1.25F);
               player.sendActionBar(Component.text("Lichtlevel: ", NamedTextColor.AQUA).append(Component.text(next, NamedTextColor.YELLOW)));
            }
         }
      } else if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
         Block block = event.getClickedBlock();
         if (block != null && block.getType() == Material.LIGHT) {
            event.setCancelled(true);
            if (!this.isRegisteredLight(block)) {
               player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.7F, 1.2F);
            } else {
               Location location = block.getLocation();
               this.unregisterLight(block);
               block.setType(Material.AIR, false);
               factory.addCharges(item, 1);
               player.getWorld().playSound(location, Sound.BLOCK_GLASS_BREAK, 0.8F, 1.5F);
            }
         }
      } else {
         if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            event.setCancelled(true);
            if (factory.getCharges(item) <= 0) {
               this.noCharges(player);
               return;
            }

            Block clicked = event.getClickedBlock();
            if (clicked == null) {
               return;
            }

            Block target = clicked.getRelative(event.getBlockFace());
            if (!target.getType().isAir()) {
               player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
               return;
            }

            target.setType(Material.LIGHT, false);
            if (target.getBlockData() instanceof Levelled levelled) {
               levelled.setLevel(15);
               target.setBlockData(levelled, false);
            }

            this.registerLight(target);
            factory.removeCharge(item);
            player.getWorld().playSound(target.getLocation(), Sound.BLOCK_GLASS_PLACE, 0.8F, 1.4F);
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void onItemFrameInteract(PlayerInteractEntityEvent event) {
      if (SpecialRewards576.allowUtility(event)) {
         if (event.getHand() == EquipmentSlot.HAND) {
            if (event.getRightClicked() instanceof ItemFrame frame) {
               Player player = event.getPlayer();
               ItemStack item = player.getInventory().getItemInMainHand();
               UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();
               if (factory.isItemFrameWand(item) && player.isSneaking()) {
                  event.setCancelled(true);
                  if (!frame.isVisible()) {
                     frame.setVisible(true);
                     factory.addCharges(item, 1);
                     this.playItemFrameEffect(frame.getLocation());
                     player.getWorld().playSound(frame.getLocation(), Sound.ENTITY_ITEM_FRAME_ADD_ITEM, 1.0F, 1.1F);
                  } else if (factory.getCharges(item) <= 0) {
                     this.noCharges(player);
                  } else {
                     frame.setVisible(false);
                     factory.removeCharge(item);
                     this.playItemFrameEffect(frame.getLocation());
                     player.getWorld().playSound(frame.getLocation(), Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 1.0F, 1.1F);
                  }
               }
            }
         }
      }
   }

   private void playItemFrameEffect(Location location) {
      World world = location.getWorld();
      if (world != null) {
         DustOptions purple = new DustOptions(Color.fromRGB(180, 0, 220), 0.9F);
         world.spawnParticle(Particle.DUST, location.clone().add(0.0, 0.35, 0.0), 2, 0.08, 0.08, 0.08, 0.0, purple);
      }
   }

   private void startVisibilityTask() {
      Bukkit.getScheduler().runTaskTimer(this.plugin, () -> {
         UtilityItemFactory factory = this.plugin.si573_getUtilityItemFactory();

         for (Player player : Bukkit.getOnlinePlayers()) {
            ItemStack mainHand = player.getInventory().getItemInMainHand();
            ItemStack offHand = player.getInventory().getItemInOffHand();
            boolean barrierHeld = factory.isBarrierGlass(mainHand) || factory.isBarrierGlass(offHand);
            boolean lightHeld = factory.isLightDust(mainHand) || factory.isLightDust(offHand);
            if (barrierHeld) {
               this.showNearbyBarriers(player);
            }

            if (lightHeld) {
               this.showNearbyLights(player);
            }
         }
      }, 10L, 10L);
   }

   private void showNearbyBarriers(Player player) {
      int radius = 6;
      Location playerLocation = player.getLocation();
      World world = player.getWorld();
      DustOptions red = new DustOptions(Color.fromRGB(255, 40, 40), 0.85F);

      for (int x = -radius; x <= radius; x++) {
         for (int y = -radius; y <= radius; y++) {
            for (int z = -radius; z <= radius; z++) {
               Block block = world.getBlockAt(playerLocation.getBlockX() + x, playerLocation.getBlockY() + y, playerLocation.getBlockZ() + z);
               if (block.getType() == Material.BARRIER && this.isRegisteredBarrier(block)) {
                  Location center = block.getLocation().add(0.5, 0.5, 0.5);
                  player.spawnParticle(Particle.DUST, center, 1, 0.0, 0.0, 0.0, 0.0, red);
               }
            }
         }
      }
   }

   private void showNearbyLights(Player player) {
      int radius = 6;
      Location playerLocation = player.getLocation();
      World world = player.getWorld();
      DustOptions blue = new DustOptions(Color.fromRGB(80, 210, 255), 0.85F);

      for (int x = -radius; x <= radius; x++) {
         for (int y = -radius; y <= radius; y++) {
            for (int z = -radius; z <= radius; z++) {
               Block block = world.getBlockAt(playerLocation.getBlockX() + x, playerLocation.getBlockY() + y, playerLocation.getBlockZ() + z);
               if (block.getType() == Material.LIGHT && this.isRegisteredLight(block)) {
                  Location center = block.getLocation().add(0.5, 0.5, 0.5);
                  player.spawnParticle(Particle.DUST, center, 1, 0.0, 0.0, 0.0, 0.0, blue);
               }
            }
         }
      }
   }

   private void noCharges(Player player) {
      player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
      player.sendActionBar(Component.text("Keine Ladungen mehr!", NamedTextColor.RED));
   }
}
