package de.maxzwo.tpodcore;

import java.nio.file.*;
import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.configuration.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.*;

/** Existing menus called directly; no NPC-only command is needed to open them. */
final class NpcMenus658 {
 static final Set<String> RETIRED=Set.of("repariernachricht","smaragdgrünumwandler","smaragdgruenumwandler");
 static final String HINT="&7&o*RECHTSKLICK*";
 static Component hint(){return Component.text("*RECHTSKLICK*",NamedTextColor.GRAY).decorate(TextDecoration.ITALIC);}
 static String root(String raw){String s=raw.trim().replaceFirst("^/","").split("\\s+",2)[0].toLowerCase(Locale.ROOT);return s.substring(s.lastIndexOf(':')+1);}
 static String menuCommand(String raw){return switch(root(raw)){case "repariernachricht"->"repair";case "smaragdgrünumwandler","smaragdgruenumwandler"->"emerald";default->"";};}
 static String namedMenu(String name){return switch(name.toLowerCase(Locale.ROOT)){case "smaggi","smaragdgrün","smaragdgruen","smaragdgrünumwandler","smaragdgruenumwandler"->"emerald";case "reparieren","item reparieren"->"repair";default->"";};}
 static boolean shop(ConfigurationSection d){return Set.of("onlineshop","talershop","tp-talershop","tp-taler shop").contains(d.getString("name","").toLowerCase(Locale.ROOT));}
 static Component shopName(long frame){
  String label="TP-TALER SHOP";Component line=Component.text("\ue301 ",NamedTextColor.YELLOW);int[] characters=label.codePoints().toArray();
  for(int i=0;i<characters.length;i++){
   double t=(1+Math.sin((i-frame*.6)*Math.PI/6))/2;int green=(int)Math.round(170+85*t);
   line=line.append(Component.text(new String(Character.toChars(characters[i])),TextColor.color(255,green,0)).decorate(TextDecoration.BOLD));
  }
  return line.append(Component.text(" \ue301",NamedTextColor.YELLOW)).decoration(TextDecoration.ITALIC,false);
 }
 static Component name(ConfigurationSection d,String fallback,long frame){return shop(d)?shopName(frame):NpcMannequins654.text(d.getString("displayName",d.getString("name",fallback)),null);}
 static boolean migrate(YamlConfiguration config){
  if(config.getInt("npc-ui-version",0)>=658)return false;var all=config.getConfigurationSection("npcs");
  if(all!=null)for(String id:all.getKeys(false)){
   var d=all.getConfigurationSection(id);String name=d.getString("name",id);
   if(name.equalsIgnoreCase("Auktionen")||name.equalsIgnoreCase("Auktion"))d.set("displayName","&6&lAuktionen");
   if(shop(d))d.set("displayName","&e\ue301 &6&lTP-TALER SHOP &e\ue301");
   String target=namedMenu(name);boolean hasMenu=false;
   var triggers=d.getConfigurationSection("actions");
   if(triggers!=null)for(String trigger:triggers.getKeys(false)){
    var group=triggers.getConfigurationSection(trigger);if(group==null)continue;boolean opensMenu=false;
    for(String order:group.getKeys(false)){
     var action=group.getConfigurationSection(order);if(action==null)continue;String kind=action.getString("action","");String menu=kind.equals("player_command")?menuCommand(action.getString("value","")):"";
     if(menu.isEmpty()&&kind.equals("player_command")&&target.equals("repair")&&Set.of("repair","fix").contains(root(action.getString("value",""))))menu="repair";
     if(!menu.isEmpty()){action.set("action","open_menu");action.set("value",menu);opensMenu=true;hasMenu=true;}
     if(kind.equals("open_menu")){opensMenu=true;hasMenu=true;}
    }
    if(opensMenu)for(String order:group.getKeys(false))if(group.getString(order+".action","").equals("wait"))group.set(order+".value","0");
   }
   if(!target.isEmpty()&&!hasMenu){String base="actions.RIGHT_CLICK.";var group=d.getConfigurationSection("actions.RIGHT_CLICK");int order=group==null?1:group.getKeys(false).stream().mapToInt(Integer::parseInt).max().orElse(0)+1;d.set(base+order+".action","open_menu");d.set(base+order+".value",target);}
  }
  config.set("npc-ui-version",658);return true;
 }
 static void migrateFile(JavaPlugin plugin,Path path,YamlConfiguration config)throws Exception{
  if(config.getInt("npc-ui-version",0)>=658)return;
  // Work on a copy: failed writes must not leave the live configuration half migrated.
  var next=new YamlConfiguration();next.loadFromString(config.saveToString());migrate(next);NpcMannequins654.validate(next);
  if(Files.isRegularFile(path)){Path backup=path.resolveSibling("mannequins.yml.tpod-before658.bak");if(!Files.exists(backup))Files.copy(path,backup);}
  LuxuryAccounts582.atomic(next,path);config.loadFromString(next.saveToString());
 }
 static boolean open(Player player,String target)throws Exception{
  if(!player.isOnline())return false;
  switch(target){
   case "spawn"->{if(Navigation627.blocked(player))return false;playerCommand(player,"tpod-core:spawn");return true;}
   case "repair"->{Repair517.command(player,new String[0]);return true;}
   case "emerald"->{if(!SpecialSystems573.enabled("emerald")){player.sendMessage(Pets608.text("&cDieses System ist derzeit deaktiviert."));return false;}Object menu=Leaderboard651.call(NpcMannequins654.plugin,"si573_getEmeraldConverterMenu");Leaderboard651.call(menu,"open",player);return true;}
   default->throw new IllegalArgumentException("Unbekanntes NPC-Menü: "+target);
  }
 }
 static void playerCommand(Player player,String raw){
  String command="/"+raw.replaceFirst("^/","");var event=new PlayerCommandPreprocessEvent(player,command);Bukkit.getPluginManager().callEvent(event);
  if(event.isCancelled())return;String changed=event.getMessage();
  if(!changed.startsWith("/")||changed.length()<2||changed.indexOf('\n')>=0||changed.indexOf('\r')>=0||changed.indexOf('\0')>=0)return;
  Bukkit.dispatchCommand(player,changed.substring(1));
 }
 static void retire(JavaPlugin owner){
  var known=Bukkit.getCommandMap().getKnownCommands();Set<Command> removed=Collections.newSetFromMap(new IdentityHashMap<>());
  for(var entry:new ArrayList<>(known.entrySet())){var command=entry.getValue();if(RETIRED.contains(root(entry.getKey()))&&((command instanceof PluginIdentifiableCommand own&&own.getPlugin()==owner)||command.getClass().getClassLoader()==owner.getClass().getClassLoader()))removed.add(command);}
  // Paper 26.3 exposes a forwarding map; entrySet removal is only a snapshot.
  for(var entry:new ArrayList<>(known.entrySet()))if(removed.contains(entry.getValue())&&known.get(entry.getKey())==entry.getValue())known.remove(entry.getKey());
  for(String name:RETIRED)owner.getConfig().set("rank-benefits.commands."+name+".prepared-only",true);
 }
}
