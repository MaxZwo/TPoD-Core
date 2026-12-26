package de.maxzwo.fahrstuhlsystem.jumppad;

import de.maxzwo.fahrstuhlsystem.util.ColorUtil;
import de.maxzwo.tpodcore.TPoDCore334;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class JumpPadGuiListener implements Listener {
   private final TPoDCore334 plugin;

   public JumpPadGuiListener(TPoDCore334 var1) {
      this.plugin = var1;
   }

   private String title() {
      return ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.jumppads.gui.title", "&8        JumpPad erstellen?"));
   }

   @EventHandler
   public void onInventoryClick(InventoryClickEvent var1) {
      if (var1.getView().getTitle().equals(this.title())) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var2 = (Player)var1.getWhoClicked();
            int var3 = var1.getRawSlot();
            if (var3 >= 0 && var3 < 5) {
               if (var3 == 0) {
                  this.plugin.getPendingJumpPads().remove(var2.getUniqueId());
                  var2.closeInventory();
               } else if (var3 == 4) {
                  Location var4 = this.plugin.getPendingJumpPads().remove(var2.getUniqueId());
                  if (var4 == null) {
                     var2.closeInventory();
                  } else if (!var2.hasPermission("fahrstuhl.jumppad.create")) {
                     var2.closeInventory();
                  } else if (this.plugin.getJumpPadManager().isJumpPad(var4)) {
                     var2.closeInventory();
                  } else {
                     this.plugin.getJumpPadManager().createJumpPad(var4);
                     var2.closeInventory();
                     String var5 = this.plugin.getConfig().getString("fahrstuhl-system.jumppads.messages.created-off", "");
                     if (var5 != null && !var5.isEmpty()) {
                        var2.sendMessage(ColorUtil.color(var5));
                     }

                     var2.sendTitle(
                        ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.jumppads.titles.created", "&5✔")),
                        ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.jumppads.titles.created-subtitle", "&7&oJumpPad erstellt!")),
                        0,
                        24,
                        10
                     );
                     this.playCreateSound(var2);
                  }
               }
            }
         }
      }
   }

   private void playCreateSound(Player var1) {
      if (this.plugin.getConfig().getBoolean("fahrstuhl-system.jumppads.sounds.enabled", true)) {
         float var2 = (float)this.plugin.getConfig().getDouble("fahrstuhl-system.jumppads.sounds.volume", 1.0);

         try {
            var1.playSound(var1.getLocation(), Sound.BLOCK_BEACON_POWER_SELECT, var2, 1.8F);
         } catch (Throwable var6) {
         }

         try {
            var1.playSound(var1.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, var2 * 0.8F, 1.3F);
         } catch (Throwable var5) {
         }

         try {
            var1.playSound(var1.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, var2 * 0.8F, 1.7F);
         } catch (Throwable var4) {
         }
      }
   }

   @EventHandler
   public void onDrag(InventoryDragEvent var1) {
      if (var1.getView().getTitle().equals(this.title())) {
         var1.setCancelled(true);
      }
   }
}
