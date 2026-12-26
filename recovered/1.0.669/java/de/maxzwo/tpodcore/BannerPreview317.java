package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;

public final class BannerPreview317 {
   private BannerPreview317() {
   }

   public static Object apply(Object var0, Object var1) {
      try {
         if (var1 == null) {
            return null;
         }

         Object var2 = call(var1, "getItemMeta");
         if (var2 == null) {
            return var1;
         }

         ArrayList var3 = new ArrayList();
         Object var4 = tryCall(var2, "getLore");
         if (var4 instanceof Iterable) {
            for (Object var6 : (Iterable)var4) {
               String var7 = String.valueOf(var6);
               if (!var7.contains("Dieses Banner wurde gesichert.") && !var7.contains("Besitzer:")) {
                  var3.add(var7);
               }
            }
         }

         while (!var3.isEmpty() && ((String)var3.get(var3.size() - 1)).trim().isEmpty()) {
            var3.remove(var3.size() - 1);
         }

         if (!var3.isEmpty()) {
            var3.add("");
         }

         String var9 = String.valueOf(call(var0, "getName"));
         var3.add("§8► §eDieses Banner wurde gesichert.");
         var3.add("  §8► §7Besitzer: §f" + var9);
         call(var2, "setLore", var3);
         call(var1, "setItemMeta", var2);
      } catch (Throwable var8) {
      }

      return var1;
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
