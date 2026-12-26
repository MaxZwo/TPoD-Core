package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class RuntimeFix143 {
   private static final List<Object> KEEP = new ArrayList<>();

   private RuntimeFix143() {
   }

   public static void start(Object var0) {
      try {
         registerInventoryOpen(var0);
         log(var0, "[Fix145] Auction-GUI liest Slot-Info/Koepfe live aus der Config.");
      } catch (Throwable var2) {
         log(var0, "[Fix145] Startfehler: " + root(var2));
      }
   }

   private static void registerInventoryOpen(Object var0) throws Exception {
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var4 = Class.forName("org.bukkit.event.inventory.InventoryOpenEvent", true, var1);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Class var6 = Class.forName("org.bukkit.plugin.Plugin", true, var1);
      Class var7 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var8 = SafeProxy329.newProxyInstance(var1, new Class[]{var2}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("toString")) {
            return "TPoD-Auction-Fix145";
         } else if (var1x.getName().equals("hashCode")) {
            return System.identityHashCode(var0x);
         } else {
            return var1x.getName().equals("equals") ? var0x == (var2x == null ? null : var2x[0]) : null;
         }
      });
      Object var9 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("execute") && var4x != null && var4x.length >= 2 && var4.isInstance(var4x[1])) {
            try {
               Object var5x = var4x[1];
               Object var6x = call(var5x, "getPlayer");
               Object var7x = call(var5x, "getInventory");
               patchOpenedMenu(var0, var6x, var7x);
            } catch (Throwable var8x) {
               log(var0, "[Fix145] Menue-Patch Fehler: " + root(var8x));
            }

            return null;
         } else {
            return null;
         }
      });
      Object var10 = GuiSkin490.invoke(var7.getMethod("getPluginManager"), null, new Object[0]);
      Enum var11 = Enum.valueOf(var5.asSubclass(Enum.class), "MONITOR");
      Method var12 = var10.getClass().getMethod("registerEvent", Class.class, var2, var5, var3, var6, boolean.class);
      GuiSkin490.invoke(var12, var10, new Object[]{var4, var8, var11, var9, var0, false});
      KEEP.add(var8);
      KEEP.add(var9);
   }

   private static void patchOpenedMenu(Object var0, Object var1, Object var2) throws Exception {
      if (var1 != null && var2 != null) {
         Object var3 = auctionModule(var0);
         if (var3 != null) {
            String var4 = activeMenu(var3, var1);
            if (var4 != null) {
               Object var5 = call(var0, "getConfig");
               int var6 = ((Number)call(var2, "getSize")).intValue();
               if ("main".equalsIgnoreCase(var4)) {
                  patchMainSlotInfo(var3, var5, var1, var2, var6);
                  patchConfigHead(
                     var3,
                     var5,
                     var2,
                     var6,
                     "auction.menus.open-main.items.create-info.Slot",
                     21,
                     "auction.menus.open-main.head-values.create-info",
                     "",
                     "auction.menus.open-main.items.create-info.Title",
                     "&aAuktion erstellen",
                     "auction.menus.open-main.items.create-info.Lore"
                  );
                  patchConfigHead(
                     var3,
                     var5,
                     var2,
                     var6,
                     "auction.menus.open-main.items.history.Slot",
                     6,
                     "auction.menus.open-main.head-values.history",
                     "",
                     "auction.menus.open-main.items.history.Title",
                     "&bAuktions Historie",
                     "auction.menus.open-main.items.history.Lore"
                  );
               } else if ("history".equalsIgnoreCase(var4)) {
                  String var7 = cfgString(var5, "auction.menus.open-history.items.info.HeadValue", "");
                  if (var7.isEmpty()) {
                     var7 = cfgString(var5, "auction.menus.open-history.head-values.history", "");
                  }

                  patchHead(
                     var3,
                     var5,
                     var2,
                     var6,
                     "auction.menus.open-history.items.info.Slot",
                     4,
                     var7,
                     cfgString(var5, "auction.menus.open-history.items.info.Title", "&eAuktionshistorie"),
                     cfgList(var5, "auction.menus.open-history.items.info.Lore")
                  );
               }
            }
         }
      }
   }

   private static void patchMainSlotInfo(Object var0, Object var1, Object var2, Object var3, int var4) throws Exception {
      int var5 = ((Number)privateCall(var0, "rankSlots", var2)).intValue();
      int var6 = boughtSlots(var0, var2);
      int var7 = cfgInt(var1, "auction.menus.open-main.slot-info.quest-slots", 0);
      int var8 = var5 + var6 + var7;
      long var9 = ((Number)privateCall(var0, "slotPrice", var6)).longValue();
      String var11 = String.valueOf(privateCall(var0, "rankColor", var2));
      String var12 = String.valueOf(call(var2, "getName"));
      LinkedHashMap var13 = new LinkedHashMap();
      var13.put("%player%", var12);
      var13.put("%rank_color%", var11);
      var13.put("%rank_slots%", String.valueOf(var5));
      var13.put("%coin_slots%", String.valueOf(var6));
      var13.put("%quest_slots%", String.valueOf(var7));
      var13.put("%total_slots%", String.valueOf(var8));
      var13.put("%next_total_slots%", String.valueOf(var8 + 1));
      var13.put("%next_coin_slots%", String.valueOf(var6 + 1));
      var13.put("%slot_price%", formatNumber(var9));
      var13.put("%rank%", "");
      int var14 = cfgInt(var1, "auction.menus.open-main.items.slot-info.Slot", cfgInt(var1, "auction.menus.item-slots.open-main.slot-info.slot", 22));
      if (var14 >= 0 && var14 < var4) {
         String var15 = cfgString(var1, "auction.menus.open-main.head-values.slot-info", "");
         String var16 = replace(cfgString(var1, "auction.menus.open-main.slot-info.title", "&eAuktions Anzahl Information"), var13);
         List var17 = cfgList(var1, "auction.menus.open-main.slot-info.lore");
         ArrayList var18 = new ArrayList();

         for (String var20 : var17) {
            var18.add(replace(var20, var13));
         }

         Object var21 = makeHead(var0, normalizeHead(var15), var16, var18.toArray(new String[0]));
         call(var3, "setItem", var14, var21);
      }
   }

   private static void patchConfigHead(
      Object var0, Object var1, Object var2, int var3, String var4, int var5, String var6, String var7, String var8, String var9, String var10
   ) throws Exception {
      patchHead(var0, var1, var2, var3, var4, var5, cfgString(var1, var6, var7), cfgString(var1, var8, var9), cfgList(var1, var10));
   }

   private static void patchHead(Object var0, Object var1, Object var2, int var3, String var4, int var5, String var6, String var7, List<String> var8) throws Exception {
      int var9 = cfgInt(var1, var4, var5);
      if (var9 >= 0 && var9 < var3) {
         Object var10 = makeHead(var0, normalizeHead(var6), var7, var8.toArray(new String[0]));
         call(var2, "setItem", var9, var10);
      }
   }

   private static int boughtSlots(Object var0, Object var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField("boughtSlots");
      var2.setAccessible(true);
      Map var3 = (Map)var2.get(var0);
      Object var4 = call(var1, "getUniqueId");
      Object var5 = var3.get(var4);
      return var5 instanceof Number ? ((Number)var5).intValue() : 0;
   }

   private static Object auctionModule(Object var0) throws Exception {
      try {
         Object var1 = call(var0, "getCommand", "auction");
         if (var1 != null) {
            Object var2 = call(var1, "getExecutor");
            if (var2 != null && "de.maxzwo.tpodcore.AuctionModule".equals(var2.getClass().getName())) {
               return var2;
            }
         }
      } catch (Throwable var9) {
      }

      ClassLoader var10 = var0.getClass().getClassLoader();
      Class var11 = Class.forName("org.bukkit.event.HandlerList", true, var10);
      Class var3 = Class.forName("org.bukkit.plugin.Plugin", true, var10);
      Object var4 = GuiSkin490.invoke(var11.getMethod("getRegisteredListeners", var3), null, new Object[]{var0});
      int var5 = Array.getLength(var4);

      for (int var6 = 0; var6 < var5; var6++) {
         Object var7 = Array.get(var4, var6);
         Object var8 = call(var7, "getListener");
         if (var8 != null && "de.maxzwo.tpodcore.AuctionModule".equals(var8.getClass().getName())) {
            return var8;
         }
      }

      return null;
   }

   private static String activeMenu(Object var0, Object var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField("activeMenu");
      var2.setAccessible(true);
      Map var3 = (Map)var2.get(var0);
      Object var4 = call(var1, "getUniqueId");
      Object var5 = var3.get(var4);
      return var5 == null ? null : String.valueOf(var5);
   }

   private static Object makeHead(Object var0, String var1, String var2, String[] var3) throws Exception {
      for (Method var7 : var0.getClass().getDeclaredMethods()) {
         if (var7.getName().equals("head") && var7.getParameterCount() == 3) {
            var7.setAccessible(true);
            return GuiSkin490.invoke(var7, null, new Object[]{var1, var2, var3});
         }
      }

      throw new NoSuchMethodException("AuctionModule.head");
   }

   private static Object privateCall(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);

      for (Method var6 : var0.getClass().getDeclaredMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, var0, var2);
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);

      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && compatible(var6.getParameterTypes(), var2)) {
            return GuiSkin490.invoke(var6, var0, var2);
         }
      }

      throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else {
            Class var3 = wrap(var0[var2]);
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static int cfgInt(Object var0, String var1, int var2) {
      try {
         return ((Number)call(var0, "getInt", var1, var2)).intValue();
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static String cfgString(Object var0, String var1, String var2) {
      try {
         Object var3 = call(var0, "getString", var1, var2);
         return var3 == null ? var2 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static List<String> cfgList(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getStringList", var1);
         if (var2 instanceof List) {
            ArrayList var3 = new ArrayList();

            for (Object var5 : (List)var2) {
               var3.add(String.valueOf(var5));
            }

            return var3;
         }
      } catch (Throwable var6) {
      }

      return new ArrayList<>();
   }

   private static String replace(String var0, Map<String, String> var1) {
      String var2 = var0 == null ? "" : var0;

      for (Entry var4 : var1.entrySet()) {
         var2 = var2.replace((CharSequence)var4.getKey(), (CharSequence)var4.getValue());
      }

      return var2;
   }

   private static String normalizeHead(String var0) {
      if (var0 == null) {
         return "";
      }

      var0 = var0.trim();
      return var0.startsWith("yJ0") ? "e" + var0 : var0;
   }

   private static String formatNumber(long var0) {
      return String.format(Locale.GERMANY, "%,d", var0).replace(' ', '.');
   }

   private static void log(Object var0, String var1) {
      try {
         call(call(var0, "getLogger"), "info", var1);
      } catch (Throwable var3) {
         LogBridge380.OUT.println(var1);
      }
   }

   private static String root(Throwable var0) {
      while (var0 instanceof InvocationTargetException && ((InvocationTargetException)var0).getTargetException() != null) {
         var0 = ((InvocationTargetException)var0).getTargetException();
      }

      while (var0.getCause() != null && var0.getCause() != var0) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + (var0.getMessage() == null ? "" : ": " + var0.getMessage());
   }
}
