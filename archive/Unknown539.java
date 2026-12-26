package de.maxzwo.tpodcore;
public final class Unknown539 {
 public static Object message()throws Exception{return Format532.component("&cDieser Befehl existiert nicht!\n&8• &7Alle für dich ausführbaren Befehle: &e/befehle");}
 public static void preprocess(Object event){try{
  if(Boolean.TRUE.equals(Settings503.call(event,"isCancelled")))return;String raw=Settings503.call(event,"getMessage").toString().trim();if(!raw.startsWith("/"))return;String name=raw.substring(1).split("\\s+",2)[0];
  Object server=Settings503.stat("org.bukkit.Bukkit","getServer"),map=Settings503.call(server,"getCommandMap");if(!name.isEmpty()&&Settings503.call(map,"getCommand",name.toLowerCase(java.util.Locale.ROOT))!=null)return;
  Settings503.call(event,"setCancelled",true);Settings503.call(Settings503.call(event,"getPlayer"),"sendMessage",message());
 }catch(Exception e){PlayerSystems479.error(e);}}
}
