package de.maxzwo.tpodcore;

import java.util.Arrays;
import java.util.StringJoiner;

public final class BoosterDisplay496 {
   static final String[] TYPES = new String[]{"fly", "woodcutter", "miner", "farmer", "hunter", "fisher"};
   static final String[] GLYPHS = new String[]{
      "\ue323\ue324",
      "\ue305\ue306\ue307\ue308\ue309\ue30a",
      "\ue30b\ue30c\ue30d\ue30e\ue30f\ue310",
      "\ue311\ue312\ue313\ue314\ue315\ue316",
      "\ue317\ue318\ue319\ue31a\ue31b\ue31c",
      "\ue31d\ue31e\ue31f\ue320\ue321\ue322"
   };
   private static volatile int[] levels = new int[6];
   private static volatile long[] expires = new long[6];

   public static void refresh() {
      int[] var0 = new int[6];
      long[] var1 = new long[6];

      for (int var2 = 0; var2 < 6; var2++) {
         Object var3 = ResourcePack490.value("boosters." + TYPES[var2] + ".level", 0);
         Object var4 = ResourcePack490.value("boosters." + TYPES[var2] + ".expires-at", 0L);
         var0[var2] = var3 instanceof Number ? Math.max(0, Math.min(GLYPHS[var2].length() - 1, ((Number)var3).intValue())) : 0;
         var1[var2] = var4 instanceof Number ? ((Number)var4).longValue() : 0L;
      }

      levels = var0;
      expires = var1;
   }

   public static int level(int var0, long var1) {
      int var3 = levels[var0];
      long var4 = expires[var0];
      return var3 <= 0 || var4 != 0L && var4 <= var1 ? 0 : var3;
   }

   public static boolean active() {
      for (int var0 = 0; var0 < 6; var0++) {
         if (level(var0, System.currentTimeMillis()) > 0) {
            return true;
         }
      }

      return false;
   }

   public static String state(Object var0) {
      if (!active()) {
         return "";
      } else {
         return ResourcePack490.currentPack(var0) ? "§r§f\ue303§r" : "§a↑";
      }
   }

   public static String label(Object var0) {
      return active() ? "§dBooster aktiv" : "";
   }

   public static String icons(Object var0) {
      if (ResourcePack490.currentPack(var0) && active()) {
         StringJoiner var1 = new StringJoiner(" ", "§r§f", "§r");

         for (int var2 = 0; var2 < 6; var2++) {
            int var3 = level(var2, System.currentTimeMillis());
            if (var3 > 0) {
               var1.add(String.valueOf(GLYPHS[var2].charAt(var3)));
            }
         }

         return var1.toString();
      } else {
         return "";
      }
   }

   public static void update(String var0, int var1, long var2) throws Exception {
      if (!Arrays.asList(TYPES).contains(var0)) {
         throw new IllegalArgumentException("Unbekannter Booster");
      }

      Object var4 = ResourcePack490.call(ResourcePack490.plugin, "getConfig");
      ResourcePack490.call(var4, "set", "resource-pack.boosters." + var0 + ".level", Math.max(0, var1));
      ResourcePack490.call(var4, "set", "resource-pack.boosters." + var0 + ".expires-at", var2);
      ResourcePack490.call(ResourcePack490.plugin, "saveConfig");
      refresh();
   }
}
