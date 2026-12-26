package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public final class SafeProxy329 {
   private SafeProxy329() {
   }

   public static Object newProxyInstance(ClassLoader var0, Class<?>[] var1, final InvocationHandler var2) {
      InvocationHandler var3 = new InvocationHandler() {
         @Override
         public Object invoke(Object var1, Method var2x, Object[] var3x) throws Throwable {
            String var4 = var2x.getName();
            if (var2x.getDeclaringClass() == Object.class) {
               if ("equals".equals(var4)) {
                  return var3x != null && var3x.length == 1 && var1 == var3x[0];
               }

               if ("hashCode".equals(var4)) {
                  return System.identityHashCode(var1);
               }

               if ("toString".equals(var4)) {
                  return "TPoDProxy@" + Integer.toHexString(System.identityHashCode(var1));
               }
            }

            return var2.invoke(var1, var2x, var3x);
         }
      };
      return ProxyGuard497.create(var0, var1, var3);
   }
}
