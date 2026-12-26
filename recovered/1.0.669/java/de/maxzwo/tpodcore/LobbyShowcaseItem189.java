package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class LobbyShowcaseItem189 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Map<Object, Boolean> PREPARED = new IdentityHashMap<>();
   private static final double EXTRA_DOWN = 0.375;

   private LobbyShowcaseItem189() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      Object var1 = scheduler();
      Runnable var2 = LobbyShowcaseItem189::safeTick;
      Object var3 = invokeByName(var1, "runTaskTimer", plugin, var2, 1L, 1L);
      KEEP.add(var2);
      if (var3 != null) {
         KEEP.add(var3);
      }
   }

   private static void safeTick() {
      try {
         tick();
      } catch (Throwable var1) {
      }
   }

   private static void tick() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("de.maxzwo.tpodcore.LobbyAuctionShowcases184", true, var0);
      Field var2 = var1.getDeclaredField("VIEWS");
      var2.setAccessible(true);
      if (var2.get(null) instanceof Map var4) {
         for (Object var6 : new ArrayList(var4.values())) {
            if (var6 != null) {
               try {
                  Field var7 = var6.getClass().getDeclaredField("itemEntity");
                  var7.setAccessible(true);
                  Object var8 = var7.get(var6);
                  if (var8 != null && alive(var8)) {
                     if (!isDroppedItem(var8)) {
                        Object var9 = convertToDroppedItem(var8, var6);
                        if (var9 == null) {
                           continue;
                        }

                        var7.set(var6, var9);
                        var8 = var9;
                     }

                     prepareDroppedItem(var8);
                     pinToRequestedHeight(var8, var6);
                  }
               } catch (Throwable var10) {
               }
            }
         }
      }
   }

   private static Object convertToDroppedItem(Object var0, Object var1) {
      try {
         Object var2 = invokeByName(var0, "getItemStack");
         if (var2 == null) {
            return null;
         }

         Object var3 = invokeByName(var2, "clone");
         if (var3 != null) {
            var2 = var3;
         }

         Object var4 = invokeByName(var0, "getLocation");
         Object var5 = invokeByName(var0, "getWorld");
         if (var4 != null && var5 != null) {
            double var6 = doubleField(var1, "itemX", Double.NaN);
            double var8 = doubleField(var1, "itemBaseY", Double.NaN);
            double var10 = doubleField(var1, "itemZ", Double.NaN);
            if (!Double.isNaN(var6) && !Double.isNaN(var8) && !Double.isNaN(var10)) {
               setLocation(var4, var6, var8 - 0.375, var10);
               Object var12 = invokeByName(var5, "dropItem", var4, var2);
               if (var12 == null) {
                  return null;
               }

               copyTags(var0, var12);

               try {
                  invokeByName(var12, "addScoreboardTag", "tpod_showcase_dynamic");
               } catch (Throwable var17) {
               }

               int var13 = intField(var1, "index", -1);
               if (var13 >= 0) {
                  try {
                     invokeByName(var12, "addScoreboardTag", "tpod_showcase_" + var13);
                  } catch (Throwable var16) {
                  }
               }

               prepareDroppedItem(var12);
               pinToRequestedHeight(var12, var1);

               try {
                  invokeByName(var0, "remove");
               } catch (Throwable var15) {
               }

               return var12;
            } else {
               return null;
            }
         } else {
            return null;
         }
      } catch (Throwable var18) {
         return null;
      }
   }

   private static void prepareDroppedItem(Object var0) {
      if (var0 != null) {
         try {
            invokeByName(var0, "setGravity", false);
         } catch (Throwable var13) {
         }

         try {
            invokeByName(var0, "setPickupDelay", Integer.MAX_VALUE);
         } catch (Throwable var12) {
         }

         try {
            invokeByName(var0, "setInvulnerable", true);
         } catch (Throwable var11) {
         }

         try {
            invokeByName(var0, "setPersistent", true);
         } catch (Throwable var10) {
         }

         try {
            invokeByName(var0, "setUnlimitedLifetime", true);
         } catch (Throwable var9) {
         }

         try {
            invokeByName(var0, "setWillAge", false);
         } catch (Throwable var8) {
         }

         try {
            invokeByName(var0, "setCanMobPickup", false);
         } catch (Throwable var7) {
         }

         try {
            invokeByName(var0, "setCustomNameVisible", false);
         } catch (Throwable var6) {
         }

         try {
            invokeByName(var0, "setCustomName", null);
         } catch (Throwable var5) {
         }

         try {
            invokeByName(var0, "customName", null);
         } catch (Throwable var4) {
         }

         try {
            Class var1 = Class.forName("org.bukkit.util.Vector", true, plugin.getClass().getClassLoader());
            Object var2 = var1.getConstructor(double.class, double.class, double.class).newInstance(0.0, 0.0, 0.0);
            invokeByName(var0, "setVelocity", var2);
         } catch (Throwable var3) {
         }

         PREPARED.put(var0, Boolean.TRUE);
      }
   }

   private static void pinToRequestedHeight(Object var0, Object var1) {
      try {
         double var2 = doubleField(var1, "itemX", Double.NaN);
         double var4 = doubleField(var1, "itemBaseY", Double.NaN);
         double var6 = doubleField(var1, "itemZ", Double.NaN);
         if (Double.isNaN(var2) || Double.isNaN(var4) || Double.isNaN(var6)) {
            return;
         }

         Object var8 = invokeByName(var0, "getLocation");
         if (var8 == null) {
            return;
         }

         setLocation(var8, var2, var4 - 0.375, var6);
         invokeByName(var0, "teleport", var8);
      } catch (Throwable var9) {
      }
   }

   private static void setLocation(Object var0, double var1, double var3, double var5) {
      try {
         invokeByName(var0, "setX", var1);
      } catch (Throwable var10) {
      }

      try {
         invokeByName(var0, "setY", var3);
      } catch (Throwable var9) {
      }

      try {
         invokeByName(var0, "setZ", var5);
      } catch (Throwable var8) {
      }
   }

   private static boolean isDroppedItem(Object var0) {
      try {
         Object var1 = invokeByName(var0, "getType");
         if (var1 != null && "ITEM".equals(String.valueOf(var1))) {
            return true;
         }
      } catch (Throwable var2) {
      }

      String var3 = var0.getClass().getName().toLowerCase();
      return var3.contains("craftitem") && !var3.contains("itemdisplay");
   }

   private static boolean alive(Object var0) {
      try {
         Object var1 = invokeByName(var0, "isDead");
         if (var1 instanceof Boolean && (Boolean)var1) {
            return false;
         }
      } catch (Throwable var3) {
      }

      try {
         Object var4 = invokeByName(var0, "isValid");
         if (var4 instanceof Boolean) {
            return (Boolean)var4;
         }
      } catch (Throwable var2) {
      }

      return true;
   }

   private static void copyTags(Object var0, Object var1) {
      try {
         Object var2 = invokeByName(var0, "getScoreboardTags");
         if (var2 instanceof Collection) {
            for (Object var4 : (Collection)var2) {
               if (var4 != null) {
                  try {
                     invokeByName(var1, "addScoreboardTag", String.valueOf(var4));
                  } catch (Throwable var6) {
                  }
               }
            }
         }
      } catch (Throwable var7) {
      }
   }

   private static double doubleField(Object var0, String var1, double var2) {
      try {
         Field var4 = var0.getClass().getDeclaredField(var1);
         var4.setAccessible(true);
         Object var5 = var4.get(var0);
         return var5 instanceof Number ? ((Number)var5).doubleValue() : var2;
      } catch (Throwable var6) {
         return var2;
      }
   }

   private static int intField(Object var0, String var1, int var2) {
      try {
         Field var3 = var0.getClass().getDeclaredField(var1);
         var3.setAccessible(true);
         Object var4 = var3.get(var0);
         return var4 instanceof Number ? ((Number)var4).intValue() : var2;
      } catch (Throwable var5) {
         return var2;
      }
   }

   private static Object scheduler() throws Exception {
      Object var0 = invokeByName(plugin, "getServer");
      return invokeByName(var0, "getScheduler");
   }

   private static Object invokeByName(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         return null;
      }

      Method var3 = null;
      Class var4 = var0.getClass();

      for (Method var8 : var4.getMethods()) {
         if (var8.getName().equals(var1) && var8.getParameterCount() == var2.length && compatible(var8.getParameterTypes(), var2)) {
            var3 = var8;
            break;
         }
      }

      if (var3 == null) {
         for (Class var11 = var4; var11 != null && var3 == null; var11 = var11.getSuperclass()) {
            for (Method var9 : var11.getDeclaredMethods()) {
               if (var9.getName().equals(var1) && var9.getParameterCount() == var2.length && compatible(var9.getParameterTypes(), var2)) {
                  var9.setAccessible(true);
                  var3 = var9;
                  break;
               }
            }
         }
      }

      if (var3 == null) {
         return null;
      }

      if (!var3.canAccess(var0)) {
         var3.setAccessible(true);
      }

      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         Object var3 = var1[var2];
         if (var3 == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else {
            Class var4 = wrap(var0[var2]);
            if (!var4.isAssignableFrom(var3.getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }
}
