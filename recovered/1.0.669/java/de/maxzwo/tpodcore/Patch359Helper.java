package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class Patch359Helper {
   private Patch359Helper() {
   }

   private static Object field(Object var0, String var1) throws Exception {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (NoSuchFieldException var4) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   private static Object invoke(Object var0, String var1, Class<?>[] var2, Object... var3) throws Exception {
      for (Class var4 = var0.getClass(); var4 != null; var4 = var4.getSuperclass()) {
         try {
            Method var5 = var4.getDeclaredMethod(var1, var2);
            var5.setAccessible(true);
            return GuiSkin490.invoke(var5, var0, var3);
         } catch (NoSuchMethodException var6) {
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static Object invokePublic(Object var0, String var1, Class<?>[] var2, Object... var3) throws Exception {
      Method var4 = var0.getClass().getMethod(var1, var2);
      return GuiSkin490.invoke(var4, var0, var3);
   }

   private static Object configFrom(Object var0) throws Exception {
      Object var1 = var0;

      try {
         var1 = field(var0, "plugin");
      } catch (Throwable var3) {
      }

      return invokePublic(var1, "getConfig", new Class[0]);
   }

   private static long getLong(Object var0, String var1, long var2) {
      try {
         Object var4 = invokePublic(var0, "getLong", new Class[]{String.class, long.class}, var1, var2);
         return ((Number)var4).longValue();
      } catch (Throwable var5) {
         return var2;
      }
   }

   private static List<String> getList(Object var0, String var1) {
      try {
         Object var2 = invokePublic(var0, "getStringList", new Class[]{String.class}, var1);
         return var2 instanceof List ? (List)var2 : List.of();
      } catch (Throwable var3) {
         return List.of();
      }
   }

   private static String getString(Object var0, String var1, String var2) {
      try {
         Object var3 = invokePublic(var0, "getString", new Class[]{String.class, String.class}, var1, var2);
         return var3 == null ? var2 : var3.toString();
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static boolean hasPermission(Object var0, String var1) {
      try {
         return Boolean.TRUE.equals(invokePublic(var0, "hasPermission", new Class[]{String.class}, var1));
      } catch (Throwable var3) {
         return false;
      }
   }

   private static boolean isOp(Object var0) {
      try {
         return Boolean.TRUE.equals(invokePublic(var0, "isOp", new Class[0]));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static Object luckPermsUser(Object var0) {
      try {
         Class var1 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var2 = GuiSkin490.invoke(var1.getMethod("get"), null, new Object[0]);
         Object var3 = GuiSkin490.invoke(var2.getClass().getMethod("getUserManager"), var2, new Object[0]);
         Object var4 = invokePublic(var0, "getUniqueId", new Class[0]);
         return GuiSkin490.invoke(var3.getClass().getMethod("getUser", UUID.class), var3, new Object[]{var4});
      } catch (Throwable var5) {
         return null;
      }
   }

   public static boolean isInhaber(Object var0) {
      if (hasPermission(var0, "tpodcore.all")) {
         return true;
      }

      if (var0 == null) {
         return false;
      }

      try {
         Object var1 = luckPermsUser(var0);
         if (var1 != null) {
            try {
               Object var2 = GuiSkin490.invoke(var1.getClass().getMethod("getPrimaryGroup"), var1, new Object[0]);
               if (var2 != null && "op".equalsIgnoreCase(var2.toString())) {
                  return true;
               }
            } catch (Throwable var7) {
            }

            try {
               Object var10 = GuiSkin490.invoke(var1.getClass().getMethod("getNodes"), var1, new Object[0]);
               if (var10 instanceof Iterable) {
                  for (Object var4 : (Iterable)var10) {
                     try {
                        Object var5 = GuiSkin490.invoke(var4.getClass().getMethod("getKey"), var4, new Object[0]);
                        if (var5 != null && "group.op".equalsIgnoreCase(var5.toString())) {
                           return true;
                        }
                     } catch (Throwable var6) {
                     }
                  }
               }
            } catch (Throwable var8) {
            }
         }
      } catch (Throwable var9) {
      }

      return hasPermission(var0, "group.op");
   }

   public static String resolvedPrimaryGroup(Object var0) {
      if (isInhaber(var0)) {
         return "op";
      }

      try {
         Object var1 = luckPermsUser(var0);
         if (var1 != null) {
            Object var2 = GuiSkin490.invoke(var1.getClass().getMethod("getPrimaryGroup"), var1, new Object[0]);
            if (var2 != null) {
               return var2.toString();
            }
         }
      } catch (Throwable var3) {
      }

      return "default";
   }

   private static String primaryGroup(Object var0, Object var1) {
      if (isInhaber(var1)) {
         return "op";
      }

      try {
         for (Method var5 : var0.getClass().getDeclaredMethods()) {
            if ((var5.getName().equals("getPrimaryGroup") || var5.getName().equals("primaryGroup")) && var5.getParameterCount() == 1) {
               var5.setAccessible(true);
               Object var6 = GuiSkin490.invoke(var5, var0, new Object[]{var1});
               return var6 == null ? null : var6.toString().toLowerCase(Locale.ROOT);
            }
         }
      } catch (Throwable var8) {
      }

      try {
         String var9 = resolvedPrimaryGroup(var1);
         return var9 == null ? null : var9.toLowerCase(Locale.ROOT);
      } catch (Throwable var7) {
         return null;
      }
   }

   private static boolean rankListed(Object var0, String var1, String var2, Object var3) {
      for (String var6 : getList(var0, var1)) {
         if (var6 != null) {
            String var7 = var6.toLowerCase(Locale.ROOT);
            if (var2 != null && var2.equals(var7)) {
               return true;
            }

            if ("op".equals(var7) && isInhaber(var3)) {
               return true;
            }

            if (hasPermission(var3, "group." + var7)) {
               return true;
            }
         }
      }

      return false;
   }

   public static long signCooldown(Object var0, Object var1) {
      return RankRules485.signCooldown(var0, var1);
   }

   public static long headCooldownMillis(Object var0, Object var1, String var2) {
      return RankRules485.headCooldownMillis(var0, var1, var2);
   }

   public static long skullValueSeconds(Object var0) {
      try {
         Object var1 = configFrom(var0);
         return Math.max(0L, getLong(var1, "cooldowns.skullvalue.default-cooldown-seconds", getLong(var1, "cooldowns.skullvalue.cooldown-seconds", 21600L)));
      } catch (Throwable var2) {
         return 21600L;
      }
   }

   public static Object flowerReward(Object var0, Object var1) {
      try {
         if (isInhaber(var1)) {
            Object var2 = invoke(var0, "getConfiguredFlowerReward", new Class[]{String.class}, "op");
            if (var2 != null) {
               return var2;
            }
         }

         String var10 = primaryGroup(var0, var1);
         Object var3 = invoke(var0, "getConfiguredFlowerReward", new Class[]{String.class}, var10);
         if (var3 != null) {
            return var3;
         }

         Method var4 = null;

         for (Method var8 : var0.getClass().getDeclaredMethods()) {
            if (var8.getName().equals("resolveFlowerRankFallback") && var8.getParameterCount() == 2) {
               var4 = var8;
               break;
            }
         }

         if (var4 != null) {
            var4.setAccessible(true);
            Object var11 = GuiSkin490.invoke(var4, var0, new Object[]{var1, var10});
            if (var11 != null) {
               return invoke(var0, "getConfiguredFlowerReward", new Class[]{String.class}, var11.toString());
            }
         }
      } catch (Throwable var9) {
      }

      return null;
   }

   public static long flowerRemaining(Object var0, Object var1) {
      try {
         Object var2 = configFrom(var0);
         String var3 = primaryGroup(var0, var1);
         if (!isOp(var1) && !rankListed(var2, "cooldowns.sign-flower.bypass-ranks", var3, var1)) {
            Method var4 = var0.getClass().getDeclaredMethod("currentMondayEpochDay");
            var4.setAccessible(true);
            long var5 = ((Number)GuiSkin490.invoke(var4, var0, new Object[0])).longValue();
            Map var7 = (Map)field(var0, "flowerWeeks");
            Object var8 = invokePublic(var1, "getUniqueId", new Class[0]);
            Object var9 = var7.get(var8);
            long var10 = var9 instanceof Number ? ((Number)var9).longValue() : Long.MIN_VALUE;
            if (var10 != var5) {
               return 0L;
            }

            String var12 = getString(var2, "cooldowns.sign-flower.timezone", "Europe/Berlin");

            ZoneId var13;
            try {
               var13 = ZoneId.of(var12);
            } catch (Throwable var16) {
               var13 = ZoneId.of("Europe/Berlin");
            }

            ZonedDateTime var14 = ZonedDateTime.now(var13);
            ZonedDateTime var15 = var14.toLocalDate().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atStartOfDay(var13);
            return Math.max(1L, Duration.between(var14, var15).getSeconds());
         } else {
            return 0L;
         }
      } catch (Throwable var17) {
         return 0L;
      }
   }
}
