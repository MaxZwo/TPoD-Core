package de.maxzwo.tpodcore;
/** Prepare the white display name and the colored scoreboard team before enabling glow. */
public final class Staff528 {
 // Minecraft 1.21.11: NAME_TAG and PASSENGER attachments both use player height.
 // Vanilla name text origin: attachment + 0.5 blocks.
 // A one-line TextDisplay adds (10 - 1) pixels * 0.025 blocks before drawing.
 // Match origins: playerHeight + translation + 9*0.025 = playerHeight + 0.5.
 private static final float NORMAL_NAME_TRANSLATION=(float)(0.5-9*0.025);

 static Object c(Object o,String m,Object...a)throws Exception{return Settings503.call(o,m,a);}
 public static boolean useLabel(Object p){return p!=null&&(Staff523.active(p)||Stream532.active(p)||(Settings503.on(p,"glow")&&PlayerSystems479.rank(p)>=2));}
 public static boolean badgesReady(Object p){return ResourcePack490.enabled()&&Boolean.TRUE.equals(ResourcePack490.value("rank-badges",true))&&!ResourcePack490.text("url","").isBlank();}
 public static void position(Object d,Object p)throws Exception{
  Object transform=c(d,"getTransformation"),translation=c(transform,"getTranslation");c(translation,"set",0.0f,Stream532.mode(p)?0.225f:NORMAL_NAME_TRANSLATION,0.0f);c(d,"setTransformation",transform);
 }
 public static void prepare(Object p)throws Exception{
  if(!useLabel(p))return;Staff524.refresh();Staff523.label(p,Staff523.players());
 }
 public static Object call(Object p,String method,Object[]a)throws Exception{
  if(method.equals("setGlowing")&&a.length==1){
   if(Boolean.TRUE.equals(a[0])){RankBadges490.refresh();prepare(p);if(!Boolean.TRUE.equals(c(p,"isGlowing"))){Staff529.queue(p);return null;}}
   else Staff529.cancel(p);
  }
  return c(p,method,a);
 }
 public static void finish(Object p,String effect)throws Exception{
  if(!effect.equals("glow"))return;
  if(!useLabel(p))Staff523.removeLabel(Staff523.id(p));
 }
 public static void install()throws Exception{
  PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent",e->{try{
   Object p=c(e,"getPlayer");c(p,"setGlowing",false);Staff524.refresh();RankBadges490.refresh();
   PlayerEffects503.power(p,"glow",false);
  }catch(Exception ex){PlayerSystems479.error(ex);}});
 }
}
