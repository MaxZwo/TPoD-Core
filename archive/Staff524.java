package de.maxzwo.tpodcore;
import java.util.*;import java.util.function.Function;
public final class Staff524 {
 public static final String SHA="5b240472b008f837e519e0a9865be18f635757e1",MARK="%tpod_vanish%";
 static final Map<UUID,Boolean> restoreExternal=new HashMap<>();
 static Object api;static boolean registered;
 static Object c(Object p,String m,Object...a)throws Exception{return Settings503.call(p,m,a);}
 public static boolean pack(Object p){return Pack550.currentPack(p);}
 public static boolean currentPack(Object p){return Pack550.currentPack(p);}
 public static String label(Object p){return pack(p)?"&f\ue326":"&8&lVANISH";}
 public static boolean on(Object p,String key){return Settings503.on(p,key)&&(!key.equals("glow")||!Staff523.active(p));}
 public static void glow(Object p,boolean vanish)throws Exception{
  UUID uid=Staff523.id(p);
  if(vanish){restoreExternal.put(uid,Boolean.TRUE.equals(c(p,"isGlowing"))&&!Settings503.on(p,"glow"));PlayerEffects503.power(p,"glow",false);c(p,"setGlowing",false);}
  else {PlayerEffects503.power(p,"glow",false);if(Boolean.TRUE.equals(restoreExternal.remove(uid)))c(p,"setGlowing",true);}
 }
 public static String suffix(Object tabPlayer){try{Object p=Settings503.stat("org.bukkit.Bukkit","getPlayer",c(tabPlayer,"getUniqueId"));return Staff523.active(p)?" "+label(p).replace('&','§')+"§r":"";}catch(Exception e){return "";}}
 public static void refresh(){try{
  Object plugin=c(Settings503.stat("org.bukkit.Bukkit","getPluginManager"),"getPlugin","TAB");if(plugin==null||!Boolean.TRUE.equals(c(plugin,"isEnabled")))return;
  Object next=Class.forName("me.neznamy.tab.api.TabAPI",true,plugin.getClass().getClassLoader()).getMethod("getInstance").invoke(null);if(next==null)return;if(next!=api){api=next;registered=false;}
  if(!registered){c(c(api,"getPlaceholderManager"),"registerPlayerPlaceholder",MARK,250,(Function<Object,String>)Staff524::suffix);registered=true;}
  Object format=c(api,"getTabListFormatManager");
  for(Object p:Staff523.players()){
   Object tp=c(api,"getPlayer",Staff523.id(p));if(tp==null)continue;
   try{Object raw=c(format,"getCustomSuffix",tp);String existing=raw==null?"":raw.toString();if(existing.contains(MARK))continue;
   if(raw==null){try{raw=c(format,"getOriginalRawSuffix",tp);}catch(Exception e){raw=c(format,"getOriginalSuffix",tp);}existing=raw==null?"":raw.toString();}
   c(format,"setSuffix",tp,existing+MARK);
   }catch(Exception ex){if(!loading(ex))PlayerSystems479.error(ex);}
  }
 }catch(Exception e){if(!TabReady574.unavailable(e))PlayerSystems479.error(e);}}
 static boolean loading(Throwable error){Set<Throwable> seen=Collections.newSetFromMap(new IdentityHashMap<>());for(Throwable cause=error;cause!=null&&seen.add(cause);cause=cause.getCause())if(cause instanceof IllegalStateException&&"This player is not loaded yet. Try again later".equals(cause.getMessage()))return true;return false;}
 public static void quit(Object p){restoreExternal.remove(Staff523.id(p));}
}
