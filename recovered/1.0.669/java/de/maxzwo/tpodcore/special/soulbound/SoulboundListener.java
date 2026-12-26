package de.maxzwo.tpodcore.special.soulbound;

import de.maxzwo.tpodcore.ItemText584;
import de.maxzwo.tpodcore.TPoDCore419;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class SoulboundListener implements Listener {
   private final TPoDCore419 plugin;
   private final NamespacedKey anvilBarrierKey;
   private final MiniMessage miniMessage = MiniMessage.miniMessage();

   public SoulboundListener(TPoDCore419 plugin) {
      this.plugin = plugin;
      this.anvilBarrierKey = new NamespacedKey("specialitems", "soulbound_anvil_barrier");
   }

   @EventHandler
   public void onPrepareAnvil(PrepareAnvilEvent event) {
      AnvilInventory inventory = event.getInventory();
      ItemStack leftItem = inventory.getItem(0);
      ItemStack rightItem = inventory.getItem(1);
      boolean leftIsSoulbound = this.plugin.si573_getItemFactory().isSoulboundBook(leftItem);
      boolean rightIsSoulbound = this.plugin.si573_getItemFactory().isSoulboundBook(rightItem);
      if (leftIsSoulbound || rightIsSoulbound) {
         event.setResult(this.createAnvilBarrier());
      }
   }

   @EventHandler
   public void onAnvilClick(InventoryClickEvent event) {
      if (event.getView().getTopInventory().getType() == InventoryType.ANVIL) {
         if (event.getRawSlot() == 2) {
            ItemStack clicked = event.getCurrentItem();
            if (this.isAnvilBarrier(clicked)) {
               event.setCancelled(true);
            }
         }
      }
   }

   private ItemStack createAnvilBarrier() {
      ItemStack barrier = new ItemStack(Material.BARRIER);
      ItemMeta meta = barrier.getItemMeta();
      if (meta == null) {
         return barrier;
      }

      ItemText584.name(meta, ((TextComponent)Component.text("Dies ist hier nicht möglich!").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false));
      List<Component> lore = new ArrayList<>();
      lore.add(
         ((TextComponent)((TextComponent)Component.text("► ").color(NamedTextColor.DARK_GRAY))
               .append(Component.text("TPoD Verzauberungen können").color(NamedTextColor.RED)))
            .decoration(TextDecoration.ITALIC, false)
      );
      lore.add(
         ((TextComponent)((TextComponent)Component.text("   nur bei dem ").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false))
            .append(this.purpleGradient("Verzauberer", false))
      );
      lore.add(((TextComponent)Component.text("   angewendet werden!").color(NamedTextColor.RED)).decoration(TextDecoration.ITALIC, false));
      lore.add(Component.empty());
      lore.add(
         ((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text("[").color(NamedTextColor.DARK_GRAY))
                     .append(Component.text("ⓘ").color(NamedTextColor.AQUA)))
                  .append(Component.text("] ").color(NamedTextColor.DARK_GRAY)))
               .append(Component.text("/warp Verzauberer").color(NamedTextColor.YELLOW)))
            .decoration(TextDecoration.ITALIC, false)
      );
      meta.lore(lore);
      meta.getPersistentDataContainer().set(this.anvilBarrierKey, PersistentDataType.BYTE, (byte)1);
      barrier.setItemMeta(meta);
      return barrier;
   }

   private Component purpleGradient(String text, boolean bold) {
      String value;
      if (bold) {
         value = "<bold><gradient:#4B166E:#7A2FA3>" + text + "</gradient></bold>";
      } else {
         value = "<gradient:#4B166E:#7A2FA3>" + text + "</gradient>";
      }

      return this.miniMessage.deserialize(value).decoration(TextDecoration.ITALIC, false);
   }

   private boolean isAnvilBarrier(ItemStack item) {
      if (item != null && item.getType() == Material.BARRIER) {
         ItemMeta meta = item.getItemMeta();
         return meta == null ? false : meta.getPersistentDataContainer().has(this.anvilBarrierKey, PersistentDataType.BYTE);
      } else {
         return false;
      }
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      Iterator<ItemStack> iterator = event.getDrops().iterator();

      while (iterator.hasNext()) {
         ItemStack item = iterator.next();
         if (this.plugin.si573_getItemFactory().isSoulbound(item)) {
            iterator.remove();
            event.getItemsToKeep().add(item);
         }
      }
   }
}
