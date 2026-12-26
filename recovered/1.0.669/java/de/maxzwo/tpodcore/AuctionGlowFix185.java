package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;

public final class AuctionGlowFix185 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static long ticks;

   private AuctionGlowFix185() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      Object var1 = scheduler();
      Runnable var2 = AuctionGlowFix185::safeTick;
      Object var3 = Reflect168.call(var1, "runTaskTimer", plugin, var2, 1L, 1L);
      KEEP.add(var2);
      KEEP.add(var3);
   }

   private static void safeTick() {
      try {
         tick();
      } catch (Throwable var1) {
      }
   }

   private static void tick() throws Exception {
      ticks++;
      Object var0 = auctionInstance();
      if (var0 != null) {
         Field var1 = var0.getClass().getDeclaredField("displaySlots");
         var1.setAccessible(true);
         Map var2 = (Map)var1.get(var0);
         if (var2 == null) {
            var2 = Collections.emptyMap();
         }

         Map var3 = mapField(var0, "searchTerm");
         Map var4 = mapField(var0, "menu");
         Class var5 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var6 = Reflect168.callStatic(var5, "getOnlinePlayers");
         if (var6 instanceof Iterable) {
            for (Object var8 : (Iterable)var6) {
               UUID var9 = Reflect168.uuid(var8);
               if (var9 != null) {
                  Object var10 = Reflect168.call(var8, "getOpenInventory");
                  Object var11 = Reflect168.call(var10, "getTopInventory");
                  int var12 = ((Number)Reflect168.call(var11, "getSize")).intValue();
                  String var13 = (String)var3.get(var9);
                  boolean var14 = "all".equals(var4.get(var9)) && var13 != null && !var13.isBlank();
                  if (var14 && var12 > 4) {
                     Object var15 = Reflect168.call(var11, "getItem", 4);
                     forceNoGlow(var15);
                  }

                  if ("all".equals(var4.get(var9))) {
                     Map var28 = (Map)var2.get(var9);
                     if (var28 != null && !var28.isEmpty()) {
                        for (Entry var17 : new ArrayList(var28.entrySet())) {
                           try {
                              int var18 = (Integer)var17.getKey();
                              if (var18 >= 18 && var18 <= 44 && var18 < var12) {
                                 Object var19 = auctionById(var0, (Integer)var17.getValue());
                                 if (var19 != null && "active".equalsIgnoreCase(String.valueOf(field(var19, "status")))) {
                                    Object var20 = field(var19, "item");
                                    Object var21;
                                    if (ticks % 20L == 0L) {
                                       var21 = auctionDisplay(var0, var19, var8);
                                       if (var21 != null) {
                                          Reflect168.call(var11, "setItem", var18, var21);
                                       }
                                    } else {
                                       var21 = Reflect168.call(var11, "getItem", var18);
                                    }

                                    if (var21 != null && !isAir(var21)) {
                                       long var22 = longField(var19, "expires");
                                       long var24 = var22 - System.currentTimeMillis();
                                       String var26 = remaining(var0, var22);
                                       patchTimeColor(var21, var26, var24 > 0L && var24 < 300000L);
                                       if (shouldGlow(var20)) {
                                          restoreGlow(var21);
                                       }
                                    }
                                 }
                              }
                           } catch (Throwable var27) {
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static Object auctionDisplay(Object var0, Object var1, Object var2) {
      try {
         for (Method var6 : var0.getClass().getDeclaredMethods()) {
            if (var6.getName().equals("auctionDisplay") && var6.getParameterCount() == 3) {
               var6.setAccessible(true);
               return GuiSkin490.invoke(var6, var0, new Object[]{var1, var2, Boolean.FALSE});
            }
         }
      } catch (Throwable var7) {
      }

      return null;
   }

   private static String remaining(Object var0, long var1) {
      try {
         Method var3 = var0.getClass().getDeclaredMethod("remaining", long.class);
         var3.setAccessible(true);
         return String.valueOf(GuiSkin490.invoke(var3, var0, new Object[]{var1}));
      } catch (Throwable var4) {
         return "";
      }
   }

   private static void patchTimeColor(Object var0, String var1, boolean var2) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         try {
            Object var3 = Reflect168.call(var0, "getItemMeta");
            if (var3 == null) {
               return;
            }

            Object var4 = Reflect168.call(var3, "getLore");
            if (!(var4 instanceof List)) {
               return;
            }

            ArrayList var5 = new ArrayList((List)var4);
            boolean var6 = false;
            String var7 = var2 ? "§c" : "§b";

            for (int var8 = 0; var8 < var5.size(); var8++) {
               if (var5.get(var8) instanceof String var10) {
                  int var11 = var10.indexOf(var1);
                  if (var11 >= 0) {
                     String var12 = var10.substring(0, var11);
                     int var13 = var12.lastIndexOf("§b");
                     int var14 = var12.lastIndexOf("§c");
                     int var15 = Math.max(var13, var14);
                     if (var15 >= 0) {
                        String var16 = var10.substring(0, var15) + var7 + var10.substring(var15 + 2);
                        if (!var16.equals(var10)) {
                           var5.set(var8, var16);
                           var6 = true;
                        }
                     } else {
                        String var18 = var10.substring(0, var11) + var7 + var10.substring(var11);
                        var5.set(var8, var18);
                        var6 = true;
                     }
                  }
               }
            }

            if (var6) {
               Reflect168.call(var3, "setLore", var5);
               Reflect168.call(var0, "setItemMeta", var3);
            }
         } catch (Throwable var17) {
         }
      }
   }

   private static boolean shouldGlow(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         Object var1 = Reflect168.call(var0, "getItemMeta");
         if (var1 != null) {
            try {
               Object var2 = Reflect168.call(var1, "hasEnchants");
               if (var2 instanceof Boolean && (Boolean)var2) {
                  return true;
               }
            } catch (Throwable var5) {
            }

            try {
               Object var7 = Reflect168.call(var1, "getEnchants");
               if (var7 instanceof Map && !((Map)var7).isEmpty()) {
                  return true;
               }
            } catch (Throwable var4) {
            }

            try {
               Object var8 = Reflect168.call(var1, "getEnchantmentGlintOverride");
               if (Boolean.TRUE.equals(var8)) {
                  return true;
               }
            } catch (Throwable var3) {
            }
         }

         Object var9 = Reflect168.call(var0, "getEnchantments");
         return var9 instanceof Map && !((Map)var9).isEmpty();
      } catch (Throwable var6) {
         return false;
      }
   }

   private static void restoreGlow(Object var0) throws Exception {
      Object var1 = Reflect168.call(var0, "getItemMeta");
      if (var1 != null) {
         try {
            ClassLoader var2 = plugin.getClass().getClassLoader();
            Class var3 = Class.forName("org.bukkit.inventory.ItemFlag", true, var2);
            Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), "HIDE_ENCHANTS");
            Object var5 = Array.newInstance(var3, 1);
            Array.set(var5, 0, var4);

            for (Method var9 : var1.getClass().getMethods()) {
               if (var9.getName().equals("removeItemFlags") && var9.getParameterCount() == 1 && var9.getParameterTypes()[0].isArray()) {
                  GuiSkin490.invoke(var9, var1, new Object[]{var5});
                  break;
               }
            }
         } catch (Throwable var11) {
         }

         try {
            Reflect168.call(var1, "setEnchantmentGlintOverride", Boolean.TRUE);
         } catch (Throwable var10) {
         }

         Reflect168.call(var0, "setItemMeta", var1);
      }
   }

   private static void forceNoGlow(Object var0) {
      if (var0 != null) {
         try {
            Object var1 = Reflect168.call(var0, "getItemMeta");
            if (var1 == null) {
               return;
            }

            try {
               Reflect168.call(var1, "setEnchantmentGlintOverride", Boolean.FALSE);
            } catch (Throwable var3) {
            }

            Reflect168.call(var0, "setItemMeta", var1);
         } catch (Throwable var4) {
         }
      }
   }

   private static <K, V> Map<K, V> mapField(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return (Map<K, V>)var2.get(var0);
   }

   private static boolean isAir(Object var0) {
      try {
         return "AIR".equals(String.valueOf(Reflect168.call(Reflect168.call(var0, "getType"), "name")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static Object auctionById(Object var0, int var1) {
      try {
         Method var2 = var0.getClass().getDeclaredMethod("auction", int.class);
         var2.setAccessible(true);
         return GuiSkin490.invoke(var2, var0, new Object[]{var1});
      } catch (Throwable var3) {
         return null;
      }
   }

   private static Object field(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0);
   }

   private static long longField(Object var0, String var1) {
      try {
         Object var2 = field(var0, var1);
         return var2 instanceof Number ? ((Number)var2).longValue() : 0L;
      } catch (Throwable var3) {
         return 0L;
      }
   }

   private static Object auctionInstance() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.Auction167", true, plugin.getClass().getClassLoader());
      Field var1 = var0.getDeclaredField("INSTANCE");
      var1.setAccessible(true);
      return var1.get(null);
   }

   private static Object scheduler() throws Exception {
      Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return Reflect168.callStatic(var0, "getScheduler");
   }
}
