package de.maxzwo.tpodcore;
import org.bukkit.entity.Player;import org.bukkit.event.*;import org.bukkit.event.player.PlayerChangedWorldEvent;import org.bukkit.plugin.java.JavaPlugin;import net.kyori.adventure.text.Component;
/** Uses the original durable payout path exactly once; changes only the successful world-exit summary. */
public final class CrateExit654 implements Listener {
 static CrateExit654 listener;static final ThreadLocal<Boolean> worldExit=ThreadLocal.withInitial(()->false);
 public static boolean active(){return worldExit.get();}
 public static Component summary(CrateEngine556.Reward reward)throws Exception{
  Component out=Crates555.text("&cDu hast deine Crate-Öffnung abgebrochen. Dein Gewinn &c(").append(CratePresentation568.name(reward).hoverEvent(reward.display.asHoverEvent()));
  for(int i=1;i<reward.items.size();i++){var item=reward.items.get(i);Component name=item.getItemMeta().displayName();if(name==null)name=Crates555.text("&f"+GermanItems563.name(item));out=out.append(Crates555.text("&c, ")).append(name.hoverEvent(item.asHoverEvent()));if(item.getAmount()>1)out=out.append(Crates555.text(" &7["+item.getAmount()+"x]"));}
  if(!reward.items.isEmpty()&&reward.coins>0)out=out.append(Crates555.text("&c, &e"+CratePreview567.money(reward.coins)+" ⛂"));
  if(!reward.items.isEmpty())for(var e:reward.keys.entrySet())out=out.append(Crates555.text("&c, ")).append(CratePreview567.crateTitle(e.getKey())).append(Crates555.text(" &7["+e.getValue()+"x]"));
  return out.append(Crates555.text("&c) wurde dir dennoch gutgeschrieben!"));
 }
 static void changed(Player p){var animation=Crates555.animations.get(p.getUniqueId());if(animation==null)return;boolean previous=active();worldExit.set(true);try{animation.finish(true);}finally{if(previous)worldExit.set(true);else worldExit.remove();}}
 @EventHandler(priority=EventPriority.MONITOR)public void changed(PlayerChangedWorldEvent e){changed(e.getPlayer());}
 static void install(JavaPlugin p){listener=new CrateExit654();p.getServer().getPluginManager().registerEvents(listener,p);}
 static void close(){if(listener!=null)HandlerList.unregisterAll(listener);listener=null;worldExit.remove();}
}
