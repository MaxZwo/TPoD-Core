package de.maxzwo.tpodcore;
import java.nio.file.*;import java.util.*;import org.bukkit.*;import org.bukkit.configuration.file.YamlConfiguration;import org.bukkit.entity.*;import org.bukkit.persistence.PersistentDataType;import net.kyori.adventure.text.Component;
/** One entity holds both lines; visibility and client distance culling cannot split them. */
final class NpcLabels659 {
 static final NamespacedKey KEY=new NamespacedKey("tpodcore","npc-label659");
 static final Map<UUID,TextDisplay> labels=new HashMap<>();static final Map<UUID,Long> retry=new HashMap<>();
 static Component content(Mannequin npc){String id=NpcMannequins654.id(npc);var d=NpcMannequins654.node(id);Component name=d==null?Component.empty():NpcMenus658.name(d,id,NpcMannequins654.labelFrame);return name.append(Component.newline()).append(NpcMenus658.hint());}
 static TextDisplay sync(Mannequin npc){
  UUID id=npc.getUniqueId();TextDisplay label=labels.get(id);if(!npc.isValid()){remove(id);return null;}
  if(label==null||!label.isValid()){
   if(System.currentTimeMillis()<retry.getOrDefault(id,0L))return null;
   label=npc.getWorld().spawn(npc.getLocation().add(0,npc.getHeight()+.28,0),TextDisplay.class,t->{t.setPersistent(false);t.setVisibleByDefault(false);t.setInvulnerable(true);t.setGravity(false);t.setSilent(true);t.setBillboard(Display.Billboard.CENTER);t.setAlignment(TextDisplay.TextAlignment.CENTER);t.setLineWidth(2048);t.setShadowed(true);t.setSeeThrough(false);t.setDefaultBackground(false);t.setBackgroundColor(Color.fromARGB(0));t.setViewRange(4);t.setDisplayWidth(0);t.setDisplayHeight(0);t.getPersistentDataContainer().set(KEY,PersistentDataType.STRING,id.toString());t.text(content(npc));});
   if(!label.isValid()){label.remove();retry.put(id,System.currentTimeMillis()+10000);NpcMannequins654.plugin.getLogger().warning("NPC-Beschriftung durch Spawn-Sperre verhindert: "+NpcMannequins654.id(npc));return null;}
   labels.put(id,label);retry.remove(id);
  }
  Component text=content(npc);if(!text.equals(label.text()))label.text(text);
  var at=npc.getLocation().add(0,npc.getHeight()+.28,0);if(label.getWorld()!=at.getWorld()||label.getLocation().distanceSquared(at)>.0001)label.teleport(at);
  npc.customName(null);npc.setCustomNameVisible(false);npc.setDescription(null);return label;
 }
 static void visibility(Player viewer,Mannequin npc,boolean show){TextDisplay label=labels.get(npc.getUniqueId());if(show){if(!viewer.canSee(npc))viewer.showEntity(NpcMannequins654.plugin,npc);if(label!=null&&label.isValid()&&!viewer.canSee(label))viewer.showEntity(NpcMannequins654.plugin,label);}else{if(viewer.canSee(npc))viewer.hideEntity(NpcMannequins654.plugin,npc);if(label!=null&&viewer.canSee(label))viewer.hideEntity(NpcMannequins654.plugin,label);}}
 static void remove(UUID id){TextDisplay label=labels.remove(id);retry.remove(id);if(label!=null)label.remove();}
 static void clear(){for(TextDisplay label:labels.values())label.remove();labels.clear();retry.clear();for(World world:Bukkit.getWorlds())for(Entity entity:world.getEntities())if(entity instanceof TextDisplay&&entity.getPersistentDataContainer().has(KEY,PersistentDataType.STRING))entity.remove();}
 static void migrate(Path path,YamlConfiguration config)throws Exception{
  if(config.getInt("npc-timing-version",0)>=659)return;var next=new YamlConfiguration();next.loadFromString(config.saveToString());var all=next.getConfigurationSection("npcs");
  if(all!=null)for(String id:all.getKeys(false)){var d=all.getConfigurationSection(id);d.set("interactionCooldown",0);var actions=d.getConfigurationSection("actions");if(actions!=null)for(String trigger:actions.getKeys(false)){var group=actions.getConfigurationSection(trigger);if(group!=null)for(String order:group.getKeys(false))if(group.getString(order+".action","").equals("wait"))group.set(order+".value","0");}}
  next.set("npc-timing-version",659);NpcMannequins654.validate(next);Path backup=path.resolveSibling("mannequins.yml.tpod-before659.bak");if(Files.isRegularFile(path)&&!Files.exists(backup))Files.copy(path,backup);LuxuryAccounts582.atomic(next,path);config.loadFromString(next.saveToString());
 }
}
