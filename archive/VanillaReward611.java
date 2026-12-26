package de.maxzwo.tpodcore;
import org.bukkit.inventory.*;import org.bukkit.inventory.meta.*;
final class VanillaReward611{
 static ItemStack clean(ItemStack item){if(item==null||!item.hasItemMeta()||!BeginnerItems577.kind(item).isEmpty()||!SpecialRewards576.kind(item).isEmpty())return item;ItemMeta m=item.getItemMeta();if(!m.getPersistentDataContainer().getKeys().isEmpty()||m.hasItemModel()||m.hasCustomModelData()||m instanceof BlockStateMeta)return item;ItemStack copy=item.clone();m.displayName(null);m.itemName(null);m.lore(null);copy.setItemMeta(m);return copy;}
}
