package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AuctionSearchFix185 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Set<UUID> SHORT_TERM_HANDLED = Collections.synchronizedSet(new HashSet<>());

   private AuctionSearchFix185() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      unregisterLegacyAuctionChatRace();
      registerClick();
      registerCommandGuard();
      Object var1 = scheduler();
      Runnable var2 = AuctionSearchFix185::safePatchAll;
      Object var3 = Reflect168.call(var1, "runTaskTimer", plugin, var2, 1L, 1L);
      KEEP.add(var2);
      KEEP.add(var3);
   }

   private static void unregisterLegacyAuctionChatRace() {
      try {
         ClassLoader var0 = plugin.getClass().getClassLoader();
         Class var1 = Class.forName("org.bukkit.event.player.AsyncPlayerChatEvent", true, var0);
         Method var2 = var1.getMethod("getHandlerList");
         Object var3 = GuiSkin490.invoke(var2, null, new Object[0]);
         Object var4 = Reflect168.call(var3, "getRegisteredListeners");
         if (var4 == null || !var4.getClass().isArray()) {
            return;
         }

         int var5 = Array.getLength(var4);

         for (int var6 = 0; var6 < var5; var6++) {
            Object var7 = Array.get(var4, var6);

            try {
               Object var8 = Reflect168.call(var7, "getPlugin");
               if (var8 == plugin) {
                  Reflect168.call(var3, "unregister", var7);
               }
            } catch (Throwable var9) {
            }
         }
      } catch (Throwable var10) {
      }
   }

   private static void registerClick() throws Exception {
      registerEvent("org.bukkit.event.inventory.InventoryClickEvent", "LOWEST", AuctionSearchFix185::onClick, "TPoD-AuctionSearchFix187-Click");
   }

   private static void registerCommandGuard() throws Exception {
      registerEvent("org.bukkit.event.player.PlayerCommandPreprocessEvent", "LOWEST", AuctionSearchFix185::onCommand, "TPoD-AuctionSearchFix187-Command");
   }

   private static void registerEvent(String var0, String var1, AuctionSearchFix185.Handler var2, String var3) throws Exception {
      ClassLoader var4 = plugin.getClass().getClassLoader();
      Class var5 = Class.forName("org.bukkit.event.Listener", true, var4);
      Class var6 = Class.forName("org.bukkit.plugin.EventExecutor", true, var4);
      Class var7 = Class.forName(var0, true, var4);
      Class var8 = Class.forName("org.bukkit.event.EventPriority", true, var4);
      Enum var9 = Enum.valueOf(var8.asSubclass(Enum.class), var1);
      Object var10 = SafeProxy329.newProxyInstance(var4, new Class[]{var5}, (var1x, var2x, var3x) -> objectMethod(var1x, var2x, var3x, var3 + "-Listener"));
      Object var11 = SafeProxy329.newProxyInstance(var4, new Class[]{var6}, (var2x, var3x, var4x) -> {
         if ("execute".equals(var3x.getName())) {
            try {
               var2.accept(var4x[1]);
            } catch (Throwable var6x) {
            }

            return null;
         } else {
            return objectMethod(var2x, var3x, var4x, var3 + "-Executor");
         }
      });
      Class var12 = Class.forName("org.bukkit.Bukkit", true, var4);
      Object var13 = Reflect168.callStatic(var12, "getPluginManager");
      Reflect168.call(var13, "registerEvent", var7, var10, var9, var11, plugin, Boolean.FALSE);
      KEEP.add(var10);
      KEEP.add(var11);
   }

   private static void onCommand(Object var0) throws Exception {
      String var1 = String.valueOf(Reflect168.call(var0, "getMessage")).trim();
      if (var1.startsWith("/")) {
         String[] var2 = var1.substring(1).trim().split("\\s+");
         if (var2.length >= 2) {
            String var3 = var2[0].toLowerCase(Locale.ROOT);
            if (var3.equals("ah") || var3.equals("auction") || var3.equals("auktion")) {
               if (var2[1].equalsIgnoreCase("search")) {
                  if (var2.length >= 3) {
                     String var4 = String.join(" ", Arrays.copyOfRange(var2, 2, var2.length)).trim();
                     Object var5 = Reflect168.call(var0, "getPlayer");
                     Object var6 = auctionInstance();
                     if (var6 != null) {
                        if (visibleLength(var4) < 3) {
                           Reflect168.call(var0, "setCancelled", Boolean.TRUE);
                           send(var6, var5, "&cDer Suchparameter muss mindestens 3 Zeichen lang sein. &8(&7&oFarbcodes werden bei der Suche ignoriert!&8)");
                        } else {
                           if (!hasMatches(var6, var4)) {
                              Reflect168.call(var0, "setCancelled", Boolean.TRUE);
                              send(var6, var5, "&cFür den Suchparameter '&7" + var4 + "&c' konnte keine Auktion gefunden werden.");
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void onClick(Object var0) throws Exception {
      Object var1 = Reflect168.call(var0, "getWhoClicked");
      UUID var2 = Reflect168.uuid(var1);
      if (var2 != null) {
         Object var3 = auctionInstance();
         if (var3 != null) {
            String var4 = menuState(var3, var2);
            if ("all".equals(var4)) {
               Map var5 = mapField(var3, "searchTerm");
               String var6 = (String)var5.get(var2);
               if (var6 != null && !var6.isBlank()) {
                  Object var7 = Reflect168.call(var1, "getOpenInventory");
                  Object var8 = Reflect168.call(var7, "getTopInventory");
                  int var9 = ((Number)Reflect168.call(var8, "getSize")).intValue();
                  if (var9 == 54) {
                     int var10 = ((Number)Reflect168.call(var0, "getRawSlot")).intValue();
                     if (var10 == 49) {
                        try {
                           Reflect168.call(var0, "setCancelled", Boolean.TRUE);
                        } catch (Throwable var19) {
                        }

                        Map var11 = mapField(var3, "sortMode");
                        int var12 = var11.getOrDefault(var2, 0);
                        int var13 = (var12 + 1) % 4;
                        var11.put(var2, var13);

                        try {
                           invokePrivate(var3, "clickSound", var1);
                        } catch (Throwable var18) {
                        }

                        Map var14 = mapField(var3, "allCategory");
                        Map var15 = mapField(var3, "allPage");
                        String var16 = var14.getOrDefault(var2, "unsorted");
                        int var17 = var15.getOrDefault(var2, 1);
                        invokePrivate(var3, "openAll", var1, var16, var17, var6);
                        patchPlayer(var3, var1);
                     }
                  }
               }
            }
         }
      }
   }

   private static void safePatchAll() {
      try {
         Object var0 = auctionInstance();
         if (var0 == null) {
            return;
         }

         Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var2 = Reflect168.callStatic(var1, "getOnlinePlayers");
         if (!(var2 instanceof Iterable)) {
            return;
         }

         for (Object var4 : (Iterable)var2) {
            try {
               patchPlayer(var0, var4);
            } catch (Throwable var6) {
            }
         }
      } catch (Throwable var7) {
      }
   }

   private static void patchPlayer(Object var0, Object var1) throws Exception {
      UUID var2 = Reflect168.uuid(var1);
      if (var2 != null && "all".equals(menuState(var0, var2))) {
         Map var3 = mapField(var0, "searchTerm");
         String var4 = (String)var3.get(var2);
         if (var4 != null && !var4.isBlank()) {
            if (visibleLength(var4) < 3) {
               if (SHORT_TERM_HANDLED.add(var2)) {
                  send(var0, var1, "&cDer Suchparameter muss mindestens 3 Zeichen lang sein. &8(&7&oFarbcodes werden bei der Suche ignoriert!&8)");
                  var3.remove(var2);

                  try {
                     Reflect168.call(var1, "closeInventory");
                  } catch (Throwable var14) {
                  }

                  try {
                     mapField(var0, "menu").remove(var2);
                  } catch (Throwable var13) {
                  }

                  try {
                     mapField(var0, "displaySlots").remove(var2);
                  } catch (Throwable var12) {
                  }
               }
            } else {
               SHORT_TERM_HANDLED.remove(var2);
               Object var5 = Reflect168.call(var1, "getOpenInventory");
               Object var6 = Reflect168.call(var5, "getTopInventory");
               int var7 = ((Number)Reflect168.call(var6, "getSize")).intValue();
               if (var7 == 54) {
                  patchSearchLayout(var0, var6, var4);
               }

               if (!hasMatches(var0, var4)) {
                  if (var7 != 27) {
                     openNoResults(var0, var1, var5, var6, var4);
                  } else {
                     patchNoResults(var0, var6, var4);
                  }
               } else {
                  if (var7 == 27) {
                     Map var8 = mapField(var0, "allCategory");
                     String var9 = var8.getOrDefault(var2, "unsorted");
                     invokePrivate(var0, "openAll", var1, var9, 1, var4);
                     Object var10 = Reflect168.call(var1, "getOpenInventory");
                     Object var11 = Reflect168.call(var10, "getTopInventory");
                     patchSearchLayout(var0, var11, var4);
                  }
               }
            }
         } else {
            SHORT_TERM_HANDLED.remove(var2);
         }
      }
   }

   private static void patchSearchLayout(Object var0, Object var1, String var2) throws Exception {
      int var3 = ((Number)Reflect168.call(var1, "getSize")).intValue();
      if (var3 == 54) {
         setItem(var1, 48, null);
         Object var4 = Reflect168.call(var1, "getItem", 50);
         if (var4 != null && !isAir(var4)) {
            setItem(var1, 49, var4);
         }

         setItem(var1, 50, null);

         for (int var5 = 1; var5 <= 8; var5++) {
            setItem(var1, var5, null);
         }

         Object var6 = searchInfoItem(var0, var2);
         setItem(var1, 4, var6);
      }
   }

   private static void openNoResults(Object var0, Object var1, Object var2, Object var3, String var4) throws Exception {
      if (((Number)Reflect168.call(var3, "getSize")).intValue() == 54) {
         patchSearchLayout(var0, var3, var4);
      }

      String var5;
      try {
         var5 = String.valueOf(Reflect168.call(var2, "getTitle"));
      } catch (Throwable var9) {
         var5 = "&8Auktionshaus - Suche";
      }

      Object var6 = invokePrivate(var0, "inventory", 27, var5);

      for (int var7 = 0; var7 < 18; var7++) {
         Object var8 = Reflect168.call(var3, "getItem", var7);
         setItem(var6, var7, var8);
      }

      patchNoResults(var0, var6, var4);
      invokePrivate(var0, "openTrackedTransition", var1, var6, "all");
   }

   private static void patchNoResults(Object var0, Object var1, String var2) throws Exception {
      int var3 = ((Number)Reflect168.call(var1, "getSize")).intValue();
      if (var3 == 27) {
         setItem(var1, 4, searchInfoItem(var0, var2));
         List var4 = Arrays.asList("&8► &fEs konnten keine Auktionen", "  &fgefunden werden für deine", "  &fSuchanfrage &b&o" + var2 + "&f.");
         Object var5 = invokePrivate(var0, "makeItem", "BARRIER", "&cDüster hier...", var4, Boolean.FALSE, 1);
         setItem(var1, 22, var5);
      }
   }

   private static Object searchInfoItem(Object var0, String var1) throws Exception {
      List var2 = Arrays.asList("&8► &b" + var1, "", "&8[&b&lℹ&8] &7&oFarbcodes werden bei der", "   &7&oSuche ignoriert.");
      Object var3 = invokePrivate(var0, "makeItem", "ANVIL", "&eAngegebener Suchparameter:", var2, Boolean.FALSE, 1);
      forceNoGlow(var3);
      return var3;
   }

   private static boolean hasMatches(Object var0, String var1) {
      try {
         Object var2 = invokePrivate(var0, "activeAuctions", var1);
         return var2 instanceof Collection && !((Collection)var2).isEmpty();
      } catch (Throwable var3) {
         return true;
      }
   }

   private static int visibleLength(String var0) {
      if (var0 == null) {
         return 0;
      }

      String var1 = var0.replaceAll("(?i)[&§][0-9A-FK-ORX]", "");
      return var1.trim().codePointCount(0, var1.trim().length());
   }

   private static void send(Object var0, Object var1, String var2) {
      try {
         invokePrivate(var0, "send", var1, var2);
      } catch (Throwable var6) {
         try {
            Reflect168.call(var1, "sendMessage", var2.replace('&', '§'));
         } catch (Throwable var5) {
         }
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

   private static boolean isAir(Object var0) {
      try {
         return "AIR".equals(String.valueOf(Reflect168.call(Reflect168.call(var0, "getType"), "name")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String menuState(Object var0, UUID var1) throws Exception {
      Map var2 = mapField(var0, "menu");
      return (String)var2.get(var1);
   }

   private static <K, V> Map<K, V> mapField(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return (Map<K, V>)var2.get(var0);
   }

   private static void setItem(Object var0, int var1, Object var2) throws Exception {
      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals("setItem") && var7.getParameterCount() == 2 && var7.getParameterTypes()[0] == int.class) {
            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException("Inventory.setItem");
      }

      GuiSkin490.invoke(var3, var0, new Object[]{var1, var2});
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

   private static Object invokePrivate(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) throws Exception {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            Class[] var7 = var6.getParameterTypes();
            boolean var8 = true;

            for (int var9 = 0; var9 < var7.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = wrap(var7[var9]);
                  if (!var10.isAssignableFrom(var2[var9].getClass())) {
                     var8 = false;
                     break;
                  }
               }
            }

            if (var8) {
               return var6;
            }
         }
      }

      throw new NoSuchMethodException(var1 + "/" + var2.length);
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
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

   private static Object objectMethod(Object var0, Method var1, Object[] var2, String var3) {
      return switch (var1.getName()) {
         case "toString" -> var3;
         case "hashCode" -> System.identityHashCode(var0);
         case "equals" -> var0 == (var2 == null ? null : var2[0]);
         default -> null;
      };
   }

   @FunctionalInterface
   private interface Handler {
      void accept(Object var1) throws Exception;
   }
}
