package de.maxzwo.fahrstuhlsystem.jumppad;

import de.maxzwo.fahrstuhlsystem.util.ColorUtil;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.TPoDCore334;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class JumpPadCreateListener implements Listener {
   private final TPoDCore334 plugin;

   public JumpPadCreateListener(TPoDCore334 var1) {
      this.plugin = var1;
   }

   @EventHandler
   public void onRightClick(PlayerInteractEvent var1) {
   }

   private void openGui(Player var1) {
      String var2 = ColorUtil.color(this.plugin.getConfig().getString("fahrstuhl-system.jumppads.gui.title", "&8JumpPad erstellen?"));
      Inventory var3 = Bukkit.createInventory(null, InventoryType.HOPPER, var2);
      var3.setItem(0, this.item(Material.RED_DYE, this.plugin.getConfig().getString("fahrstuhl-system.jumppads.gui.cancel-name", "&cJumpPad nicht erstellen")));
      var3.setItem(
         2, this.item(Material.LIGHT_WEIGHTED_PRESSURE_PLATE, this.plugin.getConfig().getString("fahrstuhl-system.jumppads.gui.center-name", "&6JumpPad"))
      );
      var3.setItem(4, this.item(Material.LIME_DYE, this.plugin.getConfig().getString("fahrstuhl-system.jumppads.gui.confirm-name", "&aJumpPad erstellen")));
      var1.openInventory(var3);
   }

   private ItemStack item(Material var1, String var2) {
      ItemStack var3 = new ItemStack(var1);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.setDisplayName(ColorUtil.color(var2));
         var4.setLore(List.of());
         var3.setItemMeta(var4);
      }

      return (ItemStack)GuiSkin490.icon(var3, "de/maxzwo/fahrstuhlsystem/jumppad/JumpPadCreateListener", -1);
   }
}
