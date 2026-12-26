package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TPoDCore402 extends TPoDCore383 {
   private static final Map<Character, String> HEX = new HashMap<>();

   @Override
   public void onEnable() {
      super.onEnable();

      try {
         ClassLoader var1 = this.getClass().getClassLoader();
         Class var2 = Class.forName("org.bukkit.Bukkit", true, var1);
         Object var3 = GuiSkin490.invoke(var2.getMethod("getScheduler"), null, new Object[0]);
         Method var4 = find(var3.getClass(), "runTaskTimer", this, this::fixOpenChatColorMenus, 5L, 5L);
         if (var4 != null) {
            GuiSkin490.invoke(var4, var3, new Object[]{this, this::fixOpenChatColorMenus, 5L, 5L});
         }
      } catch (Throwable var5) {
         this.getLogger().warning("ChatColor-Lore-Fix konnte nicht gestartet werden: " + root(var5));
      }
   }

   private void fixOpenChatColorMenus() {
      try {
         ClassLoader var1 = this.getClass().getClassLoader();
         Class var2 = Class.forName("org.bukkit.Bukkit", true, var1);
         Object var3 = GuiSkin490.invoke(var2.getMethod("getOnlinePlayers"), null, new Object[0]);
         if (!(var3 instanceof Iterable)) {
            return;
         }

         for (Object var6 : (Iterable)var3) {
            try {
               Object var7 = call(var6, "getOpenInventory");
               if (var7 != null) {
                  Object var8 = call(var7, "getTopInventory");
                  if (var8 != null && this.isChatColorInventory(var7, var8)) {
                     int var9 = ((Number)call(var8, "getSize")).intValue();

                     for (int var10 = 0; var10 < var9; var10++) {
                        Object var11 = call(var8, "getItem", var10);
                        if (var11 != null) {
                           Object var12 = call(var11, "getItemMeta");
                           if (var12 != null && call(var12, "getLore") instanceof List var14 && !var14.isEmpty()) {
                              ArrayList var15 = new ArrayList(var14.size());
                              boolean var16 = false;

                              for (Object var18 : var14) {
                                 String var19 = var18 == null ? "" : String.valueOf(var18);
                                 String var20 = fixChatCodeLine(var19);
                                 var15.add(var20);
                                 if (!var20.equals(var19)) {
                                    var16 = true;
                                 }
                              }

                              if (var16) {
                                 call(var12, "setLore", var15);
                                 call(var11, "setItemMeta", var12);
                                 call(var8, "setItem", var10, var11);
                              }
                           }
                        }
                     }
                  }
               }
            } catch (Throwable var21) {
            }
         }
      } catch (Throwable var22) {
      }
   }

   private boolean isChatColorInventory(Object var1, Object var2) {
      try {
         Object var3 = call(var2, "getHolder");
         if (var3 != null && var3.getClass().getName().endsWith("ChatColorMenuHolder")) {
            return true;
         }
      } catch (Throwable var5) {
      }

      try {
         Object var7 = call(var1, "getTitle");
         String var4 = strip(String.valueOf(var7)).toLowerCase(Locale.ROOT);
         return var4.contains("chat") && (var4.contains("color") || var4.contains("farbe"));
      } catch (Throwable var6) {
         return false;
      }
   }

   private static String fixChatCodeLine(String var0) {
      String var1 = strip(var0).toLowerCase(Locale.ROOT);
      if (!var1.contains("chatcode")) {
         return var0;
      }

      int var2 = -1;
      char var3 = 0;

      for (char var5 : HEX.keySet()) {
         int var6 = var0.toLowerCase(Locale.ROOT).lastIndexOf("&" + var5);
         if (var6 > var2) {
            var2 = var6;
            var3 = var5;
         }
      }

      if (var2 < 0) {
         return var0;
      }

      String var7;
      for (var7 = var0.substring(0, var2); var7.length() >= 2 && var7.charAt(var7.length() - 2) == 167; var7 = var7.substring(0, var7.length() - 2)) {
         char var8 = Character.toLowerCase(var7.charAt(var7.length() - 1));
         if ("0123456789abcdefklmnor".indexOf(var8) < 0) {
            break;
         }
      }

      String var9 = var0.substring(var2 + 2);
      return var7 + legacyHex(HEX.get(var3)) + "&" + var3 + var9;
   }

   private static String legacyHex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");

      for (char var5 : var0.toCharArray()) {
         var1.append('§').append(var5);
      }

      return var1.toString();
   }

   private static String strip(String var0) {
      return var0 == null ? "" : var0.replaceAll("(?i)\\u00A7x(?:\\u00A7[0-9a-f]){6}", "").replaceAll("(?i)\\u00A7[0-9a-fk-or]", "");
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = find(var0.getClass(), var1, var2);
      if (var3 == null) {
         throw new NoSuchMethodException(var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method find(Class<?> var0, String var1, Object... var2) {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            Class[] var7 = var6.getParameterTypes();
            boolean var8 = true;

            for (int var9 = 0; var9 < var7.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = var2[var9].getClass();
                  if (var7[var9].isPrimitive()) {
                     var7[var9] = wrap(var7[var9]);
                  }

                  if (!var7[var9].isAssignableFrom(var10)) {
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

      return null;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (var0 == long.class) {
         return Long.class;
      } else if (var0 == int.class) {
         return Integer.class;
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

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   static {
      HEX.put('g', "0088FF");
      HEX.put('h', "85D344");
      HEX.put('i', "5A0CEC");
      HEX.put('j', "E8CE9B");
      HEX.put('p', "712E36");
      HEX.put('q', "FC5E1F");
      HEX.put('s', "6340A3");
   }
}
