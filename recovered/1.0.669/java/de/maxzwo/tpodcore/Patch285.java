package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class Patch285 {
   private static Object plugin;

   private Patch285() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         fixAutoMessages();
      } catch (Throwable var3) {
         log("[285] AutoMessages: " + root(var3));
      }

      try {
         removeBrokenAuction165ProxyListeners();
      } catch (Throwable var2) {
         log("[285] Auction-Proxy-Cleanup: " + root(var2));
      }

      log("[285] AutoMessages finalisiert + alter Auction-Proxy bereinigt.");
   }

   private static void fixAutoMessages() throws Exception {
      Object var0 = call(plugin, "getConfig");
      Object var1 = call(var0, "getStringList", "befehle-regeln.automessages.messages");
      ArrayList var2 = new ArrayList();
      if (var1 instanceof List) {
         for (Object var4 : (List)var1) {
            if (var4 != null) {
               var2.add(String.valueOf(var4));
            }
         }
      }

      replaceOrAdd(var2, "/plot merge", "&e❐ &8| &fDu möchtest deine &eGrundstücke vereinen&f? &8» &e/plot merge");
      replaceOrAdd(var2, "/plot check", "&a⌂ &8| &fDu möchtest ein &besetztes Grundstück &fübernehmen? Prüfe, ob du es beanspruchen kannst &8» &a/plot check");
      replaceOrAdd(var2, "/wiki", "&b✎ &8| &fDu brauchst Hilfe? Antworten findest du in unserer &bWiki &8» &b/wiki");
      set(var0, "befehle-regeln.automessages.messages", var2);
      set(var0, "config-version", 54);
      call(plugin, "saveConfig");
      log("[285] /plot merge, /plot check und /wiki in finaler AutoMessage-Liste vorhanden.");
   }

   private static void replaceOrAdd(List<String> var0, String var1, String var2) {
      boolean var3 = false;

      for (int var4 = var0.size() - 1; var4 >= 0; var4--) {
         String var5 = (String)var0.get(var4);
         if (var5 != null && var5.contains(var1)) {
            if (!var3) {
               var0.set(var4, var2);
               var3 = true;
            } else {
               var0.remove(var4);
            }
         }
      }

      if (!var3) {
         var0.add(var2);
      }
   }

   private static void removeBrokenAuction165ProxyListeners() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.event.HandlerList", true, var0);
      if (invokeStatic(var1, "getHandlerLists") instanceof Iterable var3) {
         int var4 = 0;

         for (Object var6 : var3) {
            Object var7;
            try {
               var7 = call(var6, "getRegisteredListeners");
            } catch (Throwable var15) {
               continue;
            }

            if (var7 != null && var7.getClass().isArray()) {
               int var8 = Array.getLength(var7);

               for (int var9 = 0; var9 < var8; var9++) {
                  Object var10 = Array.get(var7, var9);
                  if (var10 != null) {
                     Object var11;
                     try {
                        var11 = call(var10, "getListener");
                     } catch (Throwable var18) {
                        continue;
                     }

                     if (var11 != null && Proxy.isProxyClass(var11.getClass())) {
                        InvocationHandler var12;
                        try {
                           var12 = ProxyGuard497.handler(var11);
                        } catch (Throwable var17) {
                           continue;
                        }

                        String var13 = var12 == null ? "" : var12.getClass().getName();
                        if (var13.contains("Auction165") || var13.contains("Auction166")) {
                           try {
                              Method var14 = findCompatible(var6.getClass(), "unregister", new Object[]{var10});
                              GuiSkin490.invoke(var14, var6, new Object[]{var10});
                              var4++;
                           } catch (Throwable var16) {
                              if (removeRegisteredListenerByIdentity(var6, var10)) {
                                 var4++;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         log("[285] Alte Auction165/166 Proxy-Listener entfernt: " + var4);
      }
   }

   private static boolean removeRegisteredListenerByIdentity(Object var0, Object var1) {
      try {
         for (Field var5 : var0.getClass().getDeclaredFields()) {
            var5.setAccessible(true);
            if (var5.get(var0) instanceof Map var7) {
               boolean var8 = false;

               for (Object var10 : var7.values()) {
                  if (var10 instanceof List var11) {
                     Iterator var12 = var11.iterator();

                     while (var12.hasNext()) {
                        if (var12.next() == var1) {
                           var12.remove();
                           var8 = true;
                        }
                     }
                  }
               }

               if (var8) {
                  try {
                     call(var0, "bake");
                  } catch (Throwable var13) {
                  }

                  return true;
               }
            }
         }
      } catch (Throwable var14) {
      }

      return false;
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      call(var0, "set", var1, var2);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var7) {
         Throwable var5 = var7.getCause();
         if (var5 instanceof Exception var9) {
            throw var9;
         } else if (var5 instanceof Error var6) {
            throw var6;
         } else {
            throw var7;
         }
      }
   }

   private static Object invokeStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = findCompatible(var0, var1, var2);
      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, null, var2);
      } catch (InvocationTargetException var7) {
         Throwable var5 = var7.getCause();
         if (var5 instanceof Exception var8) {
            throw var8;
         } else if (var5 instanceof Error var6) {
            throw var6;
         } else {
            throw var7;
         }
      }
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) throws Exception {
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
            Class[] var16 = var15.getParameterTypes();
            boolean var17 = true;

            for (int var18 = 0; var18 < var16.length; var18++) {
               if (var2[var18] != null) {
                  Class var19 = var16[var18].isPrimitive() ? wrap(var16[var18]) : var16[var18];
                  if (!var19.isAssignableFrom(var2[var18].getClass())) {
                     var17 = false;
                     break;
                  }
               }
            }

            if (var17) {
               return var15;
            }
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + "/" + var2.length);
   }

   private static Class<?> wrap(Class<?> var0) {
      if (var0 == boolean.class) {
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

   private static void log(String var0) {
      try {
         Object var1 = call(plugin, "getLogger");
         call(var1, "info", var0);
      } catch (Throwable var2) {
         LogBridge380.OUT.println("[TPoD-Core] " + var0);
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1 instanceof InvocationTargetException && ((InvocationTargetException)var1).getCause() != null) {
         var1 = ((InvocationTargetException)var1).getCause();
      }

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }
}
