package de.maxzwo.tpodcore;
import java.util.*;import java.lang.reflect.*;
/** A reversible LOOK-only goal; movement, trade data and the rest of the mob AI stay intact. */
public final class MobLook525 {
 static final Map<UUID,Entry> entries=new HashMap<>();static Object goals,key;static boolean warned;
 record Entry(Object mob,Object goal){}
 static Object c(Object o,String m,Object...a)throws Exception{return Settings503.call(o,m,a);}
 static boolean nearby(Object mob)throws Exception{Object target=c(mob,"getTarget");if(target!=null&&!Staff523.active(target))return false;for(Object p:(Collection<?>)c(mob,"getNearbyEntities",10.0,6.0,10.0))if(Staff523.active(p))return true;return false;}
 @SuppressWarnings({"unchecked","rawtypes"})
 static void install(Object mob)throws Exception{
  UUID uid=Staff523.id(mob);if(entries.containsKey(uid))return;
  float yaw=((Number)c(c(mob,"getLocation"),"getYaw")).floatValue(),pitch=((Number)c(c(mob,"getLocation"),"getPitch")).floatValue();
  Object goal=PlayerSystems479.proxy("com.destroystokyo.paper.entity.ai.Goal",(proxy,method,args)->{
   switch(method.getName()){
    case "shouldActivate":case "shouldStayActive":return nearby(mob);
    case "getKey":return key;
    case "getTypes":return EnumSet.of(Enum.valueOf((Class)Class.forName("com.destroystokyo.paper.entity.ai.GoalType"),"LOOK"));
    case "tick":look(mob,yaw,pitch);return null;
    case "start":case "stop":return null;
    default:return PlayerSystems479.objectMethod(proxy,method,args);
   }
  });c(goals,"addGoal",mob,0,goal);entries.put(uid,new Entry(mob,goal));
 }
 static void look(Object mob,float yaw,float pitch)throws Exception{
  Object closest=null;double distance=Double.MAX_VALUE;Object origin=c(mob,"getLocation");
  for(Object entity:(Collection<?>)c(mob,"getNearbyEntities",10.0,6.0,10.0)){
   if(!Class.forName("org.bukkit.entity.Player").isInstance(entity)||Staff523.active(entity))continue;
   double d=((Number)c(origin,"distanceSquared",c(entity,"getLocation"))).doubleValue();if(d<distance){distance=d;closest=entity;}
  }
  scrubBrain(mob);
  if(closest!=null){c(mob,"lookAt",closest);return;}
  Object handle=c(mob,"getHandle");c(handle,"setYHeadRot",yaw);c(handle,"setXRot",pitch);
 }
 static void scrubBrain(Object mob){try{
  Object brain=c(c(mob,"getHandle"),"getBrain");Class<?> memories=Class.forName("net.minecraft.world.entity.ai.memory.MemoryModuleType");
  for(String name:List.of("LOOK_TARGET","INTERACTION_TARGET","ATTACK_TARGET")){
   Object type=memories.getField(name).get(null),memory=c(brain,"getMemory",type);if(!(memory instanceof Optional<?>)||((Optional<?>)memory).isEmpty())continue;
   Object target=((Optional<?>)memory).get();boolean vanished=nativeVanished(target);
   if(!vanished)for(Class<?> cl=target.getClass();cl!=null&&cl!=Object.class;cl=cl.getSuperclass())for(Field f:cl.getDeclaredFields()){
    if(Modifier.isStatic(f.getModifiers())||f.getType().isPrimitive())continue;f.setAccessible(true);if(nativeVanished(f.get(target)))vanished=true;
   }
   if(vanished)c(brain,"eraseMemory",type);
  }
 }catch(Exception e){/* Older/custom mobs need only the public LOOK goal. */}}
 static boolean nativeVanished(Object entity){if(entity==null)return false;try{return Staff523.vanished.contains((UUID)c(entity,"getUUID"));}catch(Exception e){return false;}}
 public static void refresh(){try{
  if(goals==null){goals=Settings503.stat("org.bukkit.Bukkit","getMobGoals");Object nk=Class.forName("org.bukkit.NamespacedKey").getConstructor(Class.forName("org.bukkit.plugin.Plugin"),String.class).newInstance(Staff523.plugin,"vanish_look");key=Settings503.stat("com.destroystokyo.paper.entity.ai.GoalKey","of",Class.forName("org.bukkit.entity.Mob"),nk);}
  Set<UUID> near=new HashSet<>();for(Object p:Staff523.players())if(Staff523.active(p))for(Object entity:(Collection<?>)c(p,"getNearbyEntities",12.0,8.0,12.0)){
   if(!Class.forName("org.bukkit.entity.Mob").isInstance(entity))continue;near.add(Staff523.id(entity));install(entity);scrubBrain(entity);
   Object target=c(entity,"getTarget");if(Staff523.active(target))c(entity,"setTarget",new Object[]{null});
  }
  for(UUID uid:new HashSet<>(entries.keySet()))if(!near.contains(uid)){Entry entry=entries.remove(uid);c(goals,"removeGoal",entry.mob,entry.goal);}
 }catch(Exception e){if(!warned){warned=true;PlayerSystems479.error(e);}}}
 public static void stop(){for(Entry entry:entries.values())try{c(goals,"removeGoal",entry.mob,entry.goal);}catch(Exception e){PlayerSystems479.error(e);}entries.clear();}
}
