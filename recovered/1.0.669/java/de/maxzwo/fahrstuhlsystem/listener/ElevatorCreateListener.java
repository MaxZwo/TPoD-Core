package de.maxzwo.fahrstuhlsystem.listener;

import de.maxzwo.fahrstuhlsystem.elevator.PendingCreate;
import de.maxzwo.fahrstuhlsystem.gui.CreateElevatorGui;
import de.maxzwo.fahrstuhlsystem.util.ColorUtil;
import de.maxzwo.tpodcore.TPoDCore334;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class ElevatorCreateListener implements Listener {
   private final TPoDCore334 plugin;

   public ElevatorCreateListener(TPoDCore334 var1) {
      this.plugin = var1;
   }

   @EventHandler
   public void onPlace(BlockPlaceEvent var1) {
      if (var1.getBlockPlaced().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
         String var2 = var1.getBlockPlaced().getWorld().getName();
         List var3 = this.plugin.getConfig().getStringList("fahrstuhl-system.settings.allowed-worlds");
         if (var3.isEmpty()) {
            var3 = List.of("CBBIG", "CBSMALL", "Builder_Welt");
         }

         if (var3.contains(var2)) {
            Player var4 = var1.getPlayer();
            if (!var4.hasPermission("fahrstuhl.create")) {
               String var7 = this.plugin.getConfig().getString("fahrstuhl-system.messages.no-permission", "&cDafür hast du keine Rechte.");
               if (var7 != null && !var7.isEmpty()) {
                  var4.sendMessage(ColorUtil.color(var7));
               }
            } else {
               Location var5 = var1.getBlockPlaced().getLocation();
               Location var6 = this.findOtherPressurePlate(var5);
               if (var6 != null) {
                  this.plugin.getElevatorManager().setPendingCreate(var4.getUniqueId(), new PendingCreate(var5, var6));
                  var4.openInventory(CreateElevatorGui.create(this.plugin));
               }
            }
         }
      }
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent var1) {
      Player var2 = var1.getPlayer();
      String var3 = this.plugin.getConfig().getString("afk.world", "afk");
      if (var2.getWorld() != null && var2.getWorld().getName().equalsIgnoreCase(var3)) {
         Bukkit.getScheduler().runTask(this.plugin, () -> {
            if (var2.isOnline()) {
               World var1x = Bukkit.getWorld("Lobby");
               if (var1x != null) {
                  var2.teleport(new Location(var1x, 0.5, 64.0, 0.5, 0.0F, 0.0F));
               }
            }
         });
      }
   }

   private Location findOtherPressurePlate(Location var1) {
      int var2 = this.plugin.getConfig().getInt("fahrstuhl-system.settings.max-distance", 50);

      for (int var3 = 1; var3 <= var2; var3++) {
         Location var4 = var1.clone().add(0.0, var3, 0.0);
         if (var4.getBlock().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
            return var4;
         }
      }

      for (int var5 = 1; var5 <= var2; var5++) {
         Location var6 = var1.clone().add(0.0, -var5, 0.0);
         if (var6.getBlock().getType() == Material.HEAVY_WEIGHTED_PRESSURE_PLATE) {
            return var6;
         }
      }

      return null;
   }
}
