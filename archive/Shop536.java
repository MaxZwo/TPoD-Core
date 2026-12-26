package de.maxzwo.tpodcore;
import java.util.*;import java.lang.reflect.*;import java.math.*;import java.text.*;
public final class Shop536 {
 static Object c(Object o,String m,Object...a)throws Exception{if(m.equals("isSimilar")&&o instanceof org.bukkit.inventory.ItemStack left&&a.length==1&&a[0] instanceof org.bukkit.inventory.ItemStack right)return ItemSafety604.same(left,right);return Settings503.call(o,m,a);}
 static Object privateCall(Object o,String m,Object...a)throws Exception{for(Class<?> k=o.getClass();k!=null;k=k.getSuperclass())for(Method f:k.getDeclaredMethods())if(f.getName().equals(m)&&f.getParameterCount()==a.length){f.setAccessible(true);try{return f.invoke(o,a);}catch(InvocationTargetException e){throw new IllegalStateException(e.getCause());}}throw new NoSuchMethodException(m);}
 static Object module(){return UserShop535.module;}
 static Object shop()throws Exception{return c(module(),"getShopManager");}static Object signal()throws Exception{return c(module(),"getSignalSignManager");}static Object earnings()throws Exception{return c(module(),"getOfflineEarningsManager");}static Object eco()throws Exception{return c(module(),"getEconomy");}
 public static double price(String s){double d=Double.parseDouble(s);if(!Double.isFinite(d)||d<0)throw new NumberFormatException("Ungültiger Preis");return d;}
 public static String number(double d){return new DecimalFormat("#,##0.##",DecimalFormatSymbols.getInstance(Locale.GERMANY)).format(d);}
 public static double tax(double d){return BigDecimal.valueOf(d).multiply(new BigDecimal("0.02")).setScale(2,RoundingMode.HALF_UP).doubleValue();}
 public static double net(double d){return BigDecimal.valueOf(d).subtract(BigDecimal.valueOf(tax(d))).doubleValue();}
 static void sound(Object p,String key,float pitch)throws Exception{c(p,"playSound",c(p,"getLocation"),"minecraft:"+key,0.8f,pitch);}
 static void ping(Object p)throws Exception{sound(p,"block.note_block.chime",1.0f);} // packed ice, note F#12
 static void empty(Object p)throws Exception{sound(p,"block.glass.hit",1.6f);}
 static void title(Object p,String a,String b)throws Exception{c(p,"sendTitle",Format532.legacy(a),Format532.legacy(b),5,45,10);}
 static void poor(Object p,double price)throws Exception{sound(p,"entity.villager.no",1.0f);title(p,"&cPreis: &e&o"+number(price)+" ⛂","&7&oDu hast nicht genügend Münzen!");}
 static void action(Object p,String text)throws Exception{c(p,"sendActionBar",Format532.component(text));}
 static String name(UUID uid)throws Exception{Object p=Settings503.stat("org.bukkit.Bukkit","getOfflinePlayer",uid);Object n=c(p,"getName");return n==null?"Unbekannt":n.toString();}
 static String colored(UUID uid)throws Exception{Object p=Settings503.stat("org.bukkit.Bukkit","getPlayer",uid);if(p!=null)return PlayerSystems479.simple(p);Object off=Settings503.stat("org.bukkit.Bukkit","getOfflinePlayer",uid);String group=RankResolver314.resolve(off);return RankColor446.color(group)+name(uid);}
 static boolean air(Object item)throws Exception{return item==null||c(item,"getType").toString().equals("AIR");}
 static boolean sign(Object s){try{return Class.forName("org.bukkit.block.Sign").isInstance(s);}catch(Exception e){return false;}}
 static Object cloneItem(Object item,int count)throws Exception{Object copy=c(item,"clone");c(copy,"setAmount",count);return copy;}
 static Object inventory(Object sign)throws Exception{Object chest=c(shop(),"getChestBelow",c(sign,"getBlock"));if(chest==null)return null;return c(chest,"getBlockInventory");}
 static Object sample(Object sign)throws Exception{Object frame=c(shop(),"getItemFrameAbove",c(sign,"getBlock"));return frame==null?null:c(frame,"getItem");}
 static int count(Object inv,Object target)throws Exception{int n=0;for(Object item:(Object[])c(inv,"getContents"))if(!air(item)&&Boolean.TRUE.equals(c(item,"isSimilar",target)))n+=((Number)c(item,"getAmount")).intValue();return n;}
 public static boolean working(Object manager,Object sign){try{Object sample=sample(sign),inv=inventory(sign);Object amount=c(manager,"getAmount",sign);return !air(sample)&&inv!=null&&amount!=null&&count(inv,sample)>=((Number)amount).intValue();}catch(Exception e){return false;}}
 public static void refreshShop(Object manager,Object sign){try{UUID uid=(UUID)c(manager,"getOwner",sign);Integer amount=(Integer)c(manager,"getAmount",sign);Double price=(Double)c(manager,"getPrice",sign);if(uid==null||amount==null||price==null)return;String[] lines={working(manager,sign)?"&8[&9Usershop&8]":"&8[&cUsershop&8]","&0"+name(uid),"&0"+amount+" Stück","&0"+number(price)+" ⛂"};for(int i=0;i<4;i++)c(sign,"setLine",i,Format532.legacy(lines[i]));c(sign,"update",true,false);}catch(Exception e){PlayerSystems479.error(e);}}
 public static boolean canFit(Object p,Object wanted){try{Object inv=c(p,"getInventory");int left=((Number)c(wanted,"getAmount")).intValue(),limit=((Number)c(wanted,"getMaxStackSize")).intValue();try{limit=Math.min(limit,((Number)c(inv,"getMaxStackSize")).intValue());}catch(NoSuchMethodException ignored){}if(left<1||limit<1)return false;for(Object item:(Object[])c(inv,"getStorageContents")){if(air(item))left-=limit;else if(Boolean.TRUE.equals(c(item,"isSimilar",wanted)))left-=Math.max(0,limit-((Number)c(item,"getAmount")).intValue());if(left<=0)return true;}return false;}catch(Exception e){PlayerSystems479.error(e);return false;}}
 static boolean success(Object response)throws Exception{return Boolean.TRUE.equals(c(response,"transactionSuccess"));}
 public static void interactShop(Object listener,Object event){try{
  if(!c(event,"getAction").toString().equals("RIGHT_CLICK_BLOCK"))return;try{Object hand=c(event,"getHand");if(hand!=null&&!hand.toString().equals("HAND"))return;}catch(NoSuchMethodException ignored){}
  Object block=c(event,"getClickedBlock");if(block==null)return;Object sign=c(block,"getState"),manager=shop();if(!sign(sign)||!Boolean.TRUE.equals(c(manager,"isUserShop",sign)))return;c(event,"setCancelled",true);Object p=c(event,"getPlayer");
  UUID uid=(UUID)c(manager,"getOwner",sign);int amount=((Number)c(manager,"getAmount",sign)).intValue();double price=((Number)c(manager,"getPrice",sign)).doubleValue();if(!Double.isFinite(price)||price<0||amount<1||amount>64)return;
  if(uid.equals(Staff523.id(p))){boolean available=working(manager,sign);if(!available)sound(p,"entity.villager.no",1.0f);action(p,available?"&aDein Usershop funktioniert.":"&cDein Usershop ist gerade leer.");refreshShop(manager,sign);return;}
  Object target=sample(sign),inv=inventory(sign);if(air(target)||inv==null||count(inv,target)<amount){sound(p,"entity.villager.no",1.0f);action(p,"&cDieser Usershop ist gerade leer.");refreshShop(manager,sign);return;}
  Object bought=cloneItem(target,amount);if(!Boolean.TRUE.equals(c(manager,"canFit",p,bought))){sound(p,"entity.villager.no",1.0f);action(p,"&cDu hast nicht genug Platz im Inventar.");return;}
  Object economy=eco();if(((Number)c(economy,"getBalance",p)).doubleValue()<price){poor(p,price);return;}
  if(!success(c(economy,"withdrawPlayer",p,price))){poor(p,price);return;}
  Object owner=Settings503.stat("org.bukkit.Bukkit","getOfflinePlayer",uid);if(!success(c(economy,"depositPlayer",owner,price))){c(economy,"depositPlayer",p,price);action(p,"&cDie Zahlung konnte nicht abgeschlossen werden.");return;}
  int left=amount;for(int i=0;i<((Number)c(inv,"getSize")).intValue()&&left>0;i++){Object item=c(inv,"getItem",i);if(air(item)||!Boolean.TRUE.equals(c(item,"isSimilar",target)))continue;int n=((Number)c(item,"getAmount")).intValue(),remove=Math.min(left,n);if(n==remove)c(inv,"setItem",i,null);else{c(item,"setAmount",n-remove);c(inv,"setItem",i,item);}left-=remove;}
  Object array=Array.newInstance(Class.forName("org.bukkit.inventory.ItemStack"),1);Array.set(array,0,bought);c(c(p,"getInventory"),"addItem",array);action(p,"&aGekauft: &e"+amount+" Stück &7– &e"+number(price)+" ⛂");
  if(Boolean.TRUE.equals(c(owner,"isOnline"))){Object viewer=c(owner,"getPlayer");if(viewer!=null)action(viewer,"&aUsershop-Verkauf: &e"+amount+" Stück &7– &e"+number(price)+" ⛂");}else c(earnings(),"addOfflineUserShopEarnings",uid,price);refreshShop(manager,sign);
 }catch(Exception e){PlayerSystems479.error(e);}}
}
