package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.entity.*;import org.bukkit.event.*;import org.bukkit.event.player.*;import org.bukkit.event.entity.*;import org.bukkit.event.inventory.*;import org.bukkit.inventory.*;import org.bukkit.plugin.java.JavaPlugin;import org.bukkit.scheduler.BukkitTask;
/** Name-only normalization at creation, grant and hold boundaries; quantities and functional tags are preserved. */
public final class ItemRender609 implements Listener {
 static JavaPlugin plugin;static ItemRender609 listener;static BukkitTask timer;static final Set<UUID> queued=new HashSet<>();
 public static Object object(Object value){return value instanceof ItemStack item?ItemText584.normalize(item):value;}
 public static List<ItemStack> winnings(List<ItemStack> values){List<ItemStack> out=new ArrayList<>();for(ItemStack item:values)out.add(VanillaReward611.clean(ItemText584.normalize(item)));return out;}
 static void inventory(Inventory inv){ItemText584.inventory(inv);}
 static void refresh(Player p,boolean all){if(!p.isOnline())return;if(all)inventory(p.getInventory());else{int slot=p.getInventory().getHeldItemSlot();ItemStack old=p.getInventory().getItem(slot),next=ItemText584.normalize(old);if(old!=next)p.getInventory().setItem(slot,next);ItemStack off=p.getInventory().getItemInOffHand(),fixed=ItemText584.normalize(off);if(off!=fixed)p.getInventory().setItemInOffHand(fixed);}}
 static void later(Player p){if(!queued.add(p.getUniqueId()))return;Bukkit.getScheduler().runTask(plugin,()->{queued.remove(p.getUniqueId());refresh(p,true);});}
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void held(PlayerItemHeldEvent e){later(e.getPlayer());}
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void swap(PlayerSwapHandItemsEvent e){later(e.getPlayer());}
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void clicked(InventoryClickEvent e){if(e.getWhoClicked() instanceof Player p)later(p);}
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void opened(InventoryOpenEvent e){inventory(e.getInventory());if(e.getPlayer() instanceof Player p)refresh(p,true);}
 @EventHandler(priority=EventPriority.MONITOR)public void joined(PlayerJoinEvent e){refresh(e.getPlayer(),true);}
 @EventHandler(priority=EventPriority.LOWEST)public void command(PlayerCommandPreprocessEvent e){refresh(e.getPlayer(),true);}
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void pickup(EntityPickupItemEvent e){if(e.getEntity() instanceof Player p)later(p);}
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)public void spawned(ItemSpawnEvent e){ItemStack item=e.getEntity().getItemStack(),fixed=ItemText584.normalize(item);if(item!=fixed)e.getEntity().setItemStack(fixed);}
 static void templates(){for(var type:CrateEngine556.types.values())for(var reward:type.rewards){ItemStack fixed=ItemText584.normalize(reward.display);if(fixed!=reward.display){reward.display.setType(fixed.getType());reward.display.setItemMeta(fixed.getItemMeta());}for(int n=0;n<reward.items.size();n++)reward.items.set(n,ItemText584.normalize(reward.items.get(n)));}}
 public static void install(JavaPlugin p){if(listener!=null)return;plugin=p;templates();for(Player player:Bukkit.getOnlinePlayers())refresh(player,true);listener=new ItemRender609();Bukkit.getPluginManager().registerEvents(listener,p);timer=Bukkit.getScheduler().runTaskTimer(p,()->{for(Player player:Bukkit.getOnlinePlayers())refresh(player,false);},20,20);}
 public static void close(){if(timer!=null)timer.cancel();if(listener!=null)HandlerList.unregisterAll(listener);listener=null;queued.clear();plugin=null;}
}
