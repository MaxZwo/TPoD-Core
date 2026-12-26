package de.maxzwo.tpodcore;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class FlowerEligibility414 {
   private FlowerEligibility414() {
   }

   public static boolean allowed(Object var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = "";

      try {
         Class var2 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var3 = GuiSkin490.invoke(var2.getMethod("get"), null, new Object[0]);
         Object var4 = GuiSkin490.invoke(var3.getClass().getMethod("getUserManager"), var3, new Object[0]);
         UUID var5 = (UUID)GuiSkin490.invoke(var0.getClass().getMethod("getUniqueId"), var0, new Object[0]);
         Object var6 = GuiSkin490.invoke(var4.getClass().getMethod("getUser", UUID.class), var4, new Object[]{var5});
         if (var6 != null) {
            var1 = String.valueOf(GuiSkin490.invoke(var6.getClass().getMethod("getPrimaryGroup"), var6, new Object[0])).toLowerCase(Locale.ROOT);
         }
      } catch (Throwable var9) {
      }

      if (var1.isEmpty()) {
         try {
            Object var10 = GuiSkin490.invoke(var0.getClass().getMethod("hasPermission", String.class), var0, new Object[]{"group.jrsupporter"});
            if (Boolean.TRUE.equals(var10)) {
               return false;
            }
         } catch (Throwable var8) {
         }

         try {
            if (Boolean.TRUE.equals(GuiSkin490.invoke(var0.getClass().getMethod("isOp"), var0, new Object[0]))) {
               return true;
            }
         } catch (Throwable var7) {
         }

         return false;
      } else {
         return !var1.equals("jrsupporter") && !var1.equals("jr-supporter")
            ? Set.of(
                  "op",
                  "inhaber",
                  "owner",
                  "admin",
                  "developer",
                  "moderator",
                  "moderator+",
                  "moderatorplus",
                  "supporter",
                  "supporter+",
                  "supporterplus",
                  "streamer",
                  "youtuber"
               )
               .contains(var1)
            : false;
      }
   }
}
