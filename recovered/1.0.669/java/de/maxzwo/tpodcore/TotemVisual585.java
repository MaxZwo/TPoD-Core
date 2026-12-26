package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

final class TotemVisual585 {
   static Object packet(ItemStack var0, int var1, int var2) throws Exception {
      Object var3 = Class.forName("com.comphenix.protocol.PacketType$Play$Server").getField("SET_SLOT").get(null);
      Object var4 = Vote552.stat("com.comphenix.protocol.ProtocolLibrary", "getProtocolManager");
      Object var5 = Vote552.call(var4, "createPacket", var3);
      Object var6 = Vote552.call(var5, "getIntegers");
      Vote552.call(var6, "write", 0, 0);
      Vote552.call(var6, "write", 1, var2);
      Vote552.call(var6, "write", 2, 36 + var1);
      Vote552.call(Vote552.call(var5, "getItemModifier"), "write", 0, var0.clone());
      return var5;
   }

   static void prepare(Player var0, ItemStack var1) {
      if (Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
         try {
            int var2 = 0;

            try {
               Object var3 = Vote552.call(var0, "getHandle");
               Field var4 = null;

               for (Class var5 = var3.getClass(); var5 != null && var4 == null; var5 = var5.getSuperclass()) {
                  try {
                     var4 = var5.getDeclaredField("inventoryMenu");
                  } catch (NoSuchFieldException var7) {
                  }
               }

               if (var4 != null) {
                  var4.setAccessible(true);
                  var2 = ((Number)Vote552.call(var4.get(var3), "getStateId")).intValue();
               }
            } catch (Exception var8) {
            }

            Object var10 = packet(var1, var0.getInventory().getHeldItemSlot(), var2);
            Object var11 = Vote552.stat("com.comphenix.protocol.ProtocolLibrary", "getProtocolManager");
            Vote552.call(var11, "sendServerPacket", var0, var10);
            Bukkit.getScheduler().runTaskLater(LuxurySystems582.plugin, () -> {
               if (var0.isOnline()) {
                  var0.updateInventory();
               }
            }, 2L);
         } catch (Exception var9) {
            LuxurySystems582.plugin.getLogger().log(Level.FINE, "Seelentotem-Animationsvorschau", var9);
         }
      }
   }
}
