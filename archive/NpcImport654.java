package de.maxzwo.tpodcore;
import java.nio.file.*;import java.util.*;import org.bukkit.*;import org.bukkit.configuration.*;import org.bukkit.configuration.file.YamlConfiguration;import org.bukkit.entity.*;
/** Read-only preflight: refuse a partial or lossy migration. */
final class NpcImport654 {
 record Plan(YamlConfiguration config,List<String> problems,int count){}
 static final Set<String> callbacks=new HashSet<>();
 static Map<String,String[]> liveSkins(){Map<String,String[]> result=new HashMap<>();callbacks.clear();var fancy=Bukkit.getPluginManager().getPlugin("FancyNpcs");if(fancy==null||!fancy.isEnabled())return result;try{Object manager=Leaderboard651.call(fancy,"getNpcManager");for(Object npc:(Collection<?>)Leaderboard651.call(manager,"getAllNpcs")){Object d=Leaderboard651.call(npc,"getData");String id=Leaderboard651.call(d,"getId").toString();if(Leaderboard651.call(d,"getOnClick")!=null)callbacks.add(id);Object skin=Leaderboard651.call(d,"getSkinData");if(skin!=null){Object value=Leaderboard651.call(skin,"getTextureValue"),signature=Leaderboard651.call(skin,"getTextureSignature");if(value!=null&&!value.toString().isBlank())result.put(id,new String[]{value.toString(),signature==null?"":signature.toString()});}}}catch(Exception ex){if(CommandUpdate627.plugin!=null)CommandUpdate627.plugin.getLogger().warning("FancyNpcs-Skinwerte noch nicht vollständig verfügbar; gespeicherte Werte werden geprüft.");}return result;}
 static boolean identity(String value){return value.matches("[A-Za-z0-9_]{1,16}")||value.matches("(?i)[a-f0-9]{32}")||value.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}");}
 static boolean texture(String value){
  try{var o=com.google.gson.JsonParser.parseString(new String(Base64.getDecoder().decode(value),java.nio.charset.StandardCharsets.UTF_8));var url=new java.net.URI(o.getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString());return ("http".equalsIgnoreCase(url.getScheme())||"https".equalsIgnoreCase(url.getScheme()))&&"textures.minecraft.net".equalsIgnoreCase(url.getHost())&&url.getUserInfo()==null&&url.getPort()==-1&&url.getQuery()==null&&url.getFragment()==null&&url.getRawPath()!=null&&url.getRawPath().startsWith("/texture/")&&url.getRawPath().length()>9;}catch(Exception ex){return false;}
 }

 static void copy(ConfigurationSection from,ConfigurationSection to){for(String key:from.getKeys(false)){Object v=from.get(key);if(v instanceof ConfigurationSection child)copy(child,to.createSection(key));else to.set(key,v instanceof org.bukkit.inventory.ItemStack item?item.clone():v);}}
 static Plan plan(YamlConfiguration raw,Path folder,Map<String,String[]> live)throws Exception{
  var out=new YamlConfiguration();out.set("enabled",true);out.set("format",654);var errors=new ArrayList<String>();var all=raw.getConfigurationSection("npcs");if(all==null)return new Plan(out,List.of("Keine NPCs in der Quelldatei gefunden."),0);int count=0;Set<String> names=new HashSet<>();var defaults=YamlConfiguration.loadConfiguration(folder.resolve("config.yml").toFile());
  for(String id:all.getKeys(false)){
   var from=all.getConfigurationSection(id);if(from==null){errors.add(id+": ungültiger NPC-Eintrag");continue;}count++;String name=from.getString("name",id);var to=out.createSection("npcs."+id);copy(from,to);
   if(!names.add(name.toLowerCase(Locale.ROOT)))errors.add(name+": doppelter Name");
   if(!Set.of("PLAYER","MANNEQUIN").contains(from.getString("type","PLAYER").toUpperCase(Locale.ROOT)))errors.add(name+": nur Spieler-NPCs können übernommen werden");
   if(from.getBoolean("showInTab"))errors.add(name+": Tablisteneintrag wird von Mannequins nicht unterstützt");
   boolean mirror=from.getBoolean("skin.mirrorSkin")||from.getBoolean("mirrorSkin");to.set("skin.mirrorSkin",mirror);
   String visibility=from.getString("visibility","ALL");if(!Set.of("ALL","PERMISSION_REQUIRED").contains(visibility))errors.add(name+": Sichtbarkeit wird nicht unterstützt: "+visibility);
   String display=from.getString("displayName",name);if(display.contains("{player}")||display.matches(".*%[^%]+%.*"))errors.add(name+": spielerabhängiger Anzeigename muss zuerst aufgelöst werden");
   String world=from.getString("location.world","");if(world.isBlank()||Bukkit.getWorld(world)==null)errors.add(name+": Welt ist nicht geladen: "+world);
   for(String c:List.of("x","y","z","yaw","pitch"))if(!Double.isFinite(from.getDouble("location."+c,0)))errors.add(name+": ungültige Koordinate "+c);
   double scale=from.getDouble("scale",1),cooldown=from.getDouble("interactionCooldown",0),turn=from.getDouble("turnToPlayerDistance",-1),view=from.getDouble("visibility_distance",-1);if(turn==-1)turn=defaults.getDouble("turn_to_player_distance",5);if(view==-1)view=defaults.getDouble("visibility_distance",20);
   if(!Double.isFinite(scale)||scale<.0625||scale>16||!Double.isFinite(cooldown)||cooldown<0||!Double.isFinite(turn)||turn<0||!Double.isFinite(view)||view<0)errors.add(name+": ungültige Größen-/Abstandseinstellung");
   String pose=from.getString("attributes.pose","STANDING").toUpperCase(Locale.ROOT);try{if(!Mannequin.validPoses().contains(Pose.valueOf(pose)))throw new IllegalArgumentException();}catch(Exception ex){errors.add(name+": Pose wird nicht unterstützt: "+pose);}
   var attrs=from.getConfigurationSection("attributes");if(attrs!=null)for(String key:attrs.getKeys(false))if(!Set.of("pose","invisible","on_fire","silent").contains(key)&&!Set.of("false","").contains(String.valueOf(attrs.get(key))))errors.add(name+": unbekannte Eigenschaft: "+key);
   String value=from.getString("skin.value",""),signature=from.getString("skin.signature","");if(live.containsKey(id)){value=live.get(id)[0];signature=live.get(id)[1];}String identifier=from.getString("skin.identifier","");
   if(!mirror&&!value.isBlank()){if(!texture(value))errors.add(name+": ungültiger gespeicherter Skinwert");to.set("skin.value",value);to.set("skin.signature",signature);}else if(!mirror&&!identifier.isBlank()&&!identity(identifier))errors.add(name+": benutzerdefinierter Skin ist noch nicht gespeichert; FancyNpcs vollständig laden und erneut prüfen");
   if(callbacks.contains(id))errors.add(name+": externe API-Klickaktion kann nicht übernommen werden");
   var gear=from.getConfigurationSection("equipment");if(gear!=null)for(String slot:gear.getKeys(false))if(!Set.of("HEAD","CHEST","LEGS","FEET","MAINHAND","OFFHAND").contains(slot))errors.add(name+": unbekannter Ausrüstungsslot: "+slot);
   if(from.contains("onClick")||from.contains("playerCommands")||from.contains("serverCommands"))errors.add(name+": alte/API-Aktionen müssen zuerst umgestellt werden");
   var actions=from.getConfigurationSection("actions");if(actions!=null)for(String trigger:actions.getKeys(false)){
    if(!Set.of("LEFT_CLICK","RIGHT_CLICK","ANY_CLICK").contains(trigger)){errors.add(name+": unbekannter Klicktyp: "+trigger);continue;}var group=actions.getConfigurationSection(trigger);if(group==null){errors.add(name+": ungültige Aktionsliste");continue;}
    for(String order:group.getKeys(false)){var a=group.getConfigurationSection(order);if(a==null){errors.add(name+": ungültige Aktion");continue;}try{Integer.parseInt(order);}catch(Exception ex){errors.add(name+": ungültige Aktionsreihenfolge");}String type=a.getString("action",""),text=a.getString("value","");if(!Set.of("player_command","console_command","message","play_sound","need_permission","wait","block_until_done","open_menu").contains(type))errors.add(name+": Aktion wird nicht unterstützt: "+type);if(type.equals("open_menu")&&!Set.of("repair","emerald","spawn").contains(text))errors.add(name+": unbekanntes NPC-Menü");if(text.indexOf('\n')>=0||text.indexOf('\r')>=0||text.indexOf('\0')>=0)errors.add(name+": mehrzeilige Aktion ist nicht erlaubt");if(type.equals("wait"))try{long n=Long.parseLong(text);if(n<0||n>3600)throw new IllegalArgumentException();}catch(Exception ex){errors.add(name+": ungültige Wartezeit");}}
   }
   to.set("source","FancyNpcs");to.set("type","MANNEQUIN");to.set("attributes.pose",pose);to.set("turnToPlayerDistance",turn);to.set("visibility_distance",view);to.set("visibility",visibility);
  }
  if(count==0)errors.add("Keine NPCs gefunden.");return new Plan(out,errors,count);
 }
}
