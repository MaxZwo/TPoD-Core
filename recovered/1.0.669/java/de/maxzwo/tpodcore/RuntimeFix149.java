package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class RuntimeFix149 {
   private static final List<Object> KEEP = new ArrayList<>();
   private static final String DEFAULT_HISTORY_HEAD = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19";

   private RuntimeFix149() {
   }

   public static void start(Object var0) {
      try {
         RuntimeFix148.start(var0);
         migrateOnce(var0);
         registerOpen(var0);
         log(var0, "[Fix149] History-Kopf/Barrier/Lore direkt im aktiven Menue korrigiert.");
      } catch (Throwable var2) {
         log(var0, "[Fix149] Startfehler: " + root(var2));
      }
   }

   private static void migrateOnce(Object var0) throws Exception {
      Object var1 = call(var0, "getConfig");
      String var2 = "internal.migrations.1_0_149";
      boolean var3 = bool(call(var1, "getBoolean", var2, false));
      if (!var3) {
         set(
            var1,
            "auction.menus.open-history.head-values.history",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
         );
         set(
            var1,
            "auction.menus.open-history.items.info.HeadValue",
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
         );
         ArrayList var4 = new ArrayList();
         var4.add("&8► &fHier siehst du deine letzten");
         var4.add("  &averkauften &foder &6gekauften");
         var4.add("  &fAuktionen.");
         var4.add("");
         var4.add("&8• &fIn deiner Historie werden maximal");
         var4.add("  &fdie letzten &e27 &averkauften &foder");
         var4.add("  &6gekauften &fAuktionen angezeigt.");
         var4.add("");
         var4.add("&8[&b&lℹ&8] &7&oEine Auktion gilt erst als verkauft,");
         var4.add("   &7&osobald der Ertrag abgeholt wurde.");
         set(var1, "auction.menus.open-history.items.info.Lore", var4);
         set(var1, "auction.menus.open-history.items.empty.Slot", 31);
         set(var1, "auction.menus.open-history.items.empty.Lore", Collections.emptyList());
         set(var1, "auction.menus.item-slots.open-history.empty-info.slot", 31);
         set(var1, var2, true);
         call(var0, "saveConfig");
      }
   }

   private static void registerOpen(Object var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.event.inventory.InventoryOpenEvent");
      Class var2 = Class.forName("org.bukkit.event.Listener");
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor");
      Class var4 = Class.forName("org.bukkit.event.EventPriority");
      Enum var5 = Enum.valueOf(var4, "MONITOR");
      Object var6 = SafeProxy329.newProxyInstance(var2.getClassLoader(), new Class[]{var2}, (var0x, var1x, var2x) -> null);
      Object var7 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute") && var3x != null && var3x.length == 2) {
            try {
               onOpen(var0, var3x[1]);
            } catch (Throwable var5x) {
               log(var0, "[Fix149] History-Patch Fehler: " + root(var5x));
            }
         }

         return null;
      });
      KEEP.add(var6);
      KEEP.add(var7);
      Class var8 = Class.forName("org.bukkit.Bukkit");
      Object var9 = GuiSkin490.invoke(var8.getMethod("getPluginManager"), null, new Object[0]);
      Method var10 = null;

      for (Method var14 : var9.getClass().getMethods()) {
         if (var14.getName().equals("registerEvent") && var14.getParameterCount() == 6) {
            var10 = var14;
            break;
         }
      }

      if (var10 == null) {
         throw new NoSuchMethodException("registerEvent");
      }

      GuiSkin490.invoke(var10, var9, new Object[]{var1, var6, var5, var7, var0, false});
   }

   private static void onOpen(Object var0, Object var1) throws Exception {
      Object var2 = call(var1, "getInventory");
      if (var2 != null) {
         Object var3 = call(var2, "getHolder");
         if (var3 != null && var3.getClass().getName().endsWith("AuctionModule$MenuHolder")) {
            String var4 = String.valueOf(field(var3, "id"));
            if ("history".equalsIgnoreCase(var4)) {
               Object var5 = call(var0, "getConfig");
               String var6 = str(
                  call(
                     var5,
                     "getString",
                     "auction.menus.open-history.items.info.HeadValue",
                     "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFkYzA0OGE3Y2U3OGY3ZGFkNzJhMDdkYTI3ZDg1YzA5MTY4ODFlNTUyMmVlZWQxZTNkYWYyMTdhMzhjMWEifX19"
                  )
               );
               if (var6.startsWith("yJ0")) {
                  var6 = "e" + var6;
               }

               String var7 = str(call(var5, "getString", "auction.menus.open-history.items.info.Title", "&eAuktionshistorie"));
               List var8 = stringList(call(var5, "getStringList", "auction.menus.open-history.items.info.Lore"));
               if (var8.isEmpty()) {
                  var8 = Arrays.asList(
                     "&8► &fHier siehst du deine letzten",
                     "  &averkauften &foder &6gekauften",
                     "  &fAuktionen.",
                     "",
                     "&8• &fIn deiner Historie werden maximal",
                     "  &fdie letzten &e27 &averkauften &foder",
                     "  &6gekauften &fAuktionen angezeigt.",
                     "",
                     "&8[&b&lℹ&8] &7&oEine Auktion gilt erst als verkauft,",
                     "   &7&osobald der Ertrag abgeholt wurde."
                  );
               } else {
                  var8 = new ArrayList(var8);

                  for (int var9 = 0; var9 < var8.size(); var9++) {
                     if (((String)var8.get(var9)).contains("sobald der Ertrag abgeholt wurde.")) {
                        var8.set(var9, "   &7&osobald der Ertrag abgeholt wurde.");
                     }
                  }
               }

               int var16 = intVal(call(var5, "getInt", "auction.menus.open-history.items.info.Slot", 4), 4);
               if (valid(var2, var16)) {
                  Object var10 = invoke148("makeHead", new Class[]{Object.class, String.class, String.class, List.class}, var0, var6, var7, var8);
                  call(var2, "setItem", var16, var10);
               }

               boolean var17 = false;
               int var11 = Math.min(size(var2) - 1, 44);

               for (int var12 = 18; var12 <= var11; var12++) {
                  Object var13 = call(var2, "getItem", var12);
                  if (var13 != null) {
                     String var14 = type(var13);
                     if (!"AIR".equals(var14) && !"BARRIER".equals(var14)) {
                        var17 = true;
                        break;
                     }
                  }
               }

               for (int var18 = 18; var18 <= var11; var18++) {
                  Object var20 = call(var2, "getItem", var18);
                  if (var20 != null && "BARRIER".equals(type(var20))) {
                     call(var2, "setItem", var18, null);
                  }
               }

               if (!var17) {
                  int var19 = intVal(call(var5, "getInt", "auction.menus.open-history.items.empty.Slot", 31), 31);
                  if (valid(var2, var19)) {
                     String var21 = str(call(var5, "getString", "auction.menus.open-history.items.empty.Title", "&cKeine Auktion gefunden..."));
                     Object var22 = invoke148(
                        "makeItem",
                        new Class[]{Object.class, String.class, String.class, List.class, int.class, boolean.class},
                        var0,
                        "BARRIER",
                        var21,
                        Collections.emptyList(),
                        1,
                        false
                     );
                     call(var2, "setItem", var19, var22);
                  }
               }
            }
         }
      }
   }

   private static Object invoke148(String var0, Class<?>[] var1, Object... var2) throws Exception {
      Method var3 = RuntimeFix148.class.getDeclaredMethod(var0, var1);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, null, var2);
   }

   private static boolean valid(Object var0, int var1) throws Exception {
      return var1 >= 0 && var1 < size(var0);
   }

   private static int size(Object var0) throws Exception {
      return intVal(call(var0, "getSize"), 0);
   }

   private static String type(Object var0) throws Exception {
      Object var1 = call(var0, "getType");
      return var1 == null ? "" : String.valueOf(var1);
   }

   private static Object field(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0);
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      call(var0, "set", var1, var2);
   }

   private static List<String> stringList(Object var0) {
      ArrayList var1 = new ArrayList();
      if (var0 instanceof Iterable) {
         for (Object var4 : (Iterable)var0) {
            var1.add(String.valueOf(var4));
         }
      }

      return var1;
   }

   private static boolean bool(Object var0) {
      return var0 instanceof Boolean ? (Boolean)var0 : Boolean.parseBoolean(String.valueOf(var0));
   }

   private static int intVal(Object var0, int var1) {
      return var0 instanceof Number ? ((Number)var0).intValue() : var1;
   }

   private static String str(Object var0) {
      return var0 == null ? "" : String.valueOf(var0);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         return null;
      }

      Class var3 = var0.getClass();

      for (Method var7 : var3.getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compatible(var7.getParameterTypes(), var2)) {
            var7.setAccessible(true);
            return GuiSkin490.invoke(var7, var0, var2);
         }
      }

      for (Method var12 : var3.getDeclaredMethods()) {
         if (var12.getName().equals(var1) && var12.getParameterCount() == var2.length && compatible(var12.getParameterTypes(), var2)) {
            var12.setAccessible(true);
            return GuiSkin490.invoke(var12, var0, var2);
         }
      }

      throw new NoSuchMethodException(var3.getName() + "." + var1 + "/" + var2.length);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else {
            Class var3 = var0[var2];
            if (var3.isPrimitive()) {
               var3 = wrap(var3);
            }

            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getLogger");
         call(var2, "info", var1);
      } catch (Throwable var3) {
         LogBridge380.OUT.println(var1);
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }
}
