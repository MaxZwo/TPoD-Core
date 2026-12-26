package de.maxzwo.tpodcore;
import java.nio.file.*;import java.util.*;import org.bukkit.*;import org.bukkit.configuration.file.YamlConfiguration;import org.bukkit.inventory.*;import org.bukkit.inventory.meta.ItemMeta;import org.bukkit.plugin.java.JavaPlugin;
/** One-time catalog migration; historical rewards remain resolvable for pending payouts. */
final class BeginnerCatalog577 {
 static final Map<String,CrateEngine556.Reward> legacy=new HashMap<>();
 static Object find(CrateEngine556.Type type,String id){return type.rewards.stream().filter(r->r.id.equals(id)).findFirst().orElse(type.id.equals("Beginner")?legacy.get(id):null);}
 static YamlConfiguration cfg;static int index;static final List<String> ORDER=new ArrayList<>();
 static void reward(String id,String rarity,ItemStack display,List<ItemStack> wins,double coins,String key,String command)throws Exception{String p="rewards.b577_"+id+".";ORDER.add("b577_"+id);cfg.set(p+"rarity",rarity);double weight=switch(rarity){case "SELTEN"->40;case "EPISCH"->14;case "LEGENDAER"->8;case "MYSTISCH"->3;case "GOETTLICH"->1;default->60;};cfg.set(p+"weight",weight);cfg.set("items.b577_"+id,display.clone());cfg.set(p+"display",Map.of("material","custom:b577_"+id,"amount",display.getAmount()));List<Map<String,Object>>out=new ArrayList<>();for(ItemStack i:wins){String stored="b577_"+id+"_"+out.size();cfg.set("items."+stored,i.clone());out.add(Map.of("material","custom:"+stored,"amount",i.getAmount()));}cfg.set(p+"items",out);if(coins>0)cfg.set(p+"coins",coins);if(key!=null)cfg.set(p+"keys."+key,1);if(command!=null)cfg.set(p+"commands",List.of(command));}
 static void vanilla(String id,String rarity,String mat,int amount,String name)throws Exception{ItemStack i=BeginnerItems577.named(mat,name);i.setAmount(amount);reward(id,rarity,i,List.of(i),0,null,null);}
 static void special(String id,String rarity)throws Exception{ItemStack i=BeginnerItems577.create(id);reward(id,rarity,i,List.of(i),0,null,null);}
 static void coins(int n,String rarity)throws Exception{reward("coins_"+n,rarity,BeginnerItems577.named("GOLD_INGOT","&e"+CratePreview567.money(n)+" ⛂"),List.of(),n,null,null);}
 static void key(String id,String rarity)throws Exception{reward("key_"+id,rarity,CrateEngine556.physical(id,1),List.of(),0,id,null);}
 static void currency(String id,int n,String rarity)throws Exception{reward(id,rarity,BeginnerItems577.currency(id,n),List.of(),0,null,"@currency "+id+" "+n);}
 static void install(JavaPlugin plugin)throws Exception{
  Path file=plugin.getDataFolder().toPath().resolve("crates/Beginner.yml"),backup=plugin.getDataFolder().toPath().resolve("crate-migration-backup/beginner577/Beginner.yml");
  if(Files.exists(backup)){CrateEngine556.Type old=new CrateEngine556.Type("Beginner",YamlConfiguration.loadConfiguration(backup.toFile()));for(var r:old.rewards)legacy.put(r.id,r);}
  var before=CrateEngine556.type("Beginner");if(before==null)throw new IllegalStateException("Beginner-Crate nicht geladen");
  if(before.cfg.getBoolean("beginner-catalog577",false)){BeginnerUpdate578.apply(plugin,before);return;}
  // A previous damaged configuration must not be replaced by a seemingly valid new catalog.
  cfg=new YamlConfiguration();cfg.set("name",before.name);cfg.set("enabled",before.enabled);cfg.set("permission",before.permission);cfg.set("cooldown-seconds",before.cooldown);cfg.set("beginner-catalog577",true);ORDER.clear();
  String r="GEWOEHNLICH";vanilla("copper_lantern",r,"COPPER_LANTERN",8,"&fKupferlaterne");vanilla("poplar_logs",r,"POPLAR_LOG",64,"&fPappelholz");vanilla("honeycomb",r,"HONEYCOMB",4,"&fHonigwabe");vanilla("torchflower_seeds",r,"TORCHFLOWER_SEEDS",2,"&6Fackelliliensamen");vanilla("iron",r,"IRON_INGOT",15,"&fEisenbarren");vanilla("golden_apples",r,"GOLDEN_APPLE",4,"&fGoldener Apfel");special("xp_tiny",r);coins(3000,r);
  r="SELTEN";vanilla("shulker_shell",r,"SHULKER_SHELL",1,"&5Shulkerschale");vanilla("trial_key",r,"TRIAL_KEY",1,"&fPrüfungsschlüssel");vanilla("diamonds",r,"DIAMOND",3,"&bDiamant");vanilla("deepslate",r,"POLISHED_DEEPSLATE",32,"&fPolierter Tiefenschiefer");special("head_choice",r);coins(7000,r);
  r="EPISCH";special("sulfur_cube",r);vanilla("phantom_membrane",r,"PHANTOM_MEMBRANE",1,"&fPhantomhaut");vanilla("netherite_ingots",r,"NETHERITE_INGOT",2,"&fNetheritbarren");special("repair_stone",r);special("own_hologram",r);key("Expert",r);coins(15000,r);
  r="LEGENDAER";for(String id:List.of("resin_box","bob","piglin_pants","magnet_boots","xp_large","quartz_hunter","measure"))special(id,r);currency("moebeltokens",75,r);key("Luxus",r);coins(40000,r);
  r="MYSTISCH";for(String id:List.of("diamond_digger","diamond_cap","glowstone_hunter","portal_frame","disco_boots","disco_helmet","infinite_milk","night_helmet"))special(id,r);coins(100000,r);
  r="GOETTLICH";for(String id:List.of("netherite_hunter","photon_collector","chainsaw"))special(id,r);currency("tp-taler",150,r);
  // User described the overview from its last slot backwards.
  List<String> reverse=new ArrayList<>(ORDER);Collections.reverse(reverse);YamlConfiguration ordered=new YamlConfiguration();for(String k:cfg.getKeys(false))if(!k.equals("rewards"))ordered.set(k,cfg.get(k));for(String k:reverse)ordered.set("rewards."+k,cfg.get("rewards."+k));
  var next=new CrateEngine556.Type("Beginner",ordered);if(next.rewards.size()!=44)throw new IllegalStateException("Beginner-Katalog unvollständig: "+next.rewards.size());for(var prize:next.rewards)if(!CrateEngine556.canAward(prize))throw new IllegalStateException("Gewinn kann nicht ausgegeben werden: "+prize.id);
  Files.createDirectories(backup.getParent());if(!Files.exists(backup))Files.copy(file,backup);for(var prize:before.rewards)legacy.put(prize.id,prize);
  Path tmp=file.resolveSibling("Beginner.yml.tmp");ordered.options().setHeader(List.of("TPoD Beginner-Katalog 577. Relative Gewinngewichte sind unter rewards.<id>.weight anpassbar.","Die bisherigen Definitionen bleiben unter crate-migration-backup/beginner577 erhalten.","Nur Beginner wurde umgestellt. Währungen und Schlüssel werden direkt gutgeschrieben."));ordered.save(tmp.toFile());try{Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}CrateEngine556.types.put("Beginner",next);BeginnerUpdate578.apply(plugin,next);plugin.getLogger().info("Beginner-Crate: "+next.rewards.size()+" neue Gewinne geladen; alte ausstehende Ausgaben bleiben erhalten.");
 }
}
