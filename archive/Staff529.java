package de.maxzwo.tpodcore;
import java.util.*;
/** Let player/team tracking settle before restoring a previously hidden glow. */
public final class Staff529 {
 static final Map<UUID,Object> pending=new HashMap<>();
 static Object c(Object p,String m,Object...a)throws Exception{return Settings503.call(p,m,a);}
 static boolean colorReady(Object p)throws Exception{
  Object api=Staff524.api;if(api==null)return true;
  Object tp=c(api,"getPlayer",Staff523.id(p)),names=c(api,"getNameTagManager");if(tp==null||names==null)return false;
  String base=RankBadges490.badge(p)+" "+Settings503.tagColor(p);
  c(names,"setPrefix",tp,base+"§r"+Settings503.tagColor(p));c(names,"setPrefix",tp,base);
  return true;
 }
 public static void cancel(Object p){pending.remove(Staff523.id(p));}
 public static void queue(Object p)throws Exception{
  UUID uid=Staff523.id(p);if(pending.containsKey(uid))return;Object token=new Object();pending.put(uid,token);
  Runnable task=()->{try{
   if(pending.get(uid)!=token)return;pending.remove(uid);
   if(!Boolean.TRUE.equals(c(p,"isOnline"))||Staff523.active(p)||!Settings503.on(p,"glow")||PlayerSystems479.rank(p)<2)return;
   RankBadges490.refresh();Staff528.prepare(p);if(colorReady(p))c(p,"setGlowing",true);
  }catch(Exception e){PlayerSystems479.error(e);}};
  try{Object scheduler=Settings503.stat("org.bukkit.Bukkit","getScheduler");Class.forName("org.bukkit.scheduler.BukkitScheduler").getMethod("runTaskLater",Class.forName("org.bukkit.plugin.Plugin"),Runnable.class,long.class).invoke(scheduler,Staff523.plugin,task,2L);}catch(Exception e){pending.remove(uid);throw e;}
 }
}
