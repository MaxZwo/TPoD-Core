package de.maxzwo.tpodcore;
import org.bukkit.*;import org.bukkit.entity.Player;import org.bukkit.event.*;import org.bukkit.event.server.*;import org.bukkit.plugin.java.JavaPlugin;
/** Optional JobsReborn API hook, based on the provider's JobsLevelUpEvent contract. */
final class JobsCompat625 implements Listener{
 static JavaPlugin plugin;static boolean hooked;
 static void install(JavaPlugin p){plugin=p;Bukkit.getPluginManager().registerEvents(new JobsCompat625(),p);hook();}
 @EventHandler public void enabled(PluginEnableEvent e){if(e.getPlugin().getName().equals("Jobs")||e.getPlugin().getName().equals("JobsReborn"))hook();}
 static void hook(){if(hooked)return;var jobs=Bukkit.getPluginManager().getPlugin("Jobs");if(jobs==null)jobs=Bukkit.getPluginManager().getPlugin("JobsReborn");if(jobs==null||!jobs.isEnabled())return;try{Class<? extends Event>event=(Class<? extends Event>)Class.forName("com.gamingmesh.jobs.api.JobsLevelUpEvent",true,jobs.getClass().getClassLoader());Bukkit.getPluginManager().registerEvent(event,new JobsCompat625(),EventPriority.MONITOR,(listener,e)->{try{Object jobsPlayer=Settings503.call(e,"getPlayer");Object result=Settings503.call(jobsPlayer,"getPlayer");if(!(result instanceof Player p)||!p.isOnline())return;if(Bukkit.isPrimaryThread())Convenience624.noteJob(p);else Bukkit.getScheduler().runTask(plugin,()->Convenience624.noteJob(p));}catch(Exception ex){plugin.getLogger().log(java.util.logging.Level.WARNING,"Jobs-Level für /gg",ex);}},plugin,true);hooked=true;plugin.getLogger().info("Jobs-Level für /gg verknüpft.");}catch(ClassNotFoundException ex){plugin.getLogger().warning("Jobs-Plugin ohne unterstützte JobsLevelUpEvent-API: /gg bleibt für Crates aktiv.");}}
}
