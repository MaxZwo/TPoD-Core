package de.maxzwo.fahrstuhlsystem.jumppad;

import de.maxzwo.tpodcore.JumpPadSound456;
import de.maxzwo.tpodcore.TPoDCore334;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.Vector;

public class JumpPadUseListener implements Listener {
   private final TPoDCore334 plugin;
   private final Map<UUID, Long> cooldownUntil = new HashMap<>();

   public JumpPadUseListener(TPoDCore334 var1) {
      this.plugin = var1;
   }

   @EventHandler
   public void onPhysical(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.PHYSICAL) {
         Block var2 = var1.getClickedBlock();
         if (var2 != null && var2.getType() == Material.LIGHT_WEIGHTED_PRESSURE_PLATE) {
            if (this.plugin.getJumpPadManager().isJumpPad(var2.getLocation())) {
               Player var3 = var1.getPlayer();
               long var4 = System.currentTimeMillis();
               UUID var6 = var3.getUniqueId();
               if (var4 >= this.cooldownUntil.getOrDefault(var6, 0L)) {
                  boolean var7 = var3.getFallDistance() >= 0.75F || var3.getVelocity().getY() < -0.16;
                  if (var7) {
                     this.launchBounce(var3);
                  } else {
                     this.launchForward(var3);
                  }

                  this.cooldownUntil.put(var6, var4 + this.plugin.getConfig().getLong("fahrstuhl-system.jumppads.settings.cooldown-ms", 650L));
                  this.playWhoosh(var3, var7);
               }
            }
         }
      }
   }

   private void launchForward(Player var1) {
      double var2 = this.plugin.getConfig().getDouble("fahrstuhl-system.jumppads.settings.forward-power", 2.25);
      Vector var4 = var1.getLocation().getDirection().clone().setY(0.0);
      if (var4.lengthSquared() < 1.0E-4) {
         var4 = new Vector(0.0, 0.0, 1.0);
      }

      var4.normalize().multiply(var2).setY(0.93);
      var1.setVelocity(var4);
   }

   private void launchBounce(Player var1) {
      double var2 = this.plugin.getConfig().getDouble("fahrstuhl-system.jumppads.settings.jump-forward-power", 0.1);
      double var4 = this.plugin.getConfig().getDouble("fahrstuhl-system.jumppads.settings.jump-upward-power", 1.25);
      Vector var6 = var1.getLocation().getDirection().clone().setY(0.0);
      if (var6.lengthSquared() < 1.0E-4) {
         var6 = new Vector(0.0, 0.0, 1.0);
      }

      var6.normalize().multiply(var2).setY(var4);
      var1.setVelocity(var6);
   }

   private void playWhoosh(Player var1, boolean var2) {
      JumpPadSound456.play(this.plugin, var1);
   }
}
