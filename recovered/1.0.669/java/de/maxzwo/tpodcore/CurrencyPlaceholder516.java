package de.maxzwo.tpodcore;

import java.util.UUID;

public final class CurrencyPlaceholder516 {
   public static String format(EconomyService var0, UUID var1, String var2, String var3, boolean var4) {
      if ("muenzen".equals(var3) && var4) {
         String var5 = var0.formatCurrency(var1, var2, var3, false);
         return var5 == null ? null : "§e" + var5.replaceAll("(?i)§[0-9a-fk-orx]", "");
      } else {
         return var0.formatCurrency(var1, var2, var3, var4);
      }
   }
}
