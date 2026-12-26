package de.zwoyczyk.rtpsystem.service;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public final class DamageProtectionListener implements Listener {
   private final RtpService rtpService;

   public DamageProtectionListener(RtpService rtpService) {
      this.rtpService = rtpService;
   }

   @EventHandler(ignoreCancelled = true)
   public void onDamage(EntityDamageEvent event) {
      if (event.getEntity() instanceof Player player && this.rtpService.hasDamageProtection(player.getUniqueId())) {
         event.setCancelled(true);
      }
   }
}
