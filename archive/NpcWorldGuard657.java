package de.maxzwo.tpodcore;

import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mannequin;
import org.bukkit.event.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.RegisteredListener;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.Flags;

/**
 * WorldGuard 7.0.17 classifies mannequins as mobs, unlike decorative armor stands.
 * Delegate its real spawn listener, and waive ONLY its generic MOB_SPAWNING veto
 * during a synchronous, configured TPoD NPC spawn. Each other registered listener
 * still runs once, in its original position, and retains its own cancellation.
 * Explicit entity blacklists, halt-activity and failed region loads remain vetoes.
 * No region, world setting, plugin executor or third-party jar is modified.
 */
final class NpcWorldGuard657 {
 static final Map<RegisteredListener,RegisteredListener> delegates=new IdentityHashMap<>();
 static final String LISTENER="com.sk89q.worldguard.bukkit.listener.WorldGuardEntityListener";
 static void replace(Map<RegisteredListener,RegisteredListener> replacements){
  var handlers=CreatureSpawnEvent.getHandlerList();
  // Public Bukkit API; rebuild only the affected priority, preserving exact order.
  for(EventPriority priority:EventPriority.values()){
   var ordered=Arrays.stream(handlers.getRegisteredListeners()).filter(x->x.getPriority()==priority).toList();
   if(ordered.stream().noneMatch(replacements::containsKey))continue;
   ordered.forEach(handlers::unregister);
   for(var original:ordered)handlers.register(replacements.getOrDefault(original,original));
  }
 }
 static void install(){
  var wg=Bukkit.getPluginManager().getPlugin("WorldGuard");
  if(wg==null||!wg.isEnabled()||!wg.getDescription().getVersion().startsWith("7.0.17"))return;
  Map<RegisteredListener,RegisteredListener> changes=new IdentityHashMap<>();
  for(var original:CreatureSpawnEvent.getHandlerList().getRegisteredListeners()){
   if(original.getPlugin()!=wg||!original.getListener().getClass().getName().equals(LISTENER)||original.getPriority()!=EventPriority.HIGH||delegates.containsKey(original)||delegates.containsValue(original))continue;
   RegisteredListener wrapped=new RegisteredListener(original.getListener(),(listener,event)->{
    boolean before=event instanceof Cancellable c&&c.isCancelled();
    original.callEvent(event);
    if(!before&&event instanceof CreatureSpawnEvent spawn&&spawn.isCancelled()&&NpcMannequins654.requested(spawn.getEntity())){
     try{if(genericMobVetoOnly(spawn))spawn.setCancelled(false);}
     catch(RuntimeException|LinkageError failure){/* Fail closed on incompatible WorldGuard state/API. */}
    }
   },original.getPriority(),original.getPlugin(),original.isIgnoringCancelled());
   changes.put(original,wrapped);delegates.put(wrapped,original);
  }
  replace(changes);
 }
 static boolean genericMobVetoOnly(CreatureSpawnEvent event){
  if(!(event.getEntity() instanceof Mannequin)||event.getEntityType()!=EntityType.MANNEQUIN||event.getSpawnReason()!=CreatureSpawnEvent.SpawnReason.CUSTOM)return false;
  var wg=WorldGuard.getInstance();var global=wg.getPlatform().getGlobalStateManager();var world=global.get(BukkitAdapter.adapt(event.getEntity().getWorld()));
  if(global.activityHaltToggle||!global.useRegionsCreatureSpawnEvent||!world.useRegions||!world.blockPluginSpawning)return false;
  var type=BukkitAdapter.adapt(EntityType.MANNEQUIN);
  if(type==null||world.blockCreatureSpawn.contains(type))return false;
  var regions=wg.getPlatform().getRegionContainer().createQuery().getApplicableRegions(BukkitAdapter.adapt(event.getLocation()));
  if(regions.isVirtual()||regions.testState(null,Flags.MOB_SPAWNING))return false;
  var denied=regions.queryValue(null,Flags.DENY_SPAWN);
  return denied==null||!denied.contains(type);
 }
 static void close(){replace(delegates);delegates.clear();}
}
