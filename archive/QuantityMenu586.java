package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.entity.Player;import org.bukkit.event.inventory.*;import org.bukkit.inventory.*;import net.kyori.adventure.text.Component;
/** Nine native slots render seven central fields, with the actions at 1/3/4/5/7. */
public final class QuantityMenu586 {
 static final Set<InventoryClickEvent> sounded=Collections.newSetFromMap(new WeakHashMap<>());
 static final int[] SLOTS={1,3,4,5,7};
 static boolean managed(Inventory inv){if(inv==null||inv.getHolder()==null)return false;String c=inv.getHolder().getClass().getName();return c.endsWith("UtilityChargeMenuHolder")||c.equals("de.maxzwo.tpodcore.DrillCharge585$Menu");}
 static Component title(Player p){Component label=SpecialRewards576.text("&eLadungen aufladen");return MenuSkin557.active(p)?MenuSkin557.background(0xf050).append(MenuSkin557.space(37)).append(label):SpecialRewards576.text("      &eLadungen aufladen");}
 static Inventory create(Player p,InventoryHolder holder){return Bukkit.createInventory(holder,9,title(p));}
 public static Inventory create(InventoryHolder holder,InventoryType old,Component label,Player p){return managedHolder(holder)?create(p,holder):Bukkit.createInventory(holder,old,label);}
 static boolean managedHolder(InventoryHolder h){return h!=null&&h.getClass().getName().endsWith("UtilityChargeMenuHolder");}
 public static void click(Player p,org.bukkit.Location location,org.bukkit.Sound sound,float volume,float pitch){if(sound==org.bukkit.Sound.UI_BUTTON_CLICK)p.playSound(location,"ui.button.click",.7f,1f);else p.playSound(location,sound,volume,pitch);}
 public static void legacyClick(Player p,org.bukkit.Location location,org.bukkit.Sound sound,float volume,float pitch){if(sound==org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP){p.playSound(location,"block.beacon.power_select",1f,1f);return;}if(p.getOpenInventory().getTopInventory().getHolder()!=null&&p.getOpenInventory().getTopInventory().getHolder().getClass().getName().endsWith("UtilityChargeMenuHolder")&&sound==org.bukkit.Sound.UI_BUTTON_CLICK)return;click(p,location,sound,volume,pitch);}
 public static int raw(InventoryClickEvent e){int raw=e.getRawSlot();if(!managed(e.getView().getTopInventory())||e.getView().getTopInventory().getSize()!=9)return raw;if(raw>=9||raw<0)return raw;for(int i=0;i<SLOTS.length;i++)if(SLOTS[i]==raw){if((i==1||i==3)&&sounded.add(e))((Player)e.getWhoClicked()).playSound(e.getWhoClicked().getLocation(),"ui.button.click",.7f,1f);return i;}return -1;}
 static ItemStack icon(ItemStack original,String path){ItemStack item=original.clone();item.setType(Material.PAPER);var meta=item.getItemMeta();meta.setItemModel(NamespacedKey.minecraft("tpod/gui/"+path));meta.setEnchantmentGlintOverride(false);item.setItemMeta(meta);return item;}
 public static void set(Inventory inv,int logical,ItemStack item){if(!managed(inv)||inv.getSize()!=9){inv.setItem(logical,item);return;}if(item!=null)item=switch(logical){case 0->icon(item,"decline_flat");case 1->icon(item,"decrease_button");case 3->icon(item,"plus_button");case 4->icon(item,"confirm_flat");default->item;};inv.setItem(SLOTS[logical],item);}
}
