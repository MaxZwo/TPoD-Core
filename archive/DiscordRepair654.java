package de.maxzwo.tpodcore;
import java.nio.file.*;import java.util.*;import org.bukkit.configuration.ConfigurationSection;import org.bukkit.configuration.file.YamlConfiguration;import org.bukkit.Bukkit;import org.bukkit.plugin.java.JavaPlugin;
/** Fix only the observed malformed chat filters; console relay remains explicitly off. */
final class DiscordRepair654 {
 static boolean done,reloadNeeded;
 static boolean known(String key){return key.equals("*Online players \\(")||key.equals("*\\*\\*No online players\\*\\*")||key.equals(".*Online players \\(")||key.equals(".*\\*\\*No online players\\*\\*");}
 static String corrected(String key){return key.contains("No online players")?".*\\*\\*No online players\\*\\*.*":".*Online players \\(.*";}
 static String rootKey(String line){boolean single=false,dbl=false,escape=false;for(int at=0;at<line.length();at++){char c=line.charAt(at);if(escape){escape=false;continue;}if(c=='\\'&&dbl){escape=true;continue;}if(c=='\''&&!dbl){single=!single;continue;}if(c=='"'&&!single){dbl=!dbl;continue;}if(c==':'&&!single&&!dbl){try{var one=new YamlConfiguration();one.options().pathSeparator((char)1);one.loadFromString(line.substring(0,at)+": 1");if(!one.getKeys(false).isEmpty())return one.getKeys(false).iterator().next();}catch(Exception ignored){}break;}}return null;}
 static Map<String,Object> values(ConfigurationSection section){Map<String,Object> out=new LinkedHashMap<>();for(String key:section.getKeys(false)){Object value=section.get(key);out.put(key,value instanceof ConfigurationSection child?values(child):value);}return out;}
 static Object value(YamlConfiguration y,String k){Object v=y.get(k);return v instanceof ConfigurationSection c?values(c):v;}
 static String fixed(String raw)throws Exception{
  var parsed=new YamlConfiguration();parsed.options().pathSeparator((char)1);parsed.loadFromString(raw);Set<String> remove=new HashSet<>(List.of("DiscordConsoleChannelId","DiscordConsoleChannelFilters"));for(String key:parsed.getKeys(false))if(known(key))remove.add(key);
  Map<String,Map<String,Object>> replacements=new LinkedHashMap<>();
  for(String section:List.of("DiscordChatChannelDiscordFilters","DiscordChatChannelGameFilters")){
   var old=parsed.getConfigurationSection(section);if(old==null)continue;Map<String,Object> next=values(old);boolean changed=false;
   for(String key:new ArrayList<>(next.keySet()))if(known(key)){String target=corrected(key);Object replacement=next.get(key);if(next.containsKey(target)&&!Objects.equals(next.get(target),replacement))throw new IllegalStateException("Kollidierende Chatfilter in "+section);next.remove(key);next.put(target,replacement);changed=true;}
   if(changed){remove.add(section);replacements.put(section,next);}
  }
  StringBuilder out=new StringBuilder();boolean dropping=false;
  for(String line:raw.split("(?<=\\n)",-1)){
   if(!line.isBlank()&&!Character.isWhitespace(line.charAt(0))&&!line.startsWith("#")){String key=rootKey(line);dropping=key!=null&&remove.contains(key);}
   if(!dropping)out.append(line);
  }
  if(out.length()>0&&out.charAt(out.length()-1)!='\n')out.append('\n');
  for(var entry:replacements.entrySet()){var fragment=new YamlConfiguration();fragment.options().pathSeparator((char)1);fragment.createSection(entry.getKey(),entry.getValue());out.append(fragment.saveToString());}
  out.append("DiscordConsoleChannelId: \"\"\nDiscordConsoleChannelFilters: {}\n");
  String next=out.toString();var check=new YamlConfiguration();check.options().pathSeparator((char)1);check.loadFromString(next);
  for(String key:parsed.getKeys(false))if(!remove.contains(key)&&!Objects.equals(value(parsed,key),value(check,key)))throw new IllegalStateException("Andere Discord-Einstellung verändert: "+key);
  for(var entry:replacements.entrySet())if(!Objects.equals(entry.getValue(),value(check,entry.getKey())))throw new IllegalStateException("Chatfilter konnten nicht unverändert übernommen werden: "+entry.getKey());
  return next;
 }
 static boolean repair(Path file)throws Exception{String old=Files.readString(file),next=fixed(old);if(old.equals(next))return false;Path backup=file.resolveSibling(file.getFileName()+".tpod-before656.bak");if(!Files.exists(backup))Files.copy(file,backup);Path temp=Files.createTempFile(file.getParent(),"tpod-discord656-",".tmp");try{Files.writeString(temp,next);try{Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException ex){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(temp);}return true;}
 static void prepare(Object owner){if(!(owner instanceof JavaPlugin core))return;try{var srv=Bukkit.getPluginManager().getPlugin("DiscordSRV");Path file=(srv instanceof JavaPlugin p?p.getDataFolder().toPath():core.getDataFolder().toPath().getParent().resolve("DiscordSRV")).resolve("config.yml");if(Files.isRegularFile(file)&&repair(file)){reloadNeeded=true;core.getLogger().info("TPoD Discord: bekannte Chatfilter vor dem Serverstart korrigiert; Konsolenweiterleitung aus. Sicherung: config.yml.tpod-before656.bak");}}catch(Exception ex){core.getLogger().warning("TPoD Discord-Vorbereitung fehlgeschlagen: "+ex.getClass().getSimpleName());}}
 static void refresh(){if(done)return;var srv=Bukkit.getPluginManager().getPlugin("DiscordSRV");if(srv==null||!srv.isEnabled())return;try{if(!Boolean.TRUE.equals(srv.getClass().getField("isReady").get(null)))return;Path file=((java.io.File)Leaderboard651.call(srv,"getConfigFile")).toPath();if(repair(file)||reloadNeeded){Leaderboard651.call(srv,"reloadConfig");Leaderboard651.call(srv,"reloadRegexes");reloadNeeded=false;srv.getLogger().info("TPoD: Chatfilter korrigiert und Konsolenweiterleitung deaktiviert; Original als .tpod-before656.bak gesichert.");}done=true;}catch(Exception ex){done=true;srv.getLogger().warning("TPoD Discord-Konfiguration konnte nicht bereinigt werden: "+ex.getClass().getSimpleName());}}
}
