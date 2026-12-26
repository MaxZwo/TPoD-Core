package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.event.*;import org.bukkit.event.world.*;import org.bukkit.plugin.java.JavaPlugin;import org.bukkit.scheduler.BukkitTask;import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
/** Choose the initial world before world entry; returning locations are never overwritten. */
final class FirstJoin652 implements Listener {
 static JavaPlugin plugin;static FirstJoin652 listener;static BukkitTask timer;static volatile Location spawn;
 static void snapshot(){World lobby=Navigation627.world("Lobby");if(lobby==null){spawn=null;return;}var c=plugin.getConfig();Location next=new Location(lobby,c.getDouble("spawn.x",.5),c.getDouble("spawn.y",64),c.getDouble("spawn.z",.5),(float)c.getDouble("spawn.yaw",0),(float)c.getDouble("spawn.pitch",0));spawn=finite(next)?next:null;}
 static boolean finite(Location at){return Double.isFinite(at.getX())&&Double.isFinite(at.getY())&&Double.isFinite(at.getZ())&&Float.isFinite(at.getYaw())&&Float.isFinite(at.getPitch());}
 @EventHandler(priority=EventPriority.HIGHEST)public void initial(AsyncPlayerSpawnLocationEvent event){if(!event.isNewPlayer())return;Location target=spawn;if(target!=null)event.setSpawnLocation(target.clone());else{event.getConnection().disconnect(Pets608.text("&cDer Lobby-Spawn ist gerade nicht verfügbar. Bitte versuche es gleich erneut."));plugin.getLogger().warning("Erstbeitritt angehalten: Lobby ist nicht geladen oder Spawn-Koordinaten ungültig.");}}
 @EventHandler public void load(WorldLoadEvent e){snapshot();}
 @EventHandler public void unload(WorldUnloadEvent e){if(spawn!=null&&spawn.getWorld()==e.getWorld())spawn=null;}
 static void install(JavaPlugin p){plugin=p;snapshot();listener=new FirstJoin652();Bukkit.getPluginManager().registerEvents(listener,p);timer=Bukkit.getScheduler().runTaskTimer(p,FirstJoin652::snapshot,20,20);}
 static void close(){if(timer!=null)timer.cancel();timer=null;if(listener!=null)HandlerList.unregisterAll(listener);listener=null;spawn=null;plugin=null;}
}
