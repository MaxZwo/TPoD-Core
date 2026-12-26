package de.maxzwo.fahrstuhlsystem.listener;

import de.maxzwo.fahrstuhlsystem.elevator.PendingCreate;
import de.maxzwo.fahrstuhlsystem.util.ColorUtil;
import de.maxzwo.tpodcore.TPoDCore334;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class ElevatorGuiListener implements Listener {
   private final TPoDCore334 plugin;

   public ElevatorGuiListener(TPoDCore334 var1) {
      this.plugin = var1;
   }

   private String title() {
      return ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.gui.title", "&8          Aufzug erstellen?"));
   }

   @EventHandler
   public void onClick(InventoryClickEvent var1) {
      if (var1.getView().getTitle().equals(this.title())) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player) {
            Player var2 = (Player)var1.getWhoClicked();
            int var3 = var1.getRawSlot();
            if (var3 >= 0 && var3 < 5) {
               if (var3 == 0) {
                  this.plugin.getElevatorManager().removePendingCreate(var2.getUniqueId());
                  var2.closeInventory();
                  this.playConfigured(
                     var2,
                     "fahrstuhl-system.sounds.cancel",
                     "BLOCK_NOTE_BLOCK_BASS",
                     1.0F,
                     (float)this.plugin.getConfig().getDouble("fahrstuhl-system.sounds.pitch-cancel", 0.8)
                  );
               } else if (var3 == 4) {
                  PendingCreate var4 = this.plugin.getElevatorManager().getPendingCreate(var2.getUniqueId());
                  if (var4 == null) {
                     var2.closeInventory();
                  } else if (this.plugin.getElevatorManager().exists(var4.first(), var4.second())) {
                     this.plugin.getElevatorManager().removePendingCreate(var2.getUniqueId());
                     var2.closeInventory();
                     var2.sendMessage(
                        ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.messages.already-exists", "&eDieser Aufzug existiert bereits."))
                     );
                  } else {
                     double var5 = this.plugin.getConfig().getDouble("fahrstuhl-system.settings.price", 500.0);
                     if (this.plugin.getEconomy() == null) {
                        var2.closeInventory();
                        var2.sendMessage(
                           ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.messages.no-economy", "&cKein Economy-System gefunden."))
                        );
                     } else if (!this.plugin.getEconomy().has(var2, var5)) {
                        var2.closeInventory();
                        var2.sendMessage(
                           ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.messages.not-enough-money", "&cDu hast nicht genug Münzen."))
                        );
                     } else {
                        EconomyResponse var7 = this.plugin.getEconomy().withdrawPlayer(var2, var5);
                        if (var7 != null && var7.transactionSuccess()) {
                           this.plugin.getElevatorManager().createElevator(var4.first(), var4.second());
                           this.plugin.getElevatorManager().removePendingCreate(var2.getUniqueId());
                           var2.closeInventory();
                           String var8 = this.plugin.getConfig().getString("fahrstuhl-system.messages.create-success-off", "");
                           if (var8 != null && !var8.isEmpty()) {
                              var2.sendMessage(ColorUtil.color(var8));
                           }

                           var2.sendTitle(
                              ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.titles.created", "&5✔")),
                              ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.titles.created-subtitle", "&7&oAufzug erstellt!")),
                              0,
                              24,
                              10
                           );
                           this.playCreateSound(var2);
                        } else {
                           var2.closeInventory();
                           var2.sendMessage(
                              ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.messages.not-enough-money", "&cDu hast nicht genug Münzen."))
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void playCreateSound(Player var1) {
      if (this.plugin.getConfig().getBoolean("fahrstuhl-system.sounds.enabled", true)) {
         float var2 = (float)this.plugin.getConfig().getDouble("fahrstuhl-system.sounds.volume", 1.0);
         this.playConfigured(
            var1,
            "fahrstuhl-system.sounds.create-1",
            "ENTITY_FIREWORK_ROCKET_LAUNCH",
            var2 * 0.9F,
            (float)this.plugin.getConfig().getDouble("fahrstuhl-system.sounds.pitch-create-1", 1.15)
         );
         this.playConfigured(
            var1,
            "fahrstuhl-system.sounds.create-2",
            "BLOCK_BEACON_POWER_SELECT",
            var2,
            (float)this.plugin.getConfig().getDouble("fahrstuhl-system.sounds.pitch-create-2", 1.8)
         );
         this.playConfigured(
            var1,
            "fahrstuhl-system.sounds.create-3",
            "ENTITY_ENDERMAN_TELEPORT",
            var2 * 0.8F,
            (float)this.plugin.getConfig().getDouble("fahrstuhl-system.sounds.pitch-create-3", 1.6)
         );
         this.playConfigured(
            var1,
            "fahrstuhl-system.sounds.create-4",
            "BLOCK_AMETHYST_BLOCK_RESONATE",
            var2 * 0.7F,
            (float)this.plugin.getConfig().getDouble("fahrstuhl-system.sounds.pitch-create-4", 1.7)
         );
      }
   }

   private void playConfigured(Player var1, String var2, String var3, float var4, float var5) {
      try {
         var1.playSound(var1.getLocation(), Sound.valueOf(this.plugin.getConfig().getString(var2, var3)), var4, var5);
      } catch (Throwable var7) {
      }
   }

   @EventHandler
   public void onDrag(InventoryDragEvent var1) {
      if (var1.getView().getTitle().equals(this.title())) {
         var1.setCancelled(true);
      }
   }
}
