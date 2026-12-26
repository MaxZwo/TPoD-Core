package de.maxzwo.tpodcore.special.crate;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class CrateItemFactory {
   private final NamespacedKey crateItemKey;
   private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacyAmpersand();

   public CrateItemFactory(TPoDCore419 plugin) {
      this.crateItemKey = new NamespacedKey("specialitems", "crate_item");
   }

   public ItemStack createDiamondHunter() {
      ItemStack item = this.createItem(Material.DIAMOND_PICKAXE, "&d&kGG &b&lDiamondHunter &d&kGG", "diamond_hunter");
      item.addUnsafeEnchantment(Enchantment.FORTUNE, 4);
      item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 6);
      item.addUnsafeEnchantment(Enchantment.UNBREAKING, 4);
      item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      return item;
   }

   public ItemStack createHighHeels() {
      ItemStack item = this.createItem(Material.DIAMOND_BOOTS, "&b&kGG &d&lHigh Heels &b&kGG", "high_heels");
      item.addUnsafeEnchantment(Enchantment.PROTECTION, 5);
      item.addUnsafeEnchantment(Enchantment.BLAST_PROTECTION, 5);
      item.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 5);
      item.addUnsafeEnchantment(Enchantment.PROJECTILE_PROTECTION, 5);
      item.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 5);
      item.addUnsafeEnchantment(Enchantment.DEPTH_STRIDER, 4);
      item.addUnsafeEnchantment(Enchantment.UNBREAKING, 6);
      item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      return item;
   }

   public ItemStack createDiamondGraeber9000() {
      ItemStack item = this.createItem(Material.DIAMOND_SHOVEL, "&d&kGG &b&lDiamond Gräber 9000 &d&kGG", "diamond_graeber_9000");
      item.addUnsafeEnchantment(Enchantment.EFFICIENCY, 6);
      item.addUnsafeEnchantment(Enchantment.UNBREAKING, 9);
      return item;
   }

   public ItemStack createDiamondCap() {
      ItemStack item = this.createItem(Material.DIAMOND_HELMET, "&b&kGG &d&lDiamond Cap &b&kGG", "diamond_cap");
      item.addUnsafeEnchantment(Enchantment.PROTECTION, 5);
      item.addUnsafeEnchantment(Enchantment.BLAST_PROTECTION, 4);
      item.addUnsafeEnchantment(Enchantment.FIRE_PROTECTION, 4);
      item.addUnsafeEnchantment(Enchantment.PROJECTILE_PROTECTION, 4);
      item.addUnsafeEnchantment(Enchantment.RESPIRATION, 4);
      item.addUnsafeEnchantment(Enchantment.AQUA_AFFINITY, 1);
      item.addUnsafeEnchantment(Enchantment.UNBREAKING, 6);
      item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      return item;
   }

   public ItemStack createTaucherhelm() {
      ItemStack item = this.createItem(Material.IRON_HELMET, "&1&kG &3Taucherhelm &1&kG", "taucherhelm");
      item.addUnsafeEnchantment(Enchantment.RESPIRATION, 5);
      item.addUnsafeEnchantment(Enchantment.AQUA_AFFINITY, 5);
      return item;
   }

   public ItemStack createBergstiefel() {
      ItemStack item = this.createItem(Material.LEATHER_BOOTS, "&8Bergstiefel", "bergstiefel");
      item.addUnsafeEnchantment(Enchantment.FEATHER_FALLING, 7);
      item.addUnsafeEnchantment(Enchantment.UNBREAKING, 5);
      item.addUnsafeEnchantment(Enchantment.MENDING, 1);
      return item;
   }

   public ItemStack createGluecksbringer() {
      ItemStack item = this.createItem(Material.TOTEM_OF_UNDYING, "&f&kGG &e&lGlücksbringer &f&kGG", "gluecksbringer");
      item.addUnsafeEnchantment(Enchantment.FORTUNE, 10);
      return item;
   }

   public ItemStack createPoseidonsDreizack() {
      return this.createItem(Material.TRIDENT, "&6&kGG &b&lPoseidons Dreizack &6&kGG", "poseidons_dreizack");
   }

   private ItemStack createItem(Material material, String name, String id) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, this.legacy.deserialize(name).decoration(TextDecoration.ITALIC, false));
      meta.getPersistentDataContainer().set(this.crateItemKey, PersistentDataType.STRING, id);
      item.setItemMeta(meta);
      return item;
   }

   public boolean isCrateItem(ItemStack item) {
      return !this.getCrateItemType(item).isEmpty();
   }

   public String getCrateItemType(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return "";
         }

         String type = (String)meta.getPersistentDataContainer().get(this.crateItemKey, PersistentDataType.STRING);
         return type == null ? "" : type;
      } else {
         return "";
      }
   }

   public boolean isCrateItem(ItemStack item, String type) {
      return this.getCrateItemType(item).equalsIgnoreCase(type);
   }
}
