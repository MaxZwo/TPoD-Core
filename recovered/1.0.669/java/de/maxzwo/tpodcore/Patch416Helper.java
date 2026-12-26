package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Patch416Helper {
   private static final Pattern COLORS = Pattern.compile("(?i)(&#[0-9a-f]{6}|&x(?:&[0-9a-f]){6}|&[0-9a-fghijpqs])");

   private Patch416Helper() {
   }

   public static String formatCustom(String var0) {
      if (var0 == null) {
         return "&f&o";
      }

      Matcher var1 = COLORS.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         var1.appendReplacement(var2, Matcher.quoteReplacement(var1.group() + "&o"));
      }

      var1.appendTail(var2);
      return "&f&o" + var2;
   }

   public static void onQuit(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getPlayer"), var0, new Object[0]);
         Object var2 = GuiSkin490.invoke(var1.getClass().getMethod("getUniqueId"), var1, new Object[0]);
         Class var3 = Class.forName("de.maxzwo.tpodcore.Modify383");
         Field var4 = var3.getDeclaredField("SESSIONS");
         var4.setAccessible(true);
         if (var4.get(null) instanceof Map var6) {
            Object var7 = var6.remove(var2);
            if (var7 != null) {
               try {
                  Object var8 = GuiSkin490.invoke(var7.getClass().getMethod("attachment"), var7, new Object[0]);
                  if (var8 != null) {
                     GuiSkin490.invoke(
                        var1.getClass().getMethod("removeAttachment", Class.forName("org.bukkit.permissions.PermissionAttachment")), var1, new Object[]{var8}
                     );
                  }
               } catch (Exception var9) {
               }
            }
         }
      } catch (Throwable var10) {
      }
   }
}
