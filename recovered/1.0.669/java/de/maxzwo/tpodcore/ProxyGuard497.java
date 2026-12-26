package de.maxzwo.tpodcore;

import java.io.Serializable;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;

public final class ProxyGuard497 {
   public static Object create(ClassLoader var0, Class<?>[] var1, InvocationHandler var2) {
      return Proxy.newProxyInstance(var0, var1, new ProxyGuard497.Guard(Objects.requireNonNull(var2)));
   }

   public static InvocationHandler handler(Object var0) {
      InvocationHandler var1 = Proxy.getInvocationHandler(var0);

      while (var1 instanceof ProxyGuard497.Guard) {
         ProxyGuard497.Guard var2 = (ProxyGuard497.Guard)var1;
         var1 = var2.delegate;
      }

      return var1;
   }

   private static final class Guard implements InvocationHandler {
      final InvocationHandler delegate;

      Guard(InvocationHandler var1) {
         this.delegate = var1;
      }

      @Override
      public Object invoke(Object var1, Method var2, Object[] var3) throws Throwable {
         if (var2.getDeclaringClass() != Object.class) {
            return this.delegate.invoke(var1, var2, var3);
         }

         String var4;
         Serializable var10000;
         switch ((var4 = var2.getName()).hashCode()) {
            case -1776922004:
               if (!var4.equals("toString")) {
                  throw new UnsupportedOperationException(var2.getName());
               }

               var10000 = "TPoD proxy " + Integer.toHexString(System.identityHashCode(var1));
               break;
            case -1295482945:
               if (!var4.equals("equals")) {
                  throw new UnsupportedOperationException(var2.getName());
               }

               var10000 = var1 == var3[0];
               break;
            case 147696667:
               if (var4.equals("hashCode")) {
                  var10000 = System.identityHashCode(var1);
                  break;
               }

               throw new UnsupportedOperationException(var2.getName());
            default:
               throw new UnsupportedOperationException(var2.getName());
         }

         return var10000;
      }
   }
}
