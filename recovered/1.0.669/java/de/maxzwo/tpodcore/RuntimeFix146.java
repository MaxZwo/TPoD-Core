package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class RuntimeFix146 {
   private static final List<Object> KEEP = new ArrayList<>();
   private static final String HISTORY_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0=";

   private RuntimeFix146() {
   }

   public static void start(Object var0) {
      try {
         register(var0, "org.bukkit.event.inventory.InventoryOpenEvent", "MONITOR", (var0x, var1) -> patchOpen(var0x, var1));
         register(var0, "org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", (var0x, var1) -> protectClick(var0x, var1));
         register(var0, "org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", (var0x, var1) -> protectDrag(var0x, var1));
         log(var0, "[Fix147] Auction-Anzeige/Schutz aktiv (History + Eigene Auktionen + Config).");
      } catch (Throwable var2) {
         log(var0, "[Fix147] Startfehler: " + root(var2));
      }
   }

   private static void register(Object var0, String var1, String var2, RuntimeFix146.EventFn var3) throws Exception {
      ClassLoader var4 = var0.getClass().getClassLoader();
      Class var5 = Class.forName(var1, true, var4);
      Class var6 = Class.forName("org.bukkit.event.Listener", true, var4);
      Class var7 = Class.forName("org.bukkit.plugin.EventExecutor", true, var4);
      Class var8 = Class.forName("org.bukkit.event.EventPriority", true, var4);
      Enum var9 = Enum.valueOf(var8.asSubclass(Enum.class), var2);
      Object var10 = SafeProxy329.newProxyInstance(var4, new Class[]{var6}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x));
      Object var11 = SafeProxy329.newProxyInstance(var4, new Class[]{var7}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("execute") && var4x != null && var4x.length >= 2) {
            try {
               var3.run(var0, var4x[1]);
            } catch (Throwable var6x) {
               log(var0, "[Fix147] Eventfehler: " + root(var6x));
            }

            return null;
         } else {
            return objectMethod(var2x, var3x, var4x);
         }
      });
      KEEP.add(var10);
      KEEP.add(var11);
      Object var12 = call(call(var0, "getServer"), "getPluginManager");
      Method var13 = null;

      for (Method var17 : var12.getClass().getMethods()) {
         if (var17.getName().equals("registerEvent") && var17.getParameterCount() == 6) {
            var13 = var17;
            break;
         }
      }

      if (var13 == null) {
         throw new NoSuchMethodException("registerEvent/6");
      }

      GuiSkin490.invoke(var13, var12, new Object[]{var5, var10, var9, var11, var0, false});
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      switch (var1.getName()) {
         case "toString":
            return "RuntimeFix147Proxy";
         case "hashCode":
            return System.identityHashCode(var0);
         case "equals":
            return var0 == (var2 == null ? null : var2[0]);
         default:
            return null;
      }
   }

   private static void patchOpen(Object var0, Object var1) throws Exception {
      Object var2 = call(var1, "getPlayer");
      Object var3 = call(var1, "getInventory");
      Object var4 = auctionModule(var0);
      if (var4 != null) {
         String var5 = activeMenu(var4, var2);
         if (var5 != null) {
            switch (var5.toLowerCase(Locale.ROOT)) {
               case "history":
                  patchHistory(var0, var4, var2, var3);
                  break;
               case "own":
                  patchOwn(var0, var4, var2, var3);
                  break;
               case "all":
                  patchAll(var0, var4, var2, var3);
            }
         }
      }
   }

   private static void patchHistory(Object var0, Object var1, Object var2, Object var3) throws Exception {
      int var4 = size(var3);
      if (var4 > 0) {
         Object var5 = call(var0, "getConfig");
         clearBarriers(var3);
         if (var4 > 0) {
            setItem(
               var3,
               0,
               makeItem(
                  var1,
                  "SPRUCE_DOOR",
                  cfgString(var5, "auction.menus.open-history.items.back.Title", "&cZurück zur Übersicht"),
                  Collections.emptyList(),
                  1,
                  false
               )
            );
         }

         int var6 = cfgInt(var5, "auction.menus.open-history.items.info.Slot", 4);
         if (var6 >= 0 && var6 < var4) {
            String var7 = cfgString(
               var5,
               "auction.menus.open-history.items.info.HeadValue",
               cfgString(
                  var5,
                  "auction.menus.open-history.head-values.history",
                  "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0="
               )
            );
            var7 = normalizeHead(var7);
            String var8 = cfgString(var5, "auction.menus.open-history.items.info.Title", "&eAuktionshistorie");
            ArrayList var9 = new ArrayList<>(cfgList(var5, "auction.menus.open-history.items.info.Lore"));

            for (int var10 = 0; var10 < var9.size(); var10++) {
               String var11 = (String)var9.get(var10);
               if (var11.contains("sobald der Ertrag abgeholt wurde.")) {
                  String var12 = var11.replaceFirst("^ +", "");
                  var9.set(var10, "   " + var12);
               }
            }

            setItem(var3, var6, makeHead(var1, var7, var8, var9));
         }

         String var14 = String.valueOf(call(var2, "getUniqueId"));
         List var15 = historyRecords(var0, var14);
         if (var15 == null || var15.isEmpty()) {
            int var16 = cfgInt(var5, "auction.menus.open-history.items.empty.Slot", 22);
            if (var16 >= 0 && var16 < var4) {
               String var17 = cfgString(var5, "auction.menus.open-history.items.empty.Title", "&cKeine Auktion gefunden...");
               setItem(var3, var16, makeItem(var1, "BARRIER", var17, Collections.emptyList(), 1, false));
            }
         }
      }
   }

   private static void patchOwn(Object var0, Object var1, Object var2, Object var3) throws Exception {
      int var4 = size(var3);
      if (var4 > 0) {
         Object var5 = call(var0, "getConfig");
         String var6 = String.valueOf(call(var2, "getUniqueId"));
         String var7 = activeState(var1, var2);
         if (var7 == null) {
            var7 = "Aktiv";
         }

         int var8 = countOwner(var0, var6, "ACTIVE");
         int var9 = countOwner(var0, var6, "SOLD");
         int var10 = countOwner(var0, var6, "EXPIRED");
         int var11 = countOwner(var0, var6, "DELETED");
         setItem(
            var3,
            0,
            makeItem(
               var1, "SPRUCE_DOOR", cfgString(var5, "auction.menus.open-own.items.back.Title", "&cZurück zur Übersicht"), Collections.emptyList(), 1, false
            )
         );
         clearSlot(var3, 2);
         clearSlot(var3, 3);
         clearSlot(var3, 5);
         clearSlot(var3, 6);
         setItem(
            var3,
            2,
            ownTab(
               var0,
               var1,
               "BEACON",
               "&bAktive Auktionen",
               var8,
               "Aktiv",
               var7,
               cfgString(var5, "auction.menus.open-own.text-07", "&8► &fHier sind alle deine Auktionen,"),
               plusOneSpace(cfgString(var5, "auction.menus.open-own.text-08", "  &fdie im Moment noch laufen."))
            )
         );
         String var12 = var10 > 0 ? "CLOCK" : "GRAY_TERRACOTTA";
         setItem(
            var3,
            3,
            ownTab(
               var0,
               var1,
               var12,
               "&eVerfallene Auktionen",
               var10,
               "Verfallen",
               var7,
               cfgString(var5, "auction.menus.open-own.text-13", "Hier sind alle deine Auktionen,"),
               plusOneSpace(cfgString(var5, "auction.menus.open-own.text-14", "die abgelaufen sind."))
            )
         );
         String var13 = var9 > 0 ? "EMERALD_BLOCK" : "GRAY_TERRACOTTA";
         setItem(
            var3,
            5,
            ownTab(
               var0,
               var1,
               var13,
               "&aVerkaufte Auktionen",
               var9,
               "Verkauft",
               var7,
               cfgString(var5, "auction.menus.open-own.text-16", "Hier sind alle deine Auktionen,"),
               plusOneSpace(cfgString(var5, "auction.menus.open-own.text-17", "die gekauft wurden."))
            )
         );
         setItem(
            var3,
            6,
            ownTab(
               var0,
               var1,
               "GRAY_TERRACOTTA",
               "&cGelöschte Auktionen",
               var11,
               "Gelöscht",
               var7,
               cfgString(var5, "auction.menus.open-own.text-19", "Hier sind alle deine Auktionen,"),
               plusOneSpace(cfgString(var5, "auction.menus.open-own.text-20", "die von Teamlern gelöscht wurden."))
            )
         );
         if (recordsForState(var0, var6, var7).isEmpty() && 31 < var4) {
            setItem(var3, 31, makeItem(var1, "BARRIER", "&cKeine Auktion gefunden...", Collections.emptyList(), 1, false));
         }
      }
   }

   private static Object ownTab(Object var0, Object var1, String var2, String var3, int var4, String var5, String var6, String var7, String var8) throws Exception {
      ArrayList var9 = new ArrayList();
      var9.add(var7);
      var9.add(var8);
      var9.add("");
      boolean var10 = var5.equalsIgnoreCase(var6);
      if (var10) {
         var9.add(cfgString(call(var0, "getConfig"), "auction.menus.own-tab.text-01", "&8► &b&oIm Moment ausgewählt!"));
      } else {
         var9.add(cfgString(call(var0, "getConfig"), "auction.menus.own-tab.text-02", "&8► &7&oKlicke, um die Items dieser"));
         var9.add(plusOneSpace(cfgString(call(var0, "getConfig"), "auction.menus.own-tab.text-03", "  &7&oKategorie aufzulisten.")));
      }

      return makeItem(var1, var2, var3 + " &8<&7" + var4 + "&8>", var9, Math.max(1, Math.min(64, var4)), var10);
   }

   private static void patchAll(Object var0, Object var1, Object var2, Object var3) throws Exception {
      int var4 = size(var3);
      if (var4 > 0) {
         Object var5 = call(var0, "getConfig");
         setItem(
            var3,
            0,
            makeItem(var1, "SPRUCE_DOOR", cfgString(var5, "auction.menus.open-all.text-01", "&cZurück zur Übersicht"), Collections.emptyList(), 1, false)
         );

         for (int var6 = 0; var6 < var4; var6++) {
            Object var7 = getItem(var3, var6);
            if (var7 != null && "BARRIER".equals(typeName(var7))) {
               String var8 = displayNamePlain(var7);
               if (var8 == null || var8.isBlank()) {
                  var8 = "&cKeine Auktion gefunden...";
               }

               setItem(var3, var6, makeItem(var1, "BARRIER", var8, Collections.emptyList(), 1, false));
            }
         }
      }
   }

   private static void protectClick(Object var0, Object var1) throws Exception {
      Object var2 = call(var1, "getWhoClicked");
      Object var3 = auctionModule(var0);
      if (var3 != null) {
         String var4 = activeMenu(var3, var2);
         if (var4 != null && !var4.startsWith("__")) {
            int var5 = ((Number)call(var1, "getRawSlot")).intValue();
            Object var6 = call(var1, "getView");
            Object var7 = call(var6, "getTopInventory");
            int var8 = size(var7);
            if (var5 >= 0 && var5 < var8) {
               call(var1, "setCancelled", Boolean.TRUE);
            }

            if ("own".equalsIgnoreCase(var4)) {
               if (var5 == 3) {
                  invokePrivate2(var3, "openOwn", var2, "Verfallen");
               } else if (var5 == 5) {
                  invokePrivate2(var3, "openOwn", var2, "Verkauft");
               }
            }
         }
      }
   }

   private static void protectDrag(Object var0, Object var1) throws Exception {
      Object var2 = call(var1, "getWhoClicked");
      Object var3 = auctionModule(var0);
      if (var3 != null) {
         String var4 = activeMenu(var3, var2);
         if (var4 != null && !var4.startsWith("__")) {
            Object var5 = call(var1, "getView");
            int var6 = size(call(var5, "getTopInventory"));
            Object var7 = call(var1, "getRawSlots");
            if (var7 instanceof Iterable) {
               for (Object var9 : (Iterable)var7) {
                  if (((Number)var9).intValue() < var6) {
                     call(var1, "setCancelled", Boolean.TRUE);
                     return;
                  }
               }
            }
         }
      }
   }

   private static List<?> recordsForState(Object var0, String var1, String var2) {
      String var3 = "ACTIVE";
      if ("Verkauft".equalsIgnoreCase(var2)) {
         var3 = "SOLD";
      } else if ("Verfallen".equalsIgnoreCase(var2)) {
         var3 = "EXPIRED";
      } else if ("Gelöscht".equalsIgnoreCase(var2) || "Gelöscht".equalsIgnoreCase(var2)) {
         var3 = "DELETED";
      }

      try {
         return ownerRecords(var0, var1, var3);
      } catch (Throwable var5) {
         return Collections.emptyList();
      }
   }

   private static int countOwner(Object var0, String var1, String var2) {
      try {
         Object var3 = invokeStatic(RuntimeFix138.class, "countOwner", var0, var1, var2);
         return ((Number)var3).intValue();
      } catch (Throwable var4) {
         return 0;
      }
   }

   private static List<?> ownerRecords(Object var0, String var1, String var2) throws Exception {
      Object var3 = invokeStatic(RuntimeFix138.class, "ownerRecords", var0, var1, var2);
      return var3 instanceof List ? (List)var3 : Collections.emptyList();
   }

   private static List<?> historyRecords(Object var0, String var1) {
      try {
         Object var2 = invokeStatic(RuntimeFix138.class, "historyRecords", var0, var1);
         return var2 instanceof List ? (List)var2 : Collections.emptyList();
      } catch (Throwable var3) {
         return Collections.emptyList();
      }
   }

   private static Object makeHead(Object var0, String var1, String var2, List<String> var3) throws Exception {
      return RuntimeFix150Tools.makeHead(var0, var1, var2, var3);
   }

   private static Object makeItem(Object var0, String var1, String var2, List<String> var3, int var4, boolean var5) throws Exception {
      return GuiSkin490.icon(RuntimeFix150Tools.makeItem(var0, var1, var2, var3, var4, var5), "de/maxzwo/tpodcore/RuntimeFix146", -1);
   }

   private static void clearBarriers(Object var0) throws Exception {
      for (int var1 = 0; var1 < size(var0); var1++) {
         Object var2 = getItem(var0, var1);
         if (var2 != null && "BARRIER".equals(typeName(var2))) {
            clearSlot(var0, var1);
         }
      }
   }

   private static Object getItem(Object var0, int var1) throws Exception {
      return call(var0, "getItem", var1);
   }

   private static void clearSlot(Object var0, int var1) throws Exception {
      if (var1 >= 0 && var1 < size(var0)) {
         call(var0, "setItem", var1, null);
      }
   }

   private static void setItem(Object var0, int var1, Object var2) throws Exception {
      if (var1 >= 0 && var1 < size(var0)) {
         call(var0, "setItem", var1, var2);
      }
   }

   private static int size(Object var0) throws Exception {
      return ((Number)call(var0, "getSize")).intValue();
   }

   private static String typeName(Object var0) {
      try {
         return String.valueOf(call(var0, "getType"));
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String displayNamePlain(Object var0) {
      return null;
   }

   private static Object auctionModule(Object var0) throws Exception {
      Object var1 = call(var0, "getCommand", "auction");
      if (var1 == null) {
         return null;
      }

      Object var2 = call(var1, "getExecutor");
      return var2 != null && var2.getClass().getName().endsWith("AuctionModule") ? var2 : null;
   }

   private static String activeMenu(Object var0, Object var1) throws Exception {
      return mapValue(var0, "activeMenu", var1);
   }

   private static String activeState(Object var0, Object var1) throws Exception {
      return mapValue(var0, "activeState", var1);
   }

   private static String mapValue(Object var0, String var1, Object var2) throws Exception {
      Field var3 = var0.getClass().getDeclaredField(var1);
      var3.setAccessible(true);
      Map var4 = (Map)var3.get(var0);
      Object var5 = call(var2, "getUniqueId");
      Object var6 = var4.get(var5);
      return var6 == null ? null : String.valueOf(var6);
   }

   private static Object invokeStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (var6.getName().equals(var1) && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, null, var2);
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static Object invokePrivate2(Object var0, String var1, Object var2, Object var3) throws Exception {
      for (Method var7 : var0.getClass().getDeclaredMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == 2 && compatible(var7.getParameterTypes(), new Object[]{var2, var3})) {
            var7.setAccessible(true);
            return GuiSkin490.invoke(var7, var0, new Object[]{var2, var3});
         }
      }

      return null;
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         return null;
      }

      for (Method var6 : var0.getClass().getMethods()) {
         if (var6.getName().equals(var1) && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, var0, var2);
         }
      }

      for (Method var11 : var0.getClass().getDeclaredMethods()) {
         if (var11.getName().equals(var1) && compatible(var11.getParameterTypes(), var2)) {
            var11.setAccessible(true);
            return GuiSkin490.invoke(var11, var0, var2);
         }
      }

      throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      if (var0.length != var1.length) {
         return false;
      }

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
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
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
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

   private static String normalizeHead(String var0) {
      if (var0 != null && !var0.isBlank()) {
         var0 = var0.trim();
         if (var0.startsWith("yJ0")) {
            var0 = "e" + var0;
         }

         return var0;
      } else {
         return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2I0YzZhNWUxY2MzYTNjYjE5NmVkZmUzMTJmZTU1YTJjMDg2MGUyZGU4YTY4OTZlYTYwOWQ5YjQ5OGM3YzUwMiJ9fX0=";
      }
   }

   private static String plusOneSpace(String var0) {
      return " " + (var0 == null ? "" : var0);
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "info", var1);
      } catch (Throwable var3) {
      }
   }

   private static String root(Throwable var0) {
      while (var0 instanceof InvocationTargetException && ((InvocationTargetException)var0).getTargetException() != null) {
         var0 = ((InvocationTargetException)var0).getTargetException();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   private interface EventFn {
      void run(Object var1, Object var2) throws Exception;
   }
}
