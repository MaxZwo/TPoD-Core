package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class AuctionSearchChatGuard184 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private AuctionSearchChatGuard184() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;

      try {
         register("io.papermc.paper.event.player.AsyncChatEvent");
      } catch (Throwable var3) {
      }

      try {
         register("org.bukkit.event.player.AsyncPlayerChatEvent");
      } catch (Throwable var2) {
      }
   }

   private static void register(String var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var4 = Class.forName(var0, true, var1);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Enum var6 = Enum.valueOf(var5.asSubclass(Enum.class), "LOWEST");
      Object var7 = SafeProxy329.newProxyInstance(
         var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-AuctionSearchGuard184-Listener")
      );
      Object var8 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute")) {
            try {
               onChat(var2x[1]);
            } catch (Throwable var4x) {
            }

            return null;
         } else {
            return objectMethod(var0x, var1x, var2x, "TPoD-AuctionSearchGuard184-Executor");
         }
      });
      Class var9 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var10 = Reflect168.callStatic(var9, "getPluginManager");
      Reflect168.call(var10, "registerEvent", var4, var7, var6, var8, plugin, Boolean.FALSE);
      KEEP.add(var7);
      KEEP.add(var8);
   }

   private static void onChat(Object var0) throws Exception {
      Object var1;
      try {
         var1 = Reflect168.call(var0, "getPlayer");
      } catch (Throwable var5) {
         return;
      }

      UUID var2 = Reflect168.uuid(var1);
      if (var2 != null && isSearching(var2)) {
         try {
            Reflect168.call(var0, "setCancelled", Boolean.TRUE);
         } catch (Throwable var4) {
         }
      }
   }

   private static boolean isSearching(UUID var0) throws Exception {
      Object var1 = auctionInstance();
      if (var1 == null) {
         return false;
      }

      Field var2 = var1.getClass().getDeclaredField("searching");
      var2.setAccessible(true);
      Object var3 = var2.get(var1);
      return var3 instanceof Set && ((Set)var3).contains(var0);
   }

   private static Object auctionInstance() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.Auction167", true, plugin.getClass().getClassLoader());
      Field var1 = var0.getDeclaredField("INSTANCE");
      var1.setAccessible(true);
      return var1.get(null);
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2, String var3) {
      return switch (var1.getName()) {
         case "toString" -> var3;
         case "hashCode" -> System.identityHashCode(var0);
         case "equals" -> var0 == (var2 == null ? null : var2[0]);
         default -> null;
      };
   }
}
