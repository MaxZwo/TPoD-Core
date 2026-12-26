package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public final class RankReflect437 {
   public static Object invoke(Method var0, Object var1, Object[] var2) throws Exception {
      try {
         var0.setAccessible(true);
      } catch (RuntimeException var5) {
      }

      try {
         return GuiSkin490.invoke(var0, var1, var2);
      } catch (InvocationTargetException var6) {
         Throwable var4 = var6.getCause();
         if (var4 instanceof Exception) {
            throw (Exception)var4;
         } else if (var4 instanceof Error) {
            throw (Error)var4;
         } else {
            throw var6;
         }
      }
   }
}
