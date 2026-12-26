package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ChatSystem169 {
   private static Object plugin;
   private static boolean STARTED;
   private static final List<Object> KEEP = new ArrayList<>();

   private ChatSystem169() {
   }

   public static synchronized void start(Object var0) throws Exception {
      if (STARTED) {
         CoreSystems168.log("Chat-Bridge 1.0.174 bereits aktiv - doppelter Start unterdrueckt.");
      } else {
         plugin = var0;
         Class var1 = Class.forName("de.maxzwo.tpodcore.ChatPatch", true, var0.getClass().getClassLoader());

         try {
            Field var2 = var1.getDeclaredField("listenerProxy");
            var2.setAccessible(true);
            Object var3 = var2.get(null);
            if (var3 != null) {
               Class var4 = Class.forName("org.bukkit.event.HandlerList");
               Reflect168.callStatic(var4, "unregisterAll", var3);
            }
         } catch (Throwable var6) {
         }

         register(
            "org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", var1x -> invokePrivate(var1, "onInventoryClick", new Class[]{Object.class}, var1x)
         );

         try {
            Class.forName("io.papermc.paper.event.player.AsyncChatEvent");
            register("io.papermc.paper.event.player.AsyncChatEvent", "HIGHEST", var1x -> onModern(var1, var1x));
         } catch (ClassNotFoundException var5) {
            register("org.bukkit.event.player.AsyncPlayerChatEvent", "HIGHEST", var1x -> onLegacy(var1, var1x));
         }

         STARTED = true;
         CoreSystems168.log("Chat-Bridge 1.0.174 aktiv: genau eine Chat-Ausgabe, Smileys integriert, Spielernamen klicken für /msg.");
      }
   }

   private static void onModern(Class<?> var0, Object var1) throws Exception {
      Object var2 = Reflect168.call(var1, "getPlayer");
      if (!handleAuctionSearch(var2, var1, true)) {
         Reflect168.call(var1, "setCancelled", true);
         Object var3 = Reflect168.call(var1, "message");
         String var4 = plainText(var3);
         runSync(() -> processChat(var0, var2, var4));
      }
   }

   private static void onLegacy(Class<?> var0, Object var1) throws Exception {
      Object var2 = Reflect168.call(var1, "getPlayer");
      if (!handleAuctionSearch(var2, var1, false)) {
         Reflect168.call(var1, "setCancelled", true);
         String var3 = String.valueOf(Reflect168.call(var1, "getMessage"));
         runSync(() -> processChat(var0, var2, var3));
      }
   }

   private static void processChat(Class<?> var0, Object var1, String var2) {
      if (!ChatMute611.block(var1, var2)) {
         try {
            String var3 = Settings503.smileys(var1, var2 == null ? "" : var2);
            if (var3.startsWith("$")) {
               invokePrivate(var0, "handleChatMessage", new Class[]{Object.class, String.class}, var1, var3);
               return;
            }

            if (!(
               invokePrivateResult(var0, "canSend", new Class[]{Object.class, String.class, boolean.class}, var1, var3, false) instanceof Boolean var5 && var5
            )) {
               return;
            }

            String var6 = String.valueOf(invokePrivateResult(var0, "rankColoredName", new Class[]{Object.class}, var1));
            if (CrateAnnounce556.chat(var1, var3)) {
               return;
            }

            broadcastClickable(var1, var6, var3);
            invokePrivate(var0, "rememberMessage", new Class[]{Object.class, String.class, boolean.class}, var1, var3, false);
         } catch (Throwable var8) {
            CoreSystems168.log("Clickable-Chat Fehler: " + root(var8));

            try {
               invokePrivate(var0, "handleChatMessage", new Class[]{Object.class, String.class}, var1, var2 == null ? "" : var2);
            } catch (Throwable var7) {
            }
         }
      }
   }

   private static void broadcastClickable(Object var0, String var1, String var2) throws Exception {
      FriendPresentation483.chat(var0, var1, var2);
   }

   private static String plainText(Object var0) {
      if (var0 == null) {
         return "";
      }

      try {
         Class var1 = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer");
         Object var2 = Reflect168.callStatic(var1, "plainText");
         return String.valueOf(Reflect168.call(var2, "serialize", var0));
      } catch (Throwable var3) {
         return String.valueOf(var0);
      }
   }

   private static boolean handleAuctionSearch(Object var0, Object var1, boolean var2) {
      try {
         Class var3 = Class.forName("de.maxzwo.tpodcore.Auction167", true, plugin.getClass().getClassLoader());
         Field var4 = var3.getDeclaredField("INSTANCE");
         var4.setAccessible(true);
         Object var5 = var4.get(null);
         if (var5 == null) {
            return false;
         }

         Field var6 = var3.getDeclaredField("searching");
         var6.setAccessible(true);
         Set var7 = (Set)var6.get(var5);
         UUID var8 = Reflect168.uuid(var0);
         if (!var7.contains(var8)) {
            return false;
         }

         Reflect168.call(var1, "setCancelled", true);
         String var9;
         if (var2) {
            var9 = plainText(Reflect168.call(var1, "message")).trim();
         } else {
            var9 = String.valueOf(Reflect168.call(var1, "getMessage")).trim();
         }

         var7.remove(var8);
         runSync(() -> {
            try {
               Method var5x = var3.getDeclaredMethod("openAll", Object.class, String.class, int.class, String.class);
               var5x.setAccessible(true);
               if (var9.equalsIgnoreCase("abbruch")) {
                  Field var6x = var3.getDeclaredField("allCategory");
                  var6x.setAccessible(true);
                  Map var7x = (Map)var6x.get(var5);
                  Object var8x = var7x.get(var8);
                  GuiSkin490.invoke(var5x, var5, new Object[]{var0, var8x == null ? "unsorted" : String.valueOf(var8x), 1, null});
               } else {
                  GuiSkin490.invoke(var5x, var5, new Object[]{var0, "unsorted", 1, var9});
               }
            } catch (Throwable var9x) {
            }
         });
         return true;
      } catch (Throwable var10) {
         return false;
      }
   }

   private static void runSync(Runnable var0) {
      try {
         Class var1 = Class.forName("org.bukkit.Bukkit");
         Object var2 = Reflect168.callStatic(var1, "getScheduler");
         Reflect168.call(var2, "runTask", plugin, var0);
      } catch (Throwable var3) {
         var0.run();
      }
   }

   private static Object invokePrivateResult(Class<?> var0, String var1, Class<?>[] var2, Object... var3) throws Exception {
      Method var4 = var0.getDeclaredMethod(var1, var2);
      var4.setAccessible(true);

      try {
         return GuiSkin490.invoke(var4, null, var3);
      } catch (InvocationTargetException var8) {
         Throwable var6 = var8.getCause();
         if (var6 instanceof Exception var7) {
            throw var7;
         } else {
            throw new RuntimeException(var6);
         }
      }
   }

   private static void invokePrivate(Class<?> var0, String var1, Class<?>[] var2, Object... var3) throws Exception {
      invokePrivateResult(var0, var1, var2, var3);
   }

   private static void register(String var0, String var1, ChatSystem169.Fn var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName(var0, true, var3);
      Class var5 = Class.forName("org.bukkit.event.Listener", true, var3);
      Class var6 = Class.forName("org.bukkit.plugin.EventExecutor", true, var3);
      Class var7 = Class.forName("org.bukkit.event.EventPriority", true, var3);
      Object var8 = SafeProxy329.newProxyInstance(var5.getClassLoader(), new Class[]{var5}, (var0x, var1x, var2x) -> defaultValue(var1x.getReturnType()));
      KEEP.add(var8);
      Object var9 = SafeProxy329.newProxyInstance(var6.getClassLoader(), new Class[]{var6}, (var1x, var2x, var3x) -> {
         if ("execute".equals(var2x.getName()) && var3x != null && var3x.length >= 2) {
            var2.run(var3x[1]);
         }

         return null;
      });
      KEEP.add(var9);
      Enum var10 = Enum.valueOf(var7.asSubclass(Enum.class), var1);
      Class var11 = Class.forName("org.bukkit.Bukkit");
      Object var12 = Reflect168.callStatic(var11, "getPluginManager");
      Method var13 = null;

      for (Method var17 : var12.getClass().getMethods()) {
         if (var17.getName().equals("registerEvent") && var17.getParameterCount() == 6) {
            var13 = var17;
            break;
         }
      }

      if (var13 == null) {
         throw new NoSuchMethodException("registerEvent");
      }

      GuiSkin490.invoke(var13, var12, new Object[]{var4, var8, var10, var9, plugin, false});
   }

   private static Object defaultValue(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else if (var0 == char.class) {
         return '\u0000';
      } else if (var0 == byte.class) {
         return (byte)0;
      } else if (var0 == short.class) {
         return (short)0;
      } else if (var0 == int.class) {
         return 0;
      } else if (var0 == long.class) {
         return 0L;
      } else if (var0 == float.class) {
         return 0.0F;
      } else {
         return var0 == double.class ? 0.0 : null;
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + (var1.getMessage() == null ? "" : ": " + var1.getMessage());
   }

   @FunctionalInterface
   private interface Fn {
      void run(Object var1) throws Exception;
   }
}
