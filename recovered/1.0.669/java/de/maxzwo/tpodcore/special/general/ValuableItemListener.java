package de.maxzwo.tpodcore.special.general;

import de.maxzwo.tpodcore.Features607;
import de.maxzwo.tpodcore.Presentation606;
import de.maxzwo.tpodcore.TPoDCore419;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ValuableItemListener implements Listener {
   private final TPoDCore419 plugin;
   private final Map<UUID, Long> confirmationTimes = new HashMap<>();
   private final Map<UUID, ItemStack> confirmationItems = new HashMap<>();
   private static final long CONFIRMATION_TIME = 3000L;

   public ValuableItemListener(TPoDCore419 plugin) {
      this.plugin = plugin;
      Bukkit.getScheduler().runTaskLater(plugin, this::updateExistingItems, 2L);
   }

   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
   public void onDrop(PlayerDropItemEvent event) {
      if (!Presentation606.directDrop(event)) {
         Player player = event.getPlayer();
         Item itemEntity = event.getItemDrop();
         ItemStack stack = itemEntity.getItemStack();
         if (!this.isValuableItem(stack)) {
            this.clearConfirmation(player);
         } else {
            UUID uuid = player.getUniqueId();
            long now = System.currentTimeMillis();
            Long previousTime = this.confirmationTimes.get(uuid);
            ItemStack previousItem = this.confirmationItems.get(uuid);
            boolean confirmationStillValid = previousTime != null && now - previousTime <= 3000L;
            boolean sameItem = previousItem != null && this.isSameItem(previousItem, stack);
            if (confirmationStillValid && sameItem) {
               this.clearConfirmation(player);
               player.playSound(player.getLocation(), Sound.ENTITY_ITEM_FRAME_ADD_ITEM, 0.9F, 1.15F);
               Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                  if (itemEntity.isValid() && !itemEntity.isDead()) {
                     this.applyFloatingName(itemEntity);
                  }
               }, 1L);
            } else {
               event.setCancelled(true);
               player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0F, 1.0F);
               ItemStack copy = stack.clone();
               copy.setAmount(1);
               this.confirmationTimes.put(uuid, now);
               this.confirmationItems.put(uuid, copy);
               this.showWarning(player);
               Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                  Long storedTime = this.confirmationTimes.get(uuid);
                  if (storedTime != null && storedTime == now) {
                     this.confirmationTimes.remove(uuid);
                     this.confirmationItems.remove(uuid);
                  }
               }, 60L);
            }
         }
      }
   }

   private void showWarning(Player player) {
      Component title = ((TextComponent)((TextComponent)Component.text("Wertvolles Item!").color(TextColor.color(16755200))).decorate(TextDecoration.BOLD))
         .decoration(TextDecoration.ITALIC, false);
      Component subtitle = ((TextComponent)((TextComponent)((TextComponent)Component.text("Bestätige mit ").color(NamedTextColor.GRAY))
               .decoration(TextDecoration.ITALIC, true))
            .append(
               ((TextComponent)((TextComponent)Component.text("'Q'").color(TextColor.color(16755200))).decorate(TextDecoration.BOLD))
                  .decoration(TextDecoration.ITALIC, false)
            ))
         .append(((TextComponent)Component.text(" zum Droppen!").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true));
      player.showTitle(Title.title(title, subtitle, Times.times(Duration.ofMillis(100L), Duration.ofMillis(1300L), Duration.ofMillis(250L))));
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onItemSpawn(ItemSpawnEvent event) {
      Item itemEntity = event.getEntity();
      ItemStack stack = itemEntity.getItemStack();
      if (this.isValuableItem(stack)) {
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (itemEntity.isValid() && !itemEntity.isDead()) {
               this.applyFloatingName(itemEntity);
            }
         }, 1L);
      }
   }

   private void applyFloatingName(Item itemEntity) {
      if (itemEntity != null && itemEntity.isValid() && !itemEntity.isDead()) {
         ItemStack stack = itemEntity.getItemStack();
         Component itemName = this.getItemName(stack);
         if (itemName != null) {
            itemEntity.customName(itemName);
            itemEntity.setCustomNameVisible(true);
         }
      }
   }

   private Component getItemName(ItemStack stack) {
      if (stack != null && !stack.getType().isAir()) {
         ItemMeta meta = stack.getItemMeta();
         if (meta == null) {
            return null;
         }

         if (meta.hasCustomName()) {
            Component name = meta.customName();
            if (name != null) {
               return name;
            }
         }

         if (meta.hasDisplayName()) {
            Component name = meta.displayName();
            if (name != null) {
               return name;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private boolean isValuableItem(ItemStack var1) {
      return Features607.valuable(var1);
   }

   private boolean isSameItem(ItemStack first, ItemStack second) {
      if (first != null && second != null) {
         ItemStack a = first.clone();
         ItemStack b = second.clone();
         a.setAmount(1);
         b.setAmount(1);
         return a.isSimilar(b);
      } else {
         return false;
      }
   }

   private void clearConfirmation(Player player) {
      UUID uuid = player.getUniqueId();
      this.confirmationTimes.remove(uuid);
      this.confirmationItems.remove(uuid);
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      this.clearConfirmation(event.getPlayer());
   }

   private void updateExistingItems() {
      Bukkit.getWorlds().forEach(world -> world.getEntitiesByClass(Item.class).forEach(itemEntity -> {
         if (this.isValuableItem(itemEntity.getItemStack())) {
            this.applyFloatingName(itemEntity);
         }
      }));
   }
}
