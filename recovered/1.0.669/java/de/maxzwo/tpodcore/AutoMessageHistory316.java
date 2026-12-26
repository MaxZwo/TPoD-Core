package de.maxzwo.tpodcore;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoMessageHistory316 {
   private static int last = -1;

   private AutoMessageHistory316() {
   }

   public static synchronized String choose(List<?> var0) {
      int var1 = var0 == null ? 0 : var0.size();
      if (var1 == 0) {
         return null;
      }

      if (var1 == 1) {
         return String.valueOf(var0.get(0));
      }

      int var2 = ThreadLocalRandom.current().nextInt(var1);
      if (var2 == last) {
         int var3 = 1 + ThreadLocalRandom.current().nextInt(var1 - 1);
         var2 = (var2 + var3) % var1;
      }

      last = var2;
      return String.valueOf(var0.get(var2));
   }
}
