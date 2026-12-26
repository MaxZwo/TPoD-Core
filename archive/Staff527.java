package de.maxzwo.tpodcore;
import java.util.*;import java.util.concurrent.ConcurrentHashMap;
/** Keep client-mounted labels free of independent display position updates. */
public final class Staff527 {
 static final Map<Integer,Map<UUID,String>> mounted=new ConcurrentHashMap<>();
 static final Map<Integer,Integer> owners=new ConcurrentHashMap<>();
 static final Map<Integer,String> texts=new ConcurrentHashMap<>();
 static final Map<Class<?>,java.lang.reflect.Field> ids600=new ConcurrentHashMap<>();
 static Object listener;static Object manager;static boolean installed;
 static Object c(Object o,String m,Object...a)throws Exception{return Settings503.call(o,m,a);}
 public static void install(Object protocol)throws Exception{
  if(installed)return;manager=protocol;
  Class<?> type=Class.forName("com.comphenix.protocol.PacketType$Play$Server");List<Object> types=new ArrayList<>();
  for(String name:List.of("ENTITY_TELEPORT","ENTITY_POSITION_SYNC","REL_ENTITY_MOVE","REL_ENTITY_MOVE_LOOK","ENTITY_LOOK","SPAWN_ENTITY"))try{types.add(type.getField(name).get(null));}catch(NoSuchFieldException ignore){}
  Object builder=Settings503.stat("com.comphenix.protocol.events.ListeningWhitelist","newBuilder");c(builder,"types",types);Object whitelist=c(builder,"build"),empty=Class.forName("com.comphenix.protocol.events.ListeningWhitelist").getField("EMPTY_WHITELIST").get(null);
  listener=PlayerSystems479.proxy("com.comphenix.protocol.events.PacketListener",(p,m,a)->{switch(m.getName()){
   case "getPlugin":return Staff523.plugin;case "getSendingWhitelist":return whitelist;case "getReceivingWhitelist":return empty;case "onPacketSending":packet(a[0]);return null;case "onPacketReceiving":return null;default:return PlayerSystems479.objectMethod(p,m,a);
  }});c(manager,"addPacketListener",listener);installed=true;
 }
 public static Map<UUID,String> track(int id){return mounted.computeIfAbsent(id,k->new ConcurrentHashMap<>());}
 static boolean positionPacket(Object handle){if(handle==null)return false;String name=handle.getClass().getName();return name.endsWith(".ClientboundTeleportEntityPacket")||name.endsWith(".ClientboundEntityPositionSyncPacket")||name.endsWith(".ClientboundAddEntityPacket")||name.contains(".ClientboundMoveEntityPacket$");}
 static int entityId(Object handle)throws Exception{java.lang.reflect.Field field=ids600.get(handle.getClass());if(field==null){for(Class<?> type=handle.getClass();type!=null&&field==null;type=type.getSuperclass())for(String name:List.of("id","entityId"))try{java.lang.reflect.Field candidate=type.getDeclaredField(name);if(candidate.getType()==int.class){candidate.setAccessible(true);field=candidate;break;}}catch(NoSuchFieldException ignored){}if(field==null)throw new NoSuchFieldException("Entity-ID in "+handle.getClass().getName());ids600.put(handle.getClass(),field);}return field.getInt(handle);}
 public static void packet(Object event){try{
  Object packet=c(event,"getPacket"),handle=c(packet,"getHandle");
  // ProtocolLib can label a swing packet as teleport on26.3. Never use its cached integer modifier here.
  if(!positionPacket(handle))return;
  int id=entityId(handle);UUID viewer=Staff523.id(c(event,"getPlayer"));boolean spawn=handle.getClass().getName().endsWith(".ClientboundAddEntityPacket");
  if(spawn){Map<UUID,String> own=mounted.get(id);if(own!=null)own.remove(viewer);for(Map.Entry<Integer,Integer> entry:owners.entrySet())if(entry.getValue()==id){Map<UUID,String> state=mounted.get(entry.getKey());if(state!=null)state.remove(viewer);}return;}
  Map<UUID,String> viewers=mounted.get(id);if(viewers!=null&&viewers.containsKey(viewer))c(event,"setCancelled",true);
 }catch(Exception e){PlayerSystems479.error(e);}}
 public static boolean shouldMount(int entity,UUID viewer,String signature){return !signature.equals(track(entity).get(viewer));}
 public static void didMount(int entity,UUID viewer,String signature){track(entity).put(viewer,signature);}
 public static void hide(int entity,UUID viewer){Map<UUID,String> viewers=mounted.get(entity);if(viewers!=null)viewers.remove(viewer);}
 public static void remove(Object display){try{int id=((Number)c(display,"getEntityId")).intValue();mounted.remove(id);owners.remove(id);texts.remove(id);}catch(Exception e){PlayerSystems479.error(e);}}
}
