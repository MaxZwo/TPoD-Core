package de.maxzwo.tpodcore;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;

final class VanillaReward611 {
   static ItemStack clean(ItemStack var0) {
      if (var0 != null && var0.hasItemMeta() && BeginnerItems577.kind(var0).isEmpty() && SpecialRewards576.kind(var0).isEmpty()) {
         ItemMeta var1 = var0.getItemMeta();
         if (var1.getPersistentDataContainer().getKeys().isEmpty() && !var1.hasItemModel() && !var1.hasCustomModelData() && !(var1 instanceof BlockStateMeta)) {
            ItemStack var2 = var0.clone();
            var1.displayName(null);
            var1.itemName(null);
            var1.lore(null);
            var2.setItemMeta(var1);
            return var2;
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }
}
