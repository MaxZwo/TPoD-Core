package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.UUID;

final class Reflect168 {
   private Reflect168() {
   }

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         return null;
      }

      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compatible(var7.getParameterTypes(), var2)) {
            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         for (Class var11 = var0.getClass(); var11 != null && var3 == null; var11 = var11.getSuperclass()) {
            for (Method var8 : var11.getDeclaredMethods()) {
               if (var8.getName().equals(var1) && var8.getParameterCount() == var2.length && compatible(var8.getParameterTypes(), var2)) {
                  var3 = var8;
                  break;
               }
            }
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1 + "/" + var2.length);
      }

      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var9) {
         Throwable var13 = var9.getCause();
         if (var13 instanceof Exception var16) {
            throw var16;
         } else if (var13 instanceof Error var15) {
            throw var15;
         } else {
            throw var9;
         }
      }
   }

   static Object callStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (Modifier.isStatic(var6.getModifiers())
            && var6.getName().equals(var1)
            && var6.getParameterCount() == var2.length
            && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return GuiSkin490.invoke(var6, null, var2);
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }

   static Object field(Object var0, String var1) throws Exception {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (NoSuchFieldException var4) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   static void setField(Object var0, String var1, Object var2) throws Exception {
      for (Class var3 = var0.getClass(); var3 != null; var3 = var3.getSuperclass()) {
         try {
            Field var4 = var3.getDeclaredField(var1);
            var4.setAccessible(true);
            var4.set(var0, var2);
            return;
         } catch (NoSuchFieldException var5) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   static boolean compatible(Class<?>[] var0, Object[] var1) {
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

   static Class<?> wrap(Class<?> var0) {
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

   static boolean bool(Object var0) {
      return var0 instanceof Boolean var1 && var1;
   }

   static UUID uuid(Object var0) {
      try {
         return (UUID)call(var0, "getUniqueId");
      } catch (Throwable var2) {
         return null;
      }
   }

   static String name(Object var0) {
      try {
         return String.valueOf(call(var0, "getName"));
      } catch (Throwable var2) {
         return "?";
      }
   }

   static Object config(Object var0) {
      try {
         return call(var0, "getConfig");
      } catch (Throwable var2) {
         return null;
      }
   }

   static String cfg(Object var0, String var1, String var2) {
      try {
         Object var3 = config(var0);
         Object var4 = call(var3, "getString", var1, var2);
         return var4 == null ? var2 : String.valueOf(var4);
      } catch (Throwable var5) {
         return var2;
      }
   }

   static int cfgInt(Object var0, String var1, int var2) {
      try {
         Object var3 = config(var0);
         return call(var3, "getInt", var1, var2) instanceof Number var5 ? var5.intValue() : var2;
      } catch (Throwable var6) {
         return var2;
      }
   }

   static void send(Object var0, String var1) {
      try {
         call(var0, "sendMessage", color(var1));
      } catch (Throwable var3) {
      }
   }

   static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      StringBuilder var1 = new StringBuilder(var0.length());

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         if (var3 == '&' && var2 + 1 < var0.length()) {
            char var4 = var0.charAt(var2 + 1);
            if ("0123456789abcdefklmnorABCDEFKLMNOR".indexOf(var4) >= 0) {
               var1.append('§').append(var4);
               var2++;
               continue;
            }
         }

         var1.append(var3);
      }

      return var1.toString();
   }
}
