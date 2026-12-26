package de.zwoyczyk.rtpsystem.gui;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.util.TextUtil;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class MenuListener implements Listener {
   private final RtpSystemPlugin plugin;

   public MenuListener(RtpSystemPlugin plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onClick(InventoryClickEvent event) {
      if (event.getWhoClicked() instanceof Player player) {
         if (event.getInventory().getHolder() instanceof OverviewHolder) {
            event.setCancelled(true);
            if (event.getRawSlot() >= 0 && event.getRawSlot() < 45) {
               this.overviewClick(player, event.getRawSlot());
            }
         } else if (event.getInventory().getHolder() instanceof TeleportHolder holder) {
            event.setCancelled(true);
            if (event.getRawSlot() >= 0 && event.getRawSlot() < 27) {
               this.teleportClick(player, holder, event.getRawSlot());
            }
         } else if (event.getInventory().getHolder() instanceof CoinConfirmHolder holder) {
            event.setCancelled(true);
            if (event.getRawSlot() >= 0 && event.getRawSlot() < 5) {
               this.confirmClick(player, holder, event.getRawSlot());
            }
         } else {
            if (event.getInventory().getHolder() instanceof PortalMenuHolder holder) {
               event.setCancelled(true);
               if (event.getRawSlot() >= 0 && event.getRawSlot() < 5) {
                  this.portalClick(player, holder, event.getRawSlot());
               }
            }
         }
      }
   }

   private void overviewClick(Player player, int slot) {
      boolean nether;
      int index;
      if (slot >= 11 && slot <= 14) {
         nether = false;
         index = slot - 11;
      } else {
         if (slot < 29 || slot > 32) {
            return;
         }

         nether = true;
         index = slot - 29;
      }

      List<Map<?, ?>> worlds = this.plugin.getConfig().getMapList(nether ? "worlds.nether" : "worlds.overworld");
      if (index < worlds.size()) {
         Map<?, ?> map = worlds.get(index);
         if (!FarmweltMenu.booleanValue(map, "reachable", true)) {
            this.deny(player);
         } else {
            String displayName = FarmweltMenu.value(map, "display-name", "Farmwelt");
            String worldName = FarmweltMenu.value(map, "world", "");
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
               this.send(player, "world-not-found");
            } else {
               this.click(player);
               TeleportMenu.open(this.plugin, player, displayName, worldName, nether, TeleportHolder.ReturnTarget.OVERVIEW);
            }
         }
      }
   }

   private void teleportClick(Player player, TeleportHolder holder, int slot) {
      if (slot == 0) {
         this.click(player);
         if (holder.getReturnTarget() == TeleportHolder.ReturnTarget.NETHER_PORTAL) {
            PortalWorldMenu.open(this.plugin, player, PortalMenuHolder.Type.NETHER);
         } else {
            FarmweltMenu.open(this.plugin, player);
         }
      } else if (slot == 11) {
         if (this.plugin.getRtpService().isFreeCooldownActive(player, holder.getWorldName())) {
            this.deny(player);
         } else {
            this.click(player);
            player.closeInventory();
            boolean started = this.plugin.getRtpService().startFreeTeleport(player, Bukkit.getWorld(holder.getWorldName()));
            if (!started) {
               this.deny(player);
            }
         }
      } else if (slot == 15) {
         this.click(player);
         CoinConfirmMenu.open(this.plugin, player, holder.getDisplayName(), holder.getWorldName(), holder.isNether(), holder.getReturnTarget());
      } else {
         if (slot == 22) {
            this.click(player);
            this.plugin.getRtpService().teleportLastPosition(player, holder.getWorldName());
         }
      }
   }

   private void confirmClick(Player player, CoinConfirmHolder holder, int slot) {
      if (slot == 0) {
         this.click(player);
         TeleportMenu.open(this.plugin, player, holder.getDisplayName(), holder.getWorldName(), holder.isNether(), holder.getReturnTarget());
      } else {
         if (slot == 4) {
            this.click(player);
            boolean started = this.plugin.getRtpService().startPaidTeleport(player, Bukkit.getWorld(holder.getWorldName()));
            if (started) {
               player.closeInventory();
            } else {
               this.deny(player);
            }
         }
      }
   }

   private void portalClick(Player player, PortalMenuHolder holder, int slot) {
      if (slot >= 0 && slot <= 3) {
         boolean end = holder.getType() == PortalMenuHolder.Type.END;
         List<Map<?, ?>> worlds = this.plugin.getConfig().getMapList(end ? "worlds.end" : "worlds.nether");
         if (slot < worlds.size()) {
            Map<?, ?> map = worlds.get(slot);
            if (!FarmweltMenu.booleanValue(map, "reachable", true)) {
               this.deny(player);
            } else {
               String displayName = FarmweltMenu.value(map, "display-name", "Farmwelt");
               String worldName = FarmweltMenu.value(map, "world", "");
               World world = Bukkit.getWorld(worldName);
               if (world == null) {
                  this.send(player, "world-not-found");
               } else {
                  this.click(player);
                  if (end) {
                     this.plugin.getRtpService().teleportToEndPlatform(player, world);
                  } else {
                     TeleportMenu.open(this.plugin, player, displayName, worldName, true, TeleportHolder.ReturnTarget.NETHER_PORTAL);
                  }
               }
            }
         }
      }
   }

   private void click(Player player) {
      player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1.0F, 1.0F);
   }

   private void deny(Player player) {
      player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.9F, 1.0F);
   }

   private void send(Player player, String key) {
      player.sendMessage(TextUtil.text(this.plugin.getConfig().getString("messages.prefix", "") + this.plugin.getConfig().getString("messages." + key, "")));
   }
}
