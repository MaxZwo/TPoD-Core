package de.maxzwo.tpodcore.special.jubilaeum;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TextComponent.Builder;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class JubileeItemFactory {
   public static final String TYPE_PIXEL_CAKE = "jubilee_2021_pixel_cake";
   private final NamespacedKey typeKey;
   private final NamespacedKey uniqueIdKey;
   private final NamespacedKey cooldownKey;
   private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacyAmpersand();

   public JubileeItemFactory(TPoDCore419 plugin) {
      this.typeKey = new NamespacedKey("specialitems", "jubilee_item_type");
      this.uniqueIdKey = new NamespacedKey("specialitems", "jubilee_unique_id");
      this.cooldownKey = new NamespacedKey("specialitems", "jubilee_cooldown_end");
   }

   public ItemStack createPixelCake() {
      ItemStack item = new ItemStack(Material.CAKE);
      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return item;
      }

      ItemText584.name(meta, this.legacy.deserialize("&f&kGG &f&l[&e&lJubiläum &b&l'21&f&l] &c&lTPoD-Kuchen &f&kGG").decoration(TextDecoration.ITALIC, false));
      List<Component> lore = new ArrayList<>();
      lore.add(this.legacy.deserialize("&7► &fDieser &cKuchen &fsorgt für").decoration(TextDecoration.ITALIC, false));
      lore.add(this.legacy.deserialize("&7  &feine &bfestliche Stimmung!").decoration(TextDecoration.ITALIC, false));
      lore.add(Component.empty());
      lore.add(this.legacy.deserialize("&7► &fHerzlichsten Dank für &czwei").decoration(TextDecoration.ITALIC, false));
      lore.add(this.legacy.deserialize("&7  &fwundervolle Jahre mit euch! &c❤").decoration(TextDecoration.ITALIC, false));
      lore.add(Component.empty());
      lore.add(this.legacy.deserialize("&7▪ &7Abklingzeit: &e2 Minuten").decoration(TextDecoration.ITALIC, false));
      lore.add(Component.empty());
      lore.add(this.legacy.deserialize("&7► &fSigniert vom &bServer-Team").decoration(TextDecoration.ITALIC, false));
      TextComponent signature = (TextComponent)((Builder)((Builder)Component.text()
               .append(Component.text("  am ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
            .append(Component.text("17.05.2021", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, true)))
         .build();
      lore.add(signature);
      meta.lore(lore);
      meta.setEnchantmentGlintOverride(true);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES});
      PersistentDataContainer pdc = meta.getPersistentDataContainer();
      pdc.set(this.typeKey, PersistentDataType.STRING, "jubilee_2021_pixel_cake");
      pdc.set(this.uniqueIdKey, PersistentDataType.STRING, UUID.randomUUID().toString());
      pdc.set(this.cooldownKey, PersistentDataType.LONG, 0L);
      item.setItemMeta(meta);
      return item;
   }

   public boolean isPixelCake(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return false;
         }

         String type = (String)meta.getPersistentDataContainer().get(this.typeKey, PersistentDataType.STRING);
         return "jubilee_2021_pixel_cake".equals(type);
      } else {
         return false;
      }
   }

   public String getUniqueId(ItemStack item) {
      if (!this.isPixelCake(item)) {
         return null;
      }

      ItemMeta meta = item.getItemMeta();
      return meta == null ? null : (String)meta.getPersistentDataContainer().get(this.uniqueIdKey, PersistentDataType.STRING);
   }

   public long getCooldownEnd(ItemStack item) {
      if (!this.isPixelCake(item)) {
         return 0L;
      }

      ItemMeta meta = item.getItemMeta();
      if (meta == null) {
         return 0L;
      }

      Long cooldown = (Long)meta.getPersistentDataContainer().get(this.cooldownKey, PersistentDataType.LONG);
      return cooldown == null ? 0L : cooldown;
   }

   public void setCooldownEnd(ItemStack item, long cooldownEnd) {
      if (this.isPixelCake(item)) {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            meta.getPersistentDataContainer().set(this.cooldownKey, PersistentDataType.LONG, cooldownEnd);
            item.setItemMeta(meta);
         }
      }
   }

   public long getRemainingCooldown(ItemStack item) {
      long end = this.getCooldownEnd(item);
      return end <= 0L ? 0L : Math.max(0L, end - System.currentTimeMillis());
   }
}
