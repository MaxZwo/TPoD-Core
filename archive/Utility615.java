package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.inventory.*;import org.bukkit.persistence.*;
public final class Utility615{
 public static ItemStack fix(ItemStack item){if(item==null||!item.hasItemMeta())return item;var meta=item.getItemMeta();String type=meta.getPersistentDataContainer().get(new NamespacedKey("specialitems","utility_type"),PersistentDataType.STRING);if(type==null||!Set.of("barrier","light","frame").contains(type))return item;boolean barrier=type.equals("barrier");boolean change=!meta.hasMaxStackSize()||meta.getMaxStackSize()!=1||barrier&&(item.getType()!=Material.RED_STAINED_GLASS||!NamespacedKey.minecraft("red_stained_glass").equals(meta.getItemModel()));if(!change)return item;ItemStack out=item.clone();if(barrier)out.setType(Material.RED_STAINED_GLASS);meta=out.getItemMeta();meta.setMaxStackSize(1);if(barrier)meta.setItemModel(NamespacedKey.minecraft("red_stained_glass"));out.setItemMeta(meta);return out;}
 public static void apply(ItemStack item){ItemStack fixed=fix(item);if(fixed!=item){item.setType(fixed.getType());item.setItemMeta(fixed.getItemMeta());}}
}
