package de.maxzwo.tpodcore;
import java.util.*;
public final class Staff525 {
 static final Map<UUID,Boolean> hiddenBefore=new HashMap<>();static Object protocol;
 static Object c(Object o,String m,Object...a)throws Exception{return Settings503.call(o,m,a);}
 static Object manager()throws Exception{if(protocol==null)protocol=Settings503.stat("com.comphenix.protocol.ProtocolLibrary","getProtocolManager");Staff527.install(protocol);return protocol;}
 static void visibility(Object p,boolean hide)throws Exception{
  Object api=Staff524.api;if(api==null)return;Object nm=c(api,"getNameTagManager"),tp=c(api,"getPlayer",Staff523.id(p));if(nm==null||tp==null)return;UUID uid=Staff523.id(p);
  if(hide){if(!hiddenBefore.containsKey(uid))hiddenBefore.put(uid,Boolean.TRUE.equals(c(nm,"hasHiddenNameTag",tp)));c(nm,"hideNameTag",tp);}
  else {Boolean before=hiddenBefore.remove(uid);if(Boolean.FALSE.equals(before))c(nm,"showNameTag",tp);}
 }
 public static void remove(UUID uid){try{Object p=Settings503.stat("org.bukkit.Bukkit","getPlayer",uid);if(p!=null)visibility(p,false);else hiddenBefore.remove(uid);}catch(Exception e){PlayerSystems479.error(e);}}
 public static String text(Object p)throws Exception{return Stream532.labelText(p);}

 static void mount(Object owner,Object display,Object viewer)throws Exception{
  Object type=Class.forName("com.comphenix.protocol.PacketType$Play$Server").getField("MOUNT").get(null);
  List<?> passengers=(List<?>)c(owner,"getPassengers");int[] ids=new int[passengers.size()+1];for(int i=0;i<passengers.size();i++)ids[i]=((Number)c(passengers.get(i),"getEntityId")).intValue();ids[ids.length-1]=((Number)c(display,"getEntityId")).intValue();int entity=((Number)c(display,"getEntityId")).intValue();UUID uid=Staff523.id(viewer);Staff527.owners.put(entity,((Number)c(owner,"getEntityId")).intValue());String signature=c(owner,"getEntityId")+":"+Arrays.toString(ids);if(!Staff527.shouldMount(entity,uid,signature))return;Object packet=Packets526.mount(type,((Number)c(owner,"getEntityId")).intValue(),ids);c(manager(),"sendServerPacket",viewer,packet);Staff527.didMount(entity,uid,signature);
 }
 public static void attach(Object p,Object display,Collection<?> online)throws Exception{
  manager();visibility(p,true);Staff527.track(((Number)c(display,"getEntityId")).intValue());
  int displayId=((Number)c(display,"getEntityId")).intValue();String text=text(p);if(!text.equals(Staff527.texts.get(displayId))){c(display,"text",Dialogs501.c(text));Staff527.texts.put(displayId,text);Staff528.position(display,p);}
  for(Object viewer:online){boolean show=(!Staff523.active(p)||Staff523.staff(viewer))&&!Objects.equals(Staff523.id(viewer),Staff523.id(p))&&Boolean.TRUE.equals(c(viewer,"canSee",p));
   if(show){c(viewer,"showEntity",Staff523.plugin,display);mount(p,display,viewer);}else {Staff527.hide(((Number)c(display,"getEntityId")).intValue(),Staff523.id(viewer));c(viewer,"hideEntity",Staff523.plugin,display);}
  }
 }
 public static void setup(Object d)throws Exception{
  c(d,"setTeleportDuration",0);c(d,"setInterpolationDuration",0);
  Object transform=c(d,"getTransformation"),translation=c(transform,"getTranslation");c(translation,"set",0.0f,0.225f,0.0f);c(d,"setTransformation",transform);
 }
}
