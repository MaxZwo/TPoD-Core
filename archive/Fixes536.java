package de.maxzwo.tpodcore;
import java.util.*;
public final class Fixes536 {
 static boolean installed;
 public static boolean adminName(String name){name=name.toLowerCase(Locale.ROOT);if(name.contains(":"))name=name.substring(name.indexOf(':')+1);return Set.of("admincooldown","admincooldowns","adminresourcepack","adminressourcenpack").contains(name);}
 public static void unknown(Object p)throws Exception{Format532.msg(p,"&cDieser Befehl existiert nicht!\n&8• &7Alle für dich ausführbaren Befehle: &e/befehle");}
 public static void install(Object core)throws Exception{if(installed)return;
  Signals536.install();
  PlayerSystems479.event("org.bukkit.event.entity.EntityPickupItemEvent",e->{try{if(Staff523.active(Settings503.call(e,"getEntity")))Settings503.call(e,"setCancelled",true);}catch(Exception ex){PlayerSystems479.error(ex);}});
  PlayerSystems479.event("org.bukkit.event.player.PlayerCommandSendEvent",e->{try{Object p=Settings503.call(e,"getPlayer");if(PlayerSystems479.rank(p)<13)((Collection<?>)Settings503.call(e,"getCommands")).removeIf(n->adminName(n.toString()));}catch(Exception ex){PlayerSystems479.error(ex);}});
  PlayerSystems479.event("org.bukkit.event.server.TabCompleteEvent",e->{try{Object p=Settings503.call(e,"getSender");if(PlayerSystems479.rank(p)<13)((Collection<?>)Settings503.call(e,"getCompletions")).removeIf(n->adminName(n.toString().replaceFirst("^/","")));}catch(Exception ex){PlayerSystems479.error(ex);}});
  PlayerSystems479.event("org.bukkit.event.player.PlayerCommandPreprocessEvent",e->{try{Object p=Settings503.call(e,"getPlayer");String name=Settings503.call(e,"getMessage").toString().substring(1).split("\\s+",2)[0];if(PlayerSystems479.rank(p)<13&&adminName(name)){Settings503.call(e,"setCancelled",true);unknown(p);}}catch(Exception ex){PlayerSystems479.error(ex);}});
  installed=true;
 }
}
