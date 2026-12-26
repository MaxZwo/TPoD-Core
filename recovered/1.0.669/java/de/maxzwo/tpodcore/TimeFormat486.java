package de.maxzwo.tpodcore;

public final class TimeFormat486 {
   private TimeFormat486() {
   }

   private static String unit(long var0, String var2, String var3) {
      return var0 + " " + (var0 == 1L ? var2 : var3);
   }

   public static String format(long var0) {
      var0 = Math.max(0L, var0);
      long var2 = var0 / 86400L;
      long var4 = var0 % 86400L / 3600L;
      long var6 = var0 % 3600L / 60L;
      long var8 = var0 % 60L;
      if (var2 > 0L) {
         return unit(var2, "Tag", "Tage") + " und " + unit(var4, "Stunde", "Stunden");
      } else if (var4 > 0L) {
         return unit(var4, "Stunde", "Stunden") + " und " + unit(var6, "Minute", "Minuten");
      } else {
         return var6 > 0L ? unit(var6, "Minute", "Minuten") + " und " + unit(var8, "Sekunde", "Sekunden") : unit(var8, "Sekunde", "Sekunden");
      }
   }

   public static String head(long var0, long var2) {
      var0 = Math.max(0L, var0);
      var2 = Math.max(0L, var2);
      long var4 = var0 > 153722867280912930L ? Long.MAX_VALUE : var0 * 60L;
      var4 = var2 > Long.MAX_VALUE - var4 ? Long.MAX_VALUE : var4 + var2;
      return "&cVerfügbar in: &7&o" + format(var4);
   }
}
