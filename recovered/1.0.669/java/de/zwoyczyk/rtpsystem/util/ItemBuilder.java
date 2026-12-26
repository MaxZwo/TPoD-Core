package de.zwoyczyk.rtpsystem.util;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.HeadValueCompat;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public final class ItemBuilder {
   private ItemBuilder() {
   }

   public static ItemStack pane() {
      ItemStack item = new ItemStack(Material.GREEN_STAINED_GLASS_PANE);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.empty());
      item.setItemMeta(meta);
      return item;
   }

   public static ItemStack item(Material material, String name, List<String> lore) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(TextUtil.text(name));
      if (lore != null) {
         meta.lore(lore.stream().map(TextUtil::text).toList());
      }

      item.setItemMeta(meta);
      return (ItemStack)GuiSkin490.icon(item, "de/zwoyczyk/rtpsystem/util/ItemBuilder", -1);
   }

   public static ItemStack head(String texture, String name, List<String> lore, int amount) {
      ItemStack item = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta meta = (SkullMeta)item.getItemMeta();
      PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID(), null);
      profile.setProperty(new ProfileProperty("textures", texture));
      meta.displayName(TextUtil.text(name));
      if (lore != null) {
         meta.lore(lore.stream().map(TextUtil::text).toList());
      }

      item.setItemMeta(meta);
      item.setAmount(Math.max(1, Math.min(64, amount)));
      HeadValueCompat.apply(item, texture);
      return item;
   }
}
