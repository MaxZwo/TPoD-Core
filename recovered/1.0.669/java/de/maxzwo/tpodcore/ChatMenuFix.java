package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ChatMenuFix {
   private static Object plugin;
   private static final List<Object> KEEP = new CopyOnWriteArrayList<>();

   private ChatMenuFix() {
   }

   public static synchronized void start(Object var0) {
      if (var0 != null && plugin == null) {
         plugin = var0;

         try {
            register("org.bukkit.event.inventory.InventoryClickEvent", ChatMenuFix::onClick);
         } catch (Throwable var3) {
            log("InventoryClick: " + root(var3));
         }

         try {
            register("org.bukkit.event.inventory.InventoryDragEvent", ChatMenuFix::onDrag);
         } catch (Throwable var2) {
            log("InventoryDrag: " + root(var2));
         }
      }
   }

   private static void onClick(Object var0) throws Exception {
      Object var1 = call0(var0, "getView");
      if (isChatsView(var1)) {
         call(var0, "setCancelled", Boolean.TRUE);
         int var2 = ((Number)call0(var0, "getRawSlot")).intValue();
         if (var2 == 3) {
            String var3 = String.valueOf(call0(var0, "getClick"));
            if (var3.contains("LEFT") || var3.contains("RIGHT")) {
               Object var4 = call0(var0, "getWhoClicked");
               boolean var5 = tradeEnabled(var4);
               setTradeEnabled(var4, !var5);

               try {
                  invokeChatPatch("playToggleSounds", new Class[]{Object.class, boolean.class}, var4, !var5);
               } catch (Throwable var8) {
               }

               try {
                  invokeChatPatch("openChatMenu", new Class[]{Object.class}, var4);
               } catch (Throwable var7) {
                  log("openChatMenu: " + root(var7));
               }
            }
         }
      }
   }

   private static void onDrag(Object var0) throws Exception {
      Object var1 = call0(var0, "getView");
      if (isChatsView(var1)) {
         call(var0, "setCancelled", Boolean.TRUE);
      }
   }

   private static boolean isChatsView(Object var0) {
      try {
         String var1 = String.valueOf(call0(var0, "getTitle"));
         var1 = var1.replaceAll("(?i)§[0-9A-FK-ORX]", "").trim();
         return var1.equalsIgnoreCase("Chats") || var1.endsWith("Chats");
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean tradeEnabled(Object var0) {
      return Settings503.trade(var0);
   }

   private static void setTradeEnabled(Object var0, boolean var1) {
      Settings503.trade(var0, var1);
   }

   private static Object invokeChatPatch(String var0, Class<?>[] var1, Object... var2) throws Exception {
      Class var3 = Class.forName("de.maxzwo.tpodcore.ChatPatch", true, plugin.getClass().getClassLoader());
      Method var4 = var3.getDeclaredMethod(var0, var1);
      var4.setAccessible(true);
      return GuiSkin490.invoke(var4, null, var2);
   }

   private static void register(String var0, ChatMenuFix.Handler var1) throws Exception {
      ClassLoader var2 = plugin.getClass().getClassLoader();
      Class var3 = Class.forName("org.bukkit.event.Listener", true, var2);
      Class var4 = Class.forName("org.bukkit.plugin.EventExecutor", true, var2);
      Class var5 = Class.forName(var0, true, var2);
      Class var6 = Class.forName("org.bukkit.event.EventPriority", true, var2);
      Enum var7 = Enum.valueOf(var6.asSubclass(Enum.class), "HIGHEST");
      Object var8 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, ChatMenuFix::objectMethod);
      Object var9 = SafeProxy329.newProxyInstance(var4.getClassLoader(), new Class[]{var4}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("execute") && var4x != null && var4x.length >= 2) {
            try {
               var1.run(var4x[1]);
            } catch (Throwable var6x) {
               log(var0 + ": " + root(var6x));
            }

            return null;
         } else {
            return objectMethod(var2x, var3x, var4x);
         }
      });
      KEEP.add(var8);
      KEEP.add(var9);
      Object var10 = call0(plugin, "getServer");
      Object var11 = call0(var10, "getPluginManager");
      Method var12 = null;

      for (Method var16 : var11.getClass().getMethods()) {
         if (var16.getName().equals("registerEvent") && var16.getParameterCount() == 6) {
            var12 = var16;
            break;
         }
      }

      if (var12 == null) {
         throw new NoSuchMethodException("registerEvent");
      }

      GuiSkin490.invoke(var12, var11, new Object[]{var5, var8, var7, var9, plugin, Boolean.FALSE});
   }

   private static Object call0(Object var0, String var1) throws Exception {
      return call(var0, var1);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = find(var0.getClass(), var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method find(Class<?> var0, String var1, Object[] var2) throws NoSuchMethodException {
      for (Method var6 : var0.getMethods()) {
         if (ok(var6, var1, var2)) {
            return var6;
         }
      }

      for (Class var8 = var0; var8 != null; var8 = var8.getSuperclass()) {
         for (Method var7 : var8.getDeclaredMethods()) {
            if (ok(var7, var1, var2)) {
               return var7;
            }
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }

   private static boolean ok(Method var0, String var1, Object[] var2) {
      if (var0.getName().equals(var1) && var0.getParameterCount() == var2.length) {
         Class[] var3 = var0.getParameterTypes();

         for (int var4 = 0; var4 < var3.length; var4++) {
            if (var2[var4] != null && !wrap(var3[var4]).isAssignableFrom(var2[var4].getClass())) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == int.class) {
         return Integer.class;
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

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value TPoD ChatMenuFix
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
      //   at org.jetbrains.java.decompiler.main.ClassWriter.writeMethod(ClassWriter.java:1351)
      //
      // Bytecode:
      // 00: aload 1
      // 01: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
      // 04: astore 3
      // 05: bipush -1
      // 06: istore 4
      // 08: aload 3
      // 09: invokevirtual java/lang/String.hashCode ()I
      // 0c: lookupswitch 81 3 -1776922004 36 -1295482945 68 147696667 52
      // 30: aload 3
      // 31: ldc_w "toString"
      // 34: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 37: ifeq 5d
      // 3a: bipush 0
      // 3b: istore 4
      // 3d: goto 5d
      // 40: aload 3
      // 41: ldc_w "hashCode"
      // 44: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 47: ifeq 5d
      // 4a: bipush 1
      // 4b: istore 4
      // 4d: goto 5d
      // 50: aload 3
      // 51: ldc_w "equals"
      // 54: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 57: ifeq 5d
      // 5a: bipush 2
      // 5b: istore 4
      // 5d: iload 4
      // 5f: tableswitch 72 0 2 25 31 41
      // 78: ldc_w "TPoD ChatMenuFix"
      // 7b: goto a8
      // 7e: aload 0
      // 7f: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
      // 82: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 85: goto a8
      // 88: aload 0
      // 89: aload 2
      // 8a: ifnull 92
      // 8d: aload 2
      // 8e: arraylength
      // 8f: ifne 96
      // 92: aconst_null
      // 93: goto 99
      // 96: aload 2
      // 97: bipush 0
      // 98: aaload
      // 99: if_acmpne a0
      // 9c: bipush 1
      // 9d: goto a1
      // a0: bipush 0
      // a1: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // a4: goto a8
      // a7: aconst_null
      // a8: areturn
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }

   private static void log(String var0) {
      try {
         Object var1 = call0(plugin, "getLogger");
         call(var1, "info", "[TPoD-Core] ChatMenuFix " + var0);
      } catch (Throwable var2) {
      }
   }

   private interface Handler {
      void run(Object var1) throws Exception;
   }
}
