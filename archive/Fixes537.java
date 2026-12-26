package de.maxzwo.tpodcore;
public final class Fixes537 {
 static boolean installed;
 public static void created(Object p,String text){try{if(Format532.plain(text).toLowerCase(java.util.Locale.ROOT).contains("signalschild erstellt"))return;Shop536.action(p,text);}catch(Exception e){PlayerSystems479.error(e);}}
 public static String modify(String old,Object p){return old.isEmpty()||!Staff524.currentPack(p)?old:"&f\ue30b &aModify";}
 public static void unknown(Object e){try{Object sender=Settings503.call(e,"getSender");if(!Class.forName("org.bukkit.entity.Player").isInstance(sender))return;Settings503.call(e,"message",Unknown539.message());}catch(Exception ex){PlayerSystems479.error(ex);}}
 public static void install(Object core)throws Exception{if(installed)return;Pulse537.install(core);PlayerSystems479.event("org.bukkit.event.command.UnknownCommandEvent",Fixes537::unknown);installed=true;}
}
