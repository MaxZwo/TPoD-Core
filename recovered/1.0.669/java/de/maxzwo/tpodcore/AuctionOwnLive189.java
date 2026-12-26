package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public final class AuctionOwnLive189 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Set<UUID> OWN_OPEN = new HashSet<>();
   private static long ticks;

   private AuctionOwnLive189() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      Object var1 = scheduler();
      Runnable var2 = AuctionOwnLive189::safeTick;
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
         Map var1 = mapField(var0, "displaySlots");
         Map var2 = mapField(var0, "menu");
         if (var1 != null && var2 != null) {
            if (bukkitCall("getOnlinePlayers") instanceof Iterable var4) {
               HashSet var5 = new HashSet();

               for (Object var7 : var4) {
                  try {
                     UUID var8 = Reflect168.uuid(var7);
                     if (var8 != null && "own".equals(var2.get(var8))) {
                        Object var9 = Reflect168.call(var7, "getOpenInventory");
                        String var10 = String.valueOf(Reflect168.call(var9, "getTitle"));
                        if (var10.contains("Eigene")) {
                           Object var11 = Reflect168.call(var9, "getTopInventory");
                           Number var12 = (Number)Reflect168.call(var11, "getSize");
                           int var13 = var12 == null ? 0 : var12.intValue();
                           if (var13 >= 27) {
                              Map var14 = (Map)var1.get(var8);
                              if (var14 != null && !var14.isEmpty()) {
                                 var5.add(var8);
                                 boolean var15 = !OWN_OPEN.contains(var8);
                                 boolean var16 = var15 || ticks % 20L == 0L;

                                 for (Entry var18 : new ArrayList(var14.entrySet())) {
                                    int var19 = var18.getKey() == null ? -1 : (Integer)var18.getKey();
                                    int var20 = var18.getValue() == null ? -1 : (Integer)var18.getValue();
                                    if (var19 >= 0 && var19 < var13 && var20 >= 0) {
                                       Object var21 = findAuction(var0, var20);
                                       if (var21 != null) {
                                          Object var22 = safeField(var21, "item");
                                          if (var16) {
                                             Object var23 = auctionDisplay(var0, var21, var7);
                                             if (var23 != null) {
                                                if (shouldGlow(var22)) {
                                                   restoreEnchants(var22, var23);
                                                }

                                                Reflect168.call(var11, "setItem", var19, var23);
                                             }
                                          } else if (shouldGlow(var22)) {
                                             Object var25 = Reflect168.call(var11, "getItem", var19);
                                             if (var25 != null && !isAir(var25)) {
                                                restoreEnchants(var22, var25);
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  } catch (Throwable var24) {
                  }
               }

               OWN_OPEN.retainAll(var5);
               OWN_OPEN.addAll(var5);
            }
         }
      }
   }

   private static Object auctionDisplay(Object var0, Object var1, Object var2) {
      try {
         Method var3 = findMethod(var0.getClass(), "auctionDisplay", 3);
         var3.setAccessible(true);
         return GuiSkin490.invoke(var3, var0, new Object[]{var1, var2, Boolean.TRUE});
      } catch (Throwable var4) {
         return null;
      }
   }

   private static Object findAuction(Object var0, int var1) {
      try {
         Method var2 = findMethod(var0.getClass(), "allAuctions", 0);
         var2.setAccessible(true);
         Object var3 = GuiSkin490.invoke(var2, var0, new Object[0]);
         if (var3 instanceof Iterable) {
            for (Object var6 : (Iterable)var3) {
               if (safeField(var6, "id") instanceof Number var8 && var8.intValue() == var1) {
                  return var6;
               }
            }
         }
      } catch (Throwable var9) {
      }

      return null;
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
               if (Boolean.TRUE.equals(var2)) {
                  return true;
               }
            } catch (Throwable var6) {
            }

            try {
               if (Reflect168.call(var1, "getEnchants") instanceof Map var3 && !var3.isEmpty()) {
                  return true;
               }
            } catch (Throwable var5) {
            }

            try {
               Object var9 = Reflect168.call(var1, "getEnchantmentGlintOverride");
               if (Boolean.TRUE.equals(var9)) {
                  return true;
               }
            } catch (Throwable var4) {
            }
         }

         return Reflect168.call(var0, "getEnchantments") instanceof Map var11 && !var11.isEmpty();
      } catch (Throwable var7) {
         return false;
      }
   }

   private static void restoreEnchants(Object var0, Object var1) {
      if (var1 != null) {
         try {
            if (var0 != null) {
               try {
                  if (Reflect168.call(var0, "getEnchantments") instanceof Map var3) {
                     for (Entry var5 : var3.entrySet()) {
                        if (var5.getKey() != null && var5.getValue() instanceof Number var6) {
                           try {
                              Reflect168.call(var1, "addUnsafeEnchantment", var5.getKey(), var6.intValue());
                           } catch (Throwable var12) {
                           }
                        }
                     }
                  }
               } catch (Throwable var14) {
               }
            }

            Object var16 = Reflect168.call(var1, "getItemMeta");
            if (var16 == null) {
               return;
            }

            try {
               ClassLoader var17 = plugin.getClass().getClassLoader();
               Class var18 = Class.forName("org.bukkit.inventory.ItemFlag", true, var17);
               Enum var19 = Enum.valueOf(var18.asSubclass(Enum.class), "HIDE_ENCHANTS");
               Object var20 = Array.newInstance(var18, 1);
               Array.set(var20, 0, var19);

               for (Method var10 : var16.getClass().getMethods()) {
                  if (var10.getName().equals("removeItemFlags") && var10.getParameterCount() == 1 && var10.getParameterTypes()[0].isArray()) {
                     GuiSkin490.invoke(var10, var16, new Object[]{var20});
                     break;
                  }
               }
            } catch (Throwable var13) {
            }

            try {
               Reflect168.call(var16, "setEnchantmentGlintOverride", Boolean.TRUE);
            } catch (Throwable var11) {
            }

            Reflect168.call(var1, "setItemMeta", var16);
         } catch (Throwable var15) {
         }
      }
   }

   private static boolean isAir(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getType");
         return var1 == null || "AIR".equals(String.valueOf(var1));
      } catch (Throwable var2) {
         return true;
      }
   }

   private static Object auctionInstance() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.Auction167", true, plugin.getClass().getClassLoader());
      Field var1 = var0.getDeclaredField("INSTANCE");
      var1.setAccessible(true);
      return var1.get(null);
   }

   private static Map<?, ?> mapField(Object var0, String var1) {
      try {
         Field var2 = var0.getClass().getDeclaredField(var1);
         var2.setAccessible(true);
         return var2.get(var0) instanceof Map var4 ? var4 : Collections.emptyMap();
      } catch (Throwable var5) {
         return Collections.emptyMap();
      }
   }

   private static Object safeField(Object var0, String var1) {
      try {
         return Reflect168.field(var0, var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static Method findMethod(Class<?> var0, String var1, int var2) throws Exception {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2) {
               return var7;
            }
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static Object scheduler() throws Exception {
      return bukkitCall("getScheduler");
   }

   private static Object bukkitCall(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return Reflect168.callStatic(var1, var0);
   }
}
