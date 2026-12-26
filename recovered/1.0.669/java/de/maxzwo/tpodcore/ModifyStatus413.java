package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;

public final class ModifyStatus413 {
   private ModifyStatus413() {
   }

   public static String value(Object var0) {
      if (var0 == null) {
         return Fixes537.modify("", var0);
      }

      try {
         Method var1 = var0.getClass().getMethod("getUniqueId");
         UUID var2 = (UUID)GuiSkin490.invoke(var1, var0, new Object[0]);
         Field var3 = Modify383.class.getDeclaredField("SESSIONS");
         var3.setAccessible(true);
         Object var4 = var3.get(null);
         if (var4 instanceof Map && ((Map)var4).containsKey(var2)) {
            return Fixes537.modify("&8[&a⛏&8] &aModify", var0);
         }
      } catch (Throwable var5) {
      }

      return Fixes537.modify("", var0);
   }

   public static Object flower(Object var0, Object var1) {
      try {
         String var2 = RankResolver314.resolve(var1);
         if (var2 != null && (var2.equalsIgnoreCase("jrsupporter") || var2.equalsIgnoreCase("jrsupporter+"))) {
            return null;
         }
      } catch (Throwable var3) {
      }

      return Patch404Helper.flowerReward(var0, var1);
   }
}
