package de.maxzwo.tpodcore.special.utility;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import de.maxzwo.tpodcore.Utility615;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class UtilityItemFactory {
   public static final String TYPE_BARRIER = "barrier";
   public static final String TYPE_FRAME = "frame";
   public static final String TYPE_LIGHT = "light";
   public static final int START_CHARGES = 4;
   public static final int MAX_CHARGES = 1000;
   private final NamespacedKey typeKey;
   private final NamespacedKey chargesKey;
   private final NamespacedKey uniqueIdKey;
   private final MiniMessage miniMessage = MiniMessage.miniMessage();

   public UtilityItemFactory(TPoDCore419 plugin) {
      this.typeKey = new NamespacedKey("specialitems", "utility_type");
      this.chargesKey = new NamespacedKey("specialitems", "utility_charges");
      this.uniqueIdKey = new NamespacedKey("specialitems", "utility_unique_id");
   }

   public ItemStack createBarrierGlass() {
      return Utility615.fix(this.createBarrierGlass(4));
   }

   public ItemStack createBarrierGlass(int charges) {
      ItemStack item = new ItemStack(Material.BARRIER);
      this.initializeItem(item, "barrier", charges);
      this.refreshItem(item);
      this.makeUnstackable(item);
      return Utility615.fix(item);
   }

   public ItemStack createBarrier() {
      return Utility615.fix(this.createBarrierGlass());
   }

   public ItemStack createBarrier(int charges) {
      return Utility615.fix(this.createBarrierGlass(charges));
   }

   public ItemStack createItemFrameWand() {
      return Utility615.fix(this.createItemFrameWand(4));
   }

   public ItemStack createItemFrameWand(int charges) {
      ItemStack item = new ItemStack(Material.ECHO_SHARD);
      this.initializeItem(item, "frame", charges);
      this.refreshItem(item);
      this.makeUnstackable(item);
      return Utility615.fix(item);
   }

   public ItemStack createFrameWand() {
      return Utility615.fix(this.createItemFrameWand());
   }

   public ItemStack createFrameWand(int charges) {
      return Utility615.fix(this.createItemFrameWand(charges));
   }

   public ItemStack createFrameStick() {
      return Utility615.fix(this.createItemFrameWand());
   }

   public ItemStack createFrameStick(int charges) {
      return Utility615.fix(this.createItemFrameWand(charges));
   }

   public ItemStack createLightDust() {
      return Utility615.fix(this.createLightDust(4));
   }

   public ItemStack createLightDust(int charges) {
      ItemStack item = new ItemStack(Material.LIGHT);
      this.initializeItem(item, "light", charges);
      this.refreshItem(item);
      this.makeUnstackable(item);
      return Utility615.fix(item);
   }

   public ItemStack createLight() {
      return Utility615.fix(this.createLightDust());
   }

   public ItemStack createLight(int charges) {
      return Utility615.fix(this.createLightDust(charges));
   }

   private void initializeItem(ItemStack item, String type, int charges) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            container.set(this.typeKey, PersistentDataType.STRING, type);
            container.set(this.chargesKey, PersistentDataType.INTEGER, this.clampCharges(charges));
            item.setItemMeta(meta);
            this.makeUnstackable(item);
         }
      }
   }

   private void makeUnstackable(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            if (!container.has(this.uniqueIdKey, PersistentDataType.STRING)) {
               container.set(this.uniqueIdKey, PersistentDataType.STRING, UUID.randomUUID().toString());
               item.setItemMeta(meta);
            }
         }
      }
   }

   public void refreshItem(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         String type = this.getType(item);
         if (type == null) {
            Utility615.apply(item);
         } else {
            this.makeUnstackable(item);
            int charges = this.getCharges(item);
            ItemMeta meta = item.getItemMeta();
            if (meta == null) {
               Utility615.apply(item);
            } else {
               switch (type) {
                  case "barrier":
                     ItemText584.name(meta, this.createBarrierName(charges));
                     break;
                  case "frame":
                     ItemText584.name(meta, this.createFrameName(charges));
                     break;
                  case "light":
                     ItemText584.name(meta, this.createLightName(charges));
                     break;
                  default:
                     Utility615.apply(item);
                     return;
               }

               meta.lore(this.createLore(type));
               meta.setEnchantmentGlintOverride(true);
               meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES});
               item.setItemMeta(meta);
               this.makeUnstackable(item);
               Utility615.apply(item);
            }
         }
      } else {
         Utility615.apply(item);
      }
   }

   public void updateItem(ItemStack item) {
      this.refreshItem(item);
   }

   public void refresh(ItemStack item) {
      this.refreshItem(item);
   }

   private Component createBarrierName(int charges) {
      Component name = this.miniMessage
         .deserialize("<gradient:#ff5555:#ff9b9b>Barrieren Glas</gradient>")
         .decoration(TextDecoration.BOLD, false)
         .decoration(TextDecoration.ITALIC, false);
      return name.append(Component.text(" [", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
         .append(Component.text(charges + " Ladungen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
         .append(Component.text("]", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
   }

   private Component createFrameName(int charges) {
      Component name = this.miniMessage
         .deserialize("<gradient:#55ffff:#006b7d>Itemrahmen Stab</gradient>")
         .decoration(TextDecoration.BOLD, false)
         .decoration(TextDecoration.ITALIC, false);
      return name.append(Component.text(" [", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
         .append(Component.text(charges + " Ladungen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
         .append(Component.text("]", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
   }

   private Component createLightName(int charges) {
      Component name = this.miniMessage
         .deserialize("<gradient:#55ffff:#2387ff>Leuchtstaub</gradient>")
         .decoration(TextDecoration.BOLD, false)
         .decoration(TextDecoration.ITALIC, false);
      return name.append(Component.text(" [", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
         .append(Component.text(charges + " Ladungen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
         .append(Component.text("]", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
   }

   private List<Component> createLore(String type) {
      List<Component> lore = new ArrayList<>();
      if ("barrier".equals(type)) {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
                  .append(Component.text("Mit diesem Glas lassen sich ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text("Barrieren", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false))
         );
         lore.add(
            ((TextComponent)((TextComponent)((TextComponent)Component.text("   platzieren", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false))
                     .append(Component.text(" oder ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
                  .append(Component.text("zerstören", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text(".", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
         );
      } else if ("frame".equals(type)) {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
                  .append(Component.text("Mit diesem Stab lassen sich ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text("Itemrahmen", NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false))
         );
         lore.add(
            ((TextComponent)((TextComponent)((TextComponent)Component.text("   unsichtbar", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false))
                     .append(Component.text(" oder ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
                  .append(Component.text("sichtbar", NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text(" machen.", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
         );
      } else if ("light".equals(type)) {
         lore.add(
            ((TextComponent)((TextComponent)Component.text("► ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
                  .append(Component.text("Mit diesem Item lassen sich ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text("Lichtblöcke", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
         );
         lore.add(
            ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("   platzieren", NamedTextColor.GREEN)
                              .decoration(TextDecoration.ITALIC, false))
                           .append(Component.text(", ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
                        .append(Component.text("zerstören", NamedTextColor.RED).decoration(TextDecoration.ITALIC, false)))
                     .append(Component.text(" und ", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)))
                  .append(Component.text("anpassen", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)))
               .append(Component.text(".", NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
         );
      }

      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)Component.text("[", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
                  .append(
                     ((TextComponent)Component.text("ⓘ", NamedTextColor.AQUA).decoration(TextDecoration.BOLD, true)).decoration(TextDecoration.ITALIC, false)
                  ))
               .append(
                  ((TextComponent)Component.text("]", NamedTextColor.DARK_GRAY).decoration(TextDecoration.BOLD, false))
                     .decoration(TextDecoration.ITALIC, false)
               ))
            .append(
               ((TextComponent)Component.text(" Dafür muss das Item", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false))
                  .decoration(TextDecoration.ITALIC, true)
            )
      );
      lore.add(
         ((TextComponent)Component.text("    aufgeladen werden.", NamedTextColor.WHITE).decoration(TextDecoration.BOLD, false))
            .decoration(TextDecoration.ITALIC, true)
      );
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)Component.text("▪ ", NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false))
               .append(Component.text("Weitere Infos: ", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false)))
            .append(Component.text("'Sneak-Rechtsklick'", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false))
      );
      return lore;
   }

   public String getType(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? null : (String)meta.getPersistentDataContainer().get(this.typeKey, PersistentDataType.STRING);
      } else {
         return null;
      }
   }

   public boolean isUtilityItem(ItemStack item) {
      String type = this.getType(item);
      return "barrier".equals(type) || "frame".equals(type) || "light".equals(type);
   }

   public boolean isBarrierGlass(ItemStack item) {
      return "barrier".equals(this.getType(item));
   }

   public boolean isLightDust(ItemStack item) {
      return "light".equals(this.getType(item));
   }

   public boolean isItemFrameWand(ItemStack item) {
      return "frame".equals(this.getType(item));
   }

   public boolean isBarrier(ItemStack item) {
      return this.isBarrierGlass(item);
   }

   public boolean isLight(ItemStack item) {
      return this.isLightDust(item);
   }

   public boolean isFrame(ItemStack item) {
      return this.isItemFrameWand(item);
   }

   public boolean isFrameWand(ItemStack item) {
      return this.isItemFrameWand(item);
   }

   public int getCharges(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return 0;
         }

         Integer charges = (Integer)meta.getPersistentDataContainer().get(this.chargesKey, PersistentDataType.INTEGER);
         return charges == null ? 0 : this.clampCharges(charges);
      } else {
         return 0;
      }
   }

   public int getCharge(ItemStack item) {
      return this.getCharges(item);
   }

   public void setCharges(ItemStack item, int charges) {
      if (item != null && !item.getType().isAir()) {
         if (this.isUtilityItem(item)) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
               meta.getPersistentDataContainer().set(this.chargesKey, PersistentDataType.INTEGER, this.clampCharges(charges));
               item.setItemMeta(meta);
               this.refreshItem(item);
            }
         }
      }
   }

   public void setCharge(ItemStack item, int charges) {
      this.setCharges(item, charges);
   }

   public void addCharges(ItemStack item, int amount) {
      if (item != null && amount > 0) {
         this.setCharges(item, this.getCharges(item) + amount);
      }
   }

   public void addCharge(ItemStack item) {
      this.addCharges(item, 1);
   }

   public void addCharge(ItemStack item, int amount) {
      this.addCharges(item, amount);
   }

   public boolean consumeCharge(ItemStack item) {
      if (item != null && this.isUtilityItem(item)) {
         int current = this.getCharges(item);
         if (current <= 0) {
            return false;
         }

         this.setCharges(item, current - 1);
         return true;
      } else {
         return false;
      }
   }

   public boolean removeCharge(ItemStack item) {
      return this.consumeCharge(item);
   }

   public boolean useCharge(ItemStack item) {
      return this.consumeCharge(item);
   }

   public void refundCharge(ItemStack item) {
      if (item != null) {
         if (this.getCharges(item) < 1000) {
            this.addCharges(item, 1);
         }
      }
   }

   public void ensureUniqueId(ItemStack item) {
      this.makeUnstackable(item);
   }

   public String getUniqueId(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? null : (String)meta.getPersistentDataContainer().get(this.uniqueIdKey, PersistentDataType.STRING);
      } else {
         return null;
      }
   }

   public boolean hasCharges(ItemStack item) {
      return this.getCharges(item) > 0;
   }

   public boolean isFullyCharged(ItemStack item) {
      return this.getCharges(item) >= 1000;
   }

   private int clampCharges(int charges) {
      return Math.max(0, Math.min(1000, charges));
   }
}
