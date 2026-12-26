package de.maxzwo.tpodcore;

import java.lang.StackWalker.StackFrame;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class GuiSkin490 {
   private static final ThreadLocal<Boolean> reading = ThreadLocal.withInitial(() -> false);

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   private static Object key(String var0) throws Exception {
      return Class.forName("org.bukkit.NamespacedKey").getConstructor(String.class, String.class).newInstance("tpod", var0);
   }

   private static Object stringType() throws Exception {
      return Class.forName("org.bukkit.persistence.PersistentDataType").getField("STRING").get(null);
   }

   public static String choose(String var0, String var1, String var2, int var3) {
      String var4 = var1 == null ? "" : var1.replaceAll("(?i)[§&][0-9a-fk-orx]", "").strip().toLowerCase(Locale.ROOT);
      if (!var0.equals("ARROW")
         || !var4.contains("seite") && !var4.contains("weiter") && !var4.contains("vorher") && !var4.contains("nächste") && !var4.contains("zurück")) {
         boolean var7 = var0.equals("RED_WOOL") || var0.equals("RED_DYE");
         boolean var6 = Set.of("GREEN_WOOL", "LIME_WOOL", "GREEN_DYE", "LIME_DYE").contains(var0);
         if ((var7 || var6) && !var4.isEmpty()) {
            return var7 ? "decline_button" : "confirm_button";
         }

         if (var2.contains("Auction") || var2.contains("RuntimeFix121")) {
            if (var0.equals("ANVIL")) {
               return "filter";
            }

            if (var0.equals("PLAYER_HEAD") && var4.contains("auktion erstellen")) {
               return "plus_button";
            }
         }

         return null;
      } else {
         boolean var5 = var4.contains("zurück")
            || var4.contains("vorher")
            || var4.contains("vorige")
            || var4.contains("letzte seite")
            || var3 == 45
            || var3 == 0;
         return var5 ? "arrow_left" : "arrow_right";
      }
   }

   public static int modelData(String var0) {
      int var1 = List.of("arrow_left", "arrow_right", "confirm_button", "decline_button", "plus_button", "filter").indexOf(var0);
      if (var1 < 0) {
         throw new IllegalArgumentException(var0);
      } else {
         return 910001 + var1;
      }
   }

   public static Object icon(Object var0, String var1, int var2) {
      if (var0 != null && ResourcePack490.iconsEnabled()) {
         try {
            Object var3 = call(var0, "getItemMeta");
            if (var3 == null) {
               return var0;
            }

            String var4 = String.valueOf(call(var0, "getType"));
            String var5 = String.valueOf(call(var3, "getDisplayName"));
            String var6 = choose(var4, var5, var1, var2);
            if (var6 == null) {
               return var0;
            }

            Class var7 = Class.forName("org.bukkit.Material");
            Enum var8 = Enum.valueOf(var7, "PAPER");
            Object var9 = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var7).newInstance(var8);
            Object var10 = call(var9, "getItemMeta");
            call(var9, "setAmount", call(var0, "getAmount"));
            call(var10, "setDisplayName", var5);
            Object var11 = call(var3, "getLore");
            if (var11 != null) {
               call(var10, "setLore", var11);
            }

            try {
               Object var12 = call(var3, "getEnchantmentGlintOverride");
               if (var12 != null) {
                  call(var10, "setEnchantmentGlintOverride", var12);
               }
            } catch (Exception var14) {
            }

            try {
               Object var16 = call(var10, "getCustomModelDataComponent");
               call(var16, "setFloats", List.of((float)modelData(var6)));
               call(var10, "setCustomModelDataComponent", var16);
            } catch (NoSuchMethodException var13) {
               call(var10, "setCustomModelData", modelData(var6));
            }

            call(var10, "setItemModel", Class.forName("org.bukkit.NamespacedKey").getConstructor(String.class, String.class).newInstance("minecraft", "paper"));
            call(call(var10, "getPersistentDataContainer"), "set", key("gui_original_material"), stringType(), var4);
            call(var9, "setItemMeta", var10);
            return var9;
         } catch (Exception var15) {
            ResourcePack490.warnOnce("icons", var15);
            return var0;
         }
      } else {
         return var0;
      }
   }

   public static Object material(Object var0) throws Exception {
      boolean var1 = reading.get();
      reading.set(true);

      try {
         Object var2 = call(var0, "getType");
         if (!var1 && String.valueOf(var2).equals("PAPER")) {
            try {
               Object var3 = call(var0, "getItemMeta");
               Object var4 = call(var3, "getPersistentDataContainer");
               Object var5 = call(var4, "get", key("gui_original_material"), stringType());
               if (var5 != null) {
                  Class var6 = Class.forName("org.bukkit.Material");
                  return Enum.valueOf(var6, var5.toString());
               }
            } catch (Exception var12) {
            }
         }

         return var2;
      } finally {
         reading.set(var1);
      }
   }

   public static void setSignItem(Object var0, int var1, Object var2) throws Exception {
      call(var0, "setItem", var1, var1 != 0 && var1 != 4 ? var2 : icon(var2, "SignSystemIntegrated", var1));
   }

   public static Object invoke(Method var0, Object var1, Object[] var2) throws Exception {
      if (Staff523.blockShow(var1, var0.getName(), var2)) {
         return null;
      }

      if (var1 != null
         && var0.getName().equals("getType")
         && (var2 == null || var2.length == 0)
         && !reading.get()
         && Class.forName("org.bukkit.inventory.ItemStack").isInstance(var1)) {
         return material(var1);
      }

      if (var1 != null && var0.getName().equals("setItem") && var2 != null && var2.length == 2 && var2[0] instanceof Integer && var2[1] != null) {
         Object var3 = var2[1];
         boolean var4 = false;

         try {
            Object var5 = call(var3, "getItemMeta");
            var4 = call(call(var5, "getPersistentDataContainer"), "get", key("gui_original_material"), stringType()) != null;
         } catch (Exception var6) {
         }

         String var7 = StackWalker.getInstance()
            .walk(
               var0x -> var0x.filter(
                     var0xx -> var0xx.getClassName().endsWith("RuntimeFix121")
                        && Set.of("applyConfiguredItem", "putConfiguredNewItem").contains(var0xx.getMethodName())
                  )
                  .map(StackFrame::getClassName)
                  .findFirst()
                  .orElse("")
            );
         if (var4 || !var7.isEmpty()) {
            var2[1] = icon(var3, var7, (Integer)var2[0]);
         }
      }

      return var0.invoke(var1, var2);
   }
}
