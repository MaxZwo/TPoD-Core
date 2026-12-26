package de.maxzwo.tpodcore;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

public final class AuctionMenu317 {
   private AuctionMenu317() {
   }

   public static void apply(Object var0, List<?> var1) {
      try {
         for (int var2 = 1; var2 <= 8; var2++) {
            Object var3 = call(var0, "getItem", var2);
            if (var3 != null) {
               Object var4 = call(var3, "getItemMeta");
               if (var4 != null) {
                  Object var5 = tryCall(var4, "hasDisplayName");
                  if (!(var5 instanceof Boolean) || (Boolean)var5) {
                     Object var6 = call(var4, "getDisplayName");
                     if (var6 != null) {
                        String var7 = String.valueOf(var6);
                        String var8 = var7.replace("§e0 Auktionen", "§c0 Auktionen").replace("&e0 Auktionen", "&c0 Auktionen");
                        if (!var8.equals(var7)) {
                           call(var4, "setDisplayName", var8);
                           call(var3, "setItemMeta", var4);
                           call(var0, "setItem", var2, var3);
                        }
                     }
                  }
               }
            }
         }

         if (var1 == null || var1.isEmpty()) {
            Object var10 = newBarrier();
            if (var10 != null) {
               call(var0, "setItem", 31, var10);
            }
         }
      } catch (Throwable var9) {
      }
   }

   private static Object newBarrier() throws Exception {
      Class var0 = Class.forName("org.bukkit.Material");
      Enum var1 = Enum.valueOf(var0.asSubclass(Enum.class), "BARRIER");
      Class var2 = Class.forName("org.bukkit.inventory.ItemStack");
      Constructor var3 = var2.getConstructor(var0);
      Object var4 = var3.newInstance(var1);
      Object var5 = call(var4, "getItemMeta");
      if (var5 != null) {
         call(var5, "setDisplayName", "§cHier gibt es nichts zu sehen!");
         call(var4, "setItemMeta", var5);
      }

      return var4;
   }

   private static Object tryCall(Object var0, String var1, Object... var2) {
      var2 = FriendChat482.before(var0, var1, var2);

      try {
         return call(var0, var1, var2);
      } catch (Throwable var4) {
         return null;
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = find(var0.getClass(), var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method find(Class<?> var0, String var1, Object[] var2) throws NoSuchMethodException {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
               Class[] var8 = var7.getParameterTypes();
               boolean var9 = true;

               for (int var10 = 0; var10 < var8.length; var10++) {
                  if (var2[var10] != null) {
                     Class var11 = var8[var10].isPrimitive() ? wrap(var8[var10]) : var8[var10];
                     if (!var11.isAssignableFrom(var2[var10].getClass())) {
                        var9 = false;
                        break;
                     }
                  }
               }

               if (var9) {
                  return var7;
               }
            }
         }
      }

      for (Method var15 : var0.getMethods()) {
         if (var15.getName().equals(var1) && var15.getParameterCount() == var2.length) {
            return var15;
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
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
}
