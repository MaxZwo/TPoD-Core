package de.maxzwo.tpodcore.special.emerald;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerFishEvent.State;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class EmeraldToolListener implements Listener {
   private static final double DROP_CHANCE = 0.005;
   private static final double EMERALD_CHANCE = 0.5;
   private final TPoDCore419 plugin;
   private final NamespacedKey emeraldBowProjectileKey;
   private final NamespacedKey smithingBarrierKey;

   public EmeraldToolListener(TPoDCore419 plugin) {
      this.plugin = plugin;
      this.emeraldBowProjectileKey = new NamespacedKey("specialitems", "emerald_bow_projectile");
      this.smithingBarrierKey = new NamespacedKey("specialitems", "emerald_smithing_barrier");
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onBlockBreak(BlockBreakEvent event) {
      Player player = event.getPlayer();
      ItemStack item = player.getInventory().getItemInMainHand();
      String type = this.plugin.si573_getItemFactory().getEmeraldToolType(item);
      if (type.equals("pickaxe") || type.equals("axe") || type.equals("hoe")) {
         this.tryEmeraldDropAtLocation(player, event.getBlock().getLocation().add(0.5, 0.5, 0.5));
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onEntityDeath(EntityDeathEvent event) {
      if (event.getEntity().getLastDamageCause() instanceof EntityDamageByEntityEvent damageEvent) {
         if (damageEvent.getDamager() instanceof Player player) {
            ItemStack var6 = player.getInventory().getItemInMainHand();
            if (this.plugin.si573_getItemFactory().isEmeraldTool(var6, "sword")) {
               this.tryEmeraldDropAtLocation(player, event.getEntity().getLocation());
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onShootBow(EntityShootBowEvent event) {
      if (event.getEntity() instanceof Player) {
         ItemStack bow = event.getBow();
         if (this.plugin.si573_getItemFactory().isEmeraldTool(bow, "bow")) {
            Entity projectile = event.getProjectile();
            projectile.getPersistentDataContainer().set(this.emeraldBowProjectileKey, PersistentDataType.BYTE, (byte)1);
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onEmeraldBowDamage(EntityDamageByEntityEvent event) {
      if (event.getDamager() instanceof Projectile projectile) {
         if (projectile.getPersistentDataContainer().has(this.emeraldBowProjectileKey, PersistentDataType.BYTE)) {
            if (event.getEntity() instanceof LivingEntity victim) {
               if (!(event.getFinalDamage() < victim.getHealth())) {
                  if (projectile.getShooter() instanceof Player player) {
                     this.tryEmeraldDropAtLocation(player, victim.getLocation());
                  }
               }
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onFishing(PlayerFishEvent event) {
      if (event.getState() == State.CAUGHT_FISH) {
         Player player = event.getPlayer();
         boolean emeraldRod = this.plugin.si573_getItemFactory().isEmeraldTool(player.getInventory().getItemInMainHand(), "fishing_rod")
            || this.plugin.si573_getItemFactory().isEmeraldTool(player.getInventory().getItemInOffHand(), "fishing_rod");
         if (emeraldRod) {
            this.tryEmeraldDropIntoInventory(player);
         }
      }
   }

   private Material rollEmeraldReward() {
      if (ThreadLocalRandom.current().nextDouble() >= 0.005) {
         return null;
      } else {
         return ThreadLocalRandom.current().nextDouble() < 0.5 ? Material.EMERALD : Material.EMERALD_BLOCK;
      }
   }

   private void tryEmeraldDropAtLocation(Player player, Location location) {
      Material reward = this.rollEmeraldReward();
      if (reward != null) {
         if (location.getWorld() != null) {
            location.getWorld().dropItemNaturally(location, new ItemStack(reward, 1));
            this.showEmeraldDropTitle(player);
         }
      }
   }

   private void tryEmeraldDropIntoInventory(Player player) {
      Material reward = this.rollEmeraldReward();
      if (reward != null) {
         ItemStack item = new ItemStack(reward, 1);
         Map<Integer, ItemStack> leftovers = player.getInventory().addItem(new ItemStack[]{item});
         if (!leftovers.isEmpty()) {
            leftovers.values().forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
         }

         this.showEmeraldDropTitle(player);
      }
   }

   private void showEmeraldDropTitle(Player player) {
      Component title = ((TextComponent)((TextComponent)Component.text("Smaragdgrüner Drop!").color(NamedTextColor.GREEN))
            .decoration(TextDecoration.BOLD, false))
         .decoration(TextDecoration.ITALIC, true);
      player.showTitle(Title.title(title, Component.empty(), Times.times(Duration.ofMillis(150L), Duration.ofMillis(1500L), Duration.ofMillis(300L))));
   }

   @EventHandler
   public void onPrepareSmithing(PrepareSmithingEvent event) {
      Inventory inventory = event.getInventory();
      ItemStack equipment = inventory.getItem(1);
      if (this.plugin.si573_getItemFactory().isEmeraldTool(equipment)) {
         ItemStack template = inventory.getItem(0);
         ItemStack addition = inventory.getItem(2);
         if (template != null || addition != null) {
            event.setResult(this.createSmithingBarrier());
         }
      }
   }

   @EventHandler
   public void onSmithingClick(InventoryClickEvent event) {
      if (event.getView().getTopInventory().getType() == InventoryType.SMITHING) {
         if (event.getRawSlot() == 3) {
            ItemStack clicked = event.getCurrentItem();
            if (this.isSmithingBarrier(clicked)) {
               event.setCancelled(true);
            }
         }
      }
   }

   private ItemStack createSmithingBarrier() {
      ItemStack barrier = new ItemStack(Material.BARRIER);
      ItemMeta meta = barrier.getItemMeta();
      if (meta == null) {
         return barrier;
      }

      ItemText584.name(meta, ((TextComponent)Component.text("Dies ist nicht möglich!").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false));
      Component line1 = ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.empty()
                     .append(((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY)).decoration(TextDecoration.ITALIC, true)))
                  .append(((TextComponent)Component.text("SpezialItems").color(NamedTextColor.AQUA)).decoration(TextDecoration.ITALIC, false)))
               .append(((TextComponent)Component.text(" können ").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true)))
            .append(((TextComponent)Component.text("nicht").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false)))
         .append(((TextComponent)Component.text(" mit").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true));
      Component line2 = ((TextComponent)Component.text("  Schmiedevorlagen aufgewertet").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true);
      Component line3 = ((TextComponent)Component.text("  werden.").color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, true);
      meta.lore(List.of(line1, line2, line3));
      meta.getPersistentDataContainer().set(this.smithingBarrierKey, PersistentDataType.BYTE, (byte)1);
      barrier.setItemMeta(meta);
      return barrier;
   }

   private boolean isSmithingBarrier(ItemStack item) {
      if (item != null && item.getType() == Material.BARRIER) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? false : meta.getPersistentDataContainer().has(this.smithingBarrierKey, PersistentDataType.BYTE);
      } else {
         return false;
      }
   }
}
