package de.maxzwo.tpodcore;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public final class Confirm552 {
   static final Set<Object> styled = Collections.newSetFromMap(new WeakHashMap<>());

   public static boolean protectedInventory(Object var0) {
      return styled.contains(var0);
   }

   public static void guard(Object var0) throws Exception {
      Object var1 = Vote552.call(Vote552.call(var0, "getView"), "getTopInventory");
      if (protectedInventory(var1)) {
         Vote552.call(var0, "setCancelled", true);
      }
   }

   static String button(Object var0) throws Exception {
      if (var0 == null) {
         return "";
      }

      Object var1 = Vote552.call(var0, "getItemMeta");
      Object var2 = Vote552.call(var1, "getItemModel");
      String var3 = var2 == null ? "" : var2.toString();
      if (var3.endsWith("confirm_button") || var3.endsWith("confirm_flat")) {
         return "confirm_flat";
      }

      if (!var3.endsWith("decline_button") && !var3.endsWith("decline_flat")) {
         String var4 = Vote552.call(var0, "getType").toString();
         if (Set.of("RED_DYE", "RED_WOOL", "RED_CONCRETE").contains(var4)) {
            return "decline_flat";
         } else {
            return Set.of("GREEN_DYE", "LIME_DYE", "GREEN_WOOL", "LIME_WOOL", "GREEN_CONCRETE", "LIME_CONCRETE").contains(var4) ? "confirm_flat" : "";
         }
      } else {
         return "decline_flat";
      }
   }

   static Object model(Object var0, String var1) throws Exception {
      Object var2 = Vote552.call(var0, "clone");
      Object var3 = Vote552.call(var2, "getItemMeta");
      Enum var4 = Enum.valueOf((Class<Enum>)Vote552.cls("org.bukkit.Material"), "PAPER");
      Vote552.call(var2, "setType", var4);
      Vote552.call(var3, "setItemModel", Vote552.stat("org.bukkit.NamespacedKey", "fromString", "minecraft:tpod/gui/" + var1));
      Vote552.call(var2, "setItemMeta", var3);
      return var2;
   }

   public static void style(Object var0, Object var1) throws Exception {
      if (((Number)Vote552.call(var1, "getSize")).intValue() == 5
         && VoteMenus552.voteIcons()
         && Boolean.TRUE.equals(Vote552.core("ResourcePack490", "currentPack", var0))) {
         Object var2 = Vote552.call(var1, "getItem", 0);
         Object var3 = Vote552.call(var1, "getItem", 4);
         Object var4 = Vote552.call(var1, "getHolder");
         if (var4 == null || !Vote552.cls("org.bukkit.block.BlockState").isInstance(var4) && !Vote552.cls("org.bukkit.entity.Entity").isInstance(var4)) {
            String var5 = button(var2);
            String var6 = button(var3);
            if (!var5.isEmpty() && !var6.isEmpty() && !var5.equals(var6)) {
               Vote552.call(var1, "setItem", 0, model(var2, var5));
               Vote552.call(var1, "setItem", 4, model(var3, var6));

               for (int var10 : new int[]{1, 3}) {
                  Object var11 = Vote552.call(var1, "getItem", var10);
                  if (var11 == null || Vote552.call(var11, "getType").toString().endsWith("STAINED_GLASS_PANE")) {
                     Object var12 = VoteMenus552.item("PAPER", " ", List.of());
                     Object var13 = Vote552.call(var12, "getItemMeta");
                     Vote552.call(var13, "setHideTooltip", true);
                     Vote552.call(var12, "setItemMeta", var13);
                     Vote552.call(var1, "setItem", var10, model(var12, "blank_slot"));
                  }
               }

               styled.add(var1);
               MenuSkin557.confirm(var0, var1);
            }
         }
      }
   }
}
