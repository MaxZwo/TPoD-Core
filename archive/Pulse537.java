package de.maxzwo.tpodcore;
import java.util.*;import java.nio.file.*;import java.io.*;
public final class Pulse537 {
 record Active(Object block,String data,UUID token){}
 static final Map<String,Active> active=new HashMap<>();static final Properties journal=new Properties();static Object owner;static Path file;static boolean installed;
 static Object c(Object o,String m,Object...a)throws Exception{return Settings503.call(o,m,a);}
 static String key(Object block)throws Exception{return c(c(block,"getWorld"),"getUID")+":"+c(block,"getX")+":"+c(block,"getY")+":"+c(block,"getZ");}
 static Object attached(Object sign)throws Exception{
  Object block=c(sign,"getBlock"),data=c(block,"getBlockData");String kind=c(block,"getType").toString();Object face;
  if(kind.endsWith("_WALL_SIGN")||kind.endsWith("_WALL_HANGING_SIGN"))face=c(c(data,"getFacing"),"getOppositeFace");
  else if(kind.endsWith("_HANGING_SIGN"))face=Enum.valueOf((Class)Class.forName("org.bukkit.block.BlockFace"),"UP");
  else if(kind.endsWith("_SIGN"))face=Enum.valueOf((Class)Class.forName("org.bukkit.block.BlockFace"),"DOWN");
  else return null;
  return c(block,"getRelative",face);
 }
 public static boolean valid(Object sign){try{Object b=attached(sign);if(b==null||!Boolean.TRUE.equals(c(c(b,"getType"),"isSolid")))return false;if(Class.forName("org.bukkit.block.TileState").isInstance(c(b,"getState")))return false;return !c(b,"getType").toString().equals("REDSTONE_BLOCK")||active.containsKey(key(b));}catch(Exception e){PlayerSystems479.error(e);return false;}}
 static void save()throws Exception{if(file==null)return;Files.createDirectories(file.getParent());Path tmp=file.resolveSibling("signal-pulses.tmp");try(OutputStream out=Files.newOutputStream(tmp)){journal.store(out,"TPoD temporary signal blocks");}try{Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}}
 public static boolean pulse(Object sign){try{
  if(!valid(sign))return false;Object b=attached(sign);String key=key(b);Active previous=active.get(key);String data=previous==null?c(c(b,"getBlockData"),"getAsString").toString():previous.data;UUID token=UUID.randomUUID();
  if(previous==null){journal.setProperty(key,data);save();}active.put(key,new Active(b,data,token));
  try{SignalMask541.begin(b,data);Object redstone=Enum.valueOf((Class)Class.forName("org.bukkit.Material"),"REDSTONE_BLOCK");c(b,"setType",redstone,true);c(Settings503.stat("org.bukkit.Bukkit","getScheduler"),"runTaskLater",owner,(Runnable)()->restore(key,token),30L);return true;}
  catch(Exception e){restore(key,token);throw e;}
 }catch(Exception e){PlayerSystems479.error(e);return false;}}
 static void restore(String key,UUID token){Active state=active.get(key);if(state==null||token!=null&&!token.equals(state.token))return;try{SignalMask541.end(state.block);if(c(state.block,"getType").toString().equals("REDSTONE_BLOCK"))c(state.block,"setBlockData",Settings503.stat("org.bukkit.Bukkit","createBlockData",state.data),true);active.remove(key);journal.remove(key);save();}catch(Exception e){PlayerSystems479.error(e);}}
 static void recover(){for(String k:new ArrayList<>(journal.stringPropertyNames()))try{if(active.containsKey(k))continue;String[]a=k.split(":");if(a.length!=4)continue;Object w=Settings503.stat("org.bukkit.Bukkit","getWorld",UUID.fromString(a[0]));if(w==null)continue;Object b=c(w,"getBlockAt",Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]));if(c(b,"getType").toString().equals("REDSTONE_BLOCK"))c(b,"setBlockData",Settings503.stat("org.bukkit.Bukkit","createBlockData",journal.getProperty(k)),true);journal.remove(k);}catch(Exception e){PlayerSystems479.error(e);}try{save();}catch(Exception e){PlayerSystems479.error(e);}}
 static boolean guarded(Object b){try{return active.containsKey(key(b));}catch(Exception e){return false;}}
 public static void shutdown(){for(String k:new ArrayList<>(active.keySet()))restore(k,null);SignalMask541.stop();}
 public static void install(Object core)throws Exception{if(installed)return;SignalMask541.install(core);owner=core;file=((File)c(core,"getDataFolder")).toPath().resolve("signal-pulses.properties");if(Files.exists(file))try(InputStream in=Files.newInputStream(file)){journal.load(in);}recover();
 PlayerSystems479.event("org.bukkit.event.block.BlockBreakEvent",e->{try{if(guarded(c(e,"getBlock")))c(e,"setCancelled",true);}catch(Exception ex){PlayerSystems479.error(ex);}});
 for(String type:List.of("org.bukkit.event.block.BlockPistonExtendEvent","org.bukkit.event.block.BlockPistonRetractEvent"))PlayerSystems479.event(type,e->{try{for(Object b:(Collection<?>)c(e,"getBlocks"))if(guarded(b)){c(e,"setCancelled",true);break;}}catch(Exception ex){PlayerSystems479.error(ex);}});
 for(String type:List.of("org.bukkit.event.entity.EntityExplodeEvent","org.bukkit.event.block.BlockExplodeEvent"))PlayerSystems479.event(type,e->{try{((Collection<?>)c(e,"blockList")).removeIf(Pulse537::guarded);}catch(Exception ex){PlayerSystems479.error(ex);}});
 PlayerSystems479.event("org.bukkit.event.world.WorldUnloadEvent",e->{try{Object world=c(e,"getWorld");for(var item:new ArrayList<>(active.entrySet()))if(c(item.getValue().block,"getWorld").equals(world))restore(item.getKey(),null);}catch(Exception ex){PlayerSystems479.error(ex);}});
 PlayerSystems479.event("org.bukkit.event.world.WorldLoadEvent",e->recover());installed=true;
 }
}
