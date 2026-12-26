package de.maxzwo.tpodcore;
import org.bukkit.Bukkit;import org.bukkit.plugin.Plugin;
public final class Shutdown574 {
 public static volatile boolean stopping;
 public static void start(){stopping=false;}
 public static void begin(){stopping=true;}
 public static void finish(Plugin owner){Bukkit.getScheduler().cancelTasks(owner);long end=System.nanoTime()+2_000_000_000L;while(System.nanoTime()<end&&Bukkit.getScheduler().getActiveWorkers().stream().anyMatch(w->w.getOwner()==owner)){try{Thread.sleep(10);}catch(InterruptedException e){Thread.currentThread().interrupt();break;}}}
}
