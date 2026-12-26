package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.entity.Player;import org.bukkit.event.*;import org.bukkit.event.inventory.*;import org.bukkit.inventory.*;import org.bukkit.plugin.java.JavaPlugin;
/** Separate crate collections with a fixed non-extractable icon; original catalog stays on page four. */
public final class CrateCatalog584 implements Listener {
 static JavaPlugin plugin;static CrateCatalog584 listener;
 static final List<String> BEGINNER;static{List<String> ids=new ArrayList<>(BeginnerSystems577.CATALOG);ids.add("diamond_digger");ids.add("diamond_cap");BEGINNER=clean(ids);}
 static final List<String> EXPERT=clean(ExpertSystems580.CATALOG),LUXUS=clean(LuxurySystems582.CATALOG);
 static final List<String> IDS;static{LinkedHashSet<String> all=new LinkedHashSet<>(BEGINNER);all.addAll(EXPERT);all.addAll(LUXUS);IDS=List.copyOf(all);}
 static final Set<String> OMIT=Set.of("random_pet","booster_bomb","luxury_trident","tp-taler","moebeltokens");
 static List<String> clean(List<String> ids){return ids.stream().filter(id->!Set.of("random_pet","booster_bomb","luxury_trident","tp-taler","moebeltokens").contains(id)).toList();}
 public static int pages(String category){return category.equalsIgnoreCase("crate")?5:1;}
 public static int pages(Inventory inv){try{return pages(Vote552.call(inv.getHolder(),"getCategory").toString());}catch(Exception ex){return 2;}}
 public static void fill(Inventory inv,String category,int page){Catalog589.fill(inv,category,page);}
 static void install(JavaPlugin p){plugin=p;listener=new CrateCatalog584();Bukkit.getPluginManager().registerEvents(listener,p);}
 public static boolean handle(InventoryClickEvent e){if(!(e.getWhoClicked() instanceof Player p))return false;Inventory top=e.getView().getTopInventory();if(top.getHolder()==null||!top.getHolder().getClass().getName().equals("de.maxzwo.tpodcore.special.specialitem.SpecialMenuHolder"))return false;try{String cat=Vote552.call(top.getHolder(),"getCategory").toString();int page=((Number)Vote552.call(top.getHolder(),"getPage")).intValue(),raw=e.getRawSlot();if(raw==45||raw==53){e.setCancelled(true);int next=page+(raw==53?1:-1);if(next<1||next>pages(cat)){SpecialRewards576.no(p);return true;}if(!SpecialSystems573.catalogPermission(p,""))return true;p.playSound(p.getLocation(),"ui.button.click",.6f,1f);SpecialRewards576.later(()->Vote552.call(Vote552.call(SpecialRewards576.plugin,"si573_getItemMenu"),"openMenu",p,cat,next));return true;}if(!(cat.equalsIgnoreCase("crate")||cat.equalsIgnoreCase("special")&&page==1)||raw<9||raw>=45)return false;e.setCancelled(true);if(raw<18||!SpecialSystems573.catalogPermission(p,""))return true;ItemStack preview=top.getItem(raw);if(preview==null||preview.getType().isAir())return true;ItemStack item=preview.clone();SpecialRewards576.later(()->{if(Crates555.room(p,List.of(item))){p.getInventory().addItem(item);p.saveData();}else SpecialRewards576.no(p);});return true;}catch(Exception ex){if(plugin!=null)plugin.getLogger().log(java.util.logging.Level.WARNING,"Spezialitem-Menü",ex);e.setCancelled(true);return true;}}
 @EventHandler(priority=EventPriority.HIGHEST)public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder()!=null&&e.getView().getTopInventory().getHolder().getClass().getName().endsWith("SpecialMenuHolder"))e.setCancelled(true);}
 static void close(){if(listener!=null)HandlerList.unregisterAll(listener);listener=null;plugin=null;}
}
