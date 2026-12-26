package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.event.*;import org.bukkit.event.player.*;import org.bukkit.plugin.java.JavaPlugin;
public final class CommandVisibility615 implements Listener{
 static boolean hidden(String label){return label.substring(label.lastIndexOf(':')+1).equalsIgnoreCase("inventar");}
 public static List<?> filter(List<?> input){List<Object> out=new ArrayList<>();for(Object entry:input)try{var method=entry.getClass().getDeclaredMethod("command");method.setAccessible(true);String name=String.valueOf(method.invoke(entry));if(name.equalsIgnoreCase("smaragdgrünumwandler"))continue;out.add(entry);}catch(Exception ex){out.add(entry);}return out;}
 @EventHandler(priority=EventPriority.MONITOR)public void commands(PlayerCommandSendEvent e){e.getCommands().removeIf(CommandVisibility615::hidden);}
 static void install(JavaPlugin plugin){Bukkit.getPluginManager().registerEvents(new CommandVisibility615(),plugin);}
}
