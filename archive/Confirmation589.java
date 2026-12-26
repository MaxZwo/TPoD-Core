package de.maxzwo.tpodcore;
import org.bukkit.*;import org.bukkit.entity.Player;import org.bukkit.event.*;import org.bukkit.event.inventory.*;
public final class Confirmation589 implements Listener {
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void opened(InventoryOpenEvent e){if(!(e.getPlayer() instanceof Player p)||e.getInventory().getSize()!=5)return;var inv=e.getInventory();Bukkit.getScheduler().runTask(SpecialRewards576.plugin,()->{if(p.isOnline()&&p.getOpenInventory().getTopInventory()==inv)try{Confirm552.style(p,inv);}catch(Exception ex){SpecialRewards576.plugin.getLogger().warning("Bestätigungsmenü: "+ex.getMessage());}});}
}
