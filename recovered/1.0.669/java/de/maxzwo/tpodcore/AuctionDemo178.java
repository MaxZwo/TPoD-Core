package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AuctionDemo178 {
   private static Object plugin;
   private static final List<Object> keep = new ArrayList<>();
   private static boolean doneRuntime;
   private static final String KEY = "internal.tests.auction-expiry-maxzwo-three-178";

   private AuctionDemo178() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      boolean var1 = false;

      try {
         var1 = Reflect168.bool(Reflect168.call(Reflect168.config(var0), "getBoolean", "internal.tests.auction-expiry-maxzwo-three-178"));
      } catch (Throwable var6) {
      }

      if (!var1) {
         Class var2 = Class.forName("org.bukkit.Bukkit", true, var0.getClass().getClassLoader());
         Object var3 = Reflect168.callStatic(var2, "getScheduler");
         Runnable var4 = AuctionDemo178::tick;
         Object var5 = Reflect168.call(var3, "runTaskTimer", var0, var4, 20L, 40L);
         keep.add(var4);
         keep.add(var5);
      }
   }

   private static void tick() {
      if (!doneRuntime) {
         try {
            Class var7 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
            Object var1 = Reflect168.callStatic(var7, "getPlayerExact", "MaxZwo");
            if (var1 == null || !Reflect168.bool(Reflect168.call(var1, "isOnline"))) {
               return;
            }

            doneRuntime = true;
            createThreeExpired(var1);
            AuctionExpiryNotify176.sendDemo(var1, "&f64x Kartoffel");
            Object var2 = Reflect168.config(plugin);
            Reflect168.call(var2, "set", "internal.tests.auction-expiry-maxzwo-three-178", true);
            Reflect168.call(plugin, "saveConfig");

            try {
               CoreSystems168.log("[178] Drei verfallene Testauktionen + Testnachricht für MaxZwo angelegt.");
            } catch (Throwable var5) {
            }
         } catch (Throwable var6) {
            Throwable var0 = var6;

            try {
               CoreSystems168.log("[178] Auction-Demo Fehler: " + CoreSystems168.root(var0));
            } catch (Throwable var4) {
            }
         }
      }
   }

   private static void createThreeExpired(Object var0) throws Exception {
      Object var1 = Reflect168.config(plugin);
      UUID var2 = Reflect168.uuid(var0);
      String var3 = Reflect168.name(var0);

      String var4;
      try {
         var4 = AuctionRank168.color(var0);
      } catch (Throwable var15) {
         var4 = "&f";
      }

      String[] var5 = new String[]{"POTATO", "CARROT", "BREAD"};
      int[] var6 = new int[]{64, 32, 16};
      long[] var7 = new long[]{350L, 450L, 550L};
      long var8 = System.currentTimeMillis();
      int var10 = 1;

      try {
         Object var11 = Reflect168.call(var1, "getInt", "auction.data.next-id", 1);
         if (var11 instanceof Number) {
            var10 = ((Number)var11).intValue();
         }
      } catch (Throwable var14) {
      }

      for (int var16 = 0; var16 < 3; var16++) {
         while (Reflect168.call(var1, "get", "auction.data.items." + var10) != null) {
            var10++;
         }

         int var12 = var10++;
         String var13 = "auction.data.items." + var12;
         Reflect168.call(var1, "set", var13 + ".owner-uuid", var2.toString());
         Reflect168.call(var1, "set", var13 + ".owner-name", var3);
         Reflect168.call(var1, "set", var13 + ".owner-color", var4);
         Reflect168.call(var1, "set", var13 + ".price", var7[var16]);
         Reflect168.call(var1, "set", var13 + ".category", "food");
         Reflect168.call(var1, "set", var13 + ".status", "expired");
         Reflect168.call(var1, "set", var13 + ".created", var8 - 10800000L - var16 * 60000L);
         Reflect168.call(var1, "set", var13 + ".expires", var8 - 3600000L - var16 * 60000L);
         Reflect168.call(var1, "set", var13 + ".duration-name", "2 Stunden");
         Reflect168.call(var1, "set", var13 + ".item", item(var5[var16], var6[var16]));
      }

      Reflect168.call(var1, "set", "auction.data.next-id", var10);
      Reflect168.call(plugin, "saveConfig");
   }

   private static Object item(String var0, int var1) throws Exception {
      ClassLoader var2 = plugin.getClass().getClassLoader();
      Class var3 = Class.forName("org.bukkit.Material", true, var2);
      Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), var0);
      Class var5 = Class.forName("org.bukkit.inventory.ItemStack", true, var2);

      Object var10000;
      try {
         var10000 = var5.getConstructor(var3, int.class).newInstance(var4, var1);
      } catch (NoSuchMethodException var8) {
         Object var7 = var5.getConstructor(var3).newInstance(var4);
         Reflect168.call(var7, "setAmount", var1);
         return GuiSkin490.icon(var7, "de/maxzwo/tpodcore/AuctionDemo178", -1);
      }

      return GuiSkin490.icon(var10000, "de/maxzwo/tpodcore/AuctionDemo178", -1);
   }
}
