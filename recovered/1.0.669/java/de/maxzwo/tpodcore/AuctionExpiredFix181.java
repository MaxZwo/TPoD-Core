package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AuctionExpiredFix181 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();

   private AuctionExpiredFix181() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      register("org.bukkit.event.player.PlayerCommandPreprocessEvent", "HIGHEST", AuctionExpiredFix181::onCommandPreprocess);
   }

   private static void register(String var0, String var1, AuctionExpiredFix181.Handler var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName("org.bukkit.event.Listener", true, var3);
      Class var5 = Class.forName("org.bukkit.plugin.EventExecutor", true, var3);
      Class var6 = Class.forName(var0, true, var3);
      Class var7 = Class.forName("org.bukkit.event.EventPriority", true, var3);
      Enum var8 = Enum.valueOf(var7.asSubclass(Enum.class), var1);
      Object var9 = SafeProxy329.newProxyInstance(
         var3, new Class[]{var4}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-183-SelfMsg-Listener")
      );
      Object var10 = SafeProxy329.newProxyInstance(var3, new Class[]{var5}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            try {
               var2.handle(var3x[1]);
            } catch (Throwable var5x) {
            }

            return null;
         } else {
            return objectMethod(var1x, var2x, var3x, "TPoD-183-SelfMsg-Executor");
         }
      });
      Class var11 = Class.forName("org.bukkit.Bukkit", true, var3);
      Object var12 = Reflect168.callStatic(var11, "getPluginManager");
      Reflect168.call(var12, "registerEvent", var6, var9, var8, var10, plugin, Boolean.FALSE);
      KEEP.add(var9);
      KEEP.add(var10);
   }

   private static void onCommandPreprocess(Object var0) throws Exception {
      String var1 = String.valueOf(Reflect168.call(var0, "getMessage"));
      if (var1 != null && var1.startsWith("/")) {
         String[] var2 = var1.substring(1).trim().split("\\s+", 3);
         if (var2.length >= 2) {
            String var3 = var2[0].toLowerCase(Locale.ROOT);
            int var4 = var3.indexOf(58);
            if (var4 >= 0) {
               var3 = var3.substring(var4 + 1);
            }

            if (var3.equals("msg") || var3.equals("message") || var3.equals("tell") || var3.equals("w") || var3.equals("whisper")) {
               Object var5 = Reflect168.call(var0, "getPlayer");
               String var6 = Reflect168.name(var5);
               if (var6 != null && var6.equalsIgnoreCase(var2[1])) {
                  Reflect168.call(var0, "setCancelled", Boolean.TRUE);
                  Reflect168.send(var5, "&cSuch logic, much wow!");
               }
            }
         }
      }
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

   private interface Handler {
      void handle(Object var1) throws Exception;
   }
}
