package de.maxzwo.tpodcore;
import java.util.*;import java.net.URI;
public final class Advert532 {
 static Object c(Object p,String m,Object...a)throws Exception{return Settings503.call(p,m,a);}
 public static String link(String input){try{
  input=input.trim();if(input.startsWith("//"))input="https:"+input;if(input.matches("[A-Za-z0-9_]{1,25}"))input="https://twitch.tv/"+input;else if(input.matches("(?i)(www\\.)?twitch\\.tv/.*"))input="https://"+input;
  URI uri=new URI(input);String host=uri.getHost();if(!"https".equalsIgnoreCase(uri.getScheme())||host==null||!Set.of("twitch.tv","www.twitch.tv").contains(host.toLowerCase(Locale.ROOT))||uri.getUserInfo()!=null||uri.getPort()!=-1||uri.getQuery()!=null||uri.getFragment()!=null)return null;
  String channel=uri.getPath().replaceFirst("^/","").replaceFirst("/$","");if(!channel.matches("[A-Za-z0-9_]{1,25}"))return null;return "https://twitch.tv/"+channel;
 }catch(Exception e){return null;}}
 public static boolean command(Object p,String[] args){try{
  if(PlayerSystems479.rank(p)<4){Format532.msg(p,"&cDu benötigst mindestens den Rang &sStreamer&c.");return true;}
  if(args.length==0){Format532.msg(p,"&e/werbung link [https://twitch.tv/DeinName]\n&e/werbung description <Rainbow> <Nachricht>\n&e/werbung broadcast");return true;}
  String sub=args[0].toLowerCase(Locale.ROOT);
  if(sub.equals("link")){
   if(args.length==1){String url=Settings503.get(p,"advert-link");Format532.msg(p,url.isBlank()?"&cDu hast noch keinen Twitch-Link gespeichert.":"&cDein aktueller Link: &e&o"+url);return true;}
   String url=link(String.join("",Arrays.copyOfRange(args,1,args.length)));if(url==null){Format532.msg(p,"&cBitte gib einen gültigen Twitch-Link ein: &ehttps://twitch.tv/DeinName");return true;}
   Settings503.set(p,"advert-link",url);Format532.msg(p,"&aNeuer Twitch-Link gespeichert.");return true;
  }
  if(sub.equals("description")){
   if(args.length<3||!Format532.selector(args[1])){Format532.msg(p,"&cVerwendung: /werbung description <Rainbow> <Nachricht>");return true;}
   String body=String.join(" ",Arrays.copyOfRange(args,2,args.length)).trim();if(Format532.plain(body).isBlank()||body.codePointCount(0,body.length())>200){Format532.msg(p,"&cBitte gib eine Beschreibung mit 1 bis 200 Zeichen ein.");return true;}
   Settings503.apply(p,Map.of("advert-color",args[1],"advert-description",body));Format532.msg(p,"&8► &eRundruf Beschreibung:\n"+Format532.description(args[1],body));return true;
  }
  if(sub.equals("broadcast")&&args.length==1){
   if(!Stream532.active(p)){Format532.msg(p,"&cBitte aktiviere den Streamermode.");Sounds485.play(p,"cancel");return true;}
   String url=link(Settings503.get(p,"advert-link")),body=Settings503.get(p,"advert-description"),color=Settings503.get(p,"advert-color");
   if(url==null){Format532.msg(p,"&cDu hast noch keinen gültigen Twitch-Link gespeichert. &7/werbung link <Link>");return true;}
   if(body.isBlank()||!Format532.selector(color)){Format532.msg(p,"&cDu hast noch keine Beschreibung gespeichert. &7/werbung description <Rainbow> <Nachricht>");return true;}
   Object message=broadcast(p,url,color,body);for(Object viewer:Staff523.players())c(viewer,"sendMessage",message);return true;
  }
  Format532.msg(p,"&cVerwendung: /werbung <broadcast|link|description>");
 }catch(Exception e){PlayerSystems479.error(e);PlayerSystems479.msg(p,"&cDie Twitch-Werbung konnte nicht verarbeitet werden.");}return true;}
 public static Object hover(Object component,String text)throws Exception{return c(component,"hoverEvent",Settings503.stat("net.kyori.adventure.text.event.HoverEvent","showText",Format532.component(text)));}
 public static Object broadcast(Object p,String url,String color,String body)throws Exception{
  Object header=Format532.component("\n&s&lTWITCH WERBUNG\n &8► "+PlayerSystems479.simple(p)+" &b&oist live!\n\n");
  Object info=Format532.component("&8[&b&lⓘ&8]");Object message=c(header,"append",info);
  message=c(message,"append",Format532.component(" "+Format532.description(color,body)+"\n\n&8▪ &7Schau mir doch zu! "));
  Object watch=hover(Format532.component("&8[&s&lZUSCHAUEN&8]"),"&bKlicke, um den Stream zu öffnen");watch=c(watch,"clickEvent",Settings503.stat("net.kyori.adventure.text.event.ClickEvent","openUrl",url));
  return c(c(message,"append",watch),"append",Format532.component("\n"));
 }
 public static List<String> tabs(Object p,String[] args){if(PlayerSystems479.rank(p)<4)return List.of();List<String> options=new ArrayList<>();
  if(args.length==1)options.addAll(List.of("broadcast","link","description"));
  else if(args.length==2&&args[0].equalsIgnoreCase("link"))options.add("https://twitch.tv/");
  else if(args.length==2&&args[0].equalsIgnoreCase("description"))options.addAll(Format532.colors());
  String prefix=args.length==0?"":args[args.length-1].toLowerCase(Locale.ROOT);options.removeIf(v->!v.toLowerCase(Locale.ROOT).startsWith(prefix));return options;
 }
}
