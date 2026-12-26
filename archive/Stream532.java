package de.maxzwo.tpodcore;
import java.util.*;import java.util.concurrent.ConcurrentHashMap;import java.util.function.Function;
public final class Stream532 {
 public static final Set<UUID> active=ConcurrentHashMap.newKeySet();
 public static final String MARK="%tpod_streamermode%";
 public static final String SHA="f834c09d7866d83e6e6fde18651085a0b4253e3c";
 static final Map<UUID,String> tabNames=new HashMap<>();static Object api;static boolean registered,installed;
 static Object c(Object p,String m,Object...a)throws Exception{return Settings503.call(p,m,a);}
 public static String modifyRank(Object p){return PlayerSystems479.rank(p)>=11?"admin":"denied";}
 public static boolean active(Object p){return p!=null&&active.contains(Staff523.id(p));}
 public static boolean mode(Object p){return active(p)||Staff523.active(p);}
 public static String displayName(Object p)throws Exception{return "&f"+(active(p)?"&o":"")+PlayerSystems479.name(p);}
 public static String badge(Object p){boolean pack=ResourcePack490.loaded.contains(Staff523.id(p))&&SHA.equalsIgnoreCase(ResourcePack490.requestedHashes.get(Staff523.id(p)));return pack?"&f\ue327":"&sSTREAMING";}
 public static String labelText(Object p)throws Exception{return RankBadges490.badge(p)+" &f"+PlayerSystems479.name(p)+(Staff523.active(p)?"&r\n"+Staff524.label(p):active(p)?"&r\n"+badge(p):"");}
 public static String chatName(String old,Object p){try{return active(p)?old.replace("§f"+PlayerSystems479.name(p),"§f§o"+PlayerSystems479.name(p)+"§r"):old;}catch(Exception e){return old;}}
 public static void modeTitle(Object p,String kind,boolean value)throws Exception{
  String title=kind.equals("vanish")?"&9Vanish":kind.equals("modify")?"&aModify":"&sStreamermode";
  c(p,"sendTitle",Format532.legacy(title),Format532.legacy("&8► "+(value?"&a&oAktiviert":"&c&oDeaktiviert")),10,45,15);
 }
 public static void modifyTitle(Object p,String old){try{modeTitle(p,"modify",!old.toLowerCase(Locale.ROOT).contains("deaktiviert"));}catch(Exception e){PlayerSystems479.error(e);}}
 public static boolean blockVanish(Object p)throws Exception{
  if(!active(p)||Staff523.active(p))return false;
  Format532.msg(p,"&cDu bist aktuell im &sStreamermode &cdu kannst den &9Vanish &cnicht aktivieren.");return true;
 }
 public static boolean toggle(Object p,String[] args){try{
  if(PlayerSystems479.rank(p)<4){Format532.msg(p,"&cDu benötigst mindestens den Rang &sStreamer&c.");return true;}
  if(args.length!=0){Format532.msg(p,"&cVerwendung: /streamermode");return true;}
  boolean value=!active(p);
  if(value){if(Staff523.active(p)){Staff523.toggle(p,false,false);Staff523.notice(p,true);}active.add(Staff523.id(p));}else active.remove(Staff523.id(p));
  RankBadges490.refresh();refresh();
  if(Staff528.useLabel(p))Staff523.label(p,Staff523.players());else Staff523.removeLabel(Staff523.id(p));
  modeTitle(p,"stream",value);
 }catch(Exception e){PlayerSystems479.error(e);PlayerSystems479.msg(p,"&cDer Streamermode konnte nicht umgeschaltet werden.");}return true;}
 public static String tabSuffix(Object tp){try{Object p=Settings503.stat("org.bukkit.Bukkit","getPlayer",c(tp,"getUniqueId"));return active(p)?" "+Format532.legacy(badge(p))+"§r":"";}catch(Exception e){return "";}}
 public static void refresh(){try{
  for(Object p:Staff523.players())if(active(p)&&PlayerSystems479.rank(p)<4)active.remove(Staff523.id(p));
  Staff524.refresh();Object next=Staff524.api;if(next==null)return;if(api!=next){api=next;registered=false;tabNames.clear();}
  if(!registered){c(c(api,"getPlaceholderManager"),"registerPlayerPlaceholder",MARK,250,(Function<Object,String>)Stream532::tabSuffix);registered=true;}
  Object format=c(api,"getTabListFormatManager");Set<UUID> online=new HashSet<>();
  for(Object p:Staff523.players()){
   UUID uid=Staff523.id(p);online.add(uid);Object tp=c(api,"getPlayer",uid);if(tp==null)continue;
   Object raw=c(format,"getCustomSuffix",tp);String suffix=raw==null?"":raw.toString();if(!suffix.contains(MARK))c(format,"setSuffix",tp,suffix+MARK);
   String desired=Format532.legacy("&f"+PlayerSystems479.name(p));if(active(p)||tabNames.containsKey(uid)){
    if(!desired.equals(tabNames.get(uid)))c(format,"setName",tp,desired);if(active(p))tabNames.put(uid,desired);else tabNames.remove(uid);
   }
  }tabNames.keySet().retainAll(online);
 }catch(Exception e){PlayerSystems479.error(e);}}
 public static boolean teamlist(Object p,String[] args){try{
  if(PlayerSystems479.rank(p)<7){Format532.msg(p,"&cDazu hast du keine Berechtigung!");return true;}
  List<Object> members=new ArrayList<>();for(Object member:Staff523.players())if(PlayerSystems479.rank(member)>=7)members.add(member);
  members.sort(Comparator.<Object>comparingInt(PlayerSystems479::rank).reversed().thenComparing(v->{try{return PlayerSystems479.name(v);}catch(Exception e){return "";}},String.CASE_INSENSITIVE_ORDER));
  StringBuilder text=new StringBuilder("\n&8---- &aVerfügbare Teammitglieder &7&l[&a"+members.size()+"&7&l] &8----\n\n");
  for(Object member:members){text.append("&8► ").append(RankBadges490.badge(member)).append(' ').append(displayName(member)).append("&r");if(Staff523.active(member))text.append(' ').append(Staff524.label(member));if(active(member))text.append(' ').append(badge(member));text.append('\n');}
  text.append("\n&8-----------------------------------\n\n");Format532.msg(p,text.toString());
 }catch(Exception e){PlayerSystems479.error(e);}return true;}
 static void command(Object owner,String name,java.util.function.BiFunction<Object,String[],Boolean> execute,java.util.function.BiFunction<Object,String[],List<String>> tabs)throws Exception{
  Systems517.command(owner,name,execute);Object cmd=c(owner,"getCommand",name);c(cmd,"setTabCompleter",PlayerSystems479.proxy("org.bukkit.command.TabCompleter",(o,m,a)->m.getName().equals("onTabComplete")?tabs.apply(a[0],(String[])a[3]):PlayerSystems479.objectMethod(o,m,a)));
 }
 public static void install(Object owner)throws Exception{
  if(installed)return;
  Object config=c(owner,"getConfig");c(config,"set","rank-benefits.commands.modify.minimum-rank","moderator+");c(config,"set","rank-benefits.commands.modify.prepared-only",false);c(config,"set","rank-benefits.commands.streamermodus",(Object)null);for(String name:List.of("teamlist","streamermode","werbung")){c(config,"set","rank-benefits.commands."+name+".minimum-rank",name.equals("teamlist")?"jrsupporter":"streamer");c(config,"set","rank-benefits.commands."+name+".prepared-only",false);}c(owner,"saveConfig");
  command(owner,"teamlist",Stream532::teamlist,(p,a)->List.of());command(owner,"streamermode",Stream532::toggle,(p,a)->List.of());command(owner,"werbung",Advert532::command,Advert532::tabs);
  PlayerSystems479.event("org.bukkit.event.player.PlayerCommandSendEvent",event->{try{Object p=c(event,"getPlayer");int rank=PlayerSystems479.rank(p);((Collection<?>)c(event,"getCommands")).removeIf(v->{String name=v.toString();if(name.contains(":"))name=name.substring(name.indexOf(':')+1);return rank<4&&Set.of("streamermode","werbung").contains(name)||rank<7&&name.equals("teamlist");});}catch(Exception e){PlayerSystems479.error(e);}});
  PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent",event->{try{Object p=c(event,"getPlayer");active.remove(Staff523.id(p));tabNames.remove(Staff523.id(p));}catch(Exception e){PlayerSystems479.error(e);}});
  installed=true;
 }
}
