package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class RuntimeAdjust316 {
   private RuntimeAdjust316() {
   }

   public static void start(Object var0) {
      try {
         patchMessages(var0);
      } catch (Throwable var3) {
      }

      try {
         applyAdvancementRule();
         SchedulerCompat.runTaskTimer(var0, RuntimeAdjust316::applyAdvancementRule, 20L, 1200L);
      } catch (Throwable var2) {
      }
   }

   private static void patchMessages(Object var0) throws Exception {
      Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
      Method var2 = var1.getClass().getMethod("getStringList", String.class);
      Method var3 = var1.getClass().getMethod("set", String.class, Object.class);
      String[] var4 = new String[]{"befehle-regeln.automessages.messages", "systems.automessages.messages"};
      boolean var5 = false;

      for (String var9 : var4) {
         ArrayList var10 = new ArrayList((List)GuiSkin490.invoke(var2, var1, new Object[]{var9}));
         if (!var10.isEmpty()) {
            for (int var11 = 0; var11 < var10.size(); var11++) {
               String var12 = (String)var10.get(var11);
               if (var12 != null && var12.contains("/plot check")) {
                  String var13 = var12;
                  var13 = var13.replace("&besetztes Grundstück", "&bbesetztes Grundstück");
                  var13 = var13.replace("&besetztes Grundstueck", "&bbesetztes Grundstueck");
                  var13 = var13.replace(" ein esetztes Grundstück", " ein &bbesetztes Grundstück");
                  var13 = var13.replace(" ein esetztes Grundstueck", " ein &bbesetztes Grundstueck");
                  if (!var13.equals(var12)) {
                     var10.set(var11, var13);
                     var5 = true;
                  }
               }
            }

            GuiSkin490.invoke(var3, var1, new Object[]{var9, var10});
         }
      }

      if (var5) {
         GuiSkin490.invoke(var0.getClass().getMethod("saveConfig"), var0, new Object[0]);
      }
   }

   private static void applyAdvancementRule() {
      try {
         Class var0 = Class.forName("org.bukkit.Bukkit");
         Class var1 = Class.forName("org.bukkit.GameRule");
         Object var2 = var1.getField("ANNOUNCE_ADVANCEMENTS").get(null);

         for (Object var5 : (Collection)GuiSkin490.invoke(var0.getMethod("getWorlds"), null, new Object[0])) {
            Method var6 = null;
            Method[] var7 = var5.getClass().getMethods();
            int var8 = var7.length;
            int var9 = 0;

            while (true) {
               if (var9 < var8) {
                  Method var10 = var7[var9];
                  if (!var10.getName().equals("setGameRule") || var10.getParameterCount() != 2) {
                     var9++;
                     continue;
                  }

                  var6 = var10;
               }

               if (var6 != null) {
                  GuiSkin490.invoke(var6, var5, new Object[]{var2, Boolean.FALSE});
               }
               break;
            }
         }
      } catch (Throwable var11) {
      }
   }
}
