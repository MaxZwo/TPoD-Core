package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public final class SchedulerCompat {
   private SchedulerCompat() {
   }

   public static Object runTaskTimer(Object var0, Runnable var1, long var2, long var4) throws Exception {
      Object var6 = scheduler(var0);
      Method var7 = findRunnableMethod(var6.getClass(), "runTaskTimer", 4);
      return GuiSkin490.invoke(var7, var6, new Object[]{var0, var1, var2, var4});
   }

   public static Object runTaskLater(Object var0, Runnable var1, long var2) throws Exception {
      Object var4 = scheduler(var0);
      Method var5 = findRunnableMethod(var4.getClass(), "runTaskLater", 3);
      return GuiSkin490.invoke(var5, var4, new Object[]{var0, var1, var2});
   }

   private static Object scheduler(Object var0) throws Exception {
      Method var1 = var0.getClass().getMethod("getServer");
      Object var2 = GuiSkin490.invoke(var1, var0, new Object[0]);
      Method var3 = var2.getClass().getMethod("getScheduler");
      return GuiSkin490.invoke(var3, var2, new Object[0]);
   }

   private static Method findRunnableMethod(Class<?> var0, String var1, int var2) throws NoSuchMethodException {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            Class[] var7 = var6.getParameterTypes();
            if (var7.length > 1 && var7[1].isAssignableFrom(Runnable.class)) {
               var6.setAccessible(true);
               return var6;
            }
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + " Runnable overload");
   }
}
