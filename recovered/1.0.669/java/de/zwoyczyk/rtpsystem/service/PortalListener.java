package de.zwoyczyk.rtpsystem.service;

import de.zwoyczyk.rtpsystem.RtpSystemPlugin;
import de.zwoyczyk.rtpsystem.gui.FarmweltMenu;
import de.zwoyczyk.rtpsystem.gui.PortalMenuHolder;
import de.zwoyczyk.rtpsystem.gui.PortalWorldMenu;
import java.util.Map;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;

public final class PortalListener implements Listener {
   private final RtpSystemPlugin plugin;

   public PortalListener(RtpSystemPlugin plugin) {
      this.plugin = plugin;
   }

   @EventHandler
   public void onPortal(PlayerPortalEvent event) {
      Player player = event.getPlayer();
      if (!this.isFarmWorld(player.getWorld())) {
         switch (event.getCause()) {
            case END_PORTAL:
               event.setCancelled(true);
               if (player.getOpenInventory().getTopInventory().getHolder() instanceof PortalMenuHolder) {
                  return;
               }

               PortalWorldMenu.open(this.plugin, player, PortalMenuHolder.Type.END);
               break;
            case NETHER_PORTAL:
               event.setCancelled(true);
               if (player.getOpenInventory().getTopInventory().getHolder() instanceof PortalMenuHolder) {
                  return;
               }

               PortalWorldMenu.open(this.plugin, player, PortalMenuHolder.Type.NETHER);
         }
      }
   }

   private boolean isFarmWorld(World world) {
      String current = world.getName();

      for (String path : new String[]{"worlds.overworld", "worlds.nether", "worlds.end"}) {
         for (Map<?, ?> map : this.plugin.getConfig().getMapList(path)) {
            String name = FarmweltMenu.value(map, "world", "");
            if (current.equalsIgnoreCase(name)) {
               return true;
            }
         }
      }

      return false;
   }
}
