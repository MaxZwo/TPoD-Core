package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class SkullProfile314 {
   private SkullProfile314() {
   }

   public static void fix(Object var0) {
      if (var0 != null) {
         try {
            Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getItemMeta"), var0, new Object[0]);
            if (var1 == null) {
               return;
            }

            Object var2 = null;

            try {
               var2 = GuiSkin490.invoke(var1.getClass().getMethod("getOwningPlayer"), var1, new Object[0]);
            } catch (Throwable var10) {
            }

            if (var2 != null) {
               try {
                  Object var3 = GuiSkin490.invoke(var2.getClass().getMethod("getPlayerProfile"), var2, new Object[0]);
                  if (var3 != null) {
                     try {
                        if (GuiSkin490.invoke(var3.getClass().getMethod("update"), var3, new Object[0]) instanceof Future var5) {
                           var3 = var5.get(5L, TimeUnit.SECONDS);
                        }
                     } catch (Throwable var9) {
                     }

                     for (Method var7 : var1.getClass().getMethods()) {
                        if (var7.getName().equals("setOwnerProfile") && var7.getParameterCount() == 1) {
                           GuiSkin490.invoke(var7, var1, new Object[]{var3});
                           break;
                        }
                     }
                  }
               } catch (Throwable var11) {
               }
            }

            try {
               GuiSkin490.invoke(var1.getClass().getMethod("setLore", List.class), var1, new Object[]{null});
            } catch (Throwable var8) {
            }

            for (Method var18 : var0.getClass().getMethods()) {
               if (var18.getName().equals("setItemMeta") && var18.getParameterCount() == 1) {
                  GuiSkin490.invoke(var18, var0, new Object[]{var1});
                  break;
               }
            }
         } catch (Throwable var12) {
         }
      }
   }
}
