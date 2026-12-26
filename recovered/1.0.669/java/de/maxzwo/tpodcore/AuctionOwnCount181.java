package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AuctionOwnCount181 {
   private static Object plugin;
   private static final List<Object> keep = new ArrayList<>();

   private AuctionOwnCount181() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      ClassLoader var1 = var0.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var4 = Class.forName("org.bukkit.event.inventory.InventoryOpenEvent", true, var1);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Enum var6 = Enum.valueOf(var5.asSubclass(Enum.class), "MONITOR");
      Object var7 = SafeProxy329.newProxyInstance(
         var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "AuctionOwnCount181Listener")
      );
      Object var8 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute")) {
            try {
               Object var3x = Reflect168.call(var2x[1], "getPlayer");
               later(() -> update(var3x));
            } catch (Throwable var4x) {
            }

            return null;
         } else {
            return objectMethod(var0x, var1x, var2x, "AuctionOwnCount181Executor");
         }
      });
      Class var9 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var10 = Reflect168.callStatic(var9, "getPluginManager");
      Reflect168.call(var10, "registerEvent", var4, var7, var6, var8, plugin, false);
      keep.add(var7);
      keep.add(var8);
   }

   private static void update(Object var0) {
      try {
         Object var1 = auctionInstance();
         UUID var2 = Reflect168.uuid(var0);
         if (var2 == null) {
            return;
         }

         Map var3 = (Map)field(var1, "menu");
         if (!"main".equals(var3.get(var2))) {
            return;
         }

         int var4 = count(var1, var0, "active") + count(var1, var0, "sold") + count(var1, var0, "expired") + count(var1, var0, "deleted");
         Object var5 = Reflect168.call(var0, "getOpenInventory");
         Object var6 = Reflect168.call(var5, "getTopInventory");
         Object var7 = Reflect168.call(var6, "getItem", 4);
         if (var7 == null) {
            return;
         }

         Object var8 = Reflect168.call(var7, "getItemMeta");
         if (var8 == null) {
            return;
         }

         String var9 = Reflect168.cfg(plugin, "auction.menus.open-main.items.own-auctions.Title", "&aEigene Auktionen &8<&e%own_auctions% Auktionen&8>");
         String var10 = var9.replace("%own_auctions%", String.valueOf(var4));
         Reflect168.call(var8, "setDisplayName", Reflect168.color(var10));
         Reflect168.call(var7, "setItemMeta", var8);
         Reflect168.call(var6, "setItem", 4, var7);
      } catch (Throwable var11) {
      }
   }

   private static int count(Object var0, Object var1, String var2) throws Exception {
      Method var3 = null;

      for (Method var7 : var0.getClass().getDeclaredMethods()) {
         if (var7.getName().equals("countOwn") && var7.getParameterCount() == 2) {
            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         return 0;
      }

      var3.setAccessible(true);
      Object var8 = GuiSkin490.invoke(var3, var0, new Object[]{var1, var2});
      return var8 instanceof Number ? ((Number)var8).intValue() : 0;
   }

   private static Object auctionInstance() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.Auction167", true, plugin.getClass().getClassLoader());
      Field var1 = var0.getDeclaredField("INSTANCE");
      var1.setAccessible(true);
      return var1.get(null);
   }

   private static Object field(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0);
   }

   private static void later(Runnable var0) {
      try {
         Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var2 = Reflect168.callStatic(var1, "getScheduler");
         Object var3 = Reflect168.call(var2, "runTaskLater", plugin, var0, 1L);
         keep.add(var0);
         keep.add(var3);
      } catch (Throwable var4) {
      }
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2, String var3) {
      if (var1.getName().equals("toString")) {
         return var3;
      } else if (var1.getName().equals("hashCode")) {
         return System.identityHashCode(var0);
      } else {
         return var1.getName().equals("equals") ? var0 == var2[0] : null;
      }
   }
}
