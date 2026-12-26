package de.maxzwo.tpodcore;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public final class Patch404Helper {
   private Patch404Helper() {
   }

   public static Object flowerReward(Object var0, Object var1) {
      try {
         String var2 = Patch359Helper.resolvedPrimaryGroup(var1);
         if (var2 != null && var2.equalsIgnoreCase("jrsupporter")) {
            return null;
         }

         Object var3 = Patch359Helper.flowerReward(var0, var1);
         if (var3 != null) {
            return var3;
         }

         if (!Patch359Helper.isInhaber(var1)) {
            return null;
         }

         Method var4 = findMethod(var0.getClass(), "getConfiguredFlowerReward", String.class);
         if (var4 != null) {
            var4.setAccessible(true);

            for (String var8 : new String[]{"op", "owner", "inhaber"}) {
               Object var9 = GuiSkin490.invoke(var4, var0, new Object[]{var8});
               if (var9 != null) {
                  return var9;
               }
            }
         }

         Class var11 = Class.forName("org.bukkit.Material");
         Enum var12 = Enum.valueOf(var11.asSubclass(Enum.class), "BLUE_ORCHID");
         Class var13 = Class.forName("de.maxzwo.tpodcore.SignSystemIntegrated$FlowerReward", true, var0.getClass().getClassLoader());
         Constructor var14 = var13.getDeclaredConstructor(String.class, var11);
         var14.setAccessible(true);
         return var14.newInstance("&4&lBlumenstrauß", var12);
      } catch (Throwable var10) {
         return null;
      }
   }

   public static long flowerRemaining(Object var0, Object var1) {
      return Patch359Helper.flowerRemaining(var0, var1);
   }

   public static long signCooldown(Object var0, Object var1) {
      return Patch359Helper.signCooldown(var0, var1);
   }

   private static Method findMethod(Class<?> var0, String var1, Class<?>... var2) {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         try {
            return var3.getDeclaredMethod(var1, var2);
         } catch (NoSuchMethodException var5) {
         }
      }

      return null;
   }
}
