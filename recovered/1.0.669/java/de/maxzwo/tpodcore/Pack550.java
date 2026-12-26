package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Pack550 {
   static Object field(String var0) throws Exception {
      Field var1 = Vote550.cls("de.maxzwo.tpodcore.ResourcePack490").getDeclaredField(var0);
      var1.setAccessible(true);
      return var1.get(null);
   }

   public static String bullets(String var0) {
      return var0 == null ? null : var0.replace('▪', '•').replace('·', '•');
   }

   public static boolean matches(String var0, String var1) {
      return var0 != null && var1 != null && var0.matches("(?i)[0-9a-f]{40}") && var0.equalsIgnoreCase(var1.trim());
   }

   public static boolean currentPack(Object var0) {
      try {
         if (!Boolean.TRUE.equals(Vote550.core("ResourcePack490", "enabled"))) {
            return false;
         }

         UUID var1 = Vote550.id(var0);
         if (!((Set)field("loaded")).contains(var1)) {
            return false;
         }

         String var2 = (String)((Map)field("requestedHashes")).get(var1);
         String var3 = String.valueOf(Vote550.core("ResourcePack490", "value", "sha1", ""));
         return matches(var2, var3);
      } catch (Exception var4) {
         return false;
      }
   }
}
