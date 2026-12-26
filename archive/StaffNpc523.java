package de.maxzwo.tpodcore;
import java.util.*;import java.util.concurrent.ConcurrentHashMap;import java.lang.reflect.*;
/** FancyNpcs rotations are per receiver. Preserve its configured pose while that receiver is vanished. */
public final class StaffNpc523 {
 static Object npcPlugin,manager,listener;static boolean warned;
 static final Map<Integer,byte[]> poses=new ConcurrentHashMap<>();
 static Object c(Object o,String m,Object...a)throws Exception{return Settings503.call(o,m,a);}
 public static void install(Object owner) {
  try{
   Object pm=Settings503.stat("org.bukkit.Bukkit","getPluginManager");npcPlugin=c(pm,"getPlugin","FancyNpcs");Object protocol=c(pm,"getPlugin","ProtocolLib");
   if(npcPlugin==null||protocol==null||!Boolean.TRUE.equals(c(npcPlugin,"isEnabled"))||!Boolean.TRUE.equals(c(protocol,"isEnabled")))return;
   manager=Settings503.stat("com.comphenix.protocol.ProtocolLibrary","getProtocolManager");
   Class<?> type=Class.forName("com.comphenix.protocol.PacketType$Play$Server");List<Object> types=new ArrayList<>();for(String name:List.of("ENTITY_LOOK","ENTITY_HEAD_ROTATION","REL_ENTITY_MOVE_LOOK"))types.add(type.getField(name).get(null));
   Object builder=Settings503.stat("com.comphenix.protocol.events.ListeningWhitelist","newBuilder");c(builder,"types",types);Object sending=c(builder,"build");Object empty=Class.forName("com.comphenix.protocol.events.ListeningWhitelist").getField("EMPTY_WHITELIST").get(null);
   listener=PlayerSystems479.proxy("com.comphenix.protocol.events.PacketListener",(o,m,a)->{switch(m.getName()){
    case "getPlugin":return owner;case "getSendingWhitelist":return sending;case "getReceivingWhitelist":return empty;case "onPacketSending":apply(a[0]);return null;case "onPacketReceiving":return null;default:return PlayerSystems479.objectMethod(o,m,a);
   }});c(manager,"addPacketListener",listener);refresh();
  }catch(Exception e){warn(e);}
 }
 static void warn(Exception e){if(!warned){warned=true;PlayerSystems479.error(e);}}
 public static void refresh(){if(npcPlugin==null||manager==null)return;try{
  Object nm;try{nm=c(npcPlugin,"getNpcManager");}catch(Exception e){nm=c(npcPlugin,"getNpcManagerImpl");}
  Map<Integer,byte[]> next=new HashMap<>();for(Object npc:(Collection<?>)c(nm,"getAllNpcs")){Object loc=c(c(npc,"getData"),"getLocation");if(loc==null)continue;int entity=((Number)c(npc,"getEntityId")).intValue();float yaw=((Number)c(loc,"getYaw")).floatValue(),pitch=((Number)c(loc,"getPitch")).floatValue();next.put(entity,new byte[]{angle(yaw),angle(pitch)});}
  poses.putAll(next);poses.keySet().retainAll(next.keySet());
 }catch(Exception e){warn(e);}}
 static byte angle(float degrees){return (byte)Math.floor(degrees*256.0/360.0);}
 public static void apply(Object event){try{
  if(!Staff523.active(c(event,"getPlayer")))return;Object packet=c(event,"getPacket");int entity=((Number)c(c(packet,"getIntegers"),"read",0)).intValue();byte[] pose=poses.get(entity);if(pose==null)return;
  Object copy=Packets526.copy(packet,c(event,"getPacketType")),bytes=c(copy,"getBytes");int size=((Number)c(bytes,"size")).intValue();if(size<1)return;c(bytes,"write",0,pose[0]);if(size>1)c(bytes,"write",1,pose[1]);c(event,"setPacket",copy);
 }catch(Exception e){warn(e);}}
 public static void stop(){try{if(manager!=null&&listener!=null)c(manager,"removePacketListener",listener);}catch(Exception e){warn(e);}poses.clear();listener=null;manager=null;npcPlugin=null;}
}
