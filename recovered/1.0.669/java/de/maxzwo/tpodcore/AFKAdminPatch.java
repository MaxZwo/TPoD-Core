package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.Set;

public final class AFKAdminPatch {
   private static final String TAG = "tpodcore_afkadmin";

   private AFKAdminPatch() {
   }

   public static boolean handle(Object var0, Object var1) {
      try {
         call(var0, "getUniqueId");
         boolean var2 = bool(call(var0, "isOp")) || bool(call(var0, "hasPermission", "tpodcore.afk.admin"));
         if (!var2) {
            actionbar(var0, "&cDafür hast du keine Berechtigung!");
            return true;
         }

         boolean var3 = !hasTag(var0, "tpodcore_afkadmin");
         call(var0, var3 ? "addScoreboardTag" : "removeScoreboardTag", "tpodcore_afkadmin");
         AFKPatch.adminStateChanged(var1, var0, var3);
         actionbar(var0, var3 ? "&6AFK-Admin &8» &aBewegung aktiviert" : "&6AFK-Admin &8» &cBewegung deaktiviert");

         try {
            call(var0, "updateCommands");
         } catch (Throwable var6) {
         }

         return true;
      } catch (Throwable var7) {
         try {
            actionbar(var0, "&cAFK-Admin konnte nicht umgeschaltet werden.");
         } catch (Throwable var5) {
         }

         return true;
      }
   }

   private static boolean hasTag(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getScoreboardTags");
         return var2 instanceof Set && ((Set)var2).contains(var1);
      } catch (Throwable var3) {
         return false;
      }
   }

   private static boolean bool(Object var0) {
      return Boolean.TRUE.equals(var0);
   }

   private static void actionbar(Object var0, String var1) {
      try {
         Class var10 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer");
         Object var11 = GuiSkin490.invoke(var10.getMethod("legacyAmpersand"), null, new Object[0]);
         Object var4 = GuiSkin490.invoke(var10.getMethod("deserialize", String.class), var11, new Object[]{var1});
         Class var5 = Class.forName("net.kyori.adventure.text.Component");
         Method var6 = var0.getClass().getMethod("sendActionBar", var5);
         GuiSkin490.invoke(var6, var0, new Object[]{var4});
      } catch (Throwable var9) {
         try {
            String var2 = var1.replace('&', '§');
            Method var3 = var0.getClass().getMethod("sendActionBar", String.class);
            GuiSkin490.invoke(var3, var0, new Object[]{var2});
         } catch (Throwable var8) {
            try {
               call(var0, "sendMessage", var1.replace('&', '§'));
            } catch (Throwable var7) {
            }
         }
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compatible(var7.getParameterTypes(), var2)) {
            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var1);
      } else {
         return GuiSkin490.invoke(var3, var0, var2);
      }
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = wrap(var0[var2]);
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }
}
