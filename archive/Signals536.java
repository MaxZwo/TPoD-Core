package de.maxzwo.tpodcore;
import java.util.*;
public final class Signals536 {
 record Session(Object inventory,Object sign,UUID owner,boolean overview,Object holder){}
 static final Map<UUID,Session> sessions=new HashMap<>();static final Map<String,Boolean> readiness=new HashMap<>();static boolean installed;
 static Object c(Object o,String m,Object...a)throws Exception{return Shop536.c(o,m,a);}
 static Object manager()throws Exception{return Shop536.signal();}
 static double price(Object sign)throws Exception{return ((Number)c(manager(),"getPrice",sign)).doubleValue();}
 static UUID owner(Object sign)throws Exception{return (UUID)c(manager(),"getOwner",sign);}
 static long remaining(Object sign)throws Exception{return ((Number)c(manager(),"getRemainingCooldown",sign)).longValue();}
 static String seconds(long n){return n+(n==1?" Sekunde":" Sekunden");}
 static String fee(double p){return p<=0?"&a&oKostenlos":"&e&o"+Shop536.number(p)+" ⛂";}
 static void waitFor(Object p,Object sign)throws Exception{Shop536.sound(p,"block.note_block.bass",0.8f);Shop536.title(p,"&c&l✖","&7Abklingzeit: &e&o"+seconds(remaining(sign)));}
 static Object live(Object sign)throws Exception{return c(c(sign,"getBlock"),"getState");}
 public static void interact(Object listener,Object event){try{
  if(!c(event,"getAction").toString().equals("RIGHT_CLICK_BLOCK"))return;try{Object hand=c(event,"getHand");if(hand!=null&&!hand.toString().equals("HAND"))return;}catch(NoSuchMethodException ignored){}
  Object b=c(event,"getClickedBlock");if(b==null)return;Object sign=c(b,"getState");if(!Shop536.sign(sign)||!Boolean.TRUE.equals(c(manager(),"isSignalSign",sign)))return;c(event,"setCancelled",true);Object p=c(event,"getPlayer");UUID owner=owner(sign);
  if(Staff523.id(p).equals(owner)){if(Boolean.TRUE.equals(c(p,"isSneaking")))trigger(manager(),sign,p,false);else open(p,sign,true);return;}
  if(remaining(sign)>0){waitFor(p,sign);return;}
  if(((Number)c(Shop536.eco(),"getBalance",p)).doubleValue()<price(sign)){Shop536.poor(p,price(sign));return;}open(p,sign,false);
 }catch(Exception e){PlayerSystems479.error(e);}}
 static Object item(String material,String name,List<String>lore)throws Exception{return Ui501.item(material,name,lore);}
 static Object head(UUID uid,String name,List<String>lore)throws Exception{Object item=item("PLAYER_HEAD",name,lore),meta=c(item,"getItemMeta");c(meta,"setOwningPlayer",Settings503.stat("org.bukkit.Bukkit","getOfflinePlayer",uid));c(item,"setItemMeta",meta);return item;}
 static Object icon(boolean yes,String name,List<String>lore)throws Exception{return GuiSkin490.icon(item(yes?"GREEN_DYE":"RED_DYE",name,lore),"Signals536",yes?4:0);}
 public static void open(Object p,Object sign,boolean overview)throws Exception{
  UUID uid=owner(sign);double price=price(sign);Object type=Enum.valueOf((Class)Class.forName("org.bukkit.event.inventory.InventoryType"),"HOPPER");String title=overview?"      &6Signalschild Übersicht":"          &6Signal auslösen?";
  Object[] backing=new Object[1];Object holder=PlayerSystems479.proxy("org.bukkit.inventory.InventoryHolder",(o,m,a)->m.getName().equals("getInventory")?backing[0]:PlayerSystems479.objectMethod(o,m,a));
  Object inv=Settings503.stat("org.bukkit.Bukkit","createInventory",holder,type,Format532.component(title));backing[0]=inv;
  if(overview){Object glass=item("ORANGE_STAINED_GLASS_PANE"," ",List.of());for(int slot:new int[]{0,2,4})c(inv,"setItem",slot,glass);
   c(inv,"setItem",1,item("REDSTONE","&6Signal testen",List.of("&8► &fKlicke hier, um das &6Signal","  &fzu testen.","","&8[&b&lⓘ&8] &bSchnellzugriff:","     &7&o*Sneak + Rechtsklick*")));
   int cd=((Number)c(manager(),"getCooldown",sign)).intValue();
   c(inv,"setItem",3,head(uid,"&6Information",List.of("&8► &fAbklingzeit: &c&o"+seconds(cd),"&8► &fPreis pro Nutzung: "+fee(price),"","&8[&b&lⓘ&8] &fJede Benutzung des Schildes","      &fschreibt dir &e&o"+Shop536.number(Shop536.net(price))+" ⛂ &fgut.","      &8(&72% Server-Steuer: &c&o"+Shop536.number(Shop536.tax(price))+" ⛂&8)")));
  }else{
   c(inv,"setItem",0,icon(false,"&cSignal nicht auslösen",List.of("&8► &fKlicke hier, um das Signal","  &fnicht auszulösen.")));
   c(inv,"setItem",2,head(uid,"&6Besitzer:",List.of("&8► "+Shop536.colored(uid))));
   c(inv,"setItem",4,icon(true,"&aSignal auslösen",List.of("&8► &fKlicke hier, um das","  &6Signal &fauszulösen.","&8&m----------------","&8» &7Preis: "+fee(price))));
  }
  c(p,"openInventory",inv);sessions.put(Staff523.id(p),new Session(inv,sign,uid,overview,holder));
 }
 static boolean owns(Object inv,Session s){try{return inv!=null&&c(inv,"getHolder")==s.holder||Objects.equals(inv,s.inventory);}catch(Exception e){return Objects.equals(inv,s.inventory);}}
 public static void click(Object e){try{Object p=c(e,"getWhoClicked");Session s=sessions.get(Staff523.id(p));if(s==null)return;Object top=c(c(e,"getView"),"getTopInventory");if(!owns(top,s))return;c(e,"setCancelled",true);int slot=((Number)c(e,"getRawSlot")).intValue();if(slot<0||slot>=5)return;
  if(s.overview&&slot!=1||!s.overview&&slot!=0&&slot!=4)return;
  sessions.remove(Staff523.id(p));c(p,"closeInventory");if(!s.overview&&slot==0)return;
  Object sign=live(s.sign);if(!Shop536.sign(sign)||!Boolean.TRUE.equals(c(manager(),"isSignalSign",sign))||!s.owner.equals(owner(sign)))return;
  trigger(manager(),sign,p,!s.overview);
 }catch(Exception ex){PlayerSystems479.error(ex);}}
 public static boolean trigger(Object mgr,Object old,Object p,boolean pay){try{
  Object sign=live(old);if(!Shop536.sign(sign)||!Boolean.TRUE.equals(c(mgr,"isSignalSign",sign)))return false;
  UUID uid=owner(sign);boolean own=Staff523.id(p).equals(uid);if(!pay&&!own)return false;
  if(remaining(sign)>0){waitFor(p,sign);return false;}
  if(!Pulse537.valid(sign)){Shop536.empty(p);Shop536.action(p,"&cDas Signalschild benötigt einen festen Befestigungsblock ohne Inventar.");return false;}
  double price=price(sign);if(!Double.isFinite(price)||price<0)return false;double net=Shop536.net(price);Object economy=Shop536.eco(),off=Settings503.stat("org.bukkit.Bukkit","getOfflinePlayer",uid);boolean paid=pay&&!own&&price>0;
  if(paid){if(((Number)c(economy,"getBalance",p)).doubleValue()<price){Shop536.poor(p,price);return false;}if(!Shop536.success(c(economy,"withdrawPlayer",p,price))){Shop536.poor(p,price);return false;}if(!Shop536.success(c(economy,"depositPlayer",off,net))){c(economy,"depositPlayer",p,price);Shop536.action(p,"&cDie Zahlung konnte nicht abgeschlossen werden.");return false;}}
  boolean pulsed;
  try{pulsed=Pulse537.pulse(sign);}catch(Exception e){if(paid){c(economy,"withdrawPlayer",off,net);c(economy,"depositPlayer",p,price);}throw e;}
  if(!pulsed){if(paid){c(economy,"withdrawPlayer",off,net);c(economy,"depositPlayer",p,price);}return false;}
  c(mgr,"setCooldown",sign,c(mgr,"getCooldown",sign));Shop536.sound(p,"block.stone_button.click_on",1.0f);Shop536.action(p,"&e&oSignal ausgelöst...");particles(sign,false);readiness.put(key(sign),false);c(mgr,"refreshSign",sign);
  if(paid){Object viewer=Settings503.stat("org.bukkit.Bukkit","getPlayer",uid);if(viewer==null)c(Shop536.earnings(),"addOfflineSignalSignEarnings",uid,net);else Shop536.action(viewer,"&aSignalschild benutzt &7– &e"+Shop536.number(net)+" ⛂");}
  return true;
 }catch(Exception e){PlayerSystems479.error(e);return false;}}
 static String key(Object sign)throws Exception{return c(sign,"getLocation").toString();}
 public static void refreshed(Object sign){try{boolean ready=remaining(sign)<=0;Boolean before=readiness.put(key(sign),ready);if(ready&&Boolean.FALSE.equals(before))particles(sign,true);}catch(Exception e){PlayerSystems479.error(e);}}
 static void particles(Object sign,boolean ready)throws Exception{
  Object loc=c(c(sign,"getLocation"),"add",0.5,0.65,0.5);Object data=c(c(sign,"getBlock"),"getBlockData");try{Object facing=c(data,"getFacing");c(loc,"add",((Number)c(facing,"getModX")).doubleValue()*0.6,0.0,((Number)c(facing,"getModZ")).doubleValue()*0.6);}catch(NoSuchMethodException ignored){}
  Object color=Settings503.stat("org.bukkit.Color","fromRGB",ready?50:235,ready?220:45,ready?70:45);Object dust=Class.forName("org.bukkit.Particle$DustOptions").getConstructor(Class.forName("org.bukkit.Color"),float.class).newInstance(color,0.8f);Object particle=Enum.valueOf((Class)Class.forName("org.bukkit.Particle"),"DUST");c(c(sign,"getWorld"),"spawnParticle",particle,loc,2,0.1,0.04,0.04,0.0,dust);
 }
 public static void install()throws Exception{if(installed)return;PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent",Signals536::click);
 PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent",e->{try{Session s=sessions.get(Staff523.id(c(e,"getWhoClicked")));if(s!=null&&owns(c(c(e,"getView"),"getTopInventory"),s))c(e,"setCancelled",true);}catch(Exception ex){PlayerSystems479.error(ex);}});
 PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent",e->{try{UUID id=Staff523.id(c(e,"getPlayer"));Session s=sessions.get(id);if(s!=null&&owns(c(e,"getInventory"),s))sessions.remove(id);}catch(Exception ex){PlayerSystems479.error(ex);}});
 PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent",e->{try{sessions.remove(Staff523.id(c(e,"getPlayer")));}catch(Exception ex){PlayerSystems479.error(ex);}});installed=true;}
}
