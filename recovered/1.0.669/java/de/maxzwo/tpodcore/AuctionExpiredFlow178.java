package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AuctionExpiredFlow178 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Set<UUID> RENEWING = new HashSet<>();

   private AuctionExpiredFlow178() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      registerClick();
   }

   private static void registerClick() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var2 = Class.forName("org.bukkit.plugin.EventExecutor", true, var0);
      Class var3 = Class.forName("org.bukkit.event.inventory.InventoryClickEvent", true, var0);
      Class var4 = Class.forName("org.bukkit.event.EventPriority", true, var0);
      Enum var5 = Enum.valueOf(var4.asSubclass(Enum.class), "MONITOR");
      Object var6 = SafeProxy329.newProxyInstance(
         var0, new Class[]{var1}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-ExpiredFlow-183-Listener")
      );
      Object var7 = SafeProxy329.newProxyInstance(var0, new Class[]{var2}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute")) {
            try {
               onClick(var2x[1]);
            } catch (Throwable var4x) {
            }

            return null;
         } else {
            return objectMethod(var0x, var1x, var2x, "TPoD-ExpiredFlow-183-Executor");
         }
      });
      Class var8 = Class.forName("org.bukkit.Bukkit", true, var0);
      Object var9 = Reflect168.callStatic(var8, "getPluginManager");
      Reflect168.call(var9, "registerEvent", var3, var6, var5, var7, plugin, Boolean.FALSE);
      KEEP.add(var6);
      KEEP.add(var7);
   }

   private static void onClick(Object var0) throws Exception {
      Object var1 = Reflect168.call(var0, "getWhoClicked");
      UUID var2 = Reflect168.uuid(var1);
      if (var2 != null) {
         int var3 = -1;

         try {
            Object var4 = Reflect168.call(var0, "getRawSlot");
            if (var4 instanceof Number) {
               var3 = ((Number)var4).intValue();
            }
         } catch (Throwable var11) {
         }

         String var12 = "";

         try {
            Object var5 = Reflect168.call(var0, "getView");
            var12 = strip(String.valueOf(Reflect168.call(var5, "getTitle"))).toLowerCase(Locale.ROOT);
         } catch (Throwable var10) {
         }

         boolean var13 = var12.contains("verfallen") && var3 >= 18;
         Object var6 = auctionInstance();
         Map var7 = mapField(var6, "pending");
         Map var8 = mapField(var6, "menu");
         if (!var13) {
            if (RENEWING.contains(var2)) {
               later(() -> postAction(var2, var1));
            }
         } else {
            String var9 = (String)var8.get(var2);
            if (var7.containsKey(var2) || "create-duration".equals(var9) || "create-confirm".equals(var9)) {
               RENEWING.add(var2);
            }

            later(() -> postAction(var2, var1));
         }
      }
   }

   private static void postAction(UUID var0, Object var1) {
      try {
         Object var2 = auctionInstance();
         Map var3 = mapField(var2, "pending");
         Map var4 = mapField(var2, "menu");
         String var5 = (String)var4.get(var0);
         if (var3.containsKey(var0) || "create-duration".equals(var5) || "create-confirm".equals(var5)) {
            RENEWING.add(var0);
            return;
         }

         RENEWING.remove(var0);
         int var6 = countExpired(var1);
         if (var6 > 0) {
            AuctionExpiryNotify176.openExpiredFor(var1);
         } else {
            Reflect168.call(var1, "closeInventory");
         }
      } catch (Throwable var7) {
      }
   }

   private static int countExpired(Object var0) throws Exception {
      Object var1 = auctionInstance();
      Method var2 = findMethod(var1.getClass(), "countOwn", 2);
      var2.setAccessible(true);
      Object var3 = GuiSkin490.invoke(var2, var1, new Object[]{var0, "expired"});
      return var3 instanceof Number ? ((Number)var3).intValue() : 0;
   }

   private static <K, V> Map<K, V> mapField(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return (Map<K, V>)var2.get(var0);
   }

   private static Object auctionInstance() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.Auction167", true, plugin.getClass().getClassLoader());
      Field var1 = var0.getDeclaredField("INSTANCE");
      var1.setAccessible(true);
      Object var2 = var1.get(null);
      if (var2 == null) {
         throw new IllegalStateException("Auction167 not started");
      } else {
         return var2;
      }
   }

   private static Method findMethod(Class<?> var0, String var1, int var2) throws Exception {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            return var6;
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static void later(Runnable var0) {
      try {
         Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var2 = Reflect168.callStatic(var1, "getScheduler");
         Object var3 = Reflect168.call(var2, "runTaskLater", plugin, var0, 1L);
         KEEP.add(var0);
         KEEP.add(var3);
      } catch (Throwable var4) {
      }
   }

   private static String strip(String var0) {
      return var0 == null ? "" : var0.replaceAll("(?i)§[0-9A-FK-ORX]", "").replaceAll("(?i)&[0-9A-FK-ORX]", "");
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2, String var3) {
      switch (var1.getName()) {
         case "toString":
            return var3;
         case "hashCode":
            return System.identityHashCode(var0);
         case "equals":
            return var0 == (var2 == null ? null : var2[0]);
         default:
            return null;
      }
   }
}
