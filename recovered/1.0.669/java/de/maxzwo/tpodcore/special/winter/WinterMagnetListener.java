package de.maxzwo.tpodcore.special.winter;

import de.maxzwo.tpodcore.TPoDCore419;
import java.time.Duration;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class WinterMagnetListener implements Listener {
   private static final double MAGNET_RADIUS = 5.0;
   private static final double PULL_STRENGTH = 0.28;
   private final TPoDCore419 plugin;

   public WinterMagnetListener(TPoDCore419 plugin) {
      this.plugin = plugin;
      Bukkit.getScheduler().runTaskTimer(plugin, this::tickMagnets, 1L, 2L);
   }

   @EventHandler
   public void onRightClick(PlayerInteractEvent event) {
      if (event.getAction() == Action.RIGHT_CLICK_AIR) {
         if (event.getHand() == EquipmentSlot.HAND) {
            Player player = event.getPlayer();
            ItemStack magnet = player.getInventory().getItemInMainHand();
            if (this.plugin.si573_getItemFactory().isWinterMagnet(magnet)) {
               event.setCancelled(true);
               boolean currentlyActive = this.plugin.si573_getItemFactory().isWinterMagnetActive(magnet);
               boolean newState = !currentlyActive;
               this.plugin.si573_getItemFactory().setWinterMagnetActive(magnet, newState);
               player.getInventory().setItemInMainHand(magnet);
               if (newState) {
                  player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 1.0F, 1.0F);
               } else {
                  player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_OFF, 1.0F, 1.0F);
               }

               this.showToggleTitle(player, newState);
            }
         }
      }
   }

   private void tickMagnets() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         ItemStack offHand = player.getInventory().getItemInOffHand();
         if (this.plugin.si573_getItemFactory().isWinterMagnet(offHand) && this.plugin.si573_getItemFactory().isWinterMagnetActive(offHand)) {
            this.pullNearbyItems(player);
         }
      }
   }

   private void pullNearbyItems(Player player) {
      for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 5.0, 5.0, 5.0)) {
         if (entity instanceof Item droppedItem) {
            ItemStack droppedStack = droppedItem.getItemStack();
            if (droppedStack.getType() != Material.DRAGON_EGG) {
               Vector target = player.getLocation().add(0.0, 1.0, 0.0).toVector();
               Vector current = droppedItem.getLocation().toVector();
               Vector direction = target.subtract(current);
               double distance = direction.length();
               if (!(distance < 0.15)) {
                  direction.normalize();
                  double strength = 0.28 + Math.min(distance * 0.025, 0.14);
                  direction.multiply(strength);
                  direction.setY(direction.getY() + 0.05);
                  droppedItem.setVelocity(direction);
               }
            }
         }
      }
   }

   private void showToggleTitle(Player player, boolean active) {
      Component title = ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("Spekulatius ").color(TextColor.color(16747520)))
                  .decorate(TextDecoration.BOLD))
               .append(((TextComponent)Component.text("Mag").color(NamedTextColor.DARK_RED)).decorate(TextDecoration.BOLD)))
            .append(((TextComponent)Component.text("net").color(NamedTextColor.DARK_BLUE)).decorate(TextDecoration.BOLD)))
         .decoration(TextDecoration.ITALIC, false);
      Component subtitle;
      if (active) {
         subtitle = ((TextComponent)((TextComponent)((TextComponent)Component.text("➜ ").color(NamedTextColor.DARK_GRAY))
                  .decoration(TextDecoration.BOLD, false))
               .append(((TextComponent)Component.text("Aktiviert").color(NamedTextColor.GREEN)).decoration(TextDecoration.BOLD, false)))
            .decoration(TextDecoration.ITALIC, false);
      } else {
         subtitle = ((TextComponent)((TextComponent)((TextComponent)Component.text("➜ ").color(NamedTextColor.DARK_GRAY))
                  .decoration(TextDecoration.BOLD, false))
               .append(((TextComponent)Component.text("Deaktiviert").color(NamedTextColor.RED)).decoration(TextDecoration.BOLD, false)))
            .decoration(TextDecoration.ITALIC, false);
      }

      player.showTitle(Title.title(title, subtitle, Times.times(Duration.ofMillis(150L), Duration.ofMillis(1200L), Duration.ofMillis(300L))));
   }
}
