package de.maxzwo.fahrstuhlsystem.gui;

import de.maxzwo.fahrstuhlsystem.util.ColorUtil;
import de.maxzwo.tpodcore.GuiSkin490;
import de.maxzwo.tpodcore.TPoDCore334;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class CreateElevatorGui {
   private CreateElevatorGui() {
   }

   public static Inventory create(TPoDCore334 var0) {
      String var1 = ColorUtil.color(var0.getConfig().getString("fahrstuhl-system.gui.title", "&8Aufzug erstellen?"));
      Inventory var2 = Bukkit.createInventory(null, InventoryType.HOPPER, var1);
      var2.setItem(0, item(Material.RED_DYE, var0.getConfig().getString("fahrstuhl-system.gui.cancel-item.name", "&cAufzug nicht erstellen"), List.of()));
      var2.setItem(
         2, item(Material.HEAVY_WEIGHTED_PRESSURE_PLATE, var0.getConfig().getString("fahrstuhl-system.gui.center-item.name", "&5Plot Aufzug"), List.of())
      );
      var2.setItem(
         4,
         item(
            Material.LIME_DYE,
            var0.getConfig().getString("fahrstuhl-system.gui.confirm-item.name", "&aAufzug erstellen"),
            var0.getConfig().getStringList("fahrstuhl-system.gui.confirm-item.lore")
         )
      );
      return var2;
   }

   private static ItemStack item(Material var0, String var1, List<String> var2) {
      ItemStack var3 = new ItemStack(var0);
      ItemMeta var4 = var3.getItemMeta();
      if (var4 != null) {
         var4.setDisplayName(ColorUtil.color(var1));
         if (var2 != null && !var2.isEmpty()) {
            var4.setLore(ColorUtil.color(var2));
         }

         var3.setItemMeta(var4);
      }

      return (ItemStack)GuiSkin490.icon(var3, "de/maxzwo/fahrstuhlsystem/gui/CreateElevatorGui", -1);
   }
}
