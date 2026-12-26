package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

public final class RuntimeFix150Tools {
   private RuntimeFix150Tools() {
   }

   public static Object makeHead(Object var0, String var1, String var2, List<String> var3) throws Exception {
      ClassLoader var4 = var0.getClass().getClassLoader();
      Class var5 = Class.forName("de.maxzwo.tpodcore.AuctionModule", true, var4);
      Method var6 = findStatic(var5, "head", 3);
      var6.setAccessible(true);
      String[] var7 = var3 == null ? new String[0] : var3.toArray(new String[0]);
      return GuiSkin490.invoke(var6, null, new Object[]{var1, var2, var7});
   }

   public static Object makeItem(Object var0, String var1, String var2, List<String> var3, int var4, boolean var5) throws Exception {
      ClassLoader var6 = var0.getClass().getClassLoader();
      Class var7 = Class.forName("org.bukkit.Material", true, var6);
      Enum var8 = Enum.valueOf(var7.asSubclass(Enum.class), var1);
      Class var9 = Class.forName("de.maxzwo.tpodcore.AuctionModule", true, var6);
      Method var10 = findStatic(var9, "itemList", 3);
      var10.setAccessible(true);
      Object var11 = GuiSkin490.invoke(var10, null, new Object[]{var8, var2, var3});
      if (var11 != null) {
         try {
            GuiSkin490.invoke(var11.getClass().getMethod("setAmount", int.class), var11, new Object[]{Math.max(1, Math.min(99, var4))});
         } catch (Throwable var14) {
         }

         if (var5) {
            try {
               Method var12 = findStatic(var9, "glow", 1);
               var12.setAccessible(true);
               var11 = GuiSkin490.invoke(var12, null, new Object[]{var11});
            } catch (Throwable var13) {
            }
         }
      }

      return GuiSkin490.icon(var11, "de/maxzwo/tpodcore/RuntimeFix150Tools", -1);
   }

   private static Method findStatic(Class<?> var0, String var1, int var2) throws NoSuchMethodException {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (Modifier.isStatic(var6.getModifiers()) && var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            return var6;
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }
}
