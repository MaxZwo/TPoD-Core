package de.maxzwo.tpodcore;
import java.nio.file.*;import java.util.*;import org.bukkit.inventory.*;import org.bukkit.configuration.file.YamlConfiguration;import org.bukkit.plugin.java.JavaPlugin;
final class ExpertUpdate581 {
 static void apply(JavaPlugin owner,CrateEngine556.Type before)throws Exception{
 if(before.cfg.getBoolean("expert-presentation581",false))return;
 YamlConfiguration cfg=new YamlConfiguration();cfg.loadFromString(before.cfg.saveToString());
 var items=cfg.getConfigurationSection("items");if(items!=null)for(String key:new ArrayList<>(items.getKeys(false)))if(items.get(key) instanceof ItemStack old){ItemStack next=BeginnerUpdate578.restyle(old,true);int amount=key.startsWith("e580_ghast_tear")?2:key.startsWith("e580_xp_medium")?1:old.getAmount();next.setAmount(amount);items.set(key,next);}
 for(String id:List.of("ghast_tear","xp_medium")){int count=id.equals("ghast_tear")?2:1;String base="rewards.e580_"+id+".";if(cfg.contains(base+"display")){cfg.set(base+"display.amount",count);List<Map<?,?>> specs=cfg.getMapList(base+"items");List<Map<String,Object>> updated=new ArrayList<>();for(Map<?,?> old:specs){Map<String,Object> m=new LinkedHashMap<>();old.forEach((k,v)->m.put(k.toString(),v));m.put("amount",count);updated.add(m);}cfg.set(base+"items",updated);}}
 List<String> ids=new ArrayList<>(cfg.getConfigurationSection("rewards").getKeys(false));if(ids.remove("e580_crate_magnet")){int at=ids.indexOf("e580_nano_smelter");ids.add(at<0?0:at,"e580_crate_magnet");}
 YamlConfiguration sorted=new YamlConfiguration();for(String k:cfg.getKeys(false))if(!k.equals("rewards"))sorted.set(k,cfg.get(k));for(String id:ids)sorted.set("rewards."+id,cfg.get("rewards."+id));sorted.set("expert-presentation581",true);
 CrateEngine556.Type next=new CrateEngine556.Type("Expert",sorted);if(next.rewards.size()!=before.rewards.size())throw new IllegalStateException("Expert-Gewinnanzahl verändert");for(var r:next.rewards)if(!CrateEngine556.canAward(r))throw new IllegalStateException("Ungültiger Expert-Gewinn: "+r.id);
 Path file=owner.getDataFolder().toPath().resolve("crates/Expert.yml"),backup=owner.getDataFolder().toPath().resolve("crate-migration-backup/expert581/Expert.yml");Files.createDirectories(backup.getParent());if(!Files.exists(backup))Files.copy(file,backup);Path temp=file.resolveSibling("Expert.yml.tmp");sorted.save(temp.toFile());try{Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}CrateEngine556.types.put("Expert",next);
 }
}
